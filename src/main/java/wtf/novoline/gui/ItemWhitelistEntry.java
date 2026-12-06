package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.player.InventoryManager;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;

public class ItemWhitelistEntry {
   public float floatValue;
   public float floatValue2;
   public final ItemWhitelistScreen itemWhitelistScreen;
   public Item item;

   public void handleAmount(float f, float f2, int n) {
      if (this.checkAmount(f, f2, this.floatValue2, this.floatValue) && n == 0) {
         InventoryManager module = Modules.INVMANAGER.getModule();
         MultiSelectValue customSortIds = module.getCustomSortIds();
         int n2 = Item.getIdFromItem(this.item);
         if (customSortIds.contains(n2)) {
            customSortIds.remove(n2);
         } else {
            customSortIds.add(n2);
         }
      }
   }

   public ItemWhitelistEntry(ItemWhitelistScreen itemWhitelistScreen, Item item) {
      this.itemWhitelistScreen = itemWhitelistScreen;
      this.item = item;
   }

   public void handleAmount(float f, float f2, float f3, float f4) {
      this.floatValue2 = f3;
      this.floatValue = f4;
      InventoryManager module = Modules.INVMANAGER.getModule();
      MultiSelectValue customSortIds = module.getCustomSortIds();
      RenderUtils.drawBorderedRect(
         f3,
         f4,
         f3 + 20.0F,
         f4 + 20.0F,
         2.0F,
         new Color(29, 29, 29, 255).getRGB(),
         customSortIds.contains(Item.getIdFromItem(this.item))
            ? new Color(40, 40, 40, 255).brighter().brighter().getRGB()
            : (this.checkAmount(f, f2, f3, f4) ? new Color(40, 40, 40, 255).darker().getRGB() : new Color(40, 40, 40, 255).getRGB())
      );
      if (this.item != null) {
         GL11.glPushMatrix();
         GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         GlStateManager.enableDepth();
         ItemWhitelistScreen.createMinecraft(this.itemWhitelistScreen).getRenderItem().handleItemStack(new ItemStack(this.item), f3 + 2.0F, f4 + 2.0F);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         GlStateManager.disableDepth();
      }
   }

   public boolean checkAmount(float f, float f2, float f3, float f4) {
      return f > f3 && f < f3 + 20.0F && f2 > f4 && f2 < f4 + 20.0F;
   }
}
