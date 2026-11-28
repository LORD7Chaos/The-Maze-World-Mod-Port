package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class DesertMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setDesert(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setDesert(world, x + a, y, z + b);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Desert Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setDesert(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Desert Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setDesert(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void setDesert(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.SAND, 0, 2);
      int a = 0;
      if (LegacyWorld.random(world).nextInt(5) == 0) {
         LegacyWorld.set(world, x, y, z, Blocks.SANDSTONE, LegacyWorld.random(world).nextInt(3), 2);
         LegacyWorld.set(world, x, y + 1, z, Blocks.SAND, 0, 2);
         a++;
      }

      if (LegacyWorld.random(world).nextInt(15) == 0) {
         int c = LegacyWorld.random(world).nextInt(3) + 2;

         for (int b = 1; b < c; b++) {
            LegacyWorld.set(world, x, y + a + b, z, Blocks.CACTUS, 0, 2);
         }
      }
   }
}
