package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.RandomBlock;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class PreciousMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.DIAMOND_BLOCK, 0, 2);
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
            LegacyWorld.set(world, x + a, y, z + b, Blocks.COAL_BLOCK, 0, 2);
         }
      }

      RandomBlock RBlock1 = (RandomBlock)WeightedRandom.getRandomItem(StorageBlocks, LegacyWorld.random(world).nextInt(WeightedRandom.getTotalWeight(StorageBlocks)));
      RandomBlock RBlock2 = (RandomBlock)WeightedRandom.getRandomItem(StorageBlocks, LegacyWorld.random(world).nextInt(WeightedRandom.getTotalWeight(StorageBlocks)));
      RandomBlock RBlock3 = (RandomBlock)WeightedRandom.getRandomItem(StorageBlocks, LegacyWorld.random(world).nextInt(WeightedRandom.getTotalWeight(StorageBlocks)));
      RandomBlock RBlock4 = (RandomBlock)WeightedRandom.getRandomItem(StorageBlocks, LegacyWorld.random(world).nextInt(WeightedRandom.getTotalWeight(StorageBlocks)));

      for (int a = 0; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               if (a < 2) {
                  LegacyWorld.set(world, x, y + a, z + b, Blocks.GOLD_BLOCK, 0, 2);
               } else {
                  LegacyWorld.set(world, x, y + a, z + b, Blocks.IRON_BLOCK, 0, 2);
               }
            }

            if (Info.distx < 0.2) {
               if (a < 2) {
                  LegacyWorld.set(world, x + 6, y + a, z + b, Blocks.GOLD_BLOCK, 0, 2);
               } else {
                  LegacyWorld.set(world, x + 6, y + a, z + b, Blocks.IRON_BLOCK, 0, 2);
               }
            }

            if (Info.distz2 < 0.2) {
               if (a < 2) {
                  LegacyWorld.set(world, x + b, y + a, z, Blocks.GOLD_BLOCK, 0, 2);
               } else {
                  LegacyWorld.set(world, x + b, y + a, z, Blocks.IRON_BLOCK, 0, 2);
               }
            }

            if (Info.distz < 0.2) {
               if (a < 2) {
                  LegacyWorld.set(world, x + b, y + a, z + 6, Blocks.GOLD_BLOCK, 0, 2);
               } else {
                  LegacyWorld.set(world, x + b, y + a, z + 6, Blocks.IRON_BLOCK, 0, 2);
               }
            }
         }

         if (Info.distx2 < 0.2) {
            if (RBlock1.block != null) {
               if (RBlock1.Meta == 0) {
                  LegacyWorld.set(world, x, y + a, z + 3, RBlock1.block, 0, 2);
               } else {
                  LegacyWorld.set(world, x, y + a, z + 3, RBlock1.block, RBlock1.Meta, 2);
               }
            }

            if (a < 3) {
               LegacyWorld.set(world, x + 1, y + a, z + 3, Blocks.EMERALD_BLOCK, 0, 2);
            } else {
               LegacyWorld.set(world, x + 1, y + a, z + 3, Blocks.DIAMOND_BLOCK, 0, 2);
            }
         }

         if (Info.distx < 0.2) {
            if (RBlock2.block != null) {
               if (RBlock2.Meta == 0) {
                  LegacyWorld.set(world, x + 6, y + a, z + 3, RBlock2.block, 0, 2);
               } else {
                  LegacyWorld.set(world, x + 6, y + a, z + 3, RBlock2.block, RBlock2.Meta, 2);
               }
            }

            if (a < 3) {
               LegacyWorld.set(world, x + 5, y + a, z + 3, Blocks.EMERALD_BLOCK, 0, 2);
            } else {
               LegacyWorld.set(world, x + 5, y + a, z + 3, Blocks.DIAMOND_BLOCK, 0, 2);
            }
         }

         if (Info.distz2 < 0.2) {
            if (RBlock3.block != null) {
               if (RBlock3.Meta == 0) {
                  LegacyWorld.set(world, x + 3, y + a, z, RBlock3.block, 0, 2);
               } else {
                  LegacyWorld.set(world, x + 3, y + a, z, RBlock3.block, RBlock3.Meta, 2);
               }
            }

            if (a < 3) {
               LegacyWorld.set(world, x + 3, y + a, z + 1, Blocks.EMERALD_BLOCK, 0, 2);
            } else {
               LegacyWorld.set(world, x + 3, y + a, z + 1, Blocks.DIAMOND_BLOCK, 0, 2);
            }
         }

         if (Info.distz < 0.2) {
            if (RBlock4.block != null) {
               if (RBlock4.Meta == 0) {
                  LegacyWorld.set(world, x + 3, y + a, z + 6, RBlock4.block, 0, 2);
               } else {
                  LegacyWorld.set(world, x + 3, y + a, z + 6, RBlock4.block, RBlock4.Meta, 2);
               }
            }

            if (a < 3) {
               LegacyWorld.set(world, x + 3, y + a, z + 5, Blocks.EMERALD_BLOCK, 0, 2);
            } else {
               LegacyWorld.set(world, x + 3, y + a, z + 5, Blocks.DIAMOND_BLOCK, 0, 2);
            }
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Precious Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.REDSTONE_BLOCK, 0, 2);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Precious Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.LAPIS_BLOCK, 0, 2);
            }
         }
      }
   }
}
