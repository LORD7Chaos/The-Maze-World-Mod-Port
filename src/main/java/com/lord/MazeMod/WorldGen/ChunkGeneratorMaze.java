package com.lord.MazeMod.WorldGen;

import com.lord.MazeMod.MazeMod;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkGeneratorFlat;

/** Build final geometry and both light maps before exposing the chunk to the world. */
public final class ChunkGeneratorMaze extends ChunkGeneratorFlat {
    private final World world;
    private final GenMaze maze=new GenMaze();
    // Missing neighbours are predicted, never loaded. Bound memory even with forty layers.
    private final int cacheLimit=Math.max(12,Math.min(128,768/MazeMod.MazeLayers));
    private final Map<Long,MazeChunkBuffer> predicted=new LinkedHashMap<Long,MazeChunkBuffer>(32,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<Long,MazeChunkBuffer> e){return size()>cacheLimit;}
    };
    public ChunkGeneratorMaze(World world){
        super(world,world.getSeed(),false,"3;minecraft:bedrock,2*minecraft:dirt,minecraft:grass;1;");
        this.world=world;
    }
    private static long key(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    private MazeChunkBuffer buffer(int x,int z){
        long key=key(x,z);MazeChunkBuffer b=predicted.get(key);
        if(b==null){b=new MazeChunkBuffer(world,x,z);maze.generateBuffered(world,x,z,b);predicted.put(key,b);}
        return b;
    }
    @Override public Chunk generateChunk(int x,int z){
        MazeChunkBuffer center=buffer(x,z);
        Chunk chunk=center.build(x,z);
        predicted.remove(key(x,z));
        Biome[] biomes=world.getBiomeProvider().getBiomes(null,x<<4,z<<4,16,16);
        byte[] ids=chunk.getBiomeArray();
        for(int i=0;i<ids.length;i++)ids[i]=(byte)Biome.getIdForBiome(biomes[i]);
        chunk.generateSkylightMap();
        final Chunk[] actual=new Chunk[9];
        final MazeChunkBuffer[] forecast=new MazeChunkBuffer[9];
        int height=MazeLighting.terrainHeight();
        for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
            int index=(dz+1)*3+dx+1;
            Chunk c=dx==0&&dz==0?chunk:((WorldServer)world).getChunkProvider().getLoadedChunk(x+dx,z+dz);
            if(c!=null){actual[index]=c;height=Math.max(height,MazeLighting.height(c));}
            else forecast[index]=buffer(x+dx,z+dz);
        }
        MazeLighting.calculate(chunk,(bx,y,bz)->{
            int i=((bz>>4)-z+1)*3+((bx>>4)-x+1);
            return actual[i]!=null?MazeLighting.state(actual[i],bx,y,bz):forecast[i].get(bx,y,bz);
        },height);
        ((MazeChunk)chunk).initialLightReady();
        return chunk;
    }
}
