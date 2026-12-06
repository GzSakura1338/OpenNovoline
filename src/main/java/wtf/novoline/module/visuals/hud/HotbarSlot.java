package wtf.novoline.module.visuals.hud;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public class HotbarSlot {
   private double doubleValue;
   private double doubleValue2;
   public final HUD hUD;
   private double doubleValue3;
   private int intValue;
   private ItemStack itemStack;

   public static double calculateAmount(HotbarSlot hotbarSlot, double d) {
      return hotbarSlot.doubleValue3 = d;
   }

   public static ItemStack createItemStack(HotbarSlot hotbarSlot, ItemStack itemStack) {
      return hotbarSlot.itemStack = itemStack;
   }

   public static int calculateNumber(HotbarSlot hotbarSlot) {
      return hotbarSlot.intValue;
   }

   public static double calculateAmount2(HotbarSlot hotbarSlot, double d) {
      return hotbarSlot.doubleValue = d;
   }

   public static double calculateAmount(HotbarSlot hotbarSlot) {
      return hotbarSlot.doubleValue3;
   }

   public void handleRender2DEvent(Render2DEvent render2DEvent, int n) {
      GlStateManager.enableAlpha();
      GL11.glAlphaFunc(516, 0.0F);

      for (double d = 0.0; d < 14.0; d += 0.5) {
         RenderUtils.drawRoundedRect(
            this.doubleValue - 12.5, this.doubleValue2 - d + 20.0, 30.0, d, (float)(d / 2.0), Colors.withAlpha(n, (int)(14.0 - d))
         );
      }

      GlStateManager.disableAlpha();
      if (this.itemStack != null) {
         GL11.glScaled(this.doubleValue3, this.doubleValue3, this.doubleValue3);
         double d2 = this.doubleValue * (1.0 / this.doubleValue3);
         double d3 = this.doubleValue2 * (1.0 / this.doubleValue3);
         d2 -= 6.5;
         d3 -= 6.0;
         RenderUtils.renderItem(this.itemStack, (float)d2, (float)d3);
         if (this.itemStack.stackSize > 1) {
            String string = String.valueOf(this.itemStack.stackSize);
            GlStateManager.disableDepth();
            this.hUD.drawString(19, string, d2 + (string.length() == 1 ? 11 : 7), d3 + 9.5, 16777215, true, true);
            GlStateManager.enableDepth();
         }

         GL11.glScaled(1.0 / this.doubleValue3, 1.0 / this.doubleValue3, 1.0 / this.doubleValue3);
         int n2 = this.itemStack.getMaxDamage() - this.itemStack.getItemDamage();
         if (n2 > 0) {
            RenderUtils.drawRect(
               this.doubleValue - 12.5, this.doubleValue2 + 18.5, this.doubleValue + 17.5, this.doubleValue2 + 19.5, Colors.BLACK.getColor()
            );
            RenderUtils.drawRect(
               this.doubleValue - 12.5,
               this.doubleValue2 + 18.5,
               this.doubleValue - 12.5 + 30.0 / this.itemStack.getMaxDamage() * n2,
               this.doubleValue2 + 19.5,
               n
            );
         } else {
            RenderUtils.drawRect(this.doubleValue - 12.5, this.doubleValue2 + 18.5, this.doubleValue + 17.5, this.doubleValue2 + 19.5, n);
         }
      } else {
         RenderUtils.drawRect(this.doubleValue - 12.5, this.doubleValue2 + 18.5, this.doubleValue + 17.5, this.doubleValue2 + 19.5, n);
      }
   }

   public static double calculateAmount3(HotbarSlot hotbarSlot, double d) {
      return hotbarSlot.doubleValue2 = d;
   }

   public HotbarSlot(HUD hUD, int intValue) {
      this.hUD = hUD;
      this.doubleValue3 = 1.0;
      this.intValue = intValue;
   }
}
