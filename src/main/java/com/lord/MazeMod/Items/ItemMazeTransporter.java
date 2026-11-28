package com.lord.MazeMod.Items;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.MazeTeleporter;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.DimensionManager;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class ItemMazeTransporter extends Item {
   private static final String RETURN_KEY = "MazeModReturn";

   public ItemMazeTransporter() {
      this.setCreativeTab(CreativeTabs.TOOLS);
   }

   @Override public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float e,float f,float g) {
      if (!world.isRemote && player instanceof EntityPlayerMP) {
         EntityPlayerMP var4x = (EntityPlayerMP)player;
         if (player.dimension != MazeMod.DimID) {
            WorldServer worldSVR = getDestination(var4x, MazeMod.DimID);
            if (worldSVR == null) {
               player.sendStatusMessage(new TextComponentTranslation("mazemod.teleport.dimension_unavailable"), true);
               return EnumActionResult.FAIL;
            }
            Random random = this.getRandomiser(
               new long[]{
                  worldSVR.getSeed(),
                  (long)(player.posX / 8.0),
                  26574L,
                  (long)(player.posZ / 8.0),
                  65812L,
                  player.dimension,
                  45691L
               }
            );
            int SchunkX = (int)player.posX / (8 * MazeMod.SchunkSize * 2);
            int SchunkZ = (int)player.posZ / (8 * MazeMod.SchunkSize * 2);
            double x = SchunkX * 8 * MazeMod.SchunkSize * 2 + random.nextInt(MazeMod.SchunkSize * 2) * 8 + player.posX % 8.0;
            double y = 5 + 6 * random.nextInt(MazeMod.MazeLayers);
            double z = SchunkZ * 8 * MazeMod.SchunkSize * 2 + random.nextInt(MazeMod.SchunkSize * 2) * 8 + player.posZ % 8.0;
            int attempts = 0;
            Set<Long> prepared = new HashSet<>();
            boolean canLand = this.CheckLanding(worldSVR, x, y, z, prepared);
            Random rand = new Random();

            while (!canLand && attempts < 50) {
               int xoff = rand.nextInt(10);
               int zoff = rand.nextInt(10);
               canLand = this.CheckLanding(worldSVR, x - 4.0 + xoff, y, z - 4.0 + zoff, prepared);
               if (canLand) {
                  x = x - 4.0 + xoff;
                  z = z - 4.0 + zoff;
               }

               attempts++;
            }

            if (!canLand) {
               // Exhaust the original search area if random attempts missed a free spot.
               search:
               for (int dx = -4; dx <= 5; dx++) {
                  for (int dz = -4; dz <= 5; dz++) {
                     if (this.CheckLanding(worldSVR, x + dx, y, z + dz, prepared)) {
                        x += dx;
                        z += dz;
                        canLand = true;
                        break search;
                     }
                  }
               }
            }
            if (!canLand) {
               player.sendStatusMessage(new TextComponentTranslation("mazemod.teleport.no_landing"), true);
               return EnumActionResult.FAIL;
            }
            BlockPos landing = new BlockPos(x, y, z);
            rememberOrigin(var4x);
            new MazeTeleporter(worldSVR).teleport(player, MazeMod.DimID,
               landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5);
            if (var4x.dimension != MazeMod.DimID) {
               persisted(var4x).removeTag(RETURN_KEY);
               return EnumActionResult.FAIL;
            }
         } else {
            return returnHome(var4x);
         }
      }

      return EnumActionResult.SUCCESS;
   }


   private static NBTTagCompound persisted(EntityPlayer player) {
      NBTTagCompound data = player.getEntityData();
      if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
         data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
      }
      return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
   }

   private static void rememberOrigin(EntityPlayerMP player) {
      NBTTagCompound origin = new NBTTagCompound();
      origin.setInteger("Dimension", player.dimension);
      origin.setDouble("X", player.posX);
      origin.setDouble("Y", player.posY);
      origin.setDouble("Z", player.posZ);
      origin.setFloat("Yaw", player.rotationYaw);
      origin.setFloat("Pitch", player.rotationPitch);
      persisted(player).setTag(RETURN_KEY, origin);
   }

   private static WorldServer getDestination(EntityPlayerMP player, int dimension) {
      if (!DimensionManager.isDimensionRegistered(dimension)) return null;
      WorldServer destination = player.getServer().getWorld(dimension);
      return destination != null && destination.provider.getDimension() == dimension ? destination : null;
   }

   private EnumActionResult returnHome(EntityPlayerMP player) {
      NBTTagCompound data = persisted(player);
      boolean saved = data.hasKey(RETURN_KEY, 10);
      NBTTagCompound origin = data.getCompoundTag(RETURN_KEY);
      int dimension = saved ? origin.getInteger("Dimension") : 0;
      WorldServer destination = getDestination(player, dimension);
      if (destination == null || dimension == MazeMod.DimID) {
         player.sendStatusMessage(new TextComponentTranslation("mazemod.teleport.dimension_unavailable"), true);
         return EnumActionResult.FAIL;
      }
      double x, y, z;
      if (saved) {
         x = origin.getDouble("X"); y = origin.getDouble("Y"); z = origin.getDouble("Z");
      } else {
         BlockPos spawn = destination.getSpawnPoint();
         x = spawn.getX() + 0.5; y = spawn.getY(); z = spawn.getZ() + 0.5;
      }
      if (!safeHome(destination, player, x, y, z)) {
         BlockPos safe = findNearbyHome(destination, player, new BlockPos(x,y,z));
         if (safe == null) {
            player.sendStatusMessage(new TextComponentTranslation("mazemod.teleport.home_unsafe"), true);
            return EnumActionResult.FAIL;
         }
         x = safe.getX() + 0.5; y = safe.getY(); z = safe.getZ() + 0.5;
      }
      float yaw = saved ? origin.getFloat("Yaw") : player.rotationYaw;
      float pitch = saved ? origin.getFloat("Pitch") : player.rotationPitch;
      new MazeTeleporter(destination).teleport(player, dimension, x, y, z, yaw, pitch);
      if (player.dimension == dimension) {
         persisted(player).removeTag(RETURN_KEY);
         if (!saved) player.sendStatusMessage(new TextComponentTranslation("mazemod.teleport.home_fallback"), true);
         return EnumActionResult.SUCCESS;
      }
      return EnumActionResult.FAIL;
   }

   private boolean safeHome(WorldServer world, EntityPlayerMP player, double x, double y, double z) {
      if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || y < 1 || y > world.getActualHeight() - 2) return false;
      BlockPos pos = new BlockPos(x, y, z);
      if (!world.getWorldBorder().contains(pos)) return false;
      world.getChunk(pos);
      double half = player.width / 2.0;
      AxisAlignedBB body = new AxisAlignedBB(x-half, y, z-half, x+half, y+player.height, z+half);
      if (!world.getCollisionBoxes(null, body).isEmpty() || world.containsAnyLiquid(body)) return false;
      if (world.getBlockState(pos).getBlock() == Blocks.FIRE || world.getBlockState(pos.up()).getBlock() == Blocks.FIRE
          || world.getBlockState(pos.down()).getBlock() == Blocks.MAGMA || world.getBlockState(pos.down()).getBlock() == Blocks.CACTUS) return false;
      return !world.getCollisionBoxes(null, body.offset(0, -0.12, 0)).isEmpty();
   }

   private BlockPos findNearbyHome(WorldServer world, EntityPlayerMP player, BlockPos origin) {
      for (int radius = 0; radius <= 4; radius++) {
         for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
            BlockPos column = origin.add(dx,0,dz);
            for (int dy = 0; dy <= 4; dy++) {
               BlockPos up = column.up(dy);
               if (safeHome(world, player, up.getX()+0.5, up.getY(), up.getZ()+0.5)) return up;
               if (dy > 0) {
                  BlockPos down = column.down(dy);
                  if (safeHome(world, player, down.getX()+0.5, down.getY(), down.getZ()+0.5)) return down;
               }
            }
            world.getChunk(column);
            BlockPos top = world.getHeight(column);
            if (safeHome(world, player, top.getX()+0.5, top.getY(), top.getZ()+0.5)) return top;
         }
      }
      return null;
   }

   private boolean CheckLanding(WorldServer world, double x, double y, double z, Set<Long> prepared) {
      BlockPos feet = new BlockPos(x, y, z);
      int chunkX = feet.getX() >> 4;
      int chunkZ = feet.getZ() >> 4;

      long key = ((long)chunkX << 32) ^ (chunkZ & 0xffffffffL);
      if (prepared.add(key)) {
         world.getChunk(feet);
      }

      BlockPos head = feet.up();
      BlockPos floor = feet.down();
      return (world.isAirBlock(feet) || world.getBlockState(feet).getBlock() == Blocks.WATER)
         && (world.isAirBlock(head) || world.getBlockState(head).getBlock() == Blocks.WATER)
         && world.getBlockState(floor).isSideSolid(world, floor, EnumFacing.UP);
   }

   protected Random getRandomiser(long[] n) {
      Random random = new Random();
      random.setSeed(n[0]);

      for (int a = 1; a < n.length; a += 2) {
         random.setSeed(random.nextLong() + n[a] * n[a + 1]);
      }

      return random;
   }
}
