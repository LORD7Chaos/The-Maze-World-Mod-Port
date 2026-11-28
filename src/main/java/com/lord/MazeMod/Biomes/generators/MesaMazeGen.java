package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class MesaMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.HARDENED_CLAY, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.SAND, 1, 2);
         }
      }

      for (int a = 0; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               this.setClay(world, x, y + a, z + b);
            }

            if (Info.distx < 0.2) {
               this.setClay(world, x + 6, y + a, z + b);
            }

            if (Info.distz2 < 0.2) {
               this.setClay(world, x + b, y + a, z);
            }

            if (Info.distz < 0.2) {
               this.setClay(world, x + b, y + a, z + 6);
            }
         }

         if (Info.distx2 < 0.2) {
            this.setClay(world, x + 1, y + a, z + 3);
         }

         if (Info.distx < 0.2) {
            this.setClay(world, x + 5, y + a, z + 3);
         }

         if (Info.distz2 < 0.2) {
            this.setClay(world, x + 3, y + a, z + 1);
         }

         if (Info.distz < 0.2) {
            this.setClay(world, x + 3, y + a, z + 5);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Mesa Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.SAND, 1, 2);
               if (a < 5) {
                  this.setClay(world, x + 7, y + 4 - a, z);
                  this.setClay(world, x + 7, y + 4 - a, z + 6);
               }
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Mesa Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.SAND, 1, 2);
               if (a < 5) {
                  this.setClay(world, x, y + 4 - a, z + 7);
                  this.setClay(world, x + 6, y + 4 - a, z + 7);
               }
            }
         }
      }
   }

   private void setClay(World world, int x, int y, int z) {
      Random random = this.getRandomiser(new long[]{world.getSeed(), y, 75624L, x / 64, 24861L, z / 64, 33511L});
      if (random.nextBoolean()) {
         LegacyWorld.set(world, x, y, z, Blocks.STAINED_HARDENED_CLAY, random.nextInt(16), 2);
      } else {
         LegacyWorld.set(world, x, y, z, Blocks.HARDENED_CLAY, 0, 2);
      }
   }
}
