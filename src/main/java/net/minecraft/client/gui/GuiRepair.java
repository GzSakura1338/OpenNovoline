package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

public class GuiRepair extends GuiContainer implements ICrafting {
   private static final ResourceLocation anvilResource = new ResourceLocation("textures/gui/container/anvil.png");
   private GuiTextField nameField;
   private InventoryPlayer playerInventory;
   private ContainerRepair anvil;

   @Override
   public void sendAllWindowProperties(Container container, IInventory iInventory) {
   }

   @Override
   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      int n = (this.width - this.xSize) / 2;
      int n2 = (this.height - this.ySize) / 2;
      this.nameField = new GuiTextField(0, this.fontRendererObj, n + 62, n2 + 24, 103, 12);
      this.nameField.setTextColor(-1);
      this.nameField.setDisabledTextColour(-1);
      this.nameField.setEnableBackgroundDrawing(false);
      this.nameField.setMaxStringLength(30);
      this.inventorySlots.removeCraftingFromCrafters(this);
      this.inventorySlots.onCraftGuiOpened(this);
   }

   @Override
   public void startClosing() {
      super.startClosing();
      Keyboard.enableRepeatEvents(false);
      this.inventorySlots.removeCraftingFromCrafters(this);
   }

   private void renameItem() {
      String string = this.nameField.getText();
      Slot slot = this.anvil.getSlot(0);
      if (slot != null && slot.getHasStack() && !slot.getStack().hasDisplayName() && string.equals(slot.getStack().getDisplayName())) {
         string = "";
      }

      this.anvil.updateItemName(string);
      this.mc.thePlayer.sendQueue.addToSendQueue(new C17PacketCustomPayload("MC|ItemName", new PacketBuffer(Unpooled.buffer()).writeString(string)));
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(anvilResource);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(n3 + 59, n4 + 20, 0, this.ySize + (this.anvil.getSlot(0).getHasStack() ? 0 : 16), 110, 16);
      if ((this.anvil.getSlot(0).getHasStack() || this.anvil.getSlot(1).getHasStack()) && !this.anvil.getSlot(2).getHasStack()) {
         this.drawTexturedModalRect(n3 + 99, n4 + 45, this.xSize, 0, 28, 21);
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
      this.nameField.drawTextBox();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      this.nameField.mouseClicked(n, n2, n3);
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
      this.fontRendererObj.drawString(I18n.format("container.repair"), 60.0F, 6.0F, 4210752);
      if (this.anvil.maximumCost > 0) {
         int n3 = 8453920;
         boolean flag = true;
         String string = I18n.format("container.repair.cost", this.anvil.maximumCost);
         if (this.anvil.maximumCost >= 40 && !this.mc.thePlayer.capabilities.isCreativeMode()) {
            string = I18n.format("container.repair.expensive");
            n3 = 16736352;
         } else if (!this.anvil.getSlot(2).getHasStack()) {
            flag = false;
         } else if (!this.anvil.getSlot(2).canTakeStack(this.playerInventory.player)) {
            n3 = 16736352;
         }

         if (flag) {
            int n4 = 0xFF000000 | (n3 & 16579836) >> 2 | n3 & 0xFF000000;
            int n5 = this.xSize - 8 - this.fontRendererObj.calculateNumber(string);
            int n6 = 67;
            if (this.fontRendererObj.getUnicodeFlag()) {
               this.handleNumber(n5 - 3, n6 - 2, this.xSize - 7, n6 + 10, -16777216);
               this.handleNumber(n5 - 2, n6 - 1, this.xSize - 8, n6 + 9, -12895429);
            } else {
               this.fontRendererObj.drawString(string, n5, n6 + 1, n4);
               this.fontRendererObj.drawString(string, n5 + 1, n6, n4);
               this.fontRendererObj.drawString(string, n5 + 1, n6 + 1, n4);
            }

            this.fontRendererObj.drawString(string, n5, n6, n3);
         }
      }

      GlStateManager.enableLighting();
   }

   public GuiRepair(InventoryPlayer inventoryPlayer, World world) {
      super(new ContainerRepair(inventoryPlayer, world, Minecraft.getMinecraft().thePlayer));
      this.playerInventory = inventoryPlayer;
      this.anvil = (ContainerRepair)this.inventorySlots;
   }

   @Override
   public void sendSlotContents(Container container, int n, ItemStack itemStack) {
      if (n == 0) {
         this.nameField.setText(itemStack == null ? "" : itemStack.getDisplayName());
         this.nameField.setEnabled(itemStack != null);
         if (itemStack != null) {
            this.renameItem();
         }
      }
   }

   @Override
   public void updateCraftingInventory(Container container, List<ItemStack> list) {
      this.sendSlotContents(container, 0, container.getSlot(0).getStack());
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (this.nameField.textboxKeyTyped(c, n)) {
         this.renameItem();
      } else {
         super.keyTyped(c, n);
      }
   }

   @Override
   public void sendProgressBarUpdate(Container container, int n, int n2) {
   }
}
