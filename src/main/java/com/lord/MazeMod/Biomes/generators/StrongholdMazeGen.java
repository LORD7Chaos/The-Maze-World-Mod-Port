package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class StrongholdMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setStoneBrick(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      LegacyWorld.set(world, x + 1, y + 4, z + 5, MazeMod.CarpetLight, 0, 2);
      LegacyWorld.set(world, x + 5, y + 4, z + 1, MazeMod.CarpetLight, 0, 2);
      LegacyWorld.set(world, x + 5, y + 4, z + 5, MazeMod.CarpetLight, 0, 2);

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setStoneBrick(world, x + a, y, z + b);
         }
      }

      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) {
               this.setStoneBrick(world, x, y + a, z + b);
            }

            if (Info.distx < 0.2) {
               this.setStoneBrick(world, x + 6, y + a, z + b);
            }

            if (Info.distz2 < 0.2) {
               this.setStoneBrick(world, x + b, y + a, z);
            }

            if (Info.distz < 0.2) {
               this.setStoneBrick(world, x + b, y + a, z + 6);
            }
         }

         if (Info.distx2 < 0.2) {
            this.setStoneBrick(world, x + 1, y + a, z + 3);
         }

         if (Info.distx < 0.2) {
            this.setStoneBrick(world, x + 5, y + a, z + 3);
         }

         if (Info.distz2 < 0.2) {
            this.setStoneBrick(world, x + 3, y + a, z + 1);
         }

         if (Info.distz < 0.2) {
            this.setStoneBrick(world, x + 3, y + a, z + 5);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Stronghold Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setStoneBrick(world, x + 7, y, z + a);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Stronghold Maze")) {
            for (int a = 0; a < 7; a++) {
               this.setStoneBrick(world, x + a, y, z + 7);
            }
         }
      }
   }

   private void setStoneBrick(World world, int x, int y, int z) {
      Block block = Blocks.STONEBRICK;
      int meta = 0;
      if (LegacyWorld.random(world).nextInt(10) == 0) {
         block = Blocks.MONSTER_EGG;
         meta = 2;
      }

      if (LegacyWorld.random(world).nextInt(6) == 0) {
         if (LegacyWorld.random(world).nextBoolean()) {
            meta += 2;
         } else {
            meta++;
         }
      }

      LegacyWorld.set(world, x, y, z, block, meta, 2);
   }
}
