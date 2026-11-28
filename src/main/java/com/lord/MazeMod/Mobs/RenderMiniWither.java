package com.lord.MazeMod.Mobs;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderMiniWither extends RenderLiving<EntityMiniWither> {
    private static final ResourceLocation INVULNERABLE = new ResourceLocation("textures/entity/wither/wither_invulnerable.png");
    private static final ResourceLocation NORMAL = new ResourceLocation("textures/entity/wither/wither.png");
    public RenderMiniWither(RenderManager manager) {
        super(manager,new ModelMiniWither(),1.0F);
        addLayer(new LayerRenderer<EntityMiniWither>() {
            public void doRenderLayer(EntityMiniWither e,float limb,float amount,float pt,float age,float yaw,float pitch,float scale) {
                if (!e.isArmored()) return;
                GlStateManager.depthMask(!e.isInvisible());
                bindTexture(INVULNERABLE);
                GlStateManager.matrixMode(GL11.GL_TEXTURE);
                GlStateManager.loadIdentity();
                float tick=e.ticksExisted+pt;
                GlStateManager.translate(MathHelper.cos(tick*0.02F)*3.0F,tick*0.01F,0);
                GlStateManager.matrixMode(GL11.GL_MODELVIEW);
                GlStateManager.enableBlend(); GlStateManager.color(0.5F,0.5F,0.5F,1);
                GlStateManager.disableLighting(); GlStateManager.blendFunc(GL11.GL_ONE,GL11.GL_ONE);
                GlStateManager.pushMatrix(); GlStateManager.translate(0,-0.01F,0); GlStateManager.scale(1.1F,1.1F,1.1F);
                mainModel.render(e,limb,amount,age,yaw,pitch,scale);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(GL11.GL_TEXTURE); GlStateManager.loadIdentity(); GlStateManager.matrixMode(GL11.GL_MODELVIEW);
                GlStateManager.enableLighting(); GlStateManager.disableBlend(); GlStateManager.depthMask(true); GlStateManager.color(1,1,1,1);
            }
            public boolean shouldCombineTextures(){return false;}
        });
    }
    @Override protected ResourceLocation getEntityTexture(EntityMiniWither e){int i=e.func_82212_n();return i<=0 || i<=80 && i/5%2==1 ? NORMAL : INVULNERABLE;}
    @Override protected void preRenderCallback(EntityMiniWither e,float partial){int i=e.func_82212_n();float s=(i>0?2.0F-(i-partial)/220.0F*0.5F:2.0F)*EntityMiniWither.scaler;GlStateManager.scale(s,s,s);}
}
