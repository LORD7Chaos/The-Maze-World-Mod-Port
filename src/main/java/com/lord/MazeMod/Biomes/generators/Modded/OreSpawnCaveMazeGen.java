package com.lord.MazeMod.Biomes.generators.Modded;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.RandomBlock;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class OreSpawnCaveMazeGen extends ModdedMazeGen {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setOreSpawn(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setOreSpawn(world, x + a, y, z + b);
            this.setOreSpawn(world, x + a, y + 3, z + b);
            this.setOreSpawn(world, x + a, y + 4, z + b);
         }
      }

      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               this.setOreSpawn(world, x, y + a, z + b);
               this.setOreSpawn(world, x + 1, y + a, z + b);
            }

            if (Info.distx < 0.2) {
               this.setOreSpawn(world, x + 6, y + a, z + b);
               this.setOreSpawn(world, x + 5, y + a, z + b);
            }

            if (Info.distz2 < 0.2) {
               this.setOreSpawn(world, x + b, y + a, z);
               this.setOreSpawn(world, x + b, y + a, z + 1);
            }

            if (Info.distz < 0.2) {
               this.setOreSpawn(world, x + b, y + a, z + 6);
               this.setOreSpawn(world, x + b, y + a, z + 5);
            }
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("OreSpawn Cave Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setOreSpawn(world, x + 7, y, z + a);
               this.setOreSpawn(world, x + 7, y + 3, z + a);
               this.setOreSpawn(world, x + 7, y + 4, z + a);
               if (a < 5) {
                  this.setOreSpawn(world, x + 7, y + a, z);
                  this.setOreSpawn(world, x + 7, y + a, z + 6);
               }
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("OreSpawn Cave Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setOreSpawn(world, x + a, y, z + 7);
               this.setOreSpawn(world, x + a, y + 3, z + 7);
               this.setOreSpawn(world, x + a, y + 4, z + 7);
               if (a < 5) {
                  this.setOreSpawn(world, x, y + a, z + 7);
                  this.setOreSpawn(world, x + 6, y + a, z + 7);
               }
            }
         }
      }
   }

   private void setOreSpawn(World world, int x, int y, int z) {
      Random random = this.getRandomiser(new long[]{world.getSeed(), x, 46512L, z, 46515L, y, 16845L});
      int num = random.nextInt(4);
      if (num == 0) {
         if(OreSpawnOres.isEmpty())return;
         Block block = ((RandomBlock)WeightedRandom.getRandomItem(OreSpawnOres, random.nextInt(WeightedRandom.getTotalWeight(OreSpawnOres)))).block;
         if (block == null) {
            LegacyWorld.set(world, x, y, z, Blocks.STONE, 0, 2);
         } else {
            LegacyWorld.set(world, x, y, z, block, 0, 2);
         }
      } else {
         LegacyWorld.set(world, x, y, z, Blocks.STONE, 0, 2);
      }
   }
}
