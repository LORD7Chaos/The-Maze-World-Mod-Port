package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.RandomBlock;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class CaveMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setOre(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setOre(world, x + a, y, z + b);
            this.setOre(world, x + a, y + 3, z + b);
            this.setOre(world, x + a, y + 4, z + b);
         }
      }

      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               this.setOre(world, x, y + a, z + b);
               this.setOre(world, x + 1, y + a, z + b);
            }

            if (Info.distx < 0.2) {
               this.setOre(world, x + 6, y + a, z + b);
               this.setOre(world, x + 5, y + a, z + b);
            }

            if (Info.distz2 < 0.2) {
               this.setOre(world, x + b, y + a, z);
               this.setOre(world, x + b, y + a, z + 1);
            }

            if (Info.distz < 0.2) {
               this.setOre(world, x + b, y + a, z + 6);
               this.setOre(world, x + b, y + a, z + 5);
            }
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Cave Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setOre(world, x + 7, y, z + a);
               this.setOre(world, x + 7, y + 3, z + a);
               this.setOre(world, x + 7, y + 4, z + a);
               if (a < 5) {
                  this.setOre(world, x + 7, y + a, z);
                  this.setOre(world, x + 7, y + a, z + 6);
               }
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Cave Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setOre(world, x + a, y, z + 7);
               this.setOre(world, x + a, y + 3, z + 7);
               this.setOre(world, x + a, y + 4, z + 7);
               if (a < 5) {
                  this.setOre(world, x, y + a, z + 7);
                  this.setOre(world, x + 6, y + a, z + 7);
               }
            }
         }
      }
   }

   private void setOre(World world, int x, int y, int z) {
      int num = LegacyWorld.random(world).nextInt(6);
      if (num == 0) {
         RandomBlock RBlock = (RandomBlock)WeightedRandom.getRandomItem(SpawnOres, LegacyWorld.random(world).nextInt(WeightedRandom.getTotalWeight(SpawnOres)));
         if (RBlock.block == null) {
            LegacyWorld.set(world, x, y, z, Blocks.STONE, 0, 2);
         } else if (RBlock.Meta == 0) {
            LegacyWorld.set(world, x, y, z, RBlock.block, 0, 2);
         } else {
            LegacyWorld.set(world, x, y, z, RBlock.block, RBlock.Meta, 2);
         }
      } else {
         LegacyWorld.set(world, x, y, z, Blocks.STONE, 0, 2);
      }
   }
}
