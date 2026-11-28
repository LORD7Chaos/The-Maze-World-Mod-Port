package com.lord.MazeMod.WorldGen;

import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;

public class MazeChunckLayerInfo {
   public MazeBitInfo[][] array;
   public int x;
   public int z;
   public int y;

   public MazeChunckLayerInfo(World world, int chunkX, int chunkZ, int layer) {
      this(world, chunkX, chunkZ, layer, 0);
   }

   public MazeChunckLayerInfo(World world, int chunkX, int chunkZ, int layer, int segmentOffset) {
      this.x = chunkX * 16 + segmentOffset * 8;
      this.z = chunkZ * 16 + segmentOffset * 8;
      this.y = 4 + 6 * layer;
      this.array = new MazeBitInfo[4][4];

      for (int a = 0; a < 4; a++) {
         for (int b = 0; b < 4; b++) {
            if (a != 0 && a != 3 || b != 0 && b != 3) {
               this.array[a][b] = GenMaze.getBit(world, chunkX * 2 - 1 + a + segmentOffset, chunkZ * 2 - 1 + b + segmentOffset, layer);
            }
         }
      }
   }

   public MazeSegmentInfo getMazeSegment(int a) {
      int px;
      int pz;
      switch (a) {
         case 0:
         default:
            px = 0;
            pz = 0;
            break;
         case 1:
            px = 1;
            pz = 0;
            break;
         case 2:
            px = 0;
            pz = 1;
            break;
         case 3:
            px = 1;
            pz = 1;
      }

      return new MazeSegmentInfo(
         this.array[1 + px][1 + pz], this.array[2 + px][1 + pz], this.array[px][1 + pz], this.array[1 + px][2 + pz], this.array[1 + px][pz]
      );
   }
}
