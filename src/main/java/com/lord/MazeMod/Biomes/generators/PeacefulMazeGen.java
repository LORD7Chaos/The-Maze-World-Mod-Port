package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class PeacefulMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setGrass(world, x, y, z);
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
            this.setGrass(world, x + a, y, z + b);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Peaceful Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setGrass(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Peaceful Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setGrass(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void setGrass(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.GRASS, 0, 2);
      if (LegacyWorld.random(world).nextInt(30) == 0) {
         LegacyWorld.growGrass(world, LegacyWorld.random(world), new net.minecraft.util.math.BlockPos(x,y,z));
      }
   }
}
