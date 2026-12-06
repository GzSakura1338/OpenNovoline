package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class GuiMerchant extends GuiContainer {
   private static final ResourceLocation MERCHANT_GUI_TEXTURE = new ResourceLocation("textures/gui/container/villager.png");
   private int selectedMerchantRecipe;
   private final IMerchant merchant;
   private GuiMerchant.MerchantButton nextButton;
   private final IChatComponent chatComponent;
   private GuiMerchant.MerchantButton previousButton;

   public IMerchant getMerchant() {
      return this.merchant;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
      if (merchantRecipeList != null && !merchantRecipeList.isEmpty()) {
         int n3 = (this.width - this.xSize) / 2;
         int n4 = (this.height - this.ySize) / 2;
         int n5 = this.selectedMerchantRecipe;
         MerchantRecipe merchantRecipe = (MerchantRecipe)merchantRecipeList.get(n5);
         ItemStack itemToBuy = merchantRecipe.getItemToBuy();
         ItemStack secondItemToBuy = merchantRecipe.getSecondItemToBuy();
         ItemStack itemToSell = merchantRecipe.getItemToSell();
         GL11.glPushMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         GlStateManager.disableLighting();
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableColorMaterial();
         GlStateManager.enableLighting();
         this.itemRender.zLevel = 100.0F;
         this.itemRender.handleItemStack(itemToBuy, n3 + 36, n4 + 24);
         this.itemRender.handleFontRenderer(this.fontRendererObj, itemToBuy, n3 + 36, n4 + 24);
         if (secondItemToBuy != null) {
            this.itemRender.handleItemStack(secondItemToBuy, n3 + 62, n4 + 24);
            this.itemRender.handleFontRenderer(this.fontRendererObj, secondItemToBuy, n3 + 62, n4 + 24);
         }

         this.itemRender.handleItemStack(itemToSell, n3 + 120, n4 + 24);
         this.itemRender.handleFontRenderer(this.fontRendererObj, itemToSell, n3 + 120, n4 + 24);
         this.itemRender.zLevel = 0.0F;
         GlStateManager.disableLighting();
         if (this.isPointInRegion(36, 24, 16, 16, n, n2) && itemToBuy != null) {
            this.renderToolTip(itemToBuy, n, n2);
         } else if (secondItemToBuy != null && this.isPointInRegion(62, 24, 16, 16, n, n2)) {
            this.renderToolTip(secondItemToBuy, n, n2);
         } else if (itemToSell != null && this.isPointInRegion(120, 24, 16, 16, n, n2)) {
            this.renderToolTip(itemToSell, n, n2);
         } else if (merchantRecipe.isRecipeDisabled() && (this.isPointInRegion(83, 21, 28, 21, n, n2) || this.isPointInRegion(83, 51, 28, 21, n, n2))) {
            this.drawCreativeTabHoveringText(I18n.format("merchant.deprecated"), n, n2);
         }

         GL11.glPopMatrix();
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         RenderHelper.enableStandardItemLighting();
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      boolean flag = false;
      if (guiButton == this.nextButton) {
         this.selectedMerchantRecipe++;
         MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
         if (merchantRecipeList != null && this.selectedMerchantRecipe >= merchantRecipeList.size()) {
            this.selectedMerchantRecipe = merchantRecipeList.size() - 1;
         }

         flag = true;
      } else if (guiButton == this.previousButton) {
         this.selectedMerchantRecipe--;
         if (this.selectedMerchantRecipe < 0) {
            this.selectedMerchantRecipe = 0;
         }

         flag = true;
      }

      if (flag) {
         ((ContainerMerchant)this.inventorySlots).setCurrentRecipeIndex(this.selectedMerchantRecipe);
         PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
         packetBuffer.writeInt(this.selectedMerchantRecipe);
         this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|TrSel", packetBuffer));
      }
   }

   public GuiMerchant(InventoryPlayer inventoryPlayer, IMerchant iMerchant, World world) {
      super(new ContainerMerchant(inventoryPlayer, iMerchant, world));
      this.merchant = iMerchant;
      this.chatComponent = iMerchant.getDisplayName();
   }

   @Override
   public void initGui() {
      super.initGui();
      int n = (this.width - this.xSize) / 2;
      int n2 = (this.height - this.ySize) / 2;
      this.buttonList.add(this.nextButton = new GuiMerchant.MerchantButton(1, n + 120 + 27, n2 + 24 - 1, true));
      this.buttonList.add(this.previousButton = new GuiMerchant.MerchantButton(2, n + 36 - 19, n2 + 24 - 1, false));
      this.nextButton.enabled = false;
      this.previousButton.enabled = false;
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
      if (merchantRecipeList != null && !merchantRecipeList.isEmpty()) {
         int n5 = this.selectedMerchantRecipe;
         if (n5 < 0 || n5 >= merchantRecipeList.size()) {
            return;
         }

         MerchantRecipe merchantRecipe = (MerchantRecipe)merchantRecipeList.get(n5);
         if (merchantRecipe.isRecipeDisabled()) {
            this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 21, 212, 0, 28, 21);
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 51, 212, 0, 28, 21);
         }
      }
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      String unformattedText = this.chatComponent.getUnformattedText();
      this.fontRendererObj.drawString(unformattedText, this.xSize / 2 - this.fontRendererObj.calculateNumber(unformattedText) / 2, 6.0F, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory"), 8.0F, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
      if (merchantRecipeList != null) {
         this.nextButton.enabled = this.selectedMerchantRecipe < merchantRecipeList.size() - 1;
         this.previousButton.enabled = this.selectedMerchantRecipe > 0;
      }
   }

   public static ResourceLocation getMERCHANT_GUI_TEXTURE() {
      return MERCHANT_GUI_TEXTURE;
   }

   public static class MerchantButton extends GuiButton {
      private final boolean isNextButton;

      public MerchantButton(int id, int doubleValue2, int doubleValue, boolean isNextButton) {
         super(id, doubleValue2, doubleValue, 12, 19, "");
         this.isNextButton = isNextButton;
      }

      @Override
      public void drawButton(Minecraft minecraft, int n, int n2) {
         if (this.visible) {
            minecraft.getTextureManager().bindTexture(GuiMerchant.getMERCHANT_GUI_TEXTURE());
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            boolean flag = n >= this.doubleValue2
               && n2 >= this.doubleValue
               && n < this.doubleValue2 + this.intValue
               && n2 < this.doubleValue + this.yPosition;
            int n3 = 0;
            int n4 = 176;
            if (!this.enabled) {
               n4 += this.intValue * 2;
            } else if (flag) {
               n4 += this.intValue;
            }

            if (!this.isNextButton) {
               n3 += this.yPosition;
            }

            this.drawTexturedModalRect((int)this.doubleValue2, (int)this.doubleValue, n4, n3, this.intValue, this.yPosition);
         }
      }
   }
}
