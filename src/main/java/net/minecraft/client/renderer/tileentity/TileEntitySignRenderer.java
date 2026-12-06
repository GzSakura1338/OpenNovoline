package net.minecraft.client.renderer.tileentity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomColors;
import org.lwjgl.opengl.GL11;

public class TileEntitySignRenderer extends TileEntitySpecialRenderer<TileEntitySign> {
   private static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
   private final ModelSign model = new ModelSign();

   public void renderTileEntityAt(TileEntitySign tileEntitySign, double d, double d2, double d3, float f, int n) {
      Block blockType = tileEntitySign.getBlockType();
      GL11.glPushMatrix();
      float f2 = 0.6666667F;
      if (blockType == Blocks.standing_sign) {
         GL11.glTranslatef((float)d + 0.5F, (float)d2 + 0.75F * f2, (float)d3 + 0.5F);
         float f3 = tileEntitySign.getBlockMetadata() * 360 / 16.0F;
         GL11.glRotatef(-f3, 0.0F, 1.0F, 0.0F);
         this.model.signStick.showModel = true;
      } else {
         int blockMetadata = tileEntitySign.getBlockMetadata();
         float f4 = 0.0F;
         if (blockMetadata == 2) {
            f4 = 180.0F;
         }

         if (blockMetadata == 4) {
            f4 = 90.0F;
         }

         if (blockMetadata == 5) {
            f4 = -90.0F;
         }

         GL11.glTranslatef((float)d + 0.5F, (float)d2 + 0.75F * f2, (float)d3 + 0.5F);
         GL11.glRotatef(-f4, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
         this.model.signStick.showModel = false;
      }

      if (n >= 0) {
         this.bindTexture(TileEntitySpecialRenderer.DESTROY_STAGES[n]);
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glScalef(4.0F, 2.0F, 1.0F);
         GL11.glTranslatef(0.0625F, 0.0625F, 0.0625F);
         GL11.glMatrixMode(5888);
      } else {
         this.bindTexture(SIGN_TEXTURE);
      }

      GlStateManager.enableRescaleNormal();
      GL11.glPushMatrix();
      GL11.glScalef(f2, -f2, -f2);
      this.model.renderSign();
      GL11.glPopMatrix();
      FontRenderer fontRenderer = this.getFontRenderer();
      float f5 = 0.015625F * f2;
      GL11.glTranslatef(0.0F, 0.5F * f2, 0.07F * f2);
      GL11.glScalef(f5, -f5, f5);
      GL11.glNormal3f(0.0F, 0.0F, -1.0F * f5);
      GlStateManager.depthMask(false);
      int n3 = 0;
      if (Config.isCustomColors()) {
         n3 = CustomColors.getSignTextColor(n3);
      }

      if (n < 0) {
         for (int i = 0; i < tileEntitySign.signText.length; i++) {
            if (tileEntitySign.signText[i] != null) {
               IChatComponent iChatComponent = tileEntitySign.signText[i];
               List list = GuiUtilRenderComponents.splitText(iChatComponent, 90, fontRenderer, false, true);
               String string = list != null && !list.isEmpty() ? ((IChatComponent)list.get(0)).getFormattedText() : "";
               if (i == tileEntitySign.lineBeingEdited) {
                  string = "> " + string + " <";
               }

               fontRenderer.drawString(string, -fontRenderer.calculateNumber(string) / 2, i * 10 - tileEntitySign.signText.length * 5, n3);
            }
         }
      }

      GlStateManager.depthMask(true);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      if (n >= 0) {
         GL11.glMatrixMode(5890);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
      }
   }
}
