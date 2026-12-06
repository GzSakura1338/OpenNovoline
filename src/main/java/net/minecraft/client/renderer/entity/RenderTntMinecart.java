package net.minecraft.client.renderer.entity;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderTntMinecart extends RenderMinecart<EntityMinecartTNT> {
   public void renderMinecartBlock(EntityMinecartTNT entityMinecartTNT, float f, IBlockState iBlockState) {
      int fuseTicks = entityMinecartTNT.getFuseTicks();
      if (fuseTicks > -1 && fuseTicks - f + 1.0F < 10.0F) {
         float f2 = 1.0F - (fuseTicks - f + 1.0F) / 10.0F;
         f2 = MathHelper.clamp_float(f2, 0.0F, 1.0F);
         f2 *= f2;
         f2 *= f2;
         float f3 = 1.0F + f2 * 0.3F;
         GL11.glScalef(f3, f3, f3);
      }

      super.renderMinecartBlock(entityMinecartTNT, f, iBlockState);
      if (fuseTicks > -1 && fuseTicks / 5 % 2 == 0) {
         BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 772);
         GlStateManager.color(1.0F, 1.0F, 1.0F, (1.0F - (fuseTicks - f + 1.0F) / 100.0F) * 0.8F);
         GL11.glPushMatrix();
         blockRendererDispatcher.renderBlockBrightness(Blocks.tnt.getDefaultState(), 1.0F);
         GL11.glPopMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
      }
   }

   public RenderTntMinecart(RenderManager renderManager) {
      super(renderManager);
   }
}
