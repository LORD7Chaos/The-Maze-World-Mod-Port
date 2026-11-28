package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class QuartzMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 1, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setQuartz(world, x + a, y, z + b);
         }
      }

      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               this.setQuartz(world, x, y + a, z + b);
            }

            if (Info.distx < 0.2) {
               this.setQuartz(world, x + 6, y + a, z + b);
            }

            if (Info.distz2 < 0.2) {
               this.setQuartz(world, x + b, y + a, z);
            }

            if (Info.distz < 0.2) {
               this.setQuartz(world, x + b, y + a, z + 6);
            }
         }

         if (Info.distx2 < 0.2) {
            this.setQuartz(world, x + 1, y + a, z + 3);
         }

         if (Info.distx < 0.2) {
            this.setQuartz(world, x + 5, y + a, z + 3);
         }

         if (Info.distz2 < 0.2) {
            this.setQuartz(world, x + 3, y + a, z + 1);
         }

         if (Info.distz < 0.2) {
            this.setQuartz(world, x + 3, y + a, z + 5);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Quartz Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setQuartz(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Quartz Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setQuartz(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void setQuartz(World world, int x, int y, int z) {
      switch ((y - 4) % 6) {
         case 0:
            LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 0, 2);
            break;
         case 1:
            LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 1, 2);
            break;
         case 2:
            LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 2, 2);
            break;
         case 3:
            LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 2, 2);
            break;
         case 4:
            LegacyWorld.set(world, x, y, z, Blocks.QUARTZ_BLOCK, 2, 2);
      }
   }
}
