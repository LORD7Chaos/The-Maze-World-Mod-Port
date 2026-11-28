package com.lord.MazeMod.Blocks;

import com.lord.MazeMod.MazeMod;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.block.Block;

public class TileEntityBlockLight extends TileEntity implements ITickable {
    @Override public void update() {
        if (world == null || world.isRemote) return;
        if ((world.getTotalWorldTime() + pos.hashCode()) % 80L != 0L) return;
        Block block = world.getBlockState(pos).getBlock();
        if (!(block instanceof BlockSunLight)) {
            world.removeTileEntity(pos);
            return;
        }
        Block wanted = MazeMod.CarpetSunLights[world.getWorldTime() % 24000L < 12000 ? 1 : 0];
        if (block != wanted) world.setBlockState(pos, wanted.getDefaultState(), 18);
    }
}
