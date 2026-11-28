package com.lord.MazeMod.Mobs;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.nbt.NBTTagCompound;

public class EntityMiniDragon extends EntityMob implements IEntityMultiPart, IMob {

   private float flightYawVelocity;
   private int clientSteps;
   private double clientX, clientY, clientZ, clientYaw, clientPitch;
   private final BossInfoServer bossInfo = new BossInfoServer(getDisplayName(), BossInfo.Color.PINK, BossInfo.Overlay.PROGRESS);
   @Override public void addTrackingPlayer(EntityPlayerMP player) { super.addTrackingPlayer(player); bossInfo.addPlayer(player); }
   @Override public void removeTrackingPlayer(EntityPlayerMP player) { super.removeTrackingPlayer(player); bossInfo.removePlayer(player); }
   @Override public void setCustomNameTag(String name) { super.setCustomNameTag(name); if (bossInfo != null) bossInfo.setName(getDisplayName()); }
   @Override public void readEntityFromNBT(NBTTagCompound tag) { super.readEntityFromNBT(tag); bossInfo.setName(getDisplayName()); }
   @Override public void onUpdate() { super.onUpdate(); if (!world.isRemote) bossInfo.setPercent(getHealth()/getMaxHealth()); }
   @Override public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int increments, boolean teleport) {
      clientX=x; clientY=y; clientZ=z; clientYaw=yaw; clientPitch=pitch; clientSteps=increments;
   }
   public static float scaler = 0.1F;
   public double targetX;
   public double targetY;
   public double targetZ;
   public double[][] ringBuffer = new double[64][3];
   public int ringBufferIndex = -1;
   public MultiPartEntityPart[] dragonPartArray;
   public MultiPartEntityPart dragonPartHead;
   public MultiPartEntityPart dragonPartBody;
   public MultiPartEntityPart dragonPartTail1;
   public MultiPartEntityPart dragonPartTail2;
   public MultiPartEntityPart dragonPartTail3;
   public MultiPartEntityPart dragonPartWing1;
   public MultiPartEntityPart dragonPartWing2;
   public float prevAnimTime;
   public float animTime;
   public boolean forceNewTarget;
   public boolean slowed;
   private Entity target;
   public int deathTicks;
   public EntityEnderCrystal healingEnderCrystal;


   public EntityMiniDragon(World p_i1700_1_) {
      super(p_i1700_1_);
      this.dragonPartArray = new MultiPartEntityPart[]{
         this.dragonPartHead = new MultiPartEntityPart(this, "head", 6.0F * scaler, 6.0F * scaler),
         this.dragonPartBody = new MultiPartEntityPart(this, "body", 8.0F * scaler, 8.0F * scaler),
         this.dragonPartTail1 = new MultiPartEntityPart(this, "tail", 4.0F * scaler, 4.0F * scaler),
         this.dragonPartTail2 = new MultiPartEntityPart(this, "tail", 4.0F * scaler, 4.0F * scaler),
         this.dragonPartTail3 = new MultiPartEntityPart(this, "tail", 4.0F * scaler, 4.0F * scaler),
         this.dragonPartWing1 = new MultiPartEntityPart(this, "wing", 4.0F * scaler, 4.0F * scaler),
         this.dragonPartWing2 = new MultiPartEntityPart(this, "wing", 4.0F * scaler, 4.0F * scaler)
      };
      this.setHealth(this.getMaxHealth());
      this.setSize(16.0F * scaler, 8.0F * scaler);
      this.noClip = true;
      this.setNoGravity(true);
      this.isImmuneToFire = true;
      this.targetY = 100.0;
      this.ignoreFrustumCheck = true;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(50.0);
   }

   protected void entityInit() {
      super.entityInit();
   }

   public double[] getMovementOffsets(int p_70974_1_, float p_70974_2_) {
      if (this.getHealth() <= 0.0F) {
         p_70974_2_ = 0.0F;
      }

      p_70974_2_ = 1.0F - p_70974_2_;
      int j = this.ringBufferIndex - p_70974_1_ * 1 & 63;
      int k = this.ringBufferIndex - p_70974_1_ * 1 - 1 & 63;
      double[] adouble = new double[3];
      double d0 = this.ringBuffer[j][0];
      double d1 = MathHelper.wrapDegrees(this.ringBuffer[k][0] - d0);
      adouble[0] = d0 + d1 * p_70974_2_;
      d0 = this.ringBuffer[j][1];
      d1 = this.ringBuffer[k][1] - d0;
      adouble[1] = d0 + d1 * p_70974_2_;
      adouble[2] = this.ringBuffer[j][2] + (this.ringBuffer[k][2] - this.ringBuffer[j][2]) * p_70974_2_;
      return adouble;
   }

   public void onLivingUpdate() {
      if (this.world.isRemote) {
         float f = MathHelper.cos(this.animTime * (float) Math.PI * 2.0F);
         float f1 = MathHelper.cos(this.prevAnimTime * (float) Math.PI * 2.0F);
         if (f1 <= -0.3F && f >= -0.3F) {
            this.world
               .playSound(
                  this.posX,
                  this.posY,
                  this.posZ,
                  SoundEvents.ENTITY_ENDERDRAGON_FLAP,
                  net.minecraft.util.SoundCategory.HOSTILE,
                  5.0F,
                  0.8F + this.rand.nextFloat() * 0.3F,
                  false
               );
         }
      }

      this.prevAnimTime = this.animTime;
      if (this.getHealth() <= 0.0F) {
         float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
         float f1 = (this.rand.nextFloat() - 0.5F) * 4.0F;
         float f2 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         this.world
            .spawnParticle(
               EnumParticleTypes.EXPLOSION_NORMAL,
               this.posX + (double)f * scaler,
               this.posY + 2.0 * scaler + (double)f1 * scaler,
               this.posZ + (double)f2 * scaler,
               0.0,
               0.0,
               0.0
            );
      } else {
         this.updateDragonEnderCrystal();
         float f = 0.2F / (MathHelper.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * 10.0F + 1.0F);
         f *= (float)Math.pow(2.0, this.motionY);
         if (this.slowed) {
            this.animTime += f * 0.5F;
         } else {
            this.animTime += f;
         }

         this.rotationYaw = MathHelper.wrapDegrees(this.rotationYaw);
         if (this.ringBufferIndex < 0) {
            for (int i = 0; i < this.ringBuffer.length; i++) {
               this.ringBuffer[i][0] = this.rotationYaw;
               this.ringBuffer[i][1] = this.posY;
            }
         }

         if (++this.ringBufferIndex == this.ringBuffer.length) {
            this.ringBufferIndex = 0;
         }

         this.ringBuffer[this.ringBufferIndex][0] = this.rotationYaw;
         this.ringBuffer[this.ringBufferIndex][1] = this.posY;
         if (this.world.isRemote) {
            if (this.clientSteps > 0) {
               double d10 = this.posX + (this.clientX - this.posX) / this.clientSteps;
               double d0 = this.posY + (this.clientY - this.posY) / this.clientSteps;
               double d1 = this.posZ + (this.clientZ - this.posZ) / this.clientSteps;
               double d2 = MathHelper.wrapDegrees(this.clientYaw - this.rotationYaw);
               this.rotationYaw = (float)(this.rotationYaw + d2 / this.clientSteps);
               this.rotationPitch = (float)(this.rotationPitch + (this.clientPitch - this.rotationPitch) / this.clientSteps);
               this.clientSteps--;
               this.setPosition(d10, d0, d1);
               this.setRotation(this.rotationYaw, this.rotationPitch);
            }
         } else {
            double d10 = this.targetX - this.posX;
            double d0 = this.targetY - this.posY;
            double d1 = this.targetZ - this.posZ;
            double d2 = d10 * d10 + d0 * d0 + d1 * d1;
            if (this.target != null) {
               this.targetX = this.target.posX;
               this.targetZ = this.target.posZ;
               double d3 = this.targetX - this.posX;
               double d5 = this.targetZ - this.posZ;
               double d7 = Math.sqrt(d3 * d3 + d5 * d5);
               double d8 = 0.4F + d7 / 80.0 - 1.0;
               if (d8 > 10.0) {
                  d8 = 10.0;
               }

               this.targetY = this.target.getEntityBoundingBox().minY + d8 + 1.0;
            } else {
               this.targetX = this.targetX + this.rand.nextGaussian() * 2.0;
               this.targetZ = this.targetZ + this.rand.nextGaussian() * 2.0;
            }

            if (this.forceNewTarget || d2 < 100.0 || d2 > 22500.0 || this.collidedHorizontally || this.collidedVertically) {
               this.setNewTarget();
            }

            d0 /= MathHelper.sqrt(d10 * d10 + d1 * d1);
            float f12 = 0.6F;
            if (d0 < -f12) {
               d0 = -f12;
            }

            if (d0 > f12) {
               d0 = f12;
            }

            this.motionY += d0 * 0.1F;
            this.rotationYaw = MathHelper.wrapDegrees(this.rotationYaw);
            double d4 = 180.0 - Math.atan2(d10, d1) * 180.0 / Math.PI;
            double d6 = MathHelper.wrapDegrees(d4 - this.rotationYaw);
            if (d6 > 50.0) {
               d6 = 50.0;
            }

            if (d6 < -50.0) {
               d6 = -50.0;
            }

            Vec3d vec3 = new Vec3d(this.targetX - this.posX, this.targetY - this.posY, this.targetZ - this.posZ)
               .normalize();
            Vec3d vec32 = new Vec3d(
                  MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F),
                  this.motionY,
                  -MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F)
               )
               .normalize();
            float f5 = (float)(vec32.dotProduct(vec3) + 0.5) / 1.5F;
            if (f5 < 0.0F) {
               f5 = 0.0F;
            }

            this.flightYawVelocity *= 0.8F;
            float f6 = MathHelper.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0F + 1.0F;
            double d9 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0 + 1.0;
            if (d9 > 40.0) {
               d9 = 40.0;
            }

            this.flightYawVelocity = (float)(this.flightYawVelocity + d6 * (0.7F / d9 / f6));
            this.rotationYaw = this.rotationYaw + this.flightYawVelocity * 0.1F;
            float f7 = (float)(2.0 / (d9 + 1.0));
            float f8 = 0.06F;
            this.moveRelative(0.0F, 0.0F, -1.0F, f8 * (f5 * f7 + (1.0F - f7)));
            if (this.slowed) {
               this.move(MoverType.SELF, this.motionX * 0.8F, this.motionY * 0.8F, this.motionZ * 0.8F);
            } else {
               this.move(MoverType.SELF, this.motionX * 0.5, this.motionY * 0.5, this.motionZ * 0.5);
            }

            Vec3d vec31 = new Vec3d(this.motionX, this.motionY, this.motionZ).normalize();
            float f9 = (float)(vec31.dotProduct(vec32) + 1.0) / 2.0F;
            f9 = 0.8F + 0.15F * f9;
            this.motionX *= f9;
            this.motionZ *= f9;
            this.motionY *= 0.91F;
         }

         this.renderYawOffset = this.rotationYaw;
         this.dragonPartHead.width = this.dragonPartHead.height = 3.0F * scaler;
         this.dragonPartTail1.width = this.dragonPartTail1.height = 2.0F * scaler;
         this.dragonPartTail2.width = this.dragonPartTail2.height = 2.0F * scaler;
         this.dragonPartTail3.width = this.dragonPartTail3.height = 2.0F * scaler;
         this.dragonPartBody.height = 3.0F * scaler;
         this.dragonPartBody.width = 5.0F * scaler;
         this.dragonPartWing1.height = 2.0F * scaler;
         this.dragonPartWing1.width = 4.0F * scaler;
         this.dragonPartWing2.height = 3.0F * scaler;
         this.dragonPartWing2.width = 4.0F * scaler;
         float f1 = (float)(this.getMovementOffsets(5, 1.0F)[1] - this.getMovementOffsets(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
         float f2 = MathHelper.cos(f1);
         float f10 = -MathHelper.sin(f1);
         float f3 = this.rotationYaw * (float) Math.PI / 180.0F;
         float f11 = MathHelper.sin(f3);
         float f4 = MathHelper.cos(f3);
         this.dragonPartBody.onUpdate();
         this.dragonPartBody
            .setLocationAndAngles(this.posX + (double)(f11 * 0.5F) * scaler, this.posY, this.posZ - (double)(f4 * 0.5F) * scaler, 0.0F, 0.0F);
         this.dragonPartWing1.onUpdate();
         this.dragonPartWing1
            .setLocationAndAngles(
               this.posX + (double)(f4 * 4.5F) * scaler,
               this.posY + 2.0 * scaler,
               this.posZ + (double)(f11 * 4.5F) * scaler,
               0.0F,
               0.0F
            );
         this.dragonPartWing2.onUpdate();
         this.dragonPartWing2
            .setLocationAndAngles(
               this.posX - (double)(f4 * 4.5F) * scaler,
               this.posY + 2.0 * scaler,
               this.posZ - (double)(f11 * 4.5F) * scaler,
               0.0F,
               0.0F
            );
         if (!this.world.isRemote && this.hurtTime == 0) {
            this.collideWithEntities(
               this.world
                  .getEntitiesWithinAABBExcludingEntity(
                     this, this.dragonPartWing1.getEntityBoundingBox().grow(4.0 * scaler, 2.0 * scaler, 4.0 * scaler).offset(0.0, -2.0 * scaler, 0.0)
                  )
            );
            this.collideWithEntities(
               this.world
                  .getEntitiesWithinAABBExcludingEntity(
                     this, this.dragonPartWing2.getEntityBoundingBox().grow(4.0 * scaler, 2.0 * scaler, 4.0 * scaler).offset(0.0, -2.0 * scaler, 0.0)
                  )
            );
            this.attackEntitiesInList(
               this.world.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartHead.getEntityBoundingBox().grow(1.0 * scaler, 1.0 * scaler, 1.0 * scaler))
            );
         }

         double[] adouble1 = this.getMovementOffsets(5, 1.0F);
         double[] adouble = this.getMovementOffsets(0, 1.0F);
         float f12 = MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F - this.flightYawVelocity * 0.01F);
         float f13 = MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F - this.flightYawVelocity * 0.01F);
         this.dragonPartHead.onUpdate();
         this.dragonPartHead
            .setLocationAndAngles(
               this.posX + (double)(f12 * 5.5F * f2) * scaler,
               this.posY + (adouble[1] - adouble1[1]) * scaler * 1.0 + (double)(f10 * 5.5F) * scaler,
               this.posZ - (double)(f13 * 5.5F * f2) * scaler,
               0.0F,
               0.0F
            );

         for (int j = 0; j < 3; j++) {
            MultiPartEntityPart entitydragonpart = null;
            if (j == 0) {
               entitydragonpart = this.dragonPartTail1;
            }

            if (j == 1) {
               entitydragonpart = this.dragonPartTail2;
            }

            if (j == 2) {
               entitydragonpart = this.dragonPartTail3;
            }

            double[] adouble2 = this.getMovementOffsets(12 + j * 2, 1.0F);
            float f14 = this.rotationYaw * (float) Math.PI / 180.0F + this.simplifyAngle(adouble2[0] - adouble1[0]) * (float) Math.PI / 180.0F * 1.0F;
            float f15 = MathHelper.sin(f14);
            float f16 = MathHelper.cos(f14);
            float f17 = 1.5F;
            float f18 = (j + 1) * 2.0F;
            entitydragonpart.onUpdate();
            entitydragonpart.setLocationAndAngles(
               this.posX - (double)((f11 * f17 + f15 * f18) * f2) * scaler,
               this.posY + (adouble2[1] - adouble1[1]) * scaler * 1.0 - (double)((f18 + f17) * f10) * scaler + 1.5 * scaler,
               this.posZ + (double)((f4 * f17 + f16 * f18) * f2) * scaler,
               0.0F,
               0.0F
            );
         }

         if (!this.world.isRemote) {
         }
      }
   }

   private void updateDragonEnderCrystal() {
      if (this.healingEnderCrystal != null) {
         if (this.healingEnderCrystal.isDead) {
            if (!this.world.isRemote) {
               this.attackEntityFromPart(this.dragonPartHead, DamageSource.causeExplosionDamage((Explosion)null), 10.0F);
            }

            this.healingEnderCrystal = null;
         } else if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getHealth() + 1.0F);
         }
      }

      if (this.rand.nextInt(10) == 0) {
         float f = 32.0F;
         List<EntityEnderCrystal> list = this.world.getEntitiesWithinAABB(EntityEnderCrystal.class, this.getEntityBoundingBox().grow(f, f, f));
         EntityEnderCrystal entityendercrystal = null;
         double d0 = Double.MAX_VALUE;

         for (EntityEnderCrystal entityendercrystal1 : list) {
            double d1 = entityendercrystal1.getDistanceSq(this);
            if (d1 < d0) {
               d0 = d1;
               entityendercrystal = entityendercrystal1;
            }
         }

         this.healingEnderCrystal = entityendercrystal;
      }
   }

   private void collideWithEntities(List<Entity> p_70970_1_) {
      double d0 = (this.dragonPartBody.getEntityBoundingBox().minX + this.dragonPartBody.getEntityBoundingBox().maxX) / 2.0;
      double d1 = (this.dragonPartBody.getEntityBoundingBox().minZ + this.dragonPartBody.getEntityBoundingBox().maxZ) / 2.0;

      for (Entity entity : p_70970_1_) {
         if (entity instanceof EntityLivingBase) {
            double d2 = entity.posX - d0;
            double d3 = entity.posZ - d1;
            double d4 = d2 * d2 + d3 * d3;
            if (d4 > 1.0E-8) entity.addVelocity(d2 / d4 * 4.0, 0.2F, d3 / d4 * 4.0);
         }
      }
   }

   private void attackEntitiesInList(List<Entity> p_70971_1_) {
      for (int i = 0; i < p_70971_1_.size(); i++) {
         Entity entity = (Entity)p_70971_1_.get(i);
         if (entity instanceof EntityLivingBase) {
            entity.attackEntityFrom(DamageSource.causeMobDamage(this), 8.0F);
         }
      }
   }

   private void setNewTarget() {
      this.forceNewTarget = false;
      if (this.rand.nextInt(2) == 0 && !this.world.playerEntities.isEmpty()) {
         this.target = (Entity)this.world.playerEntities.get(this.rand.nextInt(this.world.playerEntities.size()));
      } else {
         boolean flag = false;

         do {
            this.targetX = 0.0;
            this.targetY = 70.0F + this.rand.nextFloat() * 50.0F;
            this.targetZ = 0.0;
            this.targetX = this.targetX + (this.rand.nextFloat() * 120.0F - 60.0F);
            this.targetZ = this.targetZ + (this.rand.nextFloat() * 120.0F - 60.0F);
            double d0 = this.posX - this.targetX;
            double d1 = this.posY - this.targetY;
            double d2 = this.posZ - this.targetZ;
            flag = d0 * d0 + d1 * d1 + d2 * d2 > 100.0;
         } while (!flag);

         this.target = null;
      }
   }

   private float simplifyAngle(double p_70973_1_) {
      return (float)MathHelper.wrapDegrees(p_70973_1_);
   }

   public boolean attackEntityFromPart(MultiPartEntityPart p_70965_1_, DamageSource p_70965_2_, float p_70965_3_) {
      if (p_70965_1_ != this.dragonPartHead) {
         p_70965_3_ = p_70965_3_ / 4.0F + 1.0F;
      }

      float f1 = this.rotationYaw * (float) Math.PI / 180.0F;
      float f2 = MathHelper.sin(f1);
      float f3 = MathHelper.cos(f1);
      this.targetX = this.posX + f2 * 5.0F + (this.rand.nextFloat() - 0.5F) * 2.0F;
      this.targetY = this.posY + this.rand.nextFloat() * 3.0F + 1.0;
      this.targetZ = this.posZ - f3 * 5.0F + (this.rand.nextFloat() - 0.5F) * 2.0F;
      this.target = null;
      if (p_70965_2_.getTrueSource() instanceof EntityPlayer || p_70965_2_.isExplosion()) {
         this.attackDragonFrom(p_70965_2_, p_70965_3_);
      }

      return true;
   }

   public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {
      return false;
   }

   protected boolean attackDragonFrom(DamageSource p_82195_1_, float p_82195_2_) {
      return super.attackEntityFrom(p_82195_1_, p_82195_2_);
   }

   protected void onDeathUpdate() {
      this.deathTicks++;
      if (this.deathTicks >= 180 && this.deathTicks <= 200) {
         float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
         float f1 = (this.rand.nextFloat() - 0.5F) * 4.0F;
         float f2 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         this.world
            .spawnParticle(
               EnumParticleTypes.EXPLOSION_NORMAL,
               this.posX + (double)f * scaler,
               this.posY + 2.0 * scaler + (double)f1 * scaler,
               this.posZ + (double)f2 * scaler,
               0.0,
               0.0,
               0.0
            );
      }

      if (!this.world.isRemote) {
         if (this.deathTicks > 150 && this.deathTicks % 5 == 0) {
            int i = 500;

            while (i > 0) {
               int j = EntityXPOrb.getXPSplit(i);
               i -= j;
               this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, j));
            }
         }

         if (this.deathTicks == 1) {
            this.world.playBroadcastSound(1028, new BlockPos(this), 0);
         }
      }

      this.move(MoverType.SELF, 0.0, 0.01, 0.0);
      this.renderYawOffset = this.rotationYaw += 20.0F;
      if (this.deathTicks == 200 && !this.world.isRemote) {
         int i = 1000;

         while (i > 0) {
            int j = EntityXPOrb.getXPSplit(i);
            i -= j;
            this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, j));
         }

         if (this.rand.nextBoolean()) {
            this.world
               .spawnEntity(
                  new EntityItem(this.world, this.posX, this.posY, this.posZ, new ItemStack(Blocks.DRAGON_EGG))
               );
         }

         this.setDead();
      }
   }

   @Override protected void dropLoot(boolean recentlyHit, int looting, DamageSource source) {}

   protected void despawnEntity() {
      super.despawnEntity();
   }

   public Entity[] getParts() {
      return this.dragonPartArray;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public World getWorld() {
      return this.world;
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.ENTITY_ENDERDRAGON_GROWL;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ENTITY_ENDERDRAGON_HURT;
   }

   protected float getSoundVolume() {
      return 0.8F;
   }
}
