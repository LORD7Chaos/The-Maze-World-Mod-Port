package com.lord.MazeMod;

import com.lord.MazeMod.Biomes.BiomeGenMaze;
import com.lord.MazeMod.Biomes.generators.Modded.DivineRPGMazeGen;
import com.lord.MazeMod.Biomes.generators.Modded.DivineRPGRealm;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;


public final class DivineRPGCompat {
    public static final String MODID = "divinerpg";
    private static final List<DivineRPGRealm> REGISTERED = new ArrayList<>();
    private static final Set<Biome> BIOMES = new HashSet<>();
    private static final Set<Class<?>> REALM_MOBS = new HashSet<>();
    private static final Set<ResourceLocation> BLOCKED = new HashSet<>();
    private static final Set<Class<?>> BLOCKED_CLASSES = new HashSet<>();

    private DivineRPGCompat() {}

    public static boolean isLoaded() {
        return Loader.isModLoaded(MODID);
    }

    public static void registerBiomes(RegistryEvent.Register<Biome> e) {
        if (!isLoaded()) return;
        boolean enabled = MazeMod.config.get("DivineRPG", "EnableRealmRooms", true,
            "Add rooms themed after DivineRPG dimensions to the Maze. Per-realm spawn weights are in the BiomeProb category (0 disables a realm).").getBoolean();
        if (MazeMod.config.hasChanged()) MazeMod.config.save();
        if (!enabled) return;
        for (DivineRPGRealm realm : DivineRPGRealm.values()) {
            DivineRPGMazeGen gen = new DivineRPGMazeGen(realm);
            if (!gen.isUsable()) {
                System.err.println("[MazeMod] DivineRPG realm '" + realm.biomeName + "' skipped: required DivineRPG blocks were not found.");
                continue;
            }
            MazeMod.addBiome(e, realm.biomeName, gen, realm.defaultWeight);
            REGISTERED.add(realm);
        }
    }

    public static void registerSpawns() {
        if (!isLoaded()) return;
        for (DivineRPGRealm realm : REGISTERED) {
            BiomeGenMaze biome = MazeMod.getBiome(realm.biomeName);
            if (biome == null) continue;
            biome.clearSpawns();
            BIOMES.add(biome);
            for (String name : realm.monsters) {
                Class<? extends EntityLiving> c = entity(name);
                if (c != null) { biome.AddSpawnMonster(c, 40, 1, 3); REALM_MOBS.add(c); }
            }
            for (String name : realm.creatures) {
                Class<? extends EntityLiving> c = entity(name);
                if (c != null) { biome.AddSpawnCreature(c, 20, 1, 3); REALM_MOBS.add(c); }
            }
        }

        String[] blocked = MazeMod.config.get("DivineRPG", "BlockedMobs", new String[]{"divinerpg:rainbour"},
            "DivineRPG mobs that may never spawn (or exist) in the Maze. DivineRPG adds its overworld mobs to every biome, including the Maze ones.").getStringList();
        boolean ignoreLight = MazeMod.config.get("DivineRPG", "IgnoreLightForMobSpawns", true,
            "Let DivineRPG mobs spawn in DivineRPG rooms regardless of light level (the Maze is lit, so otherwise most hostiles never spawn).").getBoolean();
        if (MazeMod.config.hasChanged()) MazeMod.config.save();

        for (String id : blocked) {
            String trimmed = id.trim();
            if (trimmed.isEmpty()) continue;
            ResourceLocation key = new ResourceLocation(trimmed);
            BLOCKED.add(key);
            if (ForgeRegistries.ENTITIES.containsKey(key)) {
                EntityEntry entry = ForgeRegistries.ENTITIES.getValue(key);
                if (entry != null && entry.getEntityClass() != null) BLOCKED_CLASSES.add(entry.getEntityClass());
            }
        }
        if (!BLOCKED_CLASSES.isEmpty()) {
            for (Biome b : ForgeRegistries.BIOMES.getValues()) {
                if (!(b instanceof BiomeGenMaze)) continue;
                for (EnumCreatureType type : EnumCreatureType.values()) {
                    b.getSpawnableList(type).removeIf(e -> BLOCKED_CLASSES.contains(e.entityClass));
                }
            }
        }
        MinecraftForge.EVENT_BUS.register(new SpawnHandler(ignoreLight));
    }

    public static final class SpawnHandler {
        private final boolean ignoreLight;

        SpawnHandler(boolean ignoreLight) {
            this.ignoreLight = ignoreLight;
        }

        private static boolean isBlocked(net.minecraft.entity.Entity entity) {
            if (BLOCKED_CLASSES.contains(entity.getClass())) return true;
            ResourceLocation id = EntityList.getKey(entity);
            return id != null && BLOCKED.contains(id);
        }

        @SubscribeEvent
        public void onJoin(EntityJoinWorldEvent event) {
            World world = event.getWorld();
            if (world.isRemote || world.provider.getDimension() != MazeMod.DimID) return;
            if (!BLOCKED.isEmpty() && isBlocked(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public void checkSpawn(LivingSpawnEvent.CheckSpawn event) {
            World world = event.getWorld();
            if (world.isRemote || world.provider.getDimension() != MazeMod.DimID) return;
            EntityLivingBase base = event.getEntityLiving();
            if (!BLOCKED.isEmpty() && isBlocked(base)) {
                event.setResult(Event.Result.DENY);
                return;
            }
            if (event.isSpawner() || !(base instanceof EntityLiving)) return;
            EntityLiving mob = (EntityLiving) base;
            if (!REALM_MOBS.contains(mob.getClass())) return;
            if (!BIOMES.contains(world.getBiome(new BlockPos(event.getX(), event.getY(), event.getZ())))) return;
            if (event.getY() >= 6 * MazeMod.MazeLayers + 3) {
                event.setResult(Event.Result.DENY);
                return;
            }
            if (!this.ignoreLight) return;
            if (mob instanceof IMob && world.getDifficulty() == EnumDifficulty.PEACEFUL) return;
            if (mob.isNotColliding()) event.setResult(Event.Result.ALLOW);
        }
    }

    private static Class<? extends EntityLiving> entity(String name) {
        ResourceLocation key = new ResourceLocation(MODID, name);
        if (!ForgeRegistries.ENTITIES.containsKey(key)) return null;
        EntityEntry entry = ForgeRegistries.ENTITIES.getValue(key);
        if (entry == null) return null;
        Class<? extends net.minecraft.entity.Entity> c = entry.getEntityClass();
        return c != null && EntityLiving.class.isAssignableFrom(c) ? c.asSubclass(EntityLiving.class) : null;
    }
}
