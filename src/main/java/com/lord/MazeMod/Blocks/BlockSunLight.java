package com.lord.MazeMod.Blocks;
import com.lord.MazeMod.MazeMod;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
public class BlockSunLight extends BlockLight {
 public BlockSunLight(int light){setLightLevel(light/15.0F);}
 @Override public Item getItemDropped(IBlockState s,Random r,int f){return Item.getItemFromBlock(MazeMod.CarpetSunLights[0]);}
}
