package com.lord.MazeMod.Mobs;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRanged;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.datasync.*;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;

public class EntityMiniWither extends EntityMob implements IRangedAttackMob {
   public static float scaler = 0.333F;
   private float[] field_82220_d = new float[2];
   private float[] field_82221_e = new float[2];
   private float[] field_82217_f = new float[2];
   private float[] field_82218_g = new float[2];
   private int[] field_82223_h = new int[2];
   private int[] field_82224_i = new int[2];
   private int field_82222_j;
   private static final Predicate<EntityLivingBase> attackEntitySelector = new Predicate<EntityLivingBase>() {


      public boolean apply(EntityLivingBase p_82704_1_) {
         return p_82704_1_ instanceof EntityLivingBase && ((EntityLivingBase)p_82704_1_).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
      }
   };


   public EntityMiniWither(World p_i1701_1_) {
      super(p_i1701_1_);
      this.setHealth(this.getMaxHealth());
      this.setSize(0.9F * scaler, 4.0F * scaler);
      this.isImmuneToFire = true;
      ((net.minecraft.pathfinding.PathNavigateGround)getNavigator()).setCanSwim(true);
      this.experienceValue = 50;
   }

   private static final DataParameter<Integer> TARGET_0=EntityDataManager.createKey(EntityMiniWither.class,DataSerializers.VARINT);
   private static final DataParameter<Integer> TARGET_1=EntityDataManager.createKey(EntityMiniWither.class,DataSerializers.VARINT);
   private static final DataParameter<Integer> TARGET_2=EntityDataManager.createKey(EntityMiniWither.class,DataSerializers.VARINT);
   private static final DataParameter<Integer> INVUL=EntityDataManager.createKey(EntityMiniWither.class,DataSerializers.VARINT);
   private static final DataParameter<Integer>[] TARGETS=new DataParameter[]{TARGET_0,TARGET_1,TARGET_2};
   private final BossInfoServer bossInfo=new BossInfoServer(getDisplayName(),BossInfo.Color.PURPLE,BossInfo.Overlay.PROGRESS);
   @Override public void addTrackingPlayer(EntityPlayerMP player){super.addTrackingPlayer(player);bossInfo.addPlayer(player);}
   @Override public void removeTrackingPlayer(EntityPlayerMP player){super.removeTrackingPlayer(player);bossInfo.removePlayer(player);}
   @Override public void setCustomNameTag(String name){super.setCustomNameTag(name);if(bossInfo!=null)bossInfo.setName(getDisplayName());}
   @Override protected void initEntityAI(){
      tasks.addTask(0,new EntityAISwimming(this));
      tasks.addTask(2,new EntityAIAttackRanged(this,1.0,40,20.0F));
      tasks.addTask(5,new EntityAIWander(this,1.0));
      tasks.addTask(6,new EntityAIWatchClosest(this,EntityPlayer.class,8.0F));
      tasks.addTask(7,new EntityAILookIdle(this));
      targetTasks.addTask(1,new EntityAIHurtByTarget(this,false));
      targetTasks.addTask(2,new EntityAINearestAttackableTarget<EntityLiving>(this,EntityLiving.class,0,false,false,attackEntitySelector));
   }
   @Override protected void entityInit(){super.entityInit(); for(DataParameter<Integer> p:TARGETS)dataManager.register(p,0);dataManager.register(INVUL,0);}
   @Override public void onUpdate(){super.onUpdate();if(!world.isRemote)bossInfo.setPercent(getHealth()/getMaxHealth());}
   @Override public void setSwingingArms(boolean swingingArms){}
   public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      super.writeEntityToNBT(p_70014_1_);
      p_70014_1_.setInteger("Invul", this.func_82212_n());
   }

   public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      super.readEntityFromNBT(p_70037_1_);
      this.func_82215_s(p_70037_1_.getInteger("Invul"));
      bossInfo.setName(getDisplayName());
   }

   @SideOnly(Side.CLIENT)
   public float getRenderSizeModifier() {
      return this.height / 8.0F;
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.ENTITY_WITHER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ENTITY_WITHER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.ENTITY_WITHER_DEATH;
   }

   public void onLivingUpdate() {
      this.motionY *= 0.2;
      if (!this.world.isRemote && this.getWatchedTargetId(0) > 0) {
         Entity entity = this.world.getEntityByID(this.getWatchedTargetId(0));
         if (entity != null) {
            if (this.posY < entity.posY || !this.isArmored() && this.posY < entity.posY + 5.0) {
               if (this.motionY < 0.0) {
                  this.motionY = 0.0;
               }

               this.motionY = this.motionY + (0.5 - this.motionY) * 0.6F;
            }

            double d0 = entity.posX - this.posX;
            double d1 = entity.posZ - this.posZ;
            double d3 = d0 * d0 + d1 * d1;
            if (d3 > 9.0) {
               double d5 = MathHelper.sqrt(d3);
               this.motionX = this.motionX + (d0 / d5 * 0.5 - this.motionX) * 0.6F;
               this.motionZ = this.motionZ + (d1 / d5 * 0.5 - this.motionZ) * 0.6F;
            }
         }
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > 0.05F) {
         this.rotationYaw = (float)Math.atan2(this.motionZ, this.motionX) * (180.0F / (float)Math.PI) - 90.0F;
      }

      super.onLivingUpdate();

      for (int i = 0; i < 2; i++) {
         this.field_82218_g[i] = this.field_82221_e[i];
         this.field_82217_f[i] = this.field_82220_d[i];
      }

      for (int var24 = 0; var24 < 2; var24++) {
         int j = this.getWatchedTargetId(var24 + 1);
         Entity entity1 = null;
         if (j > 0) {
            entity1 = this.world.getEntityByID(j);
         }

         if (entity1 != null) {
            double d1 = this.func_82214_u(var24 + 1);
            double d3 = this.func_82208_v(var24 + 1);
            double d5 = this.func_82213_w(var24 + 1);
            double d6 = entity1.posX - d1;
            double d7 = entity1.posY + entity1.getEyeHeight() - d3;
            double d8 = entity1.posZ - d5;
            double d9 = MathHelper.sqrt(d6 * d6 + d8 * d8);
            float f = (float)(Math.atan2(d8, d6) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float)(-(Math.atan2(d7, d9) * 180.0 / Math.PI));
            this.field_82220_d[var24] = this.func_82204_b(this.field_82220_d[var24], f1, 40.0F);
            this.field_82221_e[var24] = this.func_82204_b(this.field_82221_e[var24], f, 10.0F);
         } else {
            this.field_82221_e[var24] = this.func_82204_b(this.field_82221_e[var24], this.renderYawOffset, 10.0F);
         }
      }

      boolean flag = this.isArmored();

      for (int j = 0; j < 3; j++) {
         double d10 = this.func_82214_u(j);
         double d2 = this.func_82208_v(j);
         double d4 = this.func_82213_w(j);
         this.world
            .spawnParticle(
               EnumParticleTypes.SMOKE_NORMAL,
               d10 + this.rand.nextGaussian() * 0.3F,
               d2 + this.rand.nextGaussian() * 0.3F,
               d4 + this.rand.nextGaussian() * 0.3F,
               0.0,
               0.0,
               0.0
            );
         if (flag && this.world.rand.nextInt(4) == 0) {
            this.world
               .spawnParticle(
                  EnumParticleTypes.SPELL_MOB,
                  d10 + this.rand.nextGaussian() * 0.3F,
                  d2 + this.rand.nextGaussian() * 0.3F,
                  d4 + this.rand.nextGaussian() * 0.3F,
                  0.7F,
                  0.7F,
                  0.5
               );
         }
      }

      if (this.func_82212_n() > 0) {
         for (int var27 = 0; var27 < 3; var27++) {
            this.world
               .spawnParticle(
                  EnumParticleTypes.SPELL_MOB,
                  this.posX + this.rand.nextGaussian() * 1.0,
                  this.posY + this.rand.nextFloat() * 3.3F,
                  this.posZ + this.rand.nextGaussian() * 1.0,
                  0.7F,
                  0.7F,
                  0.9F
               );
         }
      }
   }

   protected void updateAITasks() {
      if (this.func_82212_n() > 0) {
         int i = this.func_82212_n() - 1;
         if (i <= 0) {
            this.world
               .newExplosion(
                  this,
                  this.posX,
                  this.posY + this.getEyeHeight(),
                  this.posZ,
                  7.0F,
                  false,
                  this.world.getGameRules().getBoolean("mobGriefing")
               );
            this.world.playBroadcastSound(1023,new BlockPos(this),0);
         }

         this.func_82215_s((int)(i * scaler));
         if (this.ticksExisted % 10 == 0) {
            this.heal(10.0F);
         }
      } else {
         super.updateAITasks();

         for (int i = 1; i < 3; i++) {
            if (this.ticksExisted >= this.field_82223_h[i - 1]) {
               this.field_82223_h[i - 1] = this.ticksExisted + 10 + this.rand.nextInt(10);
               if (this.world.getDifficulty() == EnumDifficulty.NORMAL || this.world.getDifficulty() == EnumDifficulty.HARD) {
                  int k2 = i - 1;
                  int l2 = this.field_82224_i[i - 1];
                  this.field_82224_i[k2] = this.field_82224_i[i - 1] + 1;
                  if (l2 > 15) {
                     float f = 10.0F;
                     float f1 = 5.0F;
                      double d0 = MathHelper.nextDouble(this.rand, this.posX - f, this.posX + f);
                      double d1 = MathHelper.nextDouble(this.rand, this.posY - f1, this.posY + f1);
                      double d2 = MathHelper.nextDouble(this.rand, this.posZ - f, this.posZ + f);
                     this.func_82209_a(i + 1, d0, d1, d2, true);
                     this.field_82224_i[i - 1] = 0;
                  }
               }

               int i1 = this.getWatchedTargetId(i);
               if (i1 > 0) {
                  Entity entity = this.world.getEntityByID(i1);
                  if (entity != null && entity.isEntityAlive() && this.getDistanceSq(entity) <= 900.0 && this.canEntityBeSeen(entity)) {
                     this.func_82216_a(i + 1, (EntityLivingBase)entity);
                     this.field_82223_h[i - 1] = this.ticksExisted + 40 + this.rand.nextInt(20);
                     this.field_82224_i[i - 1] = 0;
                  } else {
                     this.func_82211_c(i, 0);
                  }
               } else {
                  List list = this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(20.0, 8.0, 20.0), attackEntitySelector);

                  for (int k1 = 0; k1 < 10 && !list.isEmpty(); k1++) {
                     EntityLivingBase entitylivingbase = (EntityLivingBase)list.get(this.rand.nextInt(list.size()));
                     if (entitylivingbase != this && entitylivingbase.isEntityAlive() && this.canEntityBeSeen(entitylivingbase)) {
                        if (entitylivingbase instanceof EntityPlayer) {
                           if (!((EntityPlayer)entitylivingbase).capabilities.disableDamage) {
                              this.func_82211_c(i, entitylivingbase.getEntityId());
                           }
                        } else {
                           this.func_82211_c(i, entitylivingbase.getEntityId());
                        }
                        break;
                     }

                     list.remove(entitylivingbase);
                  }
               }
            }
         }

         if (this.getAttackTarget() != null) {
            this.func_82211_c(0, this.getAttackTarget().getEntityId());
         } else {
            this.func_82211_c(0, 0);
         }

         if (this.field_82222_j > 0) {
            this.field_82222_j--;
         }
         if (this.ticksExisted % 20 == 0) {
            this.heal(1.0F);
         }
      }
   }

   public void func_82206_m() {
      this.func_82215_s(220);
      this.setHealth(this.getMaxHealth() / 3.0F);
   }

   public void setInWeb() {
   }

   public int getTotalArmorValue() {
      return 2;
   }

   private double func_82214_u(int p_82214_1_) {
      if (p_82214_1_ <= 0) {
         return this.posX;
      }

      float f = (this.renderYawOffset + 180 * (p_82214_1_ - 1)) / 180.0F * (float) Math.PI;
      float f1 = MathHelper.cos(f);
      return this.posX + f1 * 1.3;
   }

   private double func_82208_v(int p_82208_1_) {
      return p_82208_1_ <= 0 ? this.posY + 3.0 : this.posY + 2.2;
   }

   private double func_82213_w(int p_82213_1_) {
      if (p_82213_1_ <= 0) {
         return this.posZ;
      }

      float f = (this.renderYawOffset + 180 * (p_82213_1_ - 1)) / 180.0F * (float) Math.PI;
      float f1 = MathHelper.sin(f);
      return this.posZ + f1 * 1.3;
   }

   private float func_82204_b(float p_82204_1_, float p_82204_2_, float p_82204_3_) {
      float f3 = MathHelper.wrapDegrees(p_82204_2_ - p_82204_1_);
      if (f3 > p_82204_3_) {
         f3 = p_82204_3_;
      }

      if (f3 < -p_82204_3_) {
         f3 = -p_82204_3_;
      }

      return p_82204_1_ + f3;
   }

   private void func_82216_a(int p_82216_1_, EntityLivingBase p_82216_2_) {
      this.func_82209_a(
         p_82216_1_,
         p_82216_2_.posX,
         p_82216_2_.posY + p_82216_2_.getEyeHeight() * 0.5,
         p_82216_2_.posZ,
         p_82216_1_ == 0 && this.rand.nextFloat() < 0.001F
      );
   }

   private void func_82209_a(int p_82209_1_, double p_82209_2_, double p_82209_4_, double p_82209_6_, boolean p_82209_8_) {
      this.world.playEvent(null,1024,new BlockPos(this),0);
      double d3 = this.func_82214_u(p_82209_1_);
      double d4 = this.func_82208_v(p_82209_1_);
      double d5 = this.func_82213_w(p_82209_1_);
      double d6 = p_82209_2_ - d3 * scaler;
      double d7 = p_82209_4_ - d4 * scaler;
      double d8 = p_82209_6_ - d5 * scaler;
      EntityWitherSkull entitywitherskull = new EntityWitherSkull(this.world, this, d6, d7, d8);
      if (p_82209_8_) {
         entitywitherskull.setInvulnerable(true);
      }

      entitywitherskull.posY = d4;
      entitywitherskull.posX = d3;
      entitywitherskull.posZ = d5;
      this.world.spawnEntity(entitywitherskull);
   }

   public void attackEntityWithRangedAttack(EntityLivingBase p_82196_1_, float p_82196_2_) {
      this.func_82216_a(0, p_82196_1_);
   }

   public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {
      if (this.isEntityInvulnerable(p_70097_1_)) {
         return false;
      }

      if (p_70097_1_ == DamageSource.DROWN) {
         return false;
      }

      if (this.func_82212_n() > 0) {
         return false;
      }

      if (this.isArmored()) {
         Entity entity = p_70097_1_.getImmediateSource();
         if (entity instanceof EntityArrow) {
            return false;
         }
      }

      Entity entity = p_70097_1_.getTrueSource();
      if (entity != null
         && !(entity instanceof EntityPlayer)
         && entity instanceof EntityLivingBase
         && ((EntityLivingBase)entity).getCreatureAttribute() == this.getCreatureAttribute()) {
         return false;
      }

      if (this.field_82222_j <= 0) {
         this.field_82222_j = 20;
      }

      for (int i = 0; i < this.field_82224_i.length; i++) {
         this.field_82224_i[i] = this.field_82224_i[i] + 3;
      }

      return super.attackEntityFrom(p_70097_1_, p_70097_2_);
   }

   protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source) {
      if (this.rand.nextInt(4) == 0) {
         this.dropItem(Items.NETHER_STAR, 1);
      }
   }

   protected void despawnEntity() {
      super.despawnEntity();
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender() {
      return 15728880;
   }

   public void fall(float distance, float damageMultiplier) {
   }

   public void addPotionEffect(PotionEffect p_70690_1_) {
   }

   protected boolean canDespawn() {
      return true;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(50.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6F);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(25.0);
   }

   @SideOnly(Side.CLIENT)
   public float func_82207_a(int p_82207_1_) {
      return this.field_82221_e[p_82207_1_];
   }

   @SideOnly(Side.CLIENT)
   public float func_82210_r(int p_82210_1_) {
      return this.field_82220_d[p_82210_1_];
   }

   public int func_82212_n() {
      return this.dataManager.get(INVUL);
   }

   public void func_82215_s(int p_82215_1_) {
      this.dataManager.set(INVUL,p_82215_1_);
   }

   public int getWatchedTargetId(int p_82203_1_) {
      return this.dataManager.get(TARGETS[p_82203_1_]);
   }

   public void func_82211_c(int p_82211_1_, int p_82211_2_) {
      this.dataManager.set(TARGETS[p_82211_1_],p_82211_2_);
   }

   public boolean isArmored() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   @Override public boolean startRiding(Entity entity, boolean force) { return false; }
}
