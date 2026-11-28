package com.lord.MazeMod.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
public class BlockLight extends Block {
 private static final AxisAlignedBB BOX=new AxisAlignedBB(0,15.0/16,0,1,1,1);
 public BlockLight(){super(Material.CARPET);setLightLevel(1);setLightOpacity(0);}
 @Override public boolean isOpaqueCube(IBlockState s){return false;}
 @Override public boolean isFullCube(IBlockState s){return false;}
 @Override public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess w,BlockPos p){return BOX;}
 @Override public boolean canPlaceBlockAt(World w,BlockPos p){return super.canPlaceBlockAt(w,p)&&!w.isAirBlock(p.up());}
 @Override public void neighborChanged(IBlockState s,World w,BlockPos p,Block b,BlockPos from){if(!w.isRemote&&w.isAirBlock(p.up())){dropBlockAsItem(w,p,s,0);w.setBlockToAir(p);}}
 @Override public boolean hasTileEntity(IBlockState s){return this instanceof BlockSunLight;}
 @Override public TileEntity createTileEntity(World w,IBlockState s){return hasTileEntity(s)?new TileEntityBlockLight():null;}
}
