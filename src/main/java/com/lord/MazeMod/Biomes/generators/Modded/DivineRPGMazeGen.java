package com.lord.MazeMod.Biomes.generators.Modded;

import com.lord.MazeMod.LegacyWorld;
import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;


public class DivineRPGMazeGen extends ModdedMazeGen {
   public static final String MOD = "divinerpg";

   private final DivineRPGRealm realm;
   private final Block floor, floorAlt, accent, lamp, log, leaves;
   private final Block[] walls, plants, ores, canes;
   private final boolean forest;

   public DivineRPGMazeGen(DivineRPGRealm realm) {
      this.realm = realm;
      this.floor = get(realm.floor);
      this.floorAlt = get(realm.floorAlt);
      this.accent = get(realm.accent);
      this.lamp = get(realm.lamp);
      this.log = get(realm.log);
      this.leaves = get(realm.leaves);
      this.walls = getAll(realm.walls);
      this.plants = getAll(realm.plants);
      this.ores = getAll(realm.ores);
      // Iceika gets candy-cane pillars, a nod to the Workshop.
      this.canes = realm == DivineRPGRealm.ICEIKA
         ? getAll(new String[]{"red_candy_cane", "green_candy_cane", "blue_candy_cane", "pink_candy_cane", "yellow_candy_cane"})
         : new Block[0];
      this.forest = log != null && leaves != null;
   }

   /** False if the installed DivineRPG lacks the blocks needed for this realm (the biome is then not registered). */
   public boolean isUsable() {
      return floor != null && walls.length > 0;
   }

   public DivineRPGRealm getRealm() {
      return realm;
   }

   private static Block get(String name) {
      if (name == null) return null;
      Block b = findBlock(MOD, name);
      return b == null || b == Blocks.AIR ? null : b;
   }

   private static Block[] getAll(String[] names) {
      List<Block> out = new ArrayList<>();
      for (String n : names) {
         Block b = get(n);
         if (b != null) out.add(b);
      }
      return out.toArray(new Block[0]);
   }

   @Override
   public void addtoplayer(World world, int x, int y, int z) {
      this.setFloor(world, x, y, z);
   }

   @Override
   public void populateMaze(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x + 1;
      int z = Info.z + 1;
      int y = Info.y;
      Random rnd = LegacyWorld.random(world);

      // Floor
      for (int a = 0; a < 7; a++) {
         for (int b = 0; b < 7; b++) {
            this.setFloor(world, x + a, y, z + b);
         }
      }

      // Canopy, trees and undergrowth for the "overworld-like" realms
      if (this.forest) {
         for (int a = 0; a < 7; a++) {
            for (int b = 0; b < 7; b++) {
               if (rnd.nextInt(3) == 0) this.setLeaves(world, x + a, y + 4, z + b);
               if (a >= 1 && a <= 5 && b >= 1 && b <= 5 && rnd.nextInt(22) == 0) this.addTree(world, x + a, y, z + b);
            }
         }
         if (this.plants.length > 0) {
            for (int a = 0; a < 7; a++) {
               for (int b = 0; b < 7; b++) {
                  if (rnd.nextInt(7) == 0 && LegacyWorld.block(world, x + a, y, z + b) == this.floor
                      && LegacyWorld.block(world, x + a, y + 1, z + b) == Blocks.AIR) {
                     LegacyWorld.set(world, x + a, y + 1, z + b, this.plants[rnd.nextInt(this.plants.length)], 0, 2);
                  }
               }
            }
         }
      }

      // Centrepiece: a lamp post (or a candy cane in Iceika)
      if (rnd.nextInt(4) == 0) {
         if (this.canes.length > 0) {
            Block cane = this.canes[rnd.nextInt(this.canes.length)];
            for (int a = 1; a <= 3; a++) LegacyWorld.set(world, x + 3, y + a, z + 3, cane, 0, 2);
            if (this.lamp != null) LegacyWorld.set(world, x + 3, y + 4, z + 3, this.lamp, 0, 2);
         } else if (this.accent != null) {
            LegacyWorld.set(world, x + 3, y + 1, z + 3, this.accent, 0, 2);
            if (this.lamp != null) LegacyWorld.set(world, x + 3, y + 2, z + 3, this.lamp, 0, 2);
         }
      }

      // Maze walls, same layout as the other themed mazes
      for (int a = 1; a < 5; a++) {
         for (int b = 0; b < 7; b++) {
            if (Info.distx2 < 0.2) this.setWall(world, x, y + a, z + b);
            if (Info.distx < 0.2) this.setWall(world, x + 6, y + a, z + b);
            if (Info.distz2 < 0.2) this.setWall(world, x + b, y + a, z);
            if (Info.distz < 0.2) this.setWall(world, x + b, y + a, z + 6);
         }
         if (Info.distx2 < 0.2) this.setWall(world, x + 1, y + a, z + 3);
         if (Info.distx < 0.2) this.setWall(world, x + 5, y + a, z + 3);
         if (Info.distz2 < 0.2) this.setWall(world, x + 3, y + a, z + 1);
         if (Info.distz < 0.2) this.setWall(world, x + 3, y + a, z + 5);
      }

      // Continue the floor through openings into a neighbouring room of the same realm
      if (Info.distx > 0.2 && Info.BiomeX == MazeMod.getBiome(this.realm.biomeName)) {
         for (int a = 0; a < 7; a++) this.setFloor(world, x + 7, y, z + a);
      }
      if (Info.distz > 0.2 && Info.BiomeZ == MazeMod.getBiome(this.realm.biomeName)) {
         for (int a = 0; a < 7; a++) this.setFloor(world, x + a, y, z + 7);
      }
   }

   private void setFloor(World world, int x, int y, int z) {
      Block b = this.floor;
      if (this.floorAlt != null && LegacyWorld.random(world).nextInt(100) < 18) b = this.floorAlt;
      LegacyWorld.set(world, x, y, z, b, 0, 2);
   }

   private void setWall(World world, int x, int y, int z) {
      Random rnd = LegacyWorld.random(world);
      Block b;
      if (this.ores.length > 0 && rnd.nextInt(45) == 0) {
         b = this.ores[rnd.nextInt(this.ores.length)]; // a little realm ore hidden in the walls
      } else {
         b = this.walls[rnd.nextInt(this.walls.length)];
      }
      LegacyWorld.set(world, x, y, z, b, 0, 2);
   }

   private void setLeaves(World world, int x, int y, int z) {
      if (LegacyWorld.block(world, x, y, z) == Blocks.AIR) {
         LegacyWorld.set(world, x, y, z, this.leaves, 4, 2); // meta 4 = non-decaying
      }
   }

   private void addTree(World world, int x, int y, int z) {
      if (LegacyWorld.block(world, x, y, z) != this.floor) return;
      for (int a = 1; a <= 3; a++) LegacyWorld.set(world, x, y + a, z, this.log, 0, 2);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) this.setLeaves(world, x + dx, y + 3, z + dz);
         }
      }
      this.setLeaves(world, x, y + 4, z);
   }
}
