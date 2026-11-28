package com.lord.MazeMod;

import com.lord.MazeMod.WorldGen.GenMaze;
import com.lord.MazeMod.WorldGen.MazeChunk;
import com.lord.MazeMod.WorldGen.MazeLighting;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.management.PlayerChunkMapEntry;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class MazeModEventHandler {
    private final Map<World, Set<ChunkPos>> surfaceCleanup = new WeakHashMap<>();
    private final Map<World, Set<ChunkPos>> relight = new WeakHashMap<>();
    private static int surfaceY() { return 6 * MazeMod.MazeLayers + 5; }
    private static boolean isMaze(World world) {
        return !world.isRemote && world.provider.getDimension() == MazeMod.DimID;
    }

    @SubscribeEvent public void checkSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (isMaze(event.getWorld()) && event.getEntityLiving() instanceof EntityPigZombie
                && event.getY() >= surfaceY()) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent public void onSpawn(EntityJoinWorldEvent event) {
        if (!isMaze(event.getWorld())) return;
        if (event.getEntity() instanceof EntityPigZombie && event.getEntity().posY >= surfaceY()) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof EntityWitherSkeleton && event.getWorld().getBiome(event.getEntity().getPosition()) == MazeMod.getBiome("Withering Maze")) {
            EntityWitherSkeleton skeleton = (EntityWitherSkeleton) event.getEntity();
            skeleton.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0);
            if (skeleton.getRNG().nextInt(4) != 0) skeleton.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        }
    }

    @SubscribeEvent public void onChunkLoad(ChunkEvent.Load event) {
        if (!isMaze(event.getWorld())) return;
        Chunk chunk = event.getChunk();
        if (!(chunk instanceof MazeChunk)) {
            ChunkPos pos = new ChunkPos(chunk.x, chunk.z);
            surfaceCleanup.computeIfAbsent(event.getWorld(), w -> new LinkedHashSet<>()).add(pos);
            relight.computeIfAbsent(event.getWorld(), w -> new LinkedHashSet<>()).add(pos);
        }
    }

    @SubscribeEvent public void onChunkUnload(ChunkEvent.Unload event) {
        ChunkPos pos = new ChunkPos(event.getChunk().x,event.getChunk().z);
        Set<ChunkPos> pending = surfaceCleanup.get(event.getWorld());
        if (pending != null) pending.remove(pos);
        pending = relight.get(event.getWorld());
        if (pending != null) pending.remove(pos);
    }

    @SubscribeEvent public void onWorldUnload(WorldEvent.Unload event) {
        surfaceCleanup.remove(event.getWorld());
        relight.remove(event.getWorld());
        GenMaze.clearCache(event.getWorld());
    }

    @SubscribeEvent public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isMaze(event.world) || !(event.world instanceof WorldServer)) return;
        Set<ChunkPos> pending = surfaceCleanup.get(event.world);
        WorldServer world = (WorldServer) event.world;
        if (pending == null) pending = java.util.Collections.emptySet();
        int y = surfaceY();
        for (int count = 0; count < 1 && !pending.isEmpty(); count++) {
            Iterator<ChunkPos> iterator = pending.iterator();
            ChunkPos coords = iterator.next();
            iterator.remove();
            Chunk chunk = world.getChunkProvider().getLoadedChunk(coords.x, coords.z);
            if (chunk == null) continue;
            int removed = 0;
            cleanup: for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
                BlockPos pos = new BlockPos((coords.x << 4) + dx, y, (coords.z << 4) + dz);
                if (chunk.getBlockState(pos).getBlock() == Blocks.FIRE && chunk.getBlockState(pos.down()).getBlock() == Blocks.NETHERRACK) {
                    world.setBlockState(pos, Blocks.AIR.getDefaultState(), 18);
                    if (++removed >= 16) { pending.add(coords); break cleanup; }
                }
            }
        }
    // Repair loaded legacy chunks only. Never generate neighbours to repair lighting.
        if (world.getTotalWorldTime() % 10 == 0) repairOne(world);
    }

    private void repairOne(WorldServer world) {
        Set<ChunkPos> pending = relight.get(world);
        if (pending == null || pending.isEmpty()) return;
        int attempts = Math.min(16, pending.size());
        while (attempts-- > 0) {
            Iterator<ChunkPos> it = pending.iterator();
            ChunkPos pos = it.next(); it.remove();
            Chunk target = world.getChunkProvider().getLoadedChunk(pos.x,pos.z);
            if (target == null) continue;
            final Chunk[] neighbours = new Chunk[9];
            int height = MazeLighting.terrainHeight();
            boolean ready = true;
            for (int dz=-1;dz<=1;dz++) for (int dx=-1;dx<=1;dx++) {
                Chunk c=world.getChunkProvider().getLoadedChunk(pos.x+dx,pos.z+dz);
                neighbours[(dz+1)*3+dx+1]=c;
                if(c==null || !c.isTerrainPopulated()) ready=false;
                else height=Math.max(height,MazeLighting.height(c));
            }
            if(!ready) { pending.add(pos); continue; }
            int mask=MazeLighting.calculate(target,(x,y,z)->MazeLighting.state(neighbours[((z>>4)-pos.z+1)*3+(x>>4)-pos.x+1],x,y,z),height);
            target.setLightPopulated(true);
            target.setModified(true);
            if(mask!=0) {
                PlayerChunkMapEntry entry=world.getPlayerChunkMap().getEntry(pos.x,pos.z);
                if(entry!=null) entry.sendPacket(new SPacketChunkData(target,mask));
            }
            return;
        }
    }
}
