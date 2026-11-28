package com.lord.MazeMod.Biomes.generators.Modded;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;

public class LuckyMazeGen extends ModdedMazeGen {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, luckyblock, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      LegacyWorld.set(world, x + 1, y + 4, z + 1, MazeMod.CarpetLight, 0, 2);
      LegacyWorld.set(world, x + 1, y + 4, z + 5, MazeMod.CarpetLight, 0, 2);
      LegacyWorld.set(world, x + 5, y + 4, z + 1, MazeMod.CarpetLight, 0, 2);
      LegacyWorld.set(world, x + 5, y + 4, z + 5, MazeMod.CarpetLight, 0, 2);

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, luckyblock, 0, 2);
         }
      }

      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               LegacyWorld.set(world, x, y + a, z + b, luckyblock, 0, 2);
            }

            if (Info.distx < 0.2) {
               LegacyWorld.set(world, x + 6, y + a, z + b, luckyblock, 0, 2);
            }

            if (Info.distz2 < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z, luckyblock, 0, 2);
            }

            if (Info.distz < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z + 6, luckyblock, 0, 2);
            }
         }

         if (Info.distx2 < 0.2) {
            LegacyWorld.set(world, x + 1, y + a, z + 3, luckyblock, 0, 2);
         }

         if (Info.distx < 0.2) {
            LegacyWorld.set(world, x + 5, y + a, z + 3, luckyblock, 0, 2);
         }

         if (Info.distz2 < 0.2) {
            LegacyWorld.set(world, x + 3, y + a, z + 1, luckyblock, 0, 2);
         }

         if (Info.distz < 0.2) {
            LegacyWorld.set(world, x + 3, y + a, z + 5, luckyblock, 0, 2);
         }
      }

      if (Info.distx > 0.2) {
         for (int a = 0; a < 7; a++) {
            LegacyWorld.set(world, x + 7, y, z + a, luckyblock, 0, 2);
         }
      }

      if (Info.distz > 0.2) {
         for (int a = 0; a < 7; a++) {
            LegacyWorld.set(world, x + a, y, z + 7, luckyblock, 0, 2);
         }
      }
   }

   public void setLuckyBlock(World world, int x, int y, int z) {
      ItemStack item = new ItemStack(luckyblock);
      NBTTagCompound tags = item.getTagCompound();
      if(tags==null)tags=new NBTTagCompound();
      tags.setInteger("Luck", LegacyWorld.random(world).nextInt(200) - 100);
      item.setTagCompound(tags);
      if (luckyblock instanceof net.minecraft.block.ITileEntityProvider) {
         LegacyWorld.set(world,x,y,z,luckyblock,0,2);
         net.minecraft.tileentity.TileEntity te=LegacyWorld.tile(world,x,y,z);
         if(te!=null){NBTTagCompound nbt=te.writeToNBT(new NBTTagCompound());nbt.setInteger("Luck",tags.getInteger("Luck"));te.readFromNBT(nbt);te.markDirty();}
      } else LegacyWorld.set(world,x,y,z,luckyblock,0,2);
   }
}
