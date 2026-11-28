package com.lord.MazeMod.Mobs;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderMiniDragon extends RenderLiving<EntityMiniDragon> {
   private static final ResourceLocation enderDragonExplodingTextures = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
   private static final ResourceLocation enderDragonCrystalBeamTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
   private static final ResourceLocation enderDragonEyesTextures = new ResourceLocation("textures/entity/enderdragon/dragon_eyes.png");
   private static final ResourceLocation enderDragonTextures = new ResourceLocation("textures/entity/enderdragon/dragon.png");
   protected ModelMiniDragon modelDragon = (ModelMiniDragon)this.mainModel;

   public RenderMiniDragon(RenderManager manager) {
      super(manager,new ModelMiniDragon(0.0F), 0.5F);
      addLayer(new LayerRenderer<EntityMiniDragon>() {
        public void doRenderLayer(EntityMiniDragon e,float a,float b,float pt,float age,float yaw,float pitch,float scale){renderEyes(e,a,b,age,yaw,pitch,scale);renderDeathRays(e,pt);}
        public boolean shouldCombineTextures(){return false;}
      });
   }

   protected void applyRotations(EntityMiniDragon p_77043_1_, float p_77043_2_, float p_77043_3_, float p_77043_4_) {
      float f3 = (float)p_77043_1_.getMovementOffsets(7, p_77043_4_)[0];
      float f4 = (float)(p_77043_1_.getMovementOffsets(5, p_77043_4_)[1] - p_77043_1_.getMovementOffsets(10, p_77043_4_)[1]);
      GL11.glRotatef(-f3, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f4 * 10.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, 1.0F);
      GL11.glScalef(EntityMiniDragon.scaler, EntityMiniDragon.scaler, EntityMiniDragon.scaler);
      if (p_77043_1_.deathTime > 0) {
         float f5 = (p_77043_1_.deathTime + p_77043_4_ - 1.0F) / 20.0F * 1.6F;
         f5 = MathHelper.sqrt(f5);
         if (f5 > 1.0F) {
            f5 = 1.0F;
         }

         GL11.glRotatef(f5 * this.getDeathMaxRotation(p_77043_1_), 0.0F, 0.0F, 1.0F);
      }
   }

   protected void renderModel(
      EntityMiniDragon p_77036_1_, float p_77036_2_, float p_77036_3_, float p_77036_4_, float p_77036_5_, float p_77036_6_, float p_77036_7_
   ) {
      if (p_77036_1_.deathTicks > 0) {
         float f6 = p_77036_1_.deathTicks / 200.0F;
         GL11.glDepthFunc(515);
         GL11.glEnable(3008);
         GL11.glAlphaFunc(516, f6);
         this.bindTexture(enderDragonExplodingTextures);
         this.mainModel.render(p_77036_1_, p_77036_2_, p_77036_3_, p_77036_4_, p_77036_5_, p_77036_6_, p_77036_7_);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDepthFunc(514);
      }

      this.bindEntityTexture(p_77036_1_);
      this.mainModel.render(p_77036_1_, p_77036_2_, p_77036_3_, p_77036_4_, p_77036_5_, p_77036_6_, p_77036_7_);
      if (p_77036_1_.hurtTime > 0) {
         GL11.glDepthFunc(514);
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 0.0F, 0.0F, 0.5F);
         this.mainModel.render(p_77036_1_, p_77036_2_, p_77036_3_, p_77036_4_, p_77036_5_, p_77036_6_, p_77036_7_);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glDepthFunc(515);
      }
   }

   public void doRender(EntityMiniDragon p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      
      super.doRender(p_76986_1_, p_76986_2_, p_76986_4_, p_76986_6_, p_76986_8_, p_76986_9_);
      if (p_76986_1_.healingEnderCrystal != null) {
         float f2 = p_76986_1_.healingEnderCrystal.innerRotation + p_76986_9_;
         float f3 = MathHelper.sin(f2 * 0.2F) / 2.0F + 0.5F;
         f3 = (f3 * f3 + f3) * 0.2F;
         float f4 = (float)(
            p_76986_1_.healingEnderCrystal.posX
               - p_76986_1_.posX
               - (p_76986_1_.prevPosX - p_76986_1_.posX) * (1.0F - p_76986_9_)
         );
         float f5 = (float)(
            f3
               + p_76986_1_.healingEnderCrystal.posY
               - 1.0
               - p_76986_1_.posY
               - (p_76986_1_.prevPosY - p_76986_1_.posY) * (1.0F - p_76986_9_)
         );
         float f6 = (float)(
            p_76986_1_.healingEnderCrystal.posZ
               - p_76986_1_.posZ
               - (p_76986_1_.prevPosZ - p_76986_1_.posZ) * (1.0F - p_76986_9_)
         );
         float f7 = MathHelper.sqrt(f4 * f4 + f6 * f6);
         float f8 = MathHelper.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
         GL11.glPushMatrix();
         GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_ + 2.0F, (float)p_76986_6_);
         GL11.glRotatef((float)(-Math.atan2(f6, f4)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)(-Math.atan2(f7, f5)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
         Tessellator tessellator = Tessellator.getInstance();
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2884);
         this.bindTexture(enderDragonCrystalBeamTextures);
         GL11.glShadeModel(7425);
         float f9 = 0.0F - (p_76986_1_.ticksExisted + p_76986_9_) * 0.01F;
         float f10 = MathHelper.sqrt(f4 * f4 + f5 * f5 + f6 * f6) / 32.0F - (p_76986_1_.ticksExisted + p_76986_9_) * 0.01F;
         BufferBuilder buffer=tessellator.getBuffer();
         buffer.begin(5,DefaultVertexFormats.POSITION_TEX_COLOR);
         byte b0 = 8;

         for (int i = 0; i <= b0; i++) {
            float f11 = MathHelper.sin(i % b0 * (float) Math.PI * 2.0F / b0) * 0.75F;
            float f12 = MathHelper.cos(i % b0 * (float) Math.PI * 2.0F / b0) * 0.75F;
            float f13 = i % b0 * 1.0F / b0;
            buffer.pos(f11 * 0.2F,f12 * 0.2F,0.0).tex(f13,f10).color(0,0,0,255).endVertex();
            buffer.pos(f11,f12,f8).tex(f13,f9).color(255,255,255,255).endVertex();
         }

         tessellator.draw();
         GL11.glEnable(2884);
         GL11.glShadeModel(7424);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation getEntityTexture(EntityMiniDragon p_110775_1_) {
      return enderDragonTextures;
   }

   protected void renderDeathRays(EntityMiniDragon p_77029_1_, float p_77029_2_) {

      Tessellator tessellator = Tessellator.getInstance();
      if (p_77029_1_.deathTicks > 0) {
         RenderHelper.disableStandardItemLighting();
         float f1 = (p_77029_1_.deathTicks + p_77029_2_) / 200.0F;
         float f2 = 0.0F;
         if (f1 > 0.8F) {
            f2 = (f1 - 0.8F) / 0.2F;
         }

         Random random = new Random(432L);
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDisable(3008);
         GL11.glEnable(2884);
         GL11.glDepthMask(false);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -1.0F, -2.0F);

         for (int i = 0; i < (f1 + f1 * f1) / 2.0F * 60.0F; i++) {
            GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(random.nextFloat() * 360.0F + f1 * 90.0F, 0.0F, 0.0F, 1.0F);
            BufferBuilder buffer=tessellator.getBuffer();
            buffer.begin(6,DefaultVertexFormats.POSITION_COLOR);
            float f3 = random.nextFloat() * 20.0F + 5.0F + f2 * 10.0F;
            float f4 = random.nextFloat() * 2.0F + 1.0F + f2 * 2.0F;
            buffer.pos(0,0,0).color(255,255,255,(int)(255.0F*(1.0F-f2))).endVertex();
            
            buffer.pos(-0.866 * f4, f3, -0.5F * f4).color(255,0,255,0).endVertex();
            buffer.pos(0.866 * f4, f3, -0.5F * f4).color(255,0,255,0).endVertex();
            buffer.pos(0.0, f3, 1.0F * f4).color(255,0,255,0).endVertex();
            buffer.pos(-0.866 * f4, f3, -0.5F * f4).color(255,0,255,0).endVertex();
            tessellator.draw();
         }

         GL11.glPopMatrix();
         GL11.glDepthMask(true);
         GL11.glDisable(2884);
         GL11.glDisable(3042);
         GL11.glShadeModel(7424);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
         RenderHelper.enableStandardItemLighting();
      }
   }

   private void renderEyes(EntityMiniDragon entity,float limb,float amount,float age,float yaw,float pitch,float scale){
      bindTexture(enderDragonEyesTextures);
      GL11.glEnable(3042); GL11.glDisable(3008); GL11.glBlendFunc(1,1); GL11.glDisable(2896); GL11.glDepthFunc(514);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,61680,0);
      GL11.glColor4f(1,1,1,1);
      mainModel.render(entity,limb,amount,age,yaw,pitch,scale);
      int light=entity.getBrightnessForRender();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,light%65536,light/65536);
      GL11.glEnable(2896); GL11.glDisable(3042); GL11.glEnable(3008); GL11.glDepthFunc(515);
   }
}
