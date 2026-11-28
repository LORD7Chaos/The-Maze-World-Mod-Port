package com.lord.MazeMod.WorldGen;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;

/** New chunks already have complete sky/block light before vanilla population. */
public final class MazeChunk extends Chunk {
    private boolean initialLightReady;
    public MazeChunk(World world,ChunkPrimer primer,int x,int z){super(world,primer,x,z);}
    public void initialLightReady(){initialLightReady=true;setLightPopulated(true);}
    @Override public void checkLight(){
        if(!initialLightReady){super.checkLight();return;}
        initialLightReady=false;setTerrainPopulated(true);setLightPopulated(true);
    }
}
