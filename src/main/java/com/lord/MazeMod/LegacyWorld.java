package com.lord.MazeMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.init.Blocks;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.tileentity.TileEntity;
public final class LegacyWorld {
 private static final ThreadLocal<com.lord.MazeMod.WorldGen.MazeChunkBuffer> BUFFER = new ThreadLocal<>();
 public static void begin(com.lord.MazeMod.WorldGen.MazeChunkBuffer buffer) { if (BUFFER.get()!=null) throw new IllegalStateException("Nested maze generation"); BUFFER.set(buffer); }
 public static void end() { BUFFER.remove(); }
 public static com.lord.MazeMod.WorldGen.MazeChunkBuffer buffer(World world) { com.lord.MazeMod.WorldGen.MazeChunkBuffer b=BUFFER.get(); return b!=null && b.world==world?b:null; }
 public static Random random(World world) { com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(world); return b==null?MazeMod.random:b.random; }
 private static boolean write(World w,int x,int y,int z,IBlockState state,int flags) { com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(w); return b!=null?b.set(x,y,z,state):w.setBlockState(new BlockPos(x,y,z),state,(flags & ~1)|16); }
 private static IBlockState state(World w,int x,int y,int z) { com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(w); return b==null?w.getBlockState(new BlockPos(x,y,z)):b.get(x,y,z); }
 public static void crystal(World w,int x,int y,int z) { com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(w); if(b!=null){b.crystal(x,y,z);return;} net.minecraft.entity.item.EntityEnderCrystal e=new net.minecraft.entity.item.EntityEnderCrystal(w); e.setPosition(x+.5,y+.75,z+.5); w.spawnEntity(e); }

 public static boolean set(World w,int x,int y,int z,Block b,int meta,int flags){if(b==null)return false; IBlockState state;try{state=b.getStateFromMeta(meta);}catch(IllegalArgumentException ex){state=b.getDefaultState();}return write(w,x,y,z,state,flags);}
 public static boolean set(World w,int x,int y,int z,Block b){return write(w,x,y,z,b.getDefaultState(),18);}
 public static Block block(World w,int x,int y,int z){return state(w,x,y,z).getBlock();}
 public static int meta(World w,int x,int y,int z){IBlockState s=state(w,x,y,z);return s.getBlock().getMetaFromState(s);}
 public static boolean air(World w,int x,int y,int z){return write(w,x,y,z,Blocks.AIR.getDefaultState(),18);}
 public static void growGrass(World world, Random random, BlockPos grass) {
    com.lord.MazeMod.WorldGen.MazeChunkBuffer buffer=buffer(world); if(buffer!=null){buffer.growGrass(random,grass);return;}
    BlockPos start = grass.up();
    attempts:
    for (int i = 0; i < 128; i++) {
       BlockPos target = start;
       for (int step = 0; step < i / 16; step++) {
          target = target.add(random.nextInt(3) - 1,
              (random.nextInt(3) - 1) * random.nextInt(3) / 2,
              random.nextInt(3) - 1);
          if (!world.isAreaLoaded(target, 1) || world.getBlockState(target.down()).getBlock() != Blocks.GRASS
              || world.getBlockState(target).isNormalCube()) continue attempts;
       }
       if (!world.isAreaLoaded(target, 1) || !world.isAirBlock(target)) continue;
       if (random.nextInt(8) == 0) {
          world.getBiome(target).plantFlower(world, random, target);
       } else {
          IBlockState plant = Blocks.TALLGRASS.getDefaultState().withProperty(BlockTallGrass.TYPE, BlockTallGrass.EnumType.GRASS);
          if (Blocks.TALLGRASS.canBlockStay(world, target, plant)) world.setBlockState(target, plant, 18);
       }
    }
 }
 public static Biome biome(World w,int x,int z){com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(w);return b==null?w.getBiomeProvider().getBiome(new BlockPos(x,0,z)):b.biome(x,z);}
 public static TileEntity tile(World w,int x,int y,int z){com.lord.MazeMod.WorldGen.MazeChunkBuffer b=buffer(w);return b==null?w.getTileEntity(new BlockPos(x,y,z)):b.tile(x,y,z);}
}
