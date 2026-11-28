package com.lord.MazeMod.Biomes;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;

public class GenLayerMaze extends GenLayer {
   public GenLayerMaze(long seed) {
      super(seed);
   }

   public static GenLayer[] makeTheWorld(long seed) {
      GenLayer biomes = new GenLayerBiomesMaze(1L);
      GenLayer var4 = new GenLayerZoom(1000L, biomes);
      GenLayer var5 = new GenLayerZoom(1001L, var4);
      GenLayer var6 = new GenLayerZoom(1002L, var5);
      GenLayer var7 = new GenLayerZoom(1003L, var6);
      GenLayer genlayervoronoizoom = new GenLayerVoronoiZoom(10L, var7);
      var7.initWorldGenSeed(seed);
      genlayervoronoizoom.initWorldGenSeed(seed);
      return new GenLayer[]{var7, genlayervoronoizoom};
   }

   public int[] getInts(int p_75904_1_, int p_75904_2_, int p_75904_3_, int p_75904_4_) {
      return null;
   }
}
