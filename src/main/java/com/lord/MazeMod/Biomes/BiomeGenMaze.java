package com.lord.MazeMod.Biomes;
import com.lord.MazeMod.Biomes.generators.MazeGenoratorBase;
import net.minecraft.world.biome.Biome;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
public class BiomeGenMaze extends Biome {
 public final MazeGenoratorBase Genorator;
 public BiomeGenMaze(String name,MazeGenoratorBase gen){super(new BiomeProperties(name)); Genorator=gen;topBlock=Blocks.GRASS.getDefaultState();fillerBlock=Blocks.DIRT.getDefaultState();
  clearSpawns();
  spawnableCaveCreatureList.clear();
  AddSpawnCreature(EntitySheep.class,12,4,4);
  AddSpawnCreature(EntityPig.class,10,4,4);
  AddSpawnCreature(EntityChicken.class,10,4,4);
  AddSpawnCreature(EntityCow.class,8,4,4);
  AddSpawnMonster(EntitySpider.class,100,4,4);
  AddSpawnMonster(EntityZombie.class,100,4,4);
  AddSpawnMonster(EntitySkeleton.class,100,4,4);
  AddSpawnMonster(EntityCreeper.class,100,4,4);
  AddSpawnMonster(EntitySlime.class,100,4,4);
  AddSpawnMonster(EntityEnderman.class,10,1,4);
  AddSpawnMonster(EntityWitch.class,5,1,1);
  AddSpawnWater(EntitySquid.class,10,4,4);
  spawnableCaveCreatureList.add(new SpawnListEntry(EntityBat.class,10,8,8));
 }
 public void clearSpawns(){spawnableMonsterList.clear();spawnableCreatureList.clear();spawnableWaterCreatureList.clear();}
 public void AddSpawnMonster(Class<? extends EntityLiving> c,int w,int min,int max){spawnableMonsterList.add(new SpawnListEntry(c,w,min,max));}
 public void AddSpawnCreature(Class<? extends EntityLiving> c,int w,int min,int max){spawnableCreatureList.add(new SpawnListEntry(c,w,min,max));}
 public void AddSpawnWater(Class<? extends EntityLiving> c,int w,int min,int max){spawnableWaterCreatureList.add(new SpawnListEntry(c,w,min,max));}
 public void AddSpawns(Biome b){spawnableMonsterList.addAll(b.getSpawnableList(EnumCreatureType.MONSTER));spawnableCreatureList.addAll(b.getSpawnableList(EnumCreatureType.CREATURE));spawnableWaterCreatureList.addAll(b.getSpawnableList(EnumCreatureType.WATER_CREATURE));}
 @Override public float getSpawningChance(){return super.getSpawningChance();}
}
