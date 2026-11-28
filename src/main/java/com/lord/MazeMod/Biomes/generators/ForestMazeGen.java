package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class ForestMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setleaves(world, x, y, z, true);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setGrass(world, x + a, y, z + b);
            this.setleaves(world, x + a, y + 3, z + b, false);
            this.setleaves(world, x + a, y + 4, z + b, false);
            this.addTrunks(world, x + a, y, z + b);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Forest Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setGrass(world, x + 7, y, z + a);
               this.setleaves(world, x + 7, y + 3, z + a, false);
               this.setleaves(world, x + 7, y + 4, z + a, false);
               this.addTrunks(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Forest Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setGrass(world, x + a, y, z + 7);
               this.setleaves(world, x + a, y + 3, z + 7, false);
               this.setleaves(world, x + a, y + 4, z + 7, false);
               this.addTrunks(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void addTrunks(World world, int x, int y, int z) {
      if (LegacyWorld.random(world).nextInt(20) == 0) {
         int n = LegacyWorld.random(world).nextInt(6);

         for (int a = 1; a < 5; a++) {
            switch (n) {
               case 0:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG, 0, 2);
                  break;
               case 1:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG, 1, 2);
                  break;
               case 2:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG, 2, 2);
                  break;
               case 3:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG, 3, 2);
                  break;
               case 4:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG2, 0, 2);
                  break;
               case 5:
                  LegacyWorld.set(world, x, y + a, z, Blocks.LOG2, 1, 2);
            }
         }
      }
   }

   private void setleaves(World world, int x, int y, int z, boolean decay) {
      switch (LegacyWorld.random(world).nextInt(6)) {
         case 0:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES, 0 + 4, 2);
            break;
         case 1:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES, 1 + 4, 2);
            break;
         case 2:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES, 2 + 4, 2);
            break;
         case 3:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES, 3 + 4, 2);
            break;
         case 4:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES2, 0 + 4, 2);
            break;
         case 5:
            LegacyWorld.set(world, x, y, z, Blocks.LEAVES2, 1 + 4, 2);
      }
   }

   private void setGrass(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.GRASS, 0, 2);
      if (LegacyWorld.random(world).nextInt(30) == 0) {
         LegacyWorld.growGrass(world, LegacyWorld.random(world), new net.minecraft.util.math.BlockPos(x,y,z));
      }
   }
}
