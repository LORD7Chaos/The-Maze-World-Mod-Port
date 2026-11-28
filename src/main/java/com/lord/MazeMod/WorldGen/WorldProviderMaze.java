package com.lord.MazeMod.WorldGen;
import com.lord.MazeMod.MazeMod;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
public class WorldProviderMaze extends WorldProvider {
 @Override protected void init(){biomeProvider=new WorldChunkMangerMaze(world.getSeed());hasSkyLight=true;}
 @Override public DimensionType getDimensionType(){return MazeMod.dimensionType;}
 @Override public IChunkGenerator createChunkGenerator(){return new ChunkGeneratorMaze(world);}
 @Override public int getAverageGroundLevel(){return 4;}
 @Override public boolean canRespawnHere(){return false;}
}
