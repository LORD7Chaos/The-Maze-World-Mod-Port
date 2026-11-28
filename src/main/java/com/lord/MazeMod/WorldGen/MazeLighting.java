package com.lord.MazeMod.WorldGen;

import com.lord.MazeMod.MazeMod;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** Initial and repair lighting: a 16-block halo covers the maximum light travel distance. */
public final class MazeLighting {
    private MazeLighting(){}
    public interface Source { IBlockState get(int x,int y,int z); }
    public static int terrainHeight(){return Math.min(256,6*MazeMod.MazeLayers+24);}
    public static int height(Chunk chunk){return Math.min(256,chunk.getTopFilledSegment()+32);}
    public static IBlockState state(Chunk chunk,int x,int y,int z){
        ExtendedBlockStorage s=chunk.getBlockStorageArray()[y>>4];
        return s==null?Blocks.AIR.getDefaultState():s.get(x&15,y&15,z&15);
    }
    public static int calculate(Chunk target,Source source,int height){
        height=Math.min(256,Math.max(16,(height+15)&~15));
        MazeLightSolver solver=new MazeLightSolver(48,48,height);
        int baseX=(target.x-1)<<4,baseZ=(target.z-1)<<4;
        for(int z=0;z<48;z++)for(int x=0;x<48;x++)for(int y=0;y<height;y++){
            IBlockState state=source.get(baseX+x,y,baseZ+z);
            solver.set(x,y,z,state.getLightOpacity(),state.getLightValue());
        }
        solver.solve();
        ExtendedBlockStorage[] storage=target.getBlockStorageArray();
        int changed=0;
        for(int section=0;section<height/16;section++){
            ExtendedBlockStorage existing=storage[section];
            // Empty sections have implicit sky 15 above the heightmap and zero below it.
            // Allocate only if a light value genuinely differs from that implicit value.
            boolean allocate=false;
            if(existing==null){
                scan:for(int z=0;z<16;z++)for(int x=0;x<16;x++)for(int ly=0;ly<16;ly++){
                    int y=section*16+ly,i=solver.index(x+16,y,z+16);
                    if(solver.block[i]!=0||solver.sky[i]!=(y>=target.getHeightValue(x,z)?15:0)){allocate=true;break scan;}
                }
                if(!allocate)continue;
                existing=new ExtendedBlockStorage(section<<4,true);
                storage[section]=existing;changed|=1<<section;
            }
            for(int z=0;z<16;z++)for(int x=0;x<16;x++)for(int ly=0;ly<16;ly++){
                int i=solver.index(x+16,section*16+ly,z+16),b=solver.block[i],s=solver.sky[i];
                if(existing.getBlockLight(x,ly,z)!=b){existing.setBlockLight(x,ly,z,b);changed|=1<<section;}
                if(existing.getSkyLight(x,ly,z)!=s){existing.setSkyLight(x,ly,z,s);changed|=1<<section;}
            }
        }
        if(changed!=0)target.setModified(true);
        return changed;
    }
}
