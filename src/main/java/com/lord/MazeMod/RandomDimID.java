package com.lord.MazeMod;

import net.minecraft.util.WeightedRandom.Item;

public class RandomDimID extends Item {
   public int DimID;

   public RandomDimID(int DimID, int weight) {
      super(weight);
      this.DimID = DimID;
   }
}
