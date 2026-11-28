package com.lord.MazeMod.Items;
import com.lord.MazeMod.WorldGen.GenMaze;
import net.minecraft.item.Item;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemMazeRegenerator extends Item {
 private final GenMaze mazeGen=new GenMaze();
 @Override public EnumActionResult onItemUse(EntityPlayer p,World w,BlockPos pos,EnumHand h,EnumFacing f,float x,float y,float z){if(w.isRemote)return EnumActionResult.PASS;
     mazeGen.regenerate(w, (int)Math.floor(p.posX) >> 4, (int)Math.floor(p.posZ) >> 4);
     return EnumActionResult.SUCCESS;}
}
