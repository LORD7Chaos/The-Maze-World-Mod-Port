package com.lord.MazeMod.WorldGen;

import java.util.Random;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;
import net.minecraft.world.biome.Biome;

public class MazeBitInfo {
   public int x;
   public int z;
   public int y;
   public World world;
   public int layer;
   public int chunkX;
   public int chunkZ;
   public float numba;
   public Biome Biome;

   public MazeBitInfo(World world, int chunkX, int chunkZ, int layer) {
      this.world = world;
      this.layer = layer;
      this.chunkX = chunkX;
      this.chunkZ = chunkZ;
      this.x = chunkX * 8;
      this.z = chunkZ * 8;
      this.y = 4 + 6 * layer;
      this.numba = this.GetNum(world, chunkX, chunkZ, layer);
      this.Biome = this.getBiome(world, chunkX, chunkZ, layer);
   }

   private Biome getBiome(World world, int chunkX, int chunkZ, int layer) {
      Random random = this.getRandomiser(new long[]{world.getSeed(), chunkX, 44556L, chunkZ, 991149L, layer, 22488L});
      int x = chunkX * 8 + 1;
      int z = chunkZ * 8 + 1;
      return LegacyWorld.biome(world, x + random.nextInt(8), z + random.nextInt(8));
   }

   private Random getRandomiser(long[] n) {
      Random random = new Random();
      random.setSeed(n[0]);

      for (int a = 1; a < n.length; a += 2) {
         random.setSeed(random.nextLong() + n[a] * n[a + 1]);
      }

      return random;
   }

   private float GetNum(World world, int chunkX, int chunkZ, int layer) {
      Random random = this.getRandomiser(new long[]{world.getSeed(), chunkX, 38645L, chunkZ, 42870L, layer, 98712L});
      return random.nextFloat();
   }
}
