package com.lord.MazeMod;

import com.lord.MazeMod.Biomes.generators.MazeGenoratorBase;
import com.lord.MazeMod.Biomes.generators.Modded.ModdedMazeGen;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

/** Optional material additions from Maze Mod 1.2.5. No hard mod dependencies. */
public final class MazeModCompatibility {
    private static boolean registered;
    private MazeModCompatibility() {}

    public static void register() {
        if (registered) return;
        registered = true;
        if (Loader.isModLoaded("appliedenergistics2")) {
            ore("appliedenergistics2", "oreCertusQuartz", 160, "quartz_ore");
            add(MazeGenoratorBase.SpawnOres, "appliedenergistics2", "charged_quartz_ore", 0, 60);
            storage("appliedenergistics2", "blockCertusQuartz", 30, "quartz_block");
            storage("appliedenergistics2", "blockFluix", 15, "fluix_block");
        }
        if (Loader.isModLoaded("forestry")) {
            for (int i = 0; i < 3; i++) add(MazeGenoratorBase.SpawnOres, "forestry", "resources", i, 160);
            int[] weights = {25, 25, 20, 15};
            for (int i = 0; i < weights.length; i++) add(MazeGenoratorBase.StorageBlocks, "forestry", "resource_storage", i, weights[i]);
        }
        if (Loader.isModLoaded("thaumcraft")) {
            // Prefer exact TC4-style blocks if a compatible port provides them; otherwise use TC6 equivalents.
            if (ModdedMazeGen.findBlock("thaumcraft", "blockCustomOre") != null) {
                for (int i = 0; i < 8; i++) add(MazeGenoratorBase.SpawnOres, "thaumcraft", "blockCustomOre", i, i == 7 ? 400 : 160);
                add(MazeGenoratorBase.StorageBlocks, "thaumcraft", "blockCosmeticOpaque", 0, 35);
                add(MazeGenoratorBase.StorageBlocks, "thaumcraft", "blockCosmeticSolid", 4, 10);
            } else {
                for (String aspect : new String[]{"Air", "Fire", "Water", "Earth", "Order", "Entropy"})
                    ore("thaumcraft", "oreCrystal" + aspect, 160, null);
                ore("thaumcraft", "oreAmber", 400, "ore_amber");
                ore("thaumcraft", "oreCinnabar", 160, "ore_cinnabar");
                add(MazeGenoratorBase.StorageBlocks, "thaumcraft", "stone_arcane", 0, 35);
            }
        }
        if (Loader.isModLoaded("tconstruct")) {
            ore("tconstruct", "oreCobalt", 75, null);
            ore("tconstruct", "oreArdite", 75, null);
            ore("tconstruct", "oreCopper", 160, null);
            ore("tconstruct", "oreTin", 160, null);
            ore("tconstruct", "oreAluminum", 160, null);
            String[] metals = {"Cobalt", "Ardite", "Manyullyn", "Copper", "Bronze", "Tin", "Aluminum", "AluminumBrass", "Alumite", "Steel", "Ender"};
            int[] weights = {15, 15, 10, 30, 25, 30, 25, 25, 25, 30, 25};
            for (int i = 0; i < metals.length; i++) storage("tconstruct", "block" + metals[i], weights[i], null);
            // Oreberry bushes removed from Tinkers' Construct 2 are deliberately not replaced with other mods' blocks.
        }
        if (Loader.isModLoaded("mariculture")) {
            int[] rockMeta = {3, 2, 1}, rockWeight = {100, 160, 160}, metalWeight = {30, 30, 15, 20, 10};
            for (int i = 0; i < rockMeta.length; i++) add(MazeGenoratorBase.SpawnOres, "mariculture", "rocks", rockMeta[i], rockWeight[i]);
            for (int i = 0; i < metalWeight.length; i++) add(MazeGenoratorBase.StorageBlocks, "mariculture", "metals", i, metalWeight[i]);
        }
    }

    private static void ore(String mod, String key, int weight, String fallback) {
        resolve(MazeGenoratorBase.SpawnOres, mod, key, weight, fallback);
    }
    private static void storage(String mod, String key, int weight, String fallback) {
        resolve(MazeGenoratorBase.StorageBlocks, mod, key, weight, fallback);
    }
    private static void resolve(List<WeightedRandom.Item> list, String mod, String key, int weight, String fallback) {
        // Use an actual registered block and restrict the ore dictionary match to its original mod.
        if (fallback != null && add(list, mod, fallback, 0, weight)) return;
        for (ItemStack stack : OreDictionary.getOres(key, false)) {
            Block block = Block.getBlockFromItem(stack.getItem());
            if (block == Blocks.AIR || block.getRegistryName() == null || !block.getRegistryName().toString().startsWith(mod + ":")) continue;
            int meta = stack.getMetadata() == OreDictionary.WILDCARD_VALUE ? 0 : stack.getMetadata();
            list.add(new RandomBlock(block, meta, weight));
            return;
        }
    }
    private static boolean add(List<WeightedRandom.Item> list, String mod, String name, int meta, int weight) {
        Block block = ModdedMazeGen.findBlock(mod, name);
        if (block == null || block == Blocks.AIR) return false;
        list.add(new RandomBlock(block, meta, weight));
        return true;
    }
}
