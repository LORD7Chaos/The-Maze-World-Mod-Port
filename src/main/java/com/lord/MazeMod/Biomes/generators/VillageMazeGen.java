package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.GenMaze;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityChest;
import com.lord.MazeMod.WorldGen.LegacyBlacksmithLoot;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;


public class VillageMazeGen extends MazeGenoratorBase {
   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      LegacyWorld.set(world, x, y, z, Blocks.EMERALD_BLOCK, 0, 2);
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
            LegacyWorld.set(world, x + a, y, z + b, Blocks.GRASS, 0, 2);
         }
      }

      for (int a = 2; a < 5; a++) {
         for (int b = 2; b < 5; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.GRAVEL, 0, 2);
         }
      }

      if (Info.distx > 0.2) {
         Biome biome = Info.BiomeX;
         if (biome == MazeMod.getBiome("Village Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.GRASS, 0, 2);
            }

            for (int a = 2; a < 5; a++) {
               LegacyWorld.set(world, x + 7, y, z + a, Blocks.GRAVEL, 0, 2);
            }
         }

         for (int a = 5; a < 7; a++) {
            for (int b = 2; b < 5; b++) {
               LegacyWorld.set(world, x + a, y, z + b, Blocks.GRAVEL, 0, 2);
            }
         }
      }

      if (Info.distz > 0.2) {
         Biome biome = Info.BiomeZ;
         if (biome == MazeMod.getBiome("Village Maze")) {
            for (int a = 0; a < 7; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.GRASS, 0, 2);
            }

            for (int a = 2; a < 5; a++) {
               LegacyWorld.set(world, x + a, y, z + 7, Blocks.GRAVEL, 0, 2);
            }
         }

         for (int a = 5; a < 7; a++) {
            for (int b = 2; b < 5; b++) {
               LegacyWorld.set(world, x + b, y, z + a, Blocks.GRAVEL, 0, 2);
            }
         }
      }

      if (Info.distx2 > 0.2) {
         for (int a = 0; a < 2; a++) {
            for (int b = 2; b < 5; b++) {
               LegacyWorld.set(world, x + a, y, z + b, Blocks.GRAVEL, 0, 2);
            }
         }
      }

      if (Info.distz2 > 0.2) {
         for (int a = 0; a < 2; a++) {
            for (int b = 2; b < 5; b++) {
               LegacyWorld.set(world, x + b, y, z + a, Blocks.GRAVEL, 0, 2);
            }
         }
      }

      MazeSegmentInfo Info2 = Info;
      MazeSegmentInfo Info3 = Info;
      if (Info.layer + 1 < MazeMod.MazeLayers) {
         Info2 = GenMaze.getMazeInfo(Info.world, Info.chunkX, Info.chunkZ, Info.layer + 1);
      }

      if (Info.layer > 0) {
         Info3 = GenMaze.getMazeInfo(Info.world, Info.chunkX, Info.chunkZ, Info.layer - 1);
      }

      Random rand = this.getRandomiser(new long[]{world.getSeed(), Info.chunkX, 48652L, Info.chunkZ, 14562L, Info.layer, 79614L});
      if (rand.nextInt(3) == 0) {
         if (Math.abs(Info.chunkX + Info.chunkZ) % 2 == 0) {
            this.addLargeHouse(Info);
         }
      } else if (!Info.stairsDN && !Info.stairsUP && !Info2.stairsDN && !Info3.stairsUP) {
         if (rand.nextInt(30) == 0) {
            this.addWell(Info);
         } else if (rand.nextInt(6) == 0) {
            this.addFarm(Info);
         } else if (rand.nextInt(3) == 0) {
            switch (rand.nextInt(3)) {
               case 0:
                  this.addButcher(Info);
                  break;
               case 1:
                  this.addLibrary(Info);
                  break;
               case 2:
                  this.addSmithy(Info);
            }
         } else {
            this.addTiniHouse(world, x, y, z);
         }
      }
   }

   private void addSmithy(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      this.addHut(world, x + 1, y, z + 1, x + 3, y + 3, z + 5, true);

      for (int a = 1; a < 6; a++) {
         LegacyWorld.set(world, x + 4, y, z + a, Blocks.COBBLESTONE, 0, 2);
         LegacyWorld.set(world, x + 4, y, z + a, Blocks.COBBLESTONE, 0, 2);
      }

      for (int a = 3; a < 6; a++) {
         for (int b = 1; b < 4; b++) {
            LegacyWorld.set(world, x + a, y + 1, z + b, Blocks.COBBLESTONE, 0, 2);
            LegacyWorld.set(world, x + a, y + 3, z + b, Blocks.COBBLESTONE, 0, 2);
         }
      }

      LegacyWorld.set(world, x + 3, y + 2, z + 1, Blocks.COBBLESTONE, 0, 2);
      LegacyWorld.set(world, x + 3, y + 2, z + 2, Blocks.COBBLESTONE, 0, 2);
      LegacyWorld.set(world, x + 3, y + 2, z + 3, Blocks.FURNACE, 3, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 1, Blocks.IRON_BARS, 0, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 3, Blocks.IRON_BARS, 0, 2);
      LegacyWorld.set(world, x + 5, y + 2, z + 1, Blocks.IRON_BARS, 0, 2);
      LegacyWorld.set(world, x + 5, y + 2, z + 2, Blocks.IRON_BARS, 0, 2);
      LegacyWorld.set(world, x + 4, y + 1, z + 2, Blocks.LAVA, 0, 2);
      LegacyWorld.air(world, x + 3, y + 1, z + 4);
      LegacyWorld.air(world, x + 3, y + 2, z + 4);
      LegacyWorld.set(world, x + 1, y + 2, z + 4, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 5, y + 1, z + 5, Blocks.ANVIL, LegacyWorld.random(world).nextInt(4) + 8, 2);
      LegacyWorld.set(world, x + 2, y + 1, z + 2, Blocks.CHEST, 4, 2);
      TileEntityChest tileentitychest = (TileEntityChest)LegacyWorld.tile(world, x + 2, y + 1, z + 2);
      Random rand = this.getRandomiser(new long[]{world.getSeed(), Info.chunkX, 38451L, Info.chunkZ, 2114L, Info.layer, 36842L});
      if (tileentitychest != null) {
         LegacyBlacksmithLoot.fill(rand, tileentitychest);
      }
   }

   private void addButcher(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      this.addHut(world, x + 2, y, z + 1, x + 5, y + 3, z + 5, true);
      this.addDoor(world, x + 2, y + 1, z + 4, 0);
      this.addDoor(world, x + 5, y + 1, z + 2, 2);
      LegacyWorld.set(world, x + 5, y + 2, z + 4, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 2, z + 2, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 3, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 1, z + 3, Blocks.DOUBLE_STONE_SLAB, 0, 2);
      LegacyWorld.set(world, x + 1, y + 1, z + 1, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x, y + 1, z + 1, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 1, y + 1, z + 5, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x, y + 1, z + 5, Blocks.OAK_FENCE, 0, 2);

      for (int a = 2; a < 5; a++) {
         LegacyWorld.set(world, x, y, z + a, Blocks.GRASS, 0, 2);
         LegacyWorld.set(world, x + 1, y, z + a, Blocks.GRASS, 0, 2);
         if (Info.distx2 > 0.2) {
            LegacyWorld.set(world, x, y + 1, z + a, Blocks.OAK_FENCE, 0, 2);
         }
      }
   }

   private void addLibrary(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      this.addHut(world, x + 1, y, z + 2, x + 5, y + 3, z + 5, true);
      this.addDoor(world, x + 2, y + 1, z + 2, 1);
      LegacyWorld.set(world, x + 4, y + 1, z + 2, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 2, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 5, y + 2, z + 3, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 1, y + 2, z + 4, Blocks.GLASS_PANE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 1, z + 4, Blocks.CRAFTING_TABLE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 3, z + 4, Blocks.BOOKSHELF, 0, 2);
      LegacyWorld.set(world, x + 3, y + 3, z + 4, Blocks.BOOKSHELF, 0, 2);
      LegacyWorld.set(world, x + 2, y + 3, z + 4, Blocks.BOOKSHELF, 0, 2);
      LegacyWorld.set(world, x + 4, y + 3, z + 3, Blocks.WOODEN_SLAB, 8, 2);
      LegacyWorld.set(world, x + 3, y + 3, z + 3, Blocks.WOODEN_SLAB, 8, 2);
      LegacyWorld.set(world, x + 2, y + 3, z + 3, Blocks.WOODEN_SLAB, 8, 2);
   }

   private void addLargeHouse(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      this.addHut(world, x, y, z, x + 6, y + 4, z + 6, false);
      this.boxReplace(world, Blocks.PLANKS, 0, Blocks.COBBLESTONE, 0, x, y, z, x + 6, y + 1, z + 6, "all");
      if (Info.distx2 > 0.2) {
         LegacyWorld.set(world, x, y + 2, z + 1, Blocks.GLASS_PANE, 0, 2);
         this.addDoor(world, x, y + 1, z + 3, 0);
         LegacyWorld.set(world, x, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      }

      if (Info.distz2 > 0.2) {
         LegacyWorld.set(world, x + 1, y + 2, z, Blocks.GLASS_PANE, 0, 2);
         this.addDoor(world, x + 3, y + 1, z, 1);
         LegacyWorld.set(world, x + 5, y + 2, z, Blocks.GLASS_PANE, 0, 2);
      }

      if (Info.distx > 0.2) {
         LegacyWorld.set(world, x + 6, y + 2, z + 1, Blocks.GLASS_PANE, 0, 2);
         this.addDoor(world, x + 6, y + 1, z + 3, 2);
         LegacyWorld.set(world, x + 6, y + 2, z + 5, Blocks.GLASS_PANE, 0, 2);
      }

      if (Info.distz > 0.2) {
         LegacyWorld.set(world, x + 1, y + 2, z + 6, Blocks.GLASS_PANE, 0, 2);
         this.addDoor(world, x + 3, y + 1, z + 6, 3);
         LegacyWorld.set(world, x + 5, y + 2, z + 6, Blocks.GLASS_PANE, 0, 2);
      }
   }

   private void addWell(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 2; a < 5; a++) {
         for (int b = 2; b < 5; b++) {
            LegacyWorld.set(world, x + a, y, z + b, Blocks.COBBLESTONE, 0, 2);
            LegacyWorld.set(world, x + a, y + 1, z + b, Blocks.COBBLESTONE, 0, 2);
            LegacyWorld.set(world, x + a, y + 4, z + b, Blocks.COBBLESTONE, 0, 2);
            LegacyWorld.set(world, x + a, y, z + 1, Blocks.GRAVEL, 0, 2);
            LegacyWorld.set(world, x + a, y, z + 5, Blocks.GRAVEL, 0, 2);
            LegacyWorld.set(world, x + 1, y, z + b, Blocks.GRAVEL, 0, 2);
            LegacyWorld.set(world, x + 5, y, z + b, Blocks.GRAVEL, 0, 2);
         }
      }

      LegacyWorld.set(world, x + 3, y, z + 3, Blocks.WATER, 0, 2);
      LegacyWorld.set(world, x + 3, y + 1, z + 3, Blocks.WATER, 0, 2);
      LegacyWorld.set(world, x + 2, y + 2, z + 2, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 2, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 2, z + 4, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 2, z + 4, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 3, z + 2, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 3, z + 2, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 2, y + 3, z + 4, Blocks.OAK_FENCE, 0, 2);
      LegacyWorld.set(world, x + 4, y + 3, z + 4, Blocks.OAK_FENCE, 0, 2);
   }

   private void addFarm(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;

      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            LegacyWorld.set(world, x + a, y + 1, z + b, Blocks.LOG, 0, 2);
         }
      }

      Block crop1 = Blocks.WHEAT;
      Block crop2 = Blocks.WHEAT;
      Random rand = this.getRandomiser(new long[]{world.getSeed(), Info.chunkX, 48652L, Info.chunkZ, 14562L, Info.layer, 79614L});
      if (rand.nextBoolean()) {
         if (rand.nextBoolean()) {
            crop1 = Blocks.CARROTS;
         } else {
            crop1 = Blocks.POTATOES;
         }
      }

      if (rand.nextBoolean()) {
         if (rand.nextBoolean()) {
            crop2 = Blocks.CARROTS;
         } else {
            crop2 = Blocks.POTATOES;
         }
      }

      boolean dir = rand.nextBoolean();

      for (int a = 1; a < 6; a++) {
         if (dir) {
            LegacyWorld.set(world, x + a, y + 1, z + 1, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + a, y + 1, z + 2, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + a, y + 1, z + 3, Blocks.WATER, 0, 2);
            LegacyWorld.set(world, x + a, y + 1, z + 4, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + a, y + 1, z + 5, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + a, y + 2, z + 1, crop2, 7, 2);
            LegacyWorld.set(world, x + a, y + 2, z + 2, crop2, 7, 2);
            LegacyWorld.set(world, x + a, y + 2, z + 4, crop1, 7, 2);
            LegacyWorld.set(world, x + a, y + 2, z + 5, crop1, 7, 2);
         } else {
            LegacyWorld.set(world, x + 1, y + 1, z + a, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + 2, y + 1, z + a, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + 3, y + 1, z + a, Blocks.WATER, 0, 2);
            LegacyWorld.set(world, x + 4, y + 1, z + a, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + 5, y + 1, z + a, Blocks.FARMLAND, 7, 2);
            LegacyWorld.set(world, x + 1, y + 2, z + a, crop2, 7, 2);
            LegacyWorld.set(world, x + 2, y + 2, z + a, crop2, 7, 2);
            LegacyWorld.set(world, x + 4, y + 2, z + a, crop1, 7, 2);
            LegacyWorld.set(world, x + 5, y + 2, z + a, crop1, 7, 2);
         }
      }
   }

   private void addTiniHouse(World world, int x, int y, int z) {
      this.addHut(world, x + 2, y, z + 2, x + 4, y + 3, z + 4, true);
      switch (LegacyWorld.random(world).nextInt(4)) {
         case 0:
            this.addDoor(world, x + 2, y + 1, z + 3, 0);
            break;
         case 1:
            this.addDoor(world, x + 3, y + 1, z + 2, 1);
            break;
         case 2:
            this.addDoor(world, x + 4, y + 1, z + 3, 2);
            break;
         case 3:
            this.addDoor(world, x + 3, y + 1, z + 4, 3);
      }
   }

   private void addDoor(World world, int x, int y, int z, int dir) {
      LegacyWorld.set(world, x, y, z, Blocks.OAK_DOOR, dir, 2);
      LegacyWorld.set(world, x, y + 1, z, Blocks.OAK_DOOR, 9, 2);
   }

   private void addHut(World world, int x, int y, int z, int x2, int y2, int z2, boolean roof) {
      for (int i = x; i <= x2; i++) {
         for (int k = z; k <= z2; k++) {
            LegacyWorld.set(world, i, y, k, Blocks.COBBLESTONE, 0, 2);

            for (int j = y + 1; j <= y2; j++) {
               int type = 0;
               if (i == x || i == x2) {
                  type++;
               }

               if (j == y || j == y2) {
                  type++;
               }

               if (k == z || k == z2) {
                  type++;
               }

               switch (type) {
                  case 1:
                     if (j != y2 || roof) {
                        LegacyWorld.set(world, i, j, k, Blocks.PLANKS, 0, 2);
                     }
                     break;
                  case 2:
                     if (i != x && i != x2) {
                        LegacyWorld.set(world, i, j, k, Blocks.LOG, 4, 2);
                     } else if (j != y && j != y2) {
                        LegacyWorld.set(world, i, j, k, Blocks.LOG, 0, 2);
                     } else if (k != z && k != z2) {
                        LegacyWorld.set(world, i, j, k, Blocks.LOG, 8, 2);
                     }
                     break;
                  case 3:
                     LegacyWorld.set(world, i, j, k, Blocks.LOG, 0, 2);
               }
            }
         }
      }
   }
}
