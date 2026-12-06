package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;

public class GuiFurnace extends GuiContainer {
   private static final ResourceLocation furnaceGuiTextures = new ResourceLocation("textures/gui/container/furnace.png");
   private IInventory tileFurnace;
   private final InventoryPlayer playerInventory;

   private int getBurnLeftScaled(int n) {
      int n2 = this.tileFurnace.getField(1);
      if (n2 == 0) {
         n2 = 200;
      }

      return this.tileFurnace.getField(0) * n / n2;
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(furnaceGuiTextures);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      if (TileEntityFurnace.isBurning(this.tileFurnace)) {
         int n5 = this.getBurnLeftScaled(13);
         this.drawTexturedModalRect(n3 + 56, n4 + 36 + 12 - n5, 176, 12 - n5, 14, n5 + 1);
      }

      int n6 = this.getCookProgressScaled(24);
      this.drawTexturedModalRect(n3 + 79, n4 + 34, 176, 14, n6 + 1, 16);
   }

   private int getCookProgressScaled(int n) {
      int n2 = this.tileFurnace.getField(2);
      int n3 = this.tileFurnace.getField(3);
      return n3 != 0 && n2 != 0 ? n2 * n / n3 : 0;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      String unformattedText = this.tileFurnace.getDisplayName().getUnformattedText();
      this.fontRendererObj.drawString(unformattedText, this.xSize / 2 - this.fontRendererObj.calculateNumber(unformattedText) / 2, 6.0F, 4210752);
      this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, this.ySize - 96 + 2, 4210752);
   }

   public GuiFurnace(InventoryPlayer inventoryPlayer, IInventory iInventory) {
      super(new ContainerFurnace(inventoryPlayer, iInventory));
      this.playerInventory = inventoryPlayer;
      this.tileFurnace = iInventory;
   }
}
