package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class FireyMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.NETHERRACK, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.LAVA, 0, 2);
         }
      }

      for (int a = 2; a < 5; a++) {
         this.setNetherrack(world, x + 1, y, z + a);
         this.setNetherrack(world, x + 5, y, z + a);
         this.setNetherrack(world, x + a, y, z + 1);
         this.setNetherrack(world, x + a, y, z + 2);
         this.setNetherrack(world, x + a, y, z + 3);
         this.setNetherrack(world, x + a, y, z + 4);
         this.setNetherrack(world, x + a, y, z + 5);
      }

      if (Info.distx2 > 0.2) {
         this.setNetherrack(world, x, y, z + 1 + (int)((Info.distx2 - 0.2) / 0.8 * 5.0));
      }

      if (Info.distx > 0.2) {
         this.setNetherrack(world, x + 6, y, z + 1 + (int)((Info.distx - 0.2) / 0.8 * 5.0));
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Firey Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.LAVA, 0, 2);
            }

            this.setNetherrack(world, x + 7, y, z + 1 + (int)((Info.distx - 0.2) / 0.8 * 5.0));
         }
      }

      if (Info.distz2 > 0.2) {
         this.setNetherrack(world, x + 1 + (int)((Info.distz2 - 0.2) / 0.8 * 5.0), y, z);
      }

      if (Info.distz > 0.2) {
         this.setNetherrack(world, x + 1 + (int)((Info.distz - 0.2) / 0.8 * 5.0), y, z + 6);
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Firey Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.LAVA, 0, 2);
            }

            this.setNetherrack(world, x + 1 + (int)((Info.distz - 0.2) / 0.8 * 5.0), y, z + 7);
         }
      }
   }

   private void setNetherrack(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.NETHERRACK, 0, 2);
      if (LegacyWorld.random(world).nextInt(10) == 0) {
         LegacyWorld.set(world, x, y + 1, z, Blocks.FIRE, 0, 2);
      }
   }
}
