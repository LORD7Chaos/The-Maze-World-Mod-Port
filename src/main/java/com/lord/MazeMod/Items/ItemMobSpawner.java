package com.lord.MazeMod.Items;

import com.lord.MazeMod.Mobs.EntityMiniDragon;
import com.lord.MazeMod.Mobs.EntityMiniWither;
import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

public class ItemMobSpawner extends Item {
    public ItemMobSpawner(){setHasSubtypes(true);setCreativeTab(CreativeTabs.MISC);}
    @Override public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> items){if(isInCreativeTab(tab)){items.add(new ItemStack(this,1,0));items.add(new ItemStack(this,1,1));}}
    @Override public String getTranslationKey(ItemStack stack){return super.getTranslationKey()+ (stack.getMetadata()==0?".MiniEnderDragon":stack.getMetadata()==1?".MiniWither":".SpawnerError");}
    public static int color(ItemStack stack,int layer){return layer==0?0xFFFFFF:0xFFC8C8;}
    public static EntityLiving spawnCreature(World world,int meta,double x,double y,double z){
        EntityLiving entity=meta==0?new EntityMiniDragon(world):meta==1?new EntityMiniWither(world):null;
        if(entity==null)return null;
        entity.setLocationAndAngles(x,y,z,MathHelper.wrapDegrees(world.rand.nextFloat()*360),0);
        entity.rotationYawHead=entity.rotationYaw;entity.renderYawOffset=entity.rotationYaw;
        entity.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entity)),null);
        entity.enablePersistence();
        if(!world.spawnEntity(entity))return null;
        entity.playLivingSound();return entity;
    }
    private boolean spawn(World world,EntityPlayer player,ItemStack stack,double x,double y,double z){
        EntityLiving entity=spawnCreature(world,stack.getMetadata(),x,y,z);
        if(entity==null)return false;
        if(stack.hasDisplayName())entity.setCustomNameTag(stack.getDisplayName());
        if(!player.capabilities.isCreativeMode)stack.shrink(1);
        return true;
    }
    @Override public EnumActionResult onItemUse(EntityPlayer player,World world,BlockPos pos,EnumHand hand,EnumFacing side,float hitX,float hitY,float hitZ){
        ItemStack stack=player.getHeldItem(hand);BlockPos target=pos.offset(side);
        if(!player.canPlayerEdit(target,side,stack)||!world.isBlockModifiable(player,target))return EnumActionResult.FAIL;
        if(world.isRemote)return EnumActionResult.SUCCESS;
        double offset=side==EnumFacing.UP && world.getBlockState(pos).getBlock() instanceof BlockFence?0.5:0;
        return spawn(world,player,stack,target.getX()+0.5,target.getY()+offset,target.getZ()+0.5)?EnumActionResult.SUCCESS:EnumActionResult.FAIL;
    }
    @Override public ActionResult<ItemStack> onItemRightClick(World world,EntityPlayer player,EnumHand hand){
        ItemStack stack=player.getHeldItem(hand);RayTraceResult hit=rayTrace(world,player,true);
        if(hit==null||hit.typeOfHit!=RayTraceResult.Type.BLOCK)return new ActionResult<>(EnumActionResult.PASS,stack);
        BlockPos pos=hit.getBlockPos();
        if(world.getBlockState(pos).getMaterial()!=Material.WATER)return new ActionResult<>(EnumActionResult.PASS,stack);
        if(!world.isBlockModifiable(player,pos)||!player.canPlayerEdit(pos,hit.sideHit,stack))return new ActionResult<>(EnumActionResult.FAIL,stack);
        if(!world.isRemote)spawn(world,player,stack,pos.getX(),pos.getY(),pos.getZ());
        return new ActionResult<>(EnumActionResult.SUCCESS,stack);
    }
}
