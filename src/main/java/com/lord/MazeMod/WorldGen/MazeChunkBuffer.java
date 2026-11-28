package com.lord.MazeMod.WorldGen;

import com.lord.MazeMod.MazeMod;
import java.util.*;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;

/** A temporary 25x25 region; only the central chunk is committed. */
public final class MazeChunkBuffer {
    private static final int SIZE=25;
    public final World world;
    public final Random random=new Random();
    private final int baseX,baseZ,originX,originZ,height;
    private final IBlockState[] states;
    private final net.minecraft.world.biome.Biome[] biomes = new net.minecraft.world.biome.Biome[SIZE*SIZE];
    private final Map<BlockPos,TileEntity> tiles=new HashMap<>();
    private final Set<BlockPos> crystals=new HashSet<>();
    public MazeChunkBuffer(World world,int cx,int cz) {
        this.world=world; originX=cx<<4; originZ=cz<<4; baseX=originX-8; baseZ=originZ-8;
        height=Math.min(256,6*MazeMod.MazeLayers+10);
        states=new IBlockState[SIZE*SIZE*height];
        for(int x=baseX;x<baseX+SIZE;x++) for(int z=baseZ;z<baseZ+SIZE;z++) {
            set(x,0,z,Blocks.BEDROCK.getDefaultState());
            set(x,1,z,Blocks.DIRT.getDefaultState()); set(x,2,z,Blocks.DIRT.getDefaultState());
            set(x,3,z,Blocks.GRASS.getDefaultState());
        }
    }
    public net.minecraft.world.biome.Biome biome(int x,int z) {
        int lx=x-baseX,lz=z-baseZ;
        if(lx<0||lz<0||lx>=SIZE||lz>=SIZE)return world.getBiomeProvider().getBiome(new BlockPos(x,0,z));
        int i=lx*SIZE+lz;
        if(biomes[i]==null)biomes[i]=world.getBiomeProvider().getBiome(new BlockPos(x,0,z));
        return biomes[i];
    }
    private int index(int x,int y,int z) {
        x-=baseX;z-=baseZ;
        return x<0||x>=SIZE||z<0||z>=SIZE||y<0||y>=height?-1:(x*SIZE+z)*height+y;
    }
    private boolean owns(int x,int z){return x>=originX&&x<originX+16&&z>=originZ&&z<originZ+16;}
    public IBlockState get(int x,int y,int z) {
        int i=index(x,y,z);IBlockState s=i<0?null:states[i];return s==null?Blocks.AIR.getDefaultState():s;
    }
    public boolean set(int x,int y,int z,IBlockState s) {
        int i=index(x,y,z);if(i<0)return false;
        if(get(x,y,z)==s)return false;
        IBlockState previous=states[i];states[i]=s;
        if(previous!=null&&previous.getBlock()!=s.getBlock()&&previous.getBlock().hasTileEntity(previous))tiles.remove(new BlockPos(x,y,z));
        return true;
    }
    public void seed(MazeSegmentInfo info,int phase) {
        random.setSeed(world.getSeed() ^ ((long)info.chunkX*341873128712L) ^ ((long)info.chunkZ*132897987541L) ^ ((long)info.layer*987234911L) ^ (phase*0x9E3779B97F4A7C15L));
    }
    public TileEntity tile(int x,int y,int z) {
        BlockPos pos=new BlockPos(x,y,z);IBlockState state=get(x,y,z);
        if(!state.getBlock().hasTileEntity(state))return null;
        // No World is assigned until the chunk is complete: markDirty must not load terrain.
        TileEntity te=tiles.get(pos);
        if(te==null){te=state.getBlock().createTileEntity(world,state);if(te!=null){te.setPos(pos);tiles.put(pos,te);}}
        return te;
    }
    public void crystal(int x,int y,int z){if(owns(x,z))crystals.add(new BlockPos(x,y,z));}
    public void growGrass(Random rng,BlockPos grass) {
        BlockPos start=grass.up(); int sx=grass.getX()>>3,sz=grass.getZ()>>3;
        // Keep vegetation in its segment. This prevents cross-chunk writes and order-dependent seams.
        attempts: for(int i=0;i<128;i++) {
            BlockPos target=start;
            for(int step=0;step<i/16;step++) {
                target=target.add(rng.nextInt(3)-1,(rng.nextInt(3)-1)*rng.nextInt(3)/2,rng.nextInt(3)-1);
                if((target.getX()>>3)!=sx||(target.getZ()>>3)!=sz||get(target.getX(),target.getY()-1,target.getZ()).getBlock()!=Blocks.GRASS||get(target.getX(),target.getY(),target.getZ()).getMaterial().blocksMovement())continue attempts;
            }
            int x=target.getX(),y=target.getY(),z=target.getZ();
            if(get(x,y,z).getBlock()!=Blocks.AIR||get(x,y-1,z).getBlock()!=Blocks.GRASS)continue;
            IBlockState plant=rng.nextInt(8)==0?(rng.nextBoolean()?Blocks.RED_FLOWER:Blocks.YELLOW_FLOWER).getDefaultState():Blocks.TALLGRASS.getDefaultState().withProperty(BlockTallGrass.TYPE,BlockTallGrass.EnumType.GRASS);
            set(x,y,z,plant);
        }
    }
    public Chunk build(int cx,int cz) {
        ChunkPrimer primer=new ChunkPrimer();
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<height;y++) {
            IBlockState state=get(originX+x,y,originZ+z);
            if(state.getBlock()!=Blocks.AIR)primer.setBlockState(x,y,z,state);
        }
        Chunk chunk=new MazeChunk(world,primer,cx,cz);
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<height;y++) {
            IBlockState state=get(originX+x,y,originZ+z);
            if(!state.getBlock().hasTileEntity(state))continue;
            BlockPos pos=new BlockPos(originX+x,y,originZ+z);
            TileEntity te=tiles.get(pos);
            if(te==null)te=state.getBlock().createTileEntity(world,state);
            if(te!=null)chunk.addTileEntity(pos,te);
        }
        for(BlockPos pos:crystals) {
            if(get(pos.getX(),pos.getY(),pos.getZ()).getBlock()!=Blocks.OBSIDIAN)continue;
            EntityEnderCrystal entity=new EntityEnderCrystal(world);
            entity.setPosition(pos.getX()+.5,pos.getY()+.75,pos.getZ()+.5);chunk.addEntity(entity);
        }
        return chunk;
    }
}
