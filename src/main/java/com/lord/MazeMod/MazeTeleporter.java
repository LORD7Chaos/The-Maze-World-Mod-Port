package com.lord.MazeMod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class MazeTeleporter extends Teleporter {
    private double x, y, z;
    private float yaw, pitch;
    public MazeTeleporter(WorldServer world) { super(world); }
    public void teleport(Entity entity, int dimension, double x, double y, double z) {
        teleport(entity, dimension, x, y, z, entity.rotationYaw, entity.rotationPitch);
    }
    public void teleport(Entity entity, int dimension, double x, double y, double z, float yaw, float pitch) {
        EntityPlayerMP player = (EntityPlayerMP) entity;
        this.x = x; this.y = y; this.z = z; this.yaw = yaw; this.pitch = pitch;
        WorldServer destination = player.getServer().getWorld(dimension);
        if (destination == null || destination.provider.getDimension() != dimension) return;
        destination.getChunk(new BlockPos(x, y, z));
        player.motionX = player.motionY = player.motionZ = 0;
        player.fallDistance = 0;
        if (player.dimension != dimension) player.getServer().getPlayerList().transferPlayerToDimension(player, dimension, this);
        if (player.dimension != dimension) return;
        player.connection.setPlayerLocation(x, y, z, yaw, pitch);
        player.motionX = player.motionY = player.motionZ = 0;
        player.fallDistance = 0;
    }
    @Override public void placeInPortal(Entity entity, float rotationYaw) { entity.setLocationAndAngles(x, y, z, yaw, pitch); }
    @Override public boolean placeInExistingPortal(Entity entity, float rotationYaw) { placeInPortal(entity, rotationYaw); return true; }
    @Override public boolean makePortal(Entity entity) { return false; }
    @Override public void removeStalePortalLocations(long time) {}
}
