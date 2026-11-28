package com.lord.MazeMod.Biomes;

import net.minecraft.util.WeightedRandom.Item;
import net.minecraft.world.biome.Biome;

public class RandomBiome extends Item {
   public Biome Biome;

   public RandomBiome(Biome biome, int weight) {
      super(weight);
      this.Biome = biome;
   }
}
