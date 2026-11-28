package com.lord.MazeMod.WorldGen;
import com.lord.MazeMod.MazeMod;
import com.lord.MazeMod.Biomes.GenLayerMaze;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.*;
import net.minecraft.world.gen.layer.*;
public class WorldChunkMangerMaze extends BiomeProvider {
 private final GenLayer generation,index;
 private final BiomeCache cache=new BiomeCache(this);
 public WorldChunkMangerMaze(long seed){GenLayer[] a=GenLayerMaze.makeTheWorld(seed);generation=a[0];index=a[1];}
 @Override public List<Biome> getBiomesToSpawnIn(){return new ArrayList<Biome>(MazeMod.Biomes.values());}
 @Override public Biome getBiome(BlockPos pos,Biome fallback){return cache.getBiome(pos.getX(),pos.getZ(),fallback==null?MazeMod.getBiome("Bedrock Maze"):fallback);}
 @Override public Biome getBiome(BlockPos pos){return getBiome(pos,MazeMod.getBiome("Bedrock Maze"));}
 private Biome[] fill(Biome[] out,int x,int z,int w,int h,GenLayer layer){IntCache.resetIntCache();if(out==null||out.length<w*h)out=new Biome[w*h];int[] ids=layer.getInts(x,z,w,h);for(int i=0;i<w*h;i++)out[i]=Biome.getBiome(ids[i],MazeMod.getBiome("Bedrock Maze"));return out;}
 @Override public Biome[] getBiomesForGeneration(Biome[] out,int x,int z,int w,int h){return fill(out,x,z,w,h,generation);}
 @Override public Biome[] getBiomes(Biome[] out,int x,int z,int w,int h){return getBiomes(out,x,z,w,h,true);}
 @Override public Biome[] getBiomes(Biome[] out,int x,int z,int w,int h,boolean cached){if(cached&&w==16&&h==16&&(x&15)==0&&(z&15)==0){if(out==null||out.length<256)out=new Biome[256];System.arraycopy(cache.getCachedBiomes(x,z),0,out,0,256);return out;}return fill(out,x,z,w,h,index);}
 @Override public boolean areBiomesViable(int x,int z,int radius,List<Biome> allowed){int a=(x-radius)>>2,b=(z-radius)>>2,c=(x+radius)>>2,d=(z+radius)>>2;for(Biome biome:fill(null,a,b,c-a+1,d-b+1,generation))if(!allowed.contains(biome))return false;return true;}
 @Override public BlockPos findBiomePosition(int x,int z,int radius,List<Biome> allowed,Random random){int a=(x-radius)>>2,b=(z-radius)>>2,c=(x+radius)>>2,d=(z+radius)>>2,w=c-a+1;Biome[] bs=fill(null,a,b,w,d-b+1,generation);BlockPos found=null;int n=0;for(int i=0;i<bs.length;i++)if(allowed.contains(bs[i])&&random.nextInt(++n)==0)found=new BlockPos((a+i%w)<<2,0,(b+i/w)<<2);return found;}
 @Override public void cleanupCache(){cache.cleanupCache();}
}
