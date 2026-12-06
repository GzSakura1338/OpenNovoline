package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.player.InventoryManager;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;

public class SlotSelectorEntry {
   public final SlotSelectorScreen slotSelectorScreen;
   private IntegerValue integerValue;
   private float floatValue;
   private Item item;
   private float floatValue2;
   private int intValue;
   private boolean flag;
   private boolean flag2;

   public void run() {
      InventoryManager module = Modules.INVMANAGER.getModule();
      Scaffold scaffold = Modules.SCAFFOLD.getModule();
      boolean flag = false;
      if (module.getGappleSlot().getValue() == this.intValue) {
         this.integerValue = module.getGappleSlot();
      } else if (module.getAxeSlot().getValue() == this.intValue) {
         this.integerValue = module.getAxeSlot();
      } else if (module.getBowSlot().getValue() == this.intValue) {
         this.integerValue = module.getBowSlot();
      } else if (module.getHeadSlot().getValue() == this.intValue) {
         this.integerValue = module.getHeadSlot();
      } else if (module.getShovelSlot().getValue() == this.intValue) {
         this.integerValue = module.getShovelSlot();
      } else if (module.getPickaxeSlot().getValue() == this.intValue) {
         this.integerValue = module.getPickaxeSlot();
      } else if (module.getWeaponSlot().getValue() == this.intValue) {
         this.integerValue = module.getWeaponSlot();
      } else if (scaffold.getSlot().getValue() == this.intValue) {
         this.integerValue = scaffold.getSlot();
      }
   }

   public boolean checkAmount(float f, float f2) {
      return f >= this.floatValue && f <= this.floatValue + 20.0F && f2 >= this.floatValue2 && f2 <= this.floatValue2 + 20.0F;
   }

   public static IntegerValue createIntegerValue(SlotSelectorEntry slotSelectorEntry, IntegerValue integerValue) {
      return slotSelectorEntry.integerValue = integerValue;
   }

   public void handleAmount(float f, float f2) {
      RenderUtils.drawBorderedRect(
         this.floatValue,
         this.floatValue2,
         this.floatValue + 20.0F,
         this.floatValue2 + 20.0F,
         1.0F,
         new Color(29, 29, 29, 255).getRGB(),
         !this.checkAmount(f, f2) && !this.flag2 ? new Color(40, 40, 40, 255).getRGB() : new Color(40, 40, 40, 255).brighter().getRGB()
      );
      if (this.isEnabled() && this.item != null) {
         GL11.glPushMatrix();
         GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         GlStateManager.enableDepth();
         SlotSelectorScreen.mcOf(this.slotSelectorScreen)
            .getRenderItem()
            .handleItemStack(new ItemStack(this.item), this.floatValue + 2.0F, this.floatValue2 + 2.0F);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         GlStateManager.disableDepth();
      }
   }

   public SlotSelectorEntry(SlotSelectorScreen slotSelectorScreen, int n, float floatValue, float floatValue2) {
      this.slotSelectorScreen = slotSelectorScreen;
      this.intValue = n;
      this.floatValue = floatValue;
      this.floatValue2 = floatValue2;
      InventoryManager inventoryManager = Modules.INVMANAGER.getModule();
      Scaffold module = Modules.SCAFFOLD.getModule();
      if (inventoryManager.getGappleSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.golden_apple;
      } else if (inventoryManager.getAxeSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.diamond_axe;
      } else if (inventoryManager.getBowSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.bow;
      } else if (inventoryManager.getHeadSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.skull;
      } else if (inventoryManager.getShovelSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.diamond_shovel;
      } else if (inventoryManager.getPickaxeSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.diamond_pickaxe;
      } else if (inventoryManager.getWeaponSlot().getValue() == n) {
         this.setState(true);
         this.item = Items.diamond_sword;
      } else if (module.getSlot().getValue() == n) {
         this.setState(true);
         this.item = Item.getItemFromBlock(Blocks.stone);
      }

      this.run();
   }

   public static boolean checkSlotSelectorEntry(SlotSelectorEntry slotSelectorEntry) {
      return slotSelectorEntry.flag2;
   }

   public Item getItem() {
      return this.item;
   }

   public static boolean checkSlotSelectorEntry(SlotSelectorEntry slotSelectorEntry, boolean flag) {
      return slotSelectorEntry.flag2 = flag;
   }

   public static IntegerValue integerValueOf(SlotSelectorEntry slotSelectorEntry) {
      return slotSelectorEntry.integerValue;
   }

   public void setItem(Item item) {
      this.item = item;
   }

   public static int calculateNumber(SlotSelectorEntry slotSelectorEntry) {
      return slotSelectorEntry.intValue;
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public IntegerValue getIntegerValue() {
      return this.integerValue;
   }

   public int getNumber() {
      return this.intValue;
   }
}
