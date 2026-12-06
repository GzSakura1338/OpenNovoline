package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSnowball<T extends Entity> extends Render<T> {
   public final Item item;
   private final RenderItem itemRenderer;

   @Override
   public ResourceLocation getEntityTexture(Entity entity) {
      return TextureMap.locationBlocksTexture;
   }

   public ItemStack getStackToRender(T t) {
      return new ItemStack(this.item, 1, 0);
   }

   @Override
   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      GlStateManager.enableRescaleNormal();
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      this.bindTexture(TextureMap.locationBlocksTexture);
      this.itemRenderer.renderItem(this.getStackToRender((T)t), ItemCameraTransforms.TransformType.GROUND);
      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      super.doRender((T)t, d, d2, d3, f, f2);
   }

   public RenderSnowball(RenderManager renderManager, Item item, RenderItem itemRenderer) {
      super(renderManager);
      this.item = item;
      this.itemRenderer = itemRenderer;
   }
}
