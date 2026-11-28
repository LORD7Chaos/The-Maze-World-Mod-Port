package com.lord.MazeMod.WorldGen;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.WeightedRandom;

/** The original blacksmith inventory algorithm: five weighted selections into random slots. */
public final class LegacyBlacksmithLoot {
    private LegacyBlacksmithLoot() {}
    private static class Entry extends WeightedRandom.Item {
        final Item item;
        final int min, max;
        Entry(Item item, int min, int max, int weight) {
            super(weight); this.item = item; this.min = min; this.max = max;
        }
    }
    public static void fill(Random random, TileEntityChest chest) {
        List<Entry> entries = Arrays.asList(
            new Entry(Items.DIAMOND, 1, 3, 3), new Entry(Items.IRON_INGOT, 1, 5, 10),
            new Entry(Items.GOLD_INGOT, 1, 3, 5), new Entry(Items.BREAD, 1, 3, 15),
            new Entry(Items.APPLE, 1, 3, 15), new Entry(Items.IRON_PICKAXE, 1, 1, 5),
            new Entry(Items.IRON_SWORD, 1, 1, 5), new Entry(Items.IRON_CHESTPLATE, 1, 1, 5),
            new Entry(Items.IRON_HELMET, 1, 1, 5), new Entry(Items.IRON_LEGGINGS, 1, 1, 5),
            new Entry(Items.IRON_BOOTS, 1, 1, 5), new Entry(Item.getItemFromBlock(Blocks.OBSIDIAN), 3, 7, 5),
            new Entry(Item.getItemFromBlock(Blocks.SAPLING), 3, 7, 5), new Entry(Items.SADDLE, 1, 1, 3),
            new Entry(Items.IRON_HORSE_ARMOR, 1, 1, 1), new Entry(Items.GOLDEN_HORSE_ARMOR, 1, 1, 1),
            new Entry(Items.DIAMOND_HORSE_ARMOR, 1, 1, 1));
        for (int roll = 0; roll < 5; roll++) {
            Entry entry = WeightedRandom.getRandomItem(random, entries);
            int count = entry.min + random.nextInt(entry.max - entry.min + 1);
            chest.setInventorySlotContents(random.nextInt(chest.getSizeInventory()), new ItemStack(entry.item, count));
        }
        chest.markDirty();
    }
}
