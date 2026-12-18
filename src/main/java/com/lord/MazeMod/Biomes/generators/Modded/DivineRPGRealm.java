package com.lord.MazeMod.Biomes.generators.Modded;


public enum DivineRPGRealm {
   //          biome name        weight  floor            floorAlt          wall(s)                              pillar/accent        lamp            log             leaves             plants                                   ores            mobs
   EDEN("Eden Maze", 14,
      "eden_grass", "eden_dirt", new String[]{"eden_bricks", "eden_planks"}, "eden_planks", "eden_lamp",
      "eden_log", "eden_leaves", new String[]{"eden_brush", "sun_blossom", "sunbloom"}, new String[]{"eden_ore"},
      new String[]{"eden_tomo", "eden_cadillion", "greenfeet", "madivel", "sun_archer", "weak_cori"}, new String[]{"bunny"}),

   WILDWOOD("Wildwood Maze", 12,
      "wildwood_grass", "wildwood_dirt", new String[]{"wildwood_bricks", "wildwood_planks"}, "wildwood_planks", "aqua_lamp",
      "wildwood_log", "wildwood_leaves", new String[]{"moon_bud"}, new String[]{"wildwood_ore"},
      new String[]{"wildwood_cadillion", "wildwood_tomo", "wildwood_golem", "verek", "mage", "epiphite"}, new String[]{"moon_wolf"}),

   APALACHIA("Apalachia Maze", 12,
      "apalachia_grass", "apalachia_dirt", new String[]{"apalachia_bricks", "apalachia_planks"}, "apalachia_planks", "ender_lamp",
      "apalachia_log", "apalachia_leaves", new String[]{"dusk_bloom", "apalachia_tallgrass"}, new String[]{"apalachia_ore"},
      new String[]{"apalachia_cadillion", "apalachia_golem", "apalachia_tomo", "enchanted_warrior", "enchanted_archer", "spellbinder"}, new String[]{}),

   SKYTHERN("Skythern Maze", 10,
      "skythern_grass", "skythern_dirt", new String[]{"skythern_bricks", "skythern_planks"}, "skythern_planks", "milky_lamp",
      "skythern_log", "skythern_leaves", new String[]{"dust_lily", "skythern_brush"}, new String[]{"skythern_ore"},
      new String[]{"skythern_fiend", "skythern_golem", "skythern_archer", "samek", "mystic", "advanced_cori"}, new String[]{}),

   MORTUM("Mortum Maze", 10,
      "mortum_grass", "mortum_dirt", new String[]{"mortum_bricks", "mortum_planks"}, "mortum_planks", "netherite_lamp",
      "mortum_log", "mortum_leaves", new String[]{"eye_plant", "mortum_brush"}, new String[]{"mortum_ore"},
      new String[]{"demon_of_darkness", "basilisk", "soul_stealer", "mortum_cadillion", "twilight_archer", "sorcerer"}, new String[]{}),

   ICEIKA("Iceika Maze", 12,
      "frozen_stone", "frozen_grass", new String[]{"icy_bricks", "snow_bricks", "frozen_stone"}, "icy_stone", "ice_lamp",
      null, null, new String[]{}, new String[]{},
      new String[]{"frosty", "glacide", "hastreus", "frost_archer", "fractite", "rollum", "alicanto"}, new String[]{}),

   ARCANA("Arcana Maze", 8,
      "ancient_tile_breakable", "ancient_stone_breakable", new String[]{"ancient_bricks_breakable", "degraded_bricks_breakable"}, "ancient_stone_breakable", "dungeon_lamp_breakable",
      null, null, new String[]{}, new String[]{},
      new String[]{"deathcryx", "death_hound", "dungeon_constructor", "dungeon_prisoner", "living_statue", "razorback", "roamer"}, new String[]{}),

   VETHEA("Vethea Maze", 6,
      "dream_grass", "dream_stone", new String[]{"red_dream_bricks", "dark_dream_bricks", "light_dream_bricks"}, "everstone", "dream_lamp",
      "dreamwood_log", "dreamwood_leaves", new String[]{"dreamglow", "fernite", "shine_grass"}, new String[]{},
      new String[]{"acid_hag", "biphron", "bohemite", "cymesoid", "dreamwrecker", "duo", "galroid", "gorgosion", "helio", "hover_stinger", "kazrotic", "lheiva"}, new String[]{});

   public final String biomeName;
   public final int defaultWeight;
   public final String floor, floorAlt, accent, lamp, log, leaves;
   public final String[] walls, plants, ores, monsters, creatures;

   DivineRPGRealm(String biomeName, int defaultWeight, String floor, String floorAlt, String[] walls, String accent, String lamp,
                  String log, String leaves, String[] plants, String[] ores, String[] monsters, String[] creatures) {
      this.biomeName = biomeName;
      this.defaultWeight = defaultWeight;
      this.floor = floor;
      this.floorAlt = floorAlt;
      this.walls = walls;
      this.accent = accent;
      this.lamp = lamp;
      this.log = log;
      this.leaves = leaves;
      this.plants = plants;
      this.ores = ores;
      this.monsters = monsters;
      this.creatures = creatures;
   }
}
