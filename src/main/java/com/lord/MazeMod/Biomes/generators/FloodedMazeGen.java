package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class FloodedMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.WATER, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.GRAVEL, 0, 2);

            for (int c = 1; c < 5; c++) {
               LegacyWorld.set(world, x + a, y + c, z + b, Blocks.WATER, 0, 2);
            }
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Flooded Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.GRAVEL, 0, 2);

               for (int c = 1; c < 5; c++) {
                  LegacyWorld.set(world, x + 7, y + c, z + a, Blocks.WATER, 0, 2);
               }
            }
         } else {
            for (int a = 0; a < 7; a++) {
               for (int c = 1; c < 5; c++) {
                  this.setFence(world, x + 7, y + c, z + a);
               }
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Flooded Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.GRAVEL, 0, 2);

               for (int c = 1; c < 5; c++) {
                  LegacyWorld.set(world, x + a, y + c, z + 7, Blocks.WATER, 0, 2);
               }
            }
         } else {
            for (int a = 0; a < 7; a++) {
               for (int c = 1; c < 5; c++) {
                  this.setFence(world, x + a, y + c, z + 7);
               }
            }
         }
      }

      if (Info.distx2 > 0.2) {
         Biome biome = Info.BiomeX2;
         if (biome != MazeMod.getBiome("Flooded Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x - 1, y, z + a, Blocks.BEDROCK, 0, 2);

               for (int c = 1; c < 5; c++) {
                  this.setFence(world, x - 1, y + c, z + a);
               }
            }
         }
      }

      if (Info.distz2 > 0.2) {
         Biome biome = Info.BiomeZ2;
         if (biome != MazeMod.getBiome("Flooded Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z - 1, Blocks.BEDROCK, 0, 2);

               for (int c = 1; c < 5; c++) {
                  this.setFence(world, x + a, y + c, z - 1);
               }
            }
         }
      }
   }

   private void setFence(World world, int x, int y, int z) {
      if ((x + z) % 2 == 0) {
         LegacyWorld.set(world, x, y, z, Blocks.OAK_FENCE, 0, 2);
      } else {
         LegacyWorld.set(world, x, y, z, Blocks.NETHER_BRICK_FENCE, 0, 2);
      }
   }
}
