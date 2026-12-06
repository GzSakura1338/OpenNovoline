package net.minecraft.client.gui.inventory;

import wtf.novoline.module.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import wtf.novoline.module.player.ChestStealer;

public class GuiChest extends GuiContainer {
   private static final ResourceLocation CHEST_GUI_TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
   private int inventoryRows;
   private IInventory upperChestInventory;
   public IInventory lowerChestInventory;

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      ChestStealer module = Modules.CHESTSTEALER.getModule();
      if (!module.isStealingSilently()) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(CHEST_GUI_TEXTURE);
         int n3 = (this.width - this.xSize) / 2;
         int n4 = (this.height - this.ySize) / 2;
         this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.inventoryRows * 18 + 17);
         this.drawTexturedModalRect(n3, n4 + this.inventoryRows * 18 + 17, 0, 126, this.xSize, 96);
      }
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      ChestStealer module = Modules.CHESTSTEALER.getModule();
      if (!module.isStealingSilently()) {
         this.fontRendererObj.drawString(this.lowerChestInventory.getDisplayName().getUnformattedText(), 8.0F, 6.0F, 4210752);
         this.fontRendererObj.drawString(this.upperChestInventory.getDisplayName().getUnformattedText(), 8.0F, this.ySize - 96 + 2, 4210752);
      }
   }

   public GuiChest(IInventory iInventory, IInventory iInventory2) {
      super(new ContainerChest(iInventory, iInventory2, Minecraft.getMinecraft().thePlayer));
      this.upperChestInventory = iInventory;
      this.lowerChestInventory = iInventory2;
      int n = 222;
      int n2 = n - 108;
      this.inventoryRows = iInventory2.getSizeInventory() / 9;
      this.ySize = n2 + this.inventoryRows * 18;
   }
}
