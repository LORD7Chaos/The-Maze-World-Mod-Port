package com.lord.MazeMod.Biomes.generators;

import com.lord.MazeMod.RandomBlock;
import com.lord.MazeMod.WorldGen.MazeSegmentInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom.Item;
import net.minecraft.world.World;
import com.lord.MazeMod.LegacyWorld;

public abstract class MazeGenoratorBase {
   public static List<Item> SpawnOres = new ArrayList<>();
   public static List<Item> StorageBlocks = new ArrayList<>();

   public abstract void addtoplayer(World var1, int var2, int var3, int var4);

   public abstract void populateMaze(MazeSegmentInfo var1);

   protected Random getRandomiser(long[] n) {
      Random random = new Random();
      random.setSeed(n[0]);

      for (int a = 1; a < n.length; a += 2) {
         random.setSeed(random.nextLong() + n[a] * n[a + 1]);
      }

      return random;
   }

   public void boxReplace(World world, Block BlockID, int meta, Block BlockID2, int meta2, int i, int j, int k, int i2, int j2, int k2, String Pattern) {
      for (int x = i; x <= i2; x++) {
         for (int y = j; y <= j2; y++) {
            for (int z = k; z <= k2; z++) {
               if (LegacyWorld.block(world, x, y, z) == BlockID && LegacyWorld.meta(world, x, y, z) == meta) {
                  if (Pattern == "chekers" && (x + y + z) % 2 == 0) {
                     LegacyWorld.set(world, x, y, z, BlockID2, meta2, 2);
                  }

                  if (Pattern == "all") {
                     LegacyWorld.set(world, x, y, z, BlockID2, meta2, 2);
                  }

                  if (Pattern == "random" && LegacyWorld.random(world).nextBoolean()) {
                     LegacyWorld.set(world, x, y, z, BlockID2, meta2, 2);
                  }
               }
            }
         }
      }
   }

   static {
      SpawnOres.add(new RandomBlock(Blocks.COAL_ORE, 400));
      SpawnOres.add(new RandomBlock(Blocks.IRON_ORE, 200));
      SpawnOres.add(new RandomBlock(Blocks.REDSTONE_ORE, 160));
      SpawnOres.add(new RandomBlock(Blocks.LAPIS_ORE, 160));
      SpawnOres.add(new RandomBlock(Blocks.GOLD_ORE, 120));
      SpawnOres.add(new RandomBlock(Blocks.DIAMOND_ORE, 60));
      SpawnOres.add(new RandomBlock(Blocks.EMERALD_ORE, 20));
      StorageBlocks.add(new RandomBlock(Blocks.REDSTONE_BLOCK, 30));
      StorageBlocks.add(new RandomBlock(Blocks.LAPIS_BLOCK, 25));
      StorageBlocks.add(new RandomBlock(Blocks.GOLD_BLOCK, 20));
      StorageBlocks.add(new RandomBlock(Blocks.DIAMOND_BLOCK, 15));
      StorageBlocks.add(new RandomBlock(Blocks.EMERALD_BLOCK, 10));
   }
}
