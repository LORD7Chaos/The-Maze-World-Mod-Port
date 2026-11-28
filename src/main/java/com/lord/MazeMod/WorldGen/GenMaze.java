package com.lord.MazeMod.WorldGen;

import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.Biomes.BiomeGenMaze;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenerator;

public class GenMaze extends WorldGenerator implements IWorldGenerator {
   private static final Map<Long, MazeBitInfo> Bits = new LinkedHashMap<Long, MazeBitInfo>(256, .75f, true) {
      @Override protected boolean removeEldestEntry(Map.Entry<Long, MazeBitInfo> entry) { return size() > 32768; }
   };
   static MazeSegmentInfo[][] MazeInfo;
   private static World cachedWorld;

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
      // Forge populates with this chunk and the east, south and southeast chunks loaded.
      // Offset by one 8-block segment to keep walls and decorations within that region.
      generateMaze(world, chunkX, chunkZ, 1);
   }

   public void regenerate(World world, int chunkX, int chunkZ) {
      generateMaze(world, chunkX, chunkZ, 0);
   }

   public void generateBuffered(World world, int chunkX, int chunkZ, MazeChunkBuffer buffer) {
      // West/north segments own the walls on the zero edge of the output chunk.
      MazeSegmentInfo[][] segments = new MazeSegmentInfo[MazeMod.MazeLayers][9];
      for (int layer=0;layer<MazeMod.MazeLayers;layer++) {
         int n=0;
         for(int dz=-1;dz<=1;dz++) for(int dx=-1;dx<=1;dx++)
            segments[layer][n++]=getMazeInfo(world,chunkX*2+dx,chunkZ*2+dz,layer);
      }
      LegacyWorld.begin(buffer);
      try {
         for(MazeSegmentInfo[] layer:segments) for(MazeSegmentInfo info:layer) {
            buffer.seed(info,0); GenMazeSegment(info);
         }
         for(MazeSegmentInfo[] layer:segments) for(MazeSegmentInfo info:layer) {
            buffer.seed(info,1); populateMaze(info);
         }
         for(MazeSegmentInfo[] layer:segments) for(MazeSegmentInfo info:layer) GenMazeStairs(info);
      } finally { LegacyWorld.end(); }
   }

   private void generateMaze(World world, int chunkX, int chunkZ, int segmentOffset) {
      if (world.provider.getDimension() == MazeMod.DimID) {
         MazeChunckLayerInfo[] current = new MazeChunckLayerInfo[MazeMod.MazeLayers];

         for (int a = 0; a < MazeMod.MazeLayers; a++) {
            current[a] = new MazeChunckLayerInfo(world, chunkX, chunkZ, a, segmentOffset);
         }

         for (int a = 0; a < MazeMod.MazeLayers; a++) {
            for (int b = 0; b < 4; b++) {
               this.GenMazeSegment(current[a].getMazeSegment(b));
            }
         }

         for (int a = 0; a < MazeMod.MazeLayers; a++) {
            for (int b = 0; b < 4; b++) {
               this.populateMaze(current[a].getMazeSegment(b));
            }
         }

         for (int a = 0; a < MazeMod.MazeLayers; a++) {
            for (int b = 0; b < 4; b++) {
               this.GenMazeStairs(current[a].getMazeSegment(b));
            }
         }
      }
   }

   public void GenMazeSegment(MazeSegmentInfo Info) {
      World world = Info.world;
      int x = Info.x;
      int y = Info.y;
      int z = Info.z;

      for (int a = 0; a < 9; a++) {
         LegacyWorld.set(world, x + 8, y, z + a, Blocks.BEDROCK, 0, 2);
         if (Info.distx < 0.2) {
            LegacyWorld.set(world, x + 8, y + 1, z + a, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + 8, y + 2, z + a, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + 8, y + 3, z + a, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + 8, y + 4, z + a, Blocks.BEDROCK, 0, 2);
         }

         LegacyWorld.set(world, x + a, y, z + 8, Blocks.BEDROCK, 0, 2);
         if (Info.distz < 0.2) {
            LegacyWorld.set(world, x + a, y + 1, z + 8, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + a, y + 2, z + 8, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + a, y + 3, z + 8, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + a, y + 4, z + 8, Blocks.BEDROCK, 0, 2);
         }
      }

      for (int a = 0; a < 9; a++) {
         for (int b = 0; b < 9; b++) {
            LegacyWorld.set(world, x + a, y - 1, z + b, Blocks.BEDROCK, 0, 2);
            LegacyWorld.set(world, x + a, y + 5, z + b, Blocks.BEDROCK, 0, 2);
         }
      }

      if (Info.layer == MazeMod.MazeLayers - 1) {
         for (int a = 0; a < 8; a++) {
            for (int b = 0; b < 8; b++) {
               Biome biome = LegacyWorld.biome(world, x + a, z + b);
               if (biome instanceof BiomeGenMaze) {
                  ((BiomeGenMaze)biome).Genorator.addtoplayer(world, x + a, y + 6, z + b);
               }
            }
         }
      }
   }

   private void GenMazeStairs(MazeSegmentInfo Info) {
      if (Info.stairsUP) {
         this.addStairs(Info.world, Info.chunkX, Info.chunkZ, Info.layer + 1);
      }

      if (Info.stairsDN) {
         this.addStairs(Info.world, Info.chunkX, Info.chunkZ, Info.layer);
      }
   }

   private void addStairs(World world, int chunkX, int chunkZ, int layer) {
      if (layer > 0 && layer < MazeMod.MazeLayers) {
         int x = chunkX * 8 + 4;
         int z = chunkZ * 8 + 4;
         int y = 4 + 6 * layer;

         for (int a = 0; a < 6; a++) {
            LegacyWorld.air(world, x - 1, y - a, z - 1);
            LegacyWorld.air(world, x, y - a, z - 1);
            LegacyWorld.air(world, x + 1, y - a, z - 1);
            LegacyWorld.air(world, x + 1, y - a, z);
            LegacyWorld.air(world, x - 1, y - a, z);
            LegacyWorld.air(world, x - 1, y - a, z + 1);
            LegacyWorld.air(world, x, y - a, z + 1);
            LegacyWorld.air(world, x + 1, y - a, z + 1);
            LegacyWorld.set(world, x, y - a, z, Blocks.BEDROCK, 0, 2);
            switch ((y - a) % 4) {
               case 0:
                  LegacyWorld.set(world, x, y - a, z - 1, Blocks.STONE_SLAB, 8, 2);
                  LegacyWorld.set(world, x + 1, y - a, z - 1, Blocks.STONE_SLAB, 0, 2);
                  break;
               case 1:
                  LegacyWorld.set(world, x - 1, y - a, z, Blocks.STONE_SLAB, 8, 2);
                  LegacyWorld.set(world, x - 1, y - a, z - 1, Blocks.STONE_SLAB, 0, 2);
                  break;
               case 2:
                  LegacyWorld.set(world, x, y - a, z + 1, Blocks.STONE_SLAB, 8, 2);
                  LegacyWorld.set(world, x - 1, y - a, z + 1, Blocks.STONE_SLAB, 0, 2);
                  break;
               case 3:
                  LegacyWorld.set(world, x + 1, y - a, z, Blocks.STONE_SLAB, 8, 2);
                  LegacyWorld.set(world, x + 1, y - a, z + 1, Blocks.STONE_SLAB, 0, 2);
            }
         }
      }
   }

   public void populateMaze(MazeSegmentInfo Info) {
      Biome biome = Info.Biome;
      if (biome instanceof BiomeGenMaze) {
         ((BiomeGenMaze)biome).Genorator.populateMaze(Info);
      }
   }

   private Random getRandomiser(long[] n) {
      Random random = new Random();
      random.setSeed(n[0]);

      for (int a = 1; a < n.length; a += 2) {
         random.setSeed(random.nextLong() + n[a] * n[a + 1]);
      }

      return random;
   }

   public boolean generate(World world, Random random, net.minecraft.util.math.BlockPos pos) {
      return false;
   }

   public static MazeSegmentInfo getMazeInfo(World world, int chunkX, int chunkZ, int layer) {
      if (layer < 0) {
         layer = 0;
      }

      if (layer >= MazeMod.MazeLayers) {
         layer = MazeMod.MazeLayers - 1;
      }

      return new MazeSegmentInfo(getBit(world,chunkX,chunkZ,layer),
         getBit(world,chunkX+1,chunkZ,layer),getBit(world,chunkX-1,chunkZ,layer),
         getBit(world,chunkX,chunkZ+1,layer),getBit(world,chunkX,chunkZ-1,layer));
   }

   public static void clearCache(World world) { if (cachedWorld == world) { Bits.clear(); cachedWorld = null; } }

   public static MazeBitInfo getBit(World world, int chunkX, int chunkZ, int layer) {
      if (cachedWorld != world) {
         Bits.clear();
         cachedWorld = world;
      }

      long key = ((chunkX & 0xffffffL) << 30) | ((chunkZ & 0xffffffL) << 6) | (layer & 63L);
      MazeBitInfo bit = Bits.get(key);
      if (bit == null) {
         bit = new MazeBitInfo(world, chunkX, chunkZ, layer);
         Bits.put(key, bit);
      }

      return bit;
   }
}
