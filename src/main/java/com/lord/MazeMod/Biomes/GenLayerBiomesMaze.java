package com.lord.MazeMod.Biomes;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.WeightedRandom.Item;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerBiomesMaze extends GenLayer {
   public static List<Item> ListBiomes = new ArrayList<>();

   public GenLayerBiomesMaze(long seed, GenLayer genlayer) {
      super(seed);
      this.parent = genlayer;
   }

   public GenLayerBiomesMaze(long seed) {
      super(seed);
   }

   public int[] getInts(int x, int z, int width, int depth) {
      int[] dest = IntCache.getIntCache(width * depth);

      for (int dz = 0; dz < depth; dz++) {
         for (int dx = 0; dx < width; dx++) {
            this.initChunkSeed(dx + x, dz + z);
            RandomBiome biome = (RandomBiome)WeightedRandom.getRandomItem(ListBiomes, this.nextInt(WeightedRandom.getTotalWeight(ListBiomes)));
            dest[dx + dz * width] = Biome.getIdForBiome(biome.Biome);
         }
      }

      return dest;
   }
}
