package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class WitheringMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.NETHER_BRICK, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.NETHER_BRICK, 0, 2);
         }
      }

      for (int a = 1; a < 5; a++) {
         if (Info.distx2 < 0.2 || Info.distz2 < 0.2) {
            LegacyWorld.set(world, x, y + a, z, Blocks.OBSIDIAN, 0, 2);
            LegacyWorld.set(world, x + 1, y + a, z + 1, Blocks.NETHER_BRICK, 0, 2);
         }

         if (Info.distx < 0.2 || Info.distz2 < 0.2) {
            LegacyWorld.set(world, x + 6, y + a, z, Blocks.OBSIDIAN, 0, 2);
            LegacyWorld.set(world, x + 5, y + a, z + 1, Blocks.NETHER_BRICK, 0, 2);
         }

         if (Info.distx2 < 0.2 || Info.distz < 0.2) {
            LegacyWorld.set(world, x, y + a, z + 6, Blocks.OBSIDIAN, 0, 2);
            LegacyWorld.set(world, x + 1, y + a, z + 5, Blocks.NETHER_BRICK, 0, 2);
         }

         if (Info.distx < 0.2 || Info.distz < 0.2) {
            LegacyWorld.set(world, x + 6, y + a, z + 6, Blocks.OBSIDIAN, 0, 2);
            LegacyWorld.set(world, x + 5, y + a, z + 5, Blocks.NETHER_BRICK, 0, 2);
         }

         for (int b = 1; b < 6; b++) {
            if (Info.distx2 < 0.2) {
               LegacyWorld.set(world, x, y + a, z + b, Blocks.LAVA, 0, 2);
            }

            if (Info.distx < 0.2) {
               LegacyWorld.set(world, x + 6, y + a, z + b, Blocks.LAVA, 0, 2);
            }

            if (Info.distz2 < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z, Blocks.LAVA, 0, 2);
            }

            if (Info.distz < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z + 6, Blocks.LAVA, 0, 2);
            }
         }

         for (int b = 2; b < 5; b++) {
            Block block = Blocks.NETHER_BRICK_FENCE;
            if (a == 4) {
               block = Blocks.NETHER_BRICK;
            }

            if (Info.distx2 < 0.2) {
               LegacyWorld.set(world, x + 1, y + a, z + b, block, 0, 2);
            }

            if (Info.distx < 0.2) {
               LegacyWorld.set(world, x + 5, y + a, z + b, block, 0, 2);
            }

            if (Info.distz2 < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z + 1, block, 0, 2);
            }

            if (Info.distz < 0.2) {
               LegacyWorld.set(world, x + b, y + a, z + 5, block, 0, 2);
            }
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Withering Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.NETHER_BRICK, 0, 2);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Withering Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.NETHER_BRICK, 0, 2);
            }
         }
      }
   }
}
