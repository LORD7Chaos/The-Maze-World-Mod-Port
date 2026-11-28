package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.Random;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class EnderMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.END_STONE, 0, 2);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.END_STONE, 0, 2);
         }
      }

      for (int a = 1; a < 3; a++) {
         if (Info.distx2 < 0.2 || Info.distz2 < 0.2) {
            LegacyWorld.set(world, x + 1, y + a, z + 1, Blocks.OBSIDIAN, 0, 2);
         }

         if (Info.distx < 0.2 || Info.distz2 < 0.2) {
            LegacyWorld.set(world, x + 5, y + a, z + 1, Blocks.OBSIDIAN, 0, 2);
         }

         if (Info.distx2 < 0.2 || Info.distz < 0.2) {
            LegacyWorld.set(world, x + 1, y + a, z + 5, Blocks.OBSIDIAN, 0, 2);
         }

         if (Info.distx < 0.2 || Info.distz < 0.2) {
            LegacyWorld.set(world, x + 5, y + a, z + 5, Blocks.OBSIDIAN, 0, 2);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Ender Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.END_STONE, 0, 2);
            }

            Random rand = this.getRandomiser(new long[]{world.getSeed(), Info.chunkX, 48652L, Info.chunkZ, 14562L, Info.layer, 79614L});
            if (rand.nextInt(7) == 0) {
               LegacyWorld.set(world, x + 7, y + 1, z + 3, Blocks.OBSIDIAN, 0, 2);
               this.addEndCristal(world, x + 7, y + 1, z + 3);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Ender Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.END_STONE, 0, 2);
            }

            Random rand = this.getRandomiser(new long[]{world.getSeed(), Info.chunkX, 34256L, Info.chunkZ, 97643L, Info.layer, 14562L});
            if (rand.nextInt(7) == 0) {
               LegacyWorld.set(world, x + 3, y + 1, z + 7, Blocks.OBSIDIAN, 0, 2);
               this.addEndCristal(world, x + 3, y + 1, z + 7);
            }
         }
      }
   }

   private void addEndCristal(World world, int x, int y, int z) {
      if (!world.isRemote) {
         LegacyWorld.crystal(world,x,y,z);
      }
   }
}
