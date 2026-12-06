package net.minecraft.client.gui.inventory;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiBeacon extends GuiContainer {
   private static final ResourceLocation beaconGuiTextures = new ResourceLocation("textures/gui/container/beacon.png");
   private final IInventory tileBeacon;
   private GuiBeacon.ConfirmButton confirmButton;
   private boolean buttonsCreated;

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.primary"), 62, 10, 14737632);
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.secondary"), 169, 10, 14737632);

      for (GuiButton guiButton : this.buttonList) {
         if (guiButton.isMouseOver()) {
            guiButton.drawButtonForegroundLayer(n - this.guiLeft, n2 - this.guiTop);
            break;
         }
      }

      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
   }

   public static ResourceLocation getBeaconGuiTextures() {
      return beaconGuiTextures;
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(beaconGuiTextures);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      this.itemRender.zLevel = 100.0F;
      this.itemRender.handleItemStack(new ItemStack(Items.emerald), n3 + 42, n4 + 109);
      this.itemRender.handleItemStack(new ItemStack(Items.diamond), n3 + 42 + 22, n4 + 109);
      this.itemRender.handleItemStack(new ItemStack(Items.gold_ingot), n3 + 42 + 44, n4 + 109);
      this.itemRender.handleItemStack(new ItemStack(Items.iron_ingot), n3 + 42 + 66, n4 + 109);
      this.itemRender.zLevel = 0.0F;
   }

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.add(this.confirmButton = new GuiBeacon.ConfirmButton(-1, this.guiLeft + 164, this.guiTop + 107));
      this.buttonList.add(new GuiBeacon.CancelButton(-2, this.guiLeft + 190, this.guiTop + 107));
      this.buttonsCreated = true;
      this.confirmButton.enabled = false;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      int n = this.tileBeacon.getField(0);
      int n2 = this.tileBeacon.getField(1);
      int n3 = this.tileBeacon.getField(2);
      if (this.buttonsCreated && n >= 0) {
         this.buttonsCreated = false;

         for (int i = 0; i <= 2; i++) {
            int n4 = TileEntityBeacon.effectsList[i].length;
            int n5 = n4 * 22 + (n4 - 1) * 2;

            for (int j = 0; j < n4; j++) {
               int id = TileEntityBeacon.effectsList[i][j].getId();
               GuiBeacon.PowerButton powerButton = new GuiBeacon.PowerButton(
                  i << 8 | id, this.guiLeft + 76 + j * 24 - n5 / 2, this.guiTop + 22 + i * 25, id, i
               );
               this.buttonList.add(powerButton);
               if (i >= n) {
                  powerButton.enabled = false;
               } else if (id == n2) {
                  powerButton.setSelected(true);
               }
            }
         }

         int n7 = TileEntityBeacon.effectsList[3].length + 1;
         int n8 = n7 * 22 + (n7 - 1) * 2;

         for (int k = 0; k < n7 - 1; k++) {
            int n9 = TileEntityBeacon.effectsList[3][k].getId();
            GuiBeacon.PowerButton powerButton2 = new GuiBeacon.PowerButton(768 | n9, this.guiLeft + 167 + k * 24 - n8 / 2, this.guiTop + 47, n9, 3);
            this.buttonList.add(powerButton2);
            if (3 >= n) {
               powerButton2.enabled = false;
            } else if (n9 == n3) {
               powerButton2.setSelected(true);
            }
         }

         if (n2 > 0) {
            GuiBeacon.PowerButton powerButton3 = new GuiBeacon.PowerButton(768 | n2, this.guiLeft + 167 + (n7 - 1) * 24 - n8 / 2, this.guiTop + 47, n2, 3);
            this.buttonList.add(powerButton3);
            if (3 >= n) {
               powerButton3.enabled = false;
            } else if (n2 == n3) {
               powerButton3.setSelected(true);
            }
         }
      }

      this.confirmButton.enabled = this.tileBeacon.getStackInSlot(0) != null && n2 > 0;
   }

   public GuiBeacon(InventoryPlayer inventoryPlayer, IInventory iInventory) {
      super(new ContainerBeacon(inventoryPlayer, iInventory));
      this.tileBeacon = iInventory;
      this.xSize = 230;
      this.ySize = 219;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == -2) {
         this.mc.displayGuiScreen(null);
      } else if (guiButton.id == -1) {
         PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
         packetBuffer.writeInt(this.tileBeacon.getField(1));
         packetBuffer.writeInt(this.tileBeacon.getField(2));
         this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|Beacon", packetBuffer));
         this.mc.displayGuiScreen(null);
      } else if (guiButton instanceof GuiBeacon.PowerButton) {
         if (((GuiBeacon.PowerButton)guiButton).isSelected()) {
            return;
         }

         int n = guiButton.id;
         int n2 = n & 0xFF;
         int n3 = n >> 8;
         if (n3 < 3) {
            this.tileBeacon.setField(1, n2);
         } else {
            this.tileBeacon.setField(2, n2);
         }

         this.buttonList.clear();
         this.initGui();
         this.updateScreen();
      }
   }

   public static class Button extends GuiButton {
      private boolean selected;
      private final ResourceLocation texture;
      private final int textureY;
      private final int textureX;

      @Override
      public void drawButton(Minecraft minecraft, int n, int n2) {
         if (this.visible) {
            minecraft.getTextureManager().bindTexture(GuiBeacon.getBeaconGuiTextures());
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.hovered = n >= this.doubleValue2
               && n2 >= this.doubleValue
               && n < this.doubleValue2 + this.intValue
               && n2 < this.doubleValue + this.yPosition;
            int n3 = 0;
            if (!this.enabled) {
               n3 += this.intValue * 2;
            } else if (this.selected) {
               n3 += this.intValue;
            } else if (this.hovered) {
               n3 += this.intValue * 3;
            }

            this.drawTexturedModalRect((int)this.doubleValue2, (int)this.doubleValue, n3, 219, this.intValue, this.yPosition);
            if (!GuiBeacon.getBeaconGuiTextures().equals(this.texture)) {
               minecraft.getTextureManager().bindTexture(this.texture);
            }

            this.drawTexturedModalRect((int)this.doubleValue2 + 2, (int)this.doubleValue + 2, this.textureX, this.textureY, 18, 18);
         }
      }

      public Button(int id, int doubleValue2, int doubleValue, ResourceLocation texture, int textureX, int textureY) {
         super(id, doubleValue2, doubleValue, 22, 22, "");
         this.texture = texture;
         this.textureX = textureX;
         this.textureY = textureY;
      }

      public void setSelected(boolean flag) {
         this.selected = flag;
      }

      public boolean isSelected() {
         return this.selected;
      }
   }

   public class CancelButton extends GuiBeacon.Button {
      public CancelButton(int id, int doubleValue2, int doubleValue) {
         super(id, doubleValue2, doubleValue, GuiBeacon.getBeaconGuiTextures(), 112, 220);
      }

      @Override
      public void drawButtonForegroundLayer(int n, int n2) {
         GuiBeacon.this.drawCreativeTabHoveringText(I18n.format("gui.cancel"), n, n2);
      }
   }

   public class ConfirmButton extends GuiBeacon.Button {
      public ConfirmButton(int id, int doubleValue2, int doubleValue) {
         super(id, doubleValue2, doubleValue, GuiBeacon.getBeaconGuiTextures(), 90, 220);
      }

      @Override
      public void drawButtonForegroundLayer(int n, int n2) {
         GuiBeacon.this.drawCreativeTabHoveringText(I18n.format("gui.done"), n, n2);
      }
   }

   public class PowerButton extends GuiBeacon.Button {
      private final int tier;
      private final int effectId;

      @Override
      public void drawButtonForegroundLayer(int n, int n2) {
         String string = I18n.format(Potion.potionTypes[this.effectId].getName());
         if (this.tier >= 3 && this.effectId != Potion.regeneration.getId()) {
            string = string + " II";
         }

         GuiBeacon.this.drawCreativeTabHoveringText(string, n, n2);
      }

      public PowerButton(int id, int doubleValue2, int doubleValue, int n, int tier) {
         super(
            id,
            doubleValue2,
            doubleValue,
            GuiContainer.inventoryBackground,
            Potion.potionTypes[n].getStatusIconIndex() % 8 * 18,
            198 + Potion.potionTypes[n].getStatusIconIndex() / 8 * 18
         );
         this.effectId = n;
         this.tier = tier;
      }
   }
}
