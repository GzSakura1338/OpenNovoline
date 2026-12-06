package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiBrewingStand extends GuiContainer {
   private static final ResourceLocation brewingStandGuiTextures = new ResourceLocation("textures/gui/container/brewing_stand.png");
   private final InventoryPlayer playerInventory;
   private IInventory tileBrewingStand;

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      String unformattedText = this.tileBrewingStand.getDisplayName().getUnformattedText();
      this.fontRendererObj.drawString(unformattedText, this.xSize / 2 - this.fontRendererObj.calculateNumber(unformattedText) / 2, 6.0F, 4210752);
      this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(brewingStandGuiTextures);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      int n5 = this.tileBrewingStand.getField(0);
      if (n5 > 0) {
         int n6 = (int)(28.0F * (1.0F - n5 / 400.0F));
         if (n6 > 0) {
            this.drawTexturedModalRect(n3 + 97, n4 + 16, 176, 0, 9, n6);
         }

         int n7 = n5 / 2 % 7;
         switch (n7) {
            case 0:
               n6 = 29;
               break;
            case 1:
               n6 = 24;
               break;
            case 2:
               n6 = 20;
               break;
            case 3:
               n6 = 16;
               break;
            case 4:
               n6 = 11;
               break;
            case 5:
               n6 = 6;
               break;
            case 6:
               n6 = 0;
         }

         if (n6 > 0) {
            this.drawTexturedModalRect(n3 + 65, n4 + 14 + 29 - n6, 185, 29 - n6, 12, n6);
         }
      }
   }

   public GuiBrewingStand(InventoryPlayer inventoryPlayer, IInventory iInventory) {
      super(new ContainerBrewingStand(inventoryPlayer, iInventory));
      this.playerInventory = inventoryPlayer;
      this.tileBrewingStand = iInventory;
   }
}
