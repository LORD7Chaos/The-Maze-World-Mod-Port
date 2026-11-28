package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class SwampyMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setSwampWater(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setSwampWater(world, x + a, y, z + b);
         }
      }

      for (int a = 2; a < 5; a++) {
         LegacyWorld.set(world, x + 1, y, z + a, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + 5, y, z + a, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + a, y, z + 1, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + a, y, z + 2, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + a, y, z + 3, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + a, y, z + 4, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + a, y, z + 5, Blocks.GRASS, 0, 2);
         LegacyWorld.air(world, x + 1, y + 1, z + a);
         LegacyWorld.air(world, x + 5, y + 1, z + a);
         LegacyWorld.air(world, x + a, y + 1, z + 1);
         LegacyWorld.air(world, x + a, y + 1, z + 2);
         LegacyWorld.air(world, x + a, y + 1, z + 3);
         LegacyWorld.air(world, x + a, y + 1, z + 4);
         LegacyWorld.air(world, x + a, y + 1, z + 5);
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Swampy Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setSwampWater(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Swampy Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setSwampWater(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void setSwampWater(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.WATER, 0, 2);
      if (LegacyWorld.random(world).nextInt(10) == 0) {
         LegacyWorld.set(world, x, y + 1, z, Blocks.WATERLILY, 0, 2);
      }
   }
}
