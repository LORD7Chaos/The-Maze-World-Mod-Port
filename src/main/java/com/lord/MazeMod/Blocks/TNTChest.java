package com.lord.MazeMod.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class TNTChest extends BlockChest {
    public TNTChest() { super(Type.BASIC); }
    private final Map<World, Set<BlockPos>> active = new IdentityHashMap<>();
    private boolean enter(World world, BlockPos pos) {
        return active.computeIfAbsent(world, w -> new HashSet<>()).add(pos.toImmutable());
    }
    private void leave(World world, BlockPos pos) {
        Set<BlockPos> positions = active.get(world);
        if (positions != null && positions.remove(pos) && positions.isEmpty()) active.remove(world);
    }

    private List<ItemStack> contents(World world, BlockPos pos) {
        List<ItemStack> result = new ArrayList<>();
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest) tile;
            for (int i = 0; i < chest.getSizeInventory(); i++) {
                ItemStack stack = chest.getStackInSlot(i);
                if (!stack.isEmpty()) result.add(stack.copy());
            }
        }
        return result;
    }

    private IBlockState containedState(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block == Blocks.AIR || block instanceof TNTChest) return null;
        try { return block.getStateFromMeta(stack.getMetadata()); }
        catch (IllegalArgumentException ex) { return block.getDefaultState(); }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (player.getHeldItem(hand).getItem() != Items.FLINT_AND_STEEL)
            return super.onBlockActivated(world, pos, state, player, hand, side, x, y, z);
        if (world.isRemote || !enter(world, pos)) return true;
        try {
        for (ItemStack stack : contents(world, pos)) {
            IBlockState contained = containedState(stack);
            if (contained == null) continue;
            for (int n = 0; n < stack.getCount(); n++)
                contained.getBlock().onBlockActivated(world, pos, contained, player, hand, side, x, y, z);
        }
        return true;
        } finally { leave(world, pos); }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block neighbor, BlockPos from) {
        super.neighborChanged(state, world, pos, neighbor, from);
        if (world.isRemote || !world.isBlockPowered(pos) || !enter(world,pos)) return;
        try {
        for (ItemStack stack : contents(world, pos)) {
            IBlockState contained = containedState(stack);
            if (contained == null) continue;
            for (int n = 0; n < stack.getCount(); n++)
                contained.getBlock().neighborChanged(contained, world, pos, neighbor, from);
        }
        } finally { leave(world,pos); }
    }

    @Override
    public void onBlockExploded(World world, BlockPos pos, Explosion original) {
        if (world.isRemote || !enter(world,pos)) return;
        try {
        List<ItemStack> stacks = contents(world, pos);
        // The original invokes the contained blocks twice: in breakBlock and in its explosion callback.
        for (int pass = 0; pass < 2; pass++) {
            Explosion small = world.newExplosion(null, pos.getX(), pos.getY(), pos.getZ(), 0.5F, false, false);
            for (ItemStack stack : stacks) {
                IBlockState contained = containedState(stack);
                if (contained == null) continue;
                for (int n = 0; n < stack.getCount(); n++)
                    contained.getBlock().onExplosionDestroy(world, pos, small);
            }
        }
        if (world.getBlockState(pos).getBlock() == this) world.setBlockToAir(pos);
        } finally { leave(world,pos); }
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        // The legacy chest did not drop its stored inventory on removal.
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).clear();
        super.breakBlock(world, pos, state);
    }
}
