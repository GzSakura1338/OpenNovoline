package net.minecraft.client.gui.inventory;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiContainerCreative extends InventoryEffectRenderer {
   private static final ResourceLocation creativeInventoryTabs = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
   private static InventoryBasic creativeInventory = new InventoryBasic("tmp", true, 45);
   private static int selectedTabIndex = CreativeTabs.tabBlock.getTabIndex();
   private boolean clearSearch;
   private GuiTextField searchField;
   private CreativeCrafting creativeCraftingListener;
   private Slot destroyItemSlot;
   private float currentScroll;
   private List<Slot> originalSlots;
   private boolean isScrolling;
   private boolean wasClicking;

   public boolean isMouseOverTab(CreativeTabs creativeTabs, int n, int n2) {
      int tabColumn = creativeTabs.getTabColumn();
      int n4 = 28 * tabColumn;
      int n5 = 0;
      if (tabColumn == 5) {
         n4 = this.xSize - 28 + 2;
      } else if (tabColumn > 0) {
         n4 += tabColumn;
      }

      if (creativeTabs.isTabInFirstRow()) {
         n5 -= 32;
      } else {
         n5 += this.ySize;
      }

      return n >= n4 && n <= n4 + 28 && n2 >= n5 && n2 <= n5 + 32;
   }

   @Override
   public void updateScreen() {
      if (!this.mc.playerController.isInCreativeMode()) {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }

      this.updateActivePotionEffects();
   }

   public void drawTab(CreativeTabs creativeTabs) {
      boolean flag = creativeTabs.getTabIndex() == selectedTabIndex;
      boolean tabInFirstRow = creativeTabs.isTabInFirstRow();
      int tabColumn = creativeTabs.getTabColumn();
      int n2 = tabColumn * 28;
      int n = 0;
      int n4 = this.guiLeft + 28 * tabColumn;
      int n5 = this.guiTop;
      int n6 = 32;
      if (flag) {
         n += 32;
      }

      if (tabColumn == 5) {
         n4 = this.guiLeft + this.xSize - 28;
      } else if (tabColumn > 0) {
         n4 += tabColumn;
      }

      if (tabInFirstRow) {
         n5 -= 28;
      } else {
         n += 64;
         n5 = n5 + this.ySize - 4;
      }

      GlStateManager.disableLighting();
      this.drawTexturedModalRect(n4, n5, n2, n, 28, n6);
      Gui.zLevel = 100.0F;
      this.itemRender.zLevel = 100.0F;
      n4 += 6;
      n5 = n5 + 8 + (tabInFirstRow ? 1 : -1);
      GlStateManager.enableLighting();
      GlStateManager.enableRescaleNormal();
      ItemStack iconItemStack = creativeTabs.getIconItemStack();
      this.itemRender.handleItemStack(iconItemStack, n4, n5);
      this.itemRender.handleFontRenderer(this.fontRendererObj, iconItemStack, n4, n5);
      GlStateManager.disableLighting();
      this.itemRender.zLevel = 0.0F;
      Gui.zLevel = 0.0F;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      if (n3 == 0) {
         int n4 = n - this.guiLeft;
         int n5 = n2 - this.guiTop;

         for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
            if (this.isMouseOverTab(creativeTabs, n4, n5)) {
               return;
            }
         }
      }

      super.mouseClicked(n, n2, n3);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 0) {
         this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatWriter()));
      }

      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatWriter()));
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (selectedTabIndex != CreativeTabs.tabAllSearch.getTabIndex()) {
         if (GameSettings.isKeyDown(this.mc.gameSettings.keyBinding)) {
            this.setCurrentCreativeTab(CreativeTabs.tabAllSearch);
         } else {
            super.keyTyped(c, n);
         }
      } else {
         if (this.clearSearch) {
            this.clearSearch = false;
            this.searchField.setText("");
         }

         if (!this.checkHotbarKeys(n)) {
            if (this.searchField.textboxKeyTyped(c, n)) {
               this.updateCreativeSearch();
            } else {
               super.keyTyped(c, n);
            }
         }
      }
   }

   private void updateCreativeSearch() {
      GuiContainerCreative.ContainerCreative containerCreative = (GuiContainerCreative.ContainerCreative)this.inventorySlots;
      containerCreative.itemList.clear();

      for (Item item : Item.itemRegistry) {
         if (item != null && item.getCreativeTab() != null) {
            item.getSubItems(item, null, containerCreative.itemList);
         }
      }

      for (Enchantment enchantment : Enchantment.enchantmentsBookList) {
         if (enchantment != null && enchantment.type != null) {
            Items.enchanted_book.getAll(enchantment, containerCreative.itemList);
         }
      }

      Iterator iterator = containerCreative.itemList.iterator();
      String string = this.searchField.getText().toLowerCase();

      while (iterator.hasNext()) {
         ItemStack itemStack = (ItemStack)iterator.next();
         boolean flag = false;

         for (String string2 : itemStack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips)) {
            if (EnumChatFormatting.getTextWithoutFormattingCodes(string2).toLowerCase().contains(string)) {
               flag = true;
               break;
            }
         }

         if (!flag) {
            iterator.remove();
         }
      }

      this.currentScroll = 0.0F;
      containerCreative.scrollTo(0.0F);
   }

   @Override
   public void initGui() {
      if (this.mc.playerController.isInCreativeMode()) {
         super.initGui();
         this.buttonList.clear();
         Keyboard.enableRepeatEvents(true);
         this.searchField = new GuiTextField(0, this.fontRendererObj, this.guiLeft + 82, this.guiTop + 6, 89, this.fontRendererObj.getHeight());
         this.searchField.setMaxStringLength(15);
         this.searchField.setEnableBackgroundDrawing(false);
         this.searchField.setVisible(false);
         this.searchField.setTextColor(16777215);
         int n = selectedTabIndex;
         selectedTabIndex = -1;
         this.setCurrentCreativeTab(CreativeTabs.creativeTabArray[n]);
         this.creativeCraftingListener = new CreativeCrafting(this.mc);
         this.mc.thePlayer.inventoryContainer.onCraftGuiOpened(this.creativeCraftingListener);
      } else {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }
   }

   @Override
   public void startClosing() {
      super.startClosing();
      if (this.mc.thePlayer != null && this.mc.thePlayer.inventory != null) {
         this.mc.thePlayer.inventoryContainer.removeCraftingFromCrafters(this.creativeCraftingListener);
      }

      Keyboard.enableRepeatEvents(false);
   }

   private boolean needsScrollBars() {
      return selectedTabIndex != CreativeTabs.tabInventory.getTabIndex()
         && CreativeTabs.creativeTabArray[selectedTabIndex].shouldHidePlayerInventory()
         && ((GuiContainerCreative.ContainerCreative)this.inventorySlots).canScroll();
   }

   public GuiContainerCreative(EntityPlayer entityPlayer) {
      super(new GuiContainerCreative.ContainerCreative(entityPlayer));
      entityPlayer.openContainer = this.inventorySlots;
      this.ySize = 136;
      this.xSize = 195;
   }

   public int getSelectedTabIndex() {
      return selectedTabIndex;
   }

   @Override
   public void updateActivePotionEffects() {
      int n = this.guiLeft;
      super.updateActivePotionEffects();
      if (this.searchField != null && this.guiLeft != n) {
         this.searchField.floatValue2 = this.guiLeft + 82;
      }
   }

   public boolean renderCreativeInventoryHoveringText(CreativeTabs creativeTabs, int n, int n2) {
      int tabColumn = creativeTabs.getTabColumn();
      int n4 = 28 * tabColumn;
      int n5 = 0;
      if (tabColumn == 5) {
         n4 = this.xSize - 28 + 2;
      } else if (tabColumn > 0) {
         n4 += tabColumn;
      }

      if (creativeTabs.isTabInFirstRow()) {
         n5 -= 32;
      } else {
         n5 += this.ySize;
      }

      if (this.isPointInRegion(n4 + 3, n5 + 3, 23, 27, n, n2)) {
         this.drawCreativeTabHoveringText(I18n.format(creativeTabs.getTranslatedTabLabel()), n, n2);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      CreativeTabs creativeTabs = CreativeTabs.creativeTabArray[selectedTabIndex];

      for (CreativeTabs creativeTabs2 : CreativeTabs.creativeTabArray) {
         this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
         if (creativeTabs2.getTabIndex() != selectedTabIndex) {
            this.drawTab(creativeTabs2);
         }
      }

      this.mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/container/creative_inventory/tab_" + creativeTabs.getBackgroundImageName()));
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.searchField.drawTextBox();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      int n3 = this.guiLeft + 175;
      int n4 = this.guiTop + 18;
      int n5 = n4 + 112;
      this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
      if (creativeTabs.shouldHidePlayerInventory()) {
         this.drawTexturedModalRect(n3, n4 + (int)((n5 - n4 - 17) * this.currentScroll), 232 + (this.needsScrollBars() ? 0 : 12), 0, 12, 15);
      }

      this.drawTab(creativeTabs);
      if (creativeTabs == CreativeTabs.tabInventory) {
         GuiInventory.drawEntityOnScreen(this.guiLeft + 43, this.guiTop + 45, 20, this.guiLeft + 43 - n, this.guiTop + 45 - 30 - n2, this.mc.thePlayer);
      }
   }

   private void setCurrentCreativeTab(CreativeTabs creativeTabs) {
      int n = selectedTabIndex;
      selectedTabIndex = creativeTabs.getTabIndex();
      GuiContainerCreative.ContainerCreative containerCreative = (GuiContainerCreative.ContainerCreative)this.inventorySlots;
      this.dragSplittingSlots.clear();
      containerCreative.itemList.clear();
      creativeTabs.displayAllRelevantItems(containerCreative.itemList);
      if (creativeTabs == CreativeTabs.tabInventory) {
         Container container = this.mc.thePlayer.inventoryContainer;
         if (this.originalSlots == null) {
            this.originalSlots = containerCreative.inventorySlots;
         }

         containerCreative.inventorySlots = Lists.<Slot>newArrayList();

         for (int i = 0; i < container.inventorySlots.size(); i++) {
            GuiContainerCreative.CreativeSlot creativeSlot = new GuiContainerCreative.CreativeSlot((Slot)container.inventorySlots.get(i), i);
            containerCreative.inventorySlots.add(creativeSlot);
            if (i >= 5 && i < 9) {
               int n2 = i - 5;
               int n3 = n2 / 2;
               int n4 = n2 % 2;
               creativeSlot.xDisplayPosition = 9 + n3 * 54;
               creativeSlot.yDisplayPosition = 6 + n4 * 27;
            } else if (i >= 0 && i < 5) {
               creativeSlot.yDisplayPosition = -2000;
               creativeSlot.xDisplayPosition = -2000;
            } else if (i < container.inventorySlots.size()) {
               int n5 = i - 9;
               int n6 = n5 % 9;
               int n7 = n5 / 9;
               creativeSlot.xDisplayPosition = 9 + n6 * 18;
               if (i >= 36) {
                  creativeSlot.yDisplayPosition = 112;
               } else {
                  creativeSlot.yDisplayPosition = 54 + n7 * 18;
               }
            }
         }

         this.destroyItemSlot = new Slot(creativeInventory, 0, 173, 112);
         containerCreative.inventorySlots.add(this.destroyItemSlot);
      } else if (n == CreativeTabs.tabInventory.getTabIndex()) {
         containerCreative.inventorySlots = this.originalSlots;
         this.originalSlots = null;
      }

      if (this.searchField != null) {
         if (creativeTabs == CreativeTabs.tabAllSearch) {
            this.searchField.setVisible(true);
            this.searchField.setCanLoseFocus(false);
            this.searchField.setFocused(true);
            this.searchField.setText("");
            this.updateCreativeSearch();
         } else {
            this.searchField.setVisible(false);
            this.searchField.setCanLoseFocus(true);
            this.searchField.setFocused(false);
         }
      }

      this.currentScroll = 0.0F;
      containerCreative.scrollTo(0.0F);
   }

   @Override
   public void handleMouseClick(Slot slot, int n, int n2, int n3) {
      this.clearSearch = true;
      boolean flag = n3 == 1;
      n3 = n == -999 && n3 == 0 ? 4 : n3;
      if (slot == null && selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && n3 != 5) {
         InventoryPlayer inventoryPlayer = this.mc.thePlayer.inventory;
         if (inventoryPlayer.getItemStack() != null) {
            if (n2 == 0) {
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack(), true);
               this.mc.playerController.sendPacketDropItem(inventoryPlayer.getItemStack());
               inventoryPlayer.setItemStack(null);
            }

            if (n2 == 1) {
               ItemStack itemStack = inventoryPlayer.getItemStack().splitStack(1);
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack, true);
               this.mc.playerController.sendPacketDropItem(itemStack);
               if (inventoryPlayer.getItemStack().stackSize == 0) {
                  inventoryPlayer.setItemStack(null);
               }
            }
         }
      } else if (slot == this.destroyItemSlot && flag) {
         for (int i = 0; i < this.mc.thePlayer.inventoryContainer.getInventory().size(); i++) {
            this.mc.playerController.sendSlotPacket(null, i);
         }
      } else if (selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()) {
         if (slot == this.destroyItemSlot) {
            this.mc.thePlayer.inventory.setItemStack(null);
         } else if (n3 == 4 && slot != null && slot.getHasStack()) {
            ItemStack itemStack2 = slot.decrStackSize(n2 == 0 ? 1 : slot.getStack().getMaxStackSize());
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack2, true);
            this.mc.playerController.sendPacketDropItem(itemStack2);
         } else if (n3 == 4 && this.mc.thePlayer.inventory.getItemStack() != null) {
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(this.mc.thePlayer.inventory.getItemStack(), true);
            this.mc.playerController.sendPacketDropItem(this.mc.thePlayer.inventory.getItemStack());
            this.mc.thePlayer.inventory.setItemStack(null);
         } else {
            this.mc
               .thePlayer
               .inventoryContainer
               .slotClick(slot == null ? n : ((GuiContainerCreative.CreativeSlot)slot).slot.slotNumber, n2, n3, this.mc.thePlayer);
            this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
         }
      } else if (n3 != 5 && slot.inventory == creativeInventory) {
         InventoryPlayer inventoryPlayer2 = this.mc.thePlayer.inventory;
         ItemStack itemStack3 = inventoryPlayer2.getItemStack();
         ItemStack itemStack4 = slot.getStack();
         if (n3 == 2) {
            if (itemStack4 != null && n2 >= 0 && n2 < 9) {
               ItemStack itemStack5 = itemStack4.copy();
               itemStack5.stackSize = itemStack5.getMaxStackSize();
               this.mc.thePlayer.inventory.setInventorySlotContents(n2, itemStack5);
               this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
            }

            return;
         }

         if (n3 == 3) {
            if (inventoryPlayer2.getItemStack() == null && slot.getHasStack()) {
               ItemStack itemStack6 = slot.getStack().copy();
               itemStack6.stackSize = itemStack6.getMaxStackSize();
               inventoryPlayer2.setItemStack(itemStack6);
            }

            return;
         }

         if (n3 == 4) {
            if (itemStack4 != null) {
               ItemStack itemStack7 = itemStack4.copy();
               itemStack7.stackSize = n2 == 0 ? 1 : itemStack7.getMaxStackSize();
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack7, true);
               this.mc.playerController.sendPacketDropItem(itemStack7);
            }

            return;
         }

         if (itemStack3 != null && itemStack3.isItemEqual(itemStack4)) {
            if (n2 == 0) {
               if (flag) {
                  itemStack3.stackSize = itemStack3.getMaxStackSize();
               } else if (itemStack3.stackSize < itemStack3.getMaxStackSize()) {
                  itemStack3.stackSize++;
               }
            } else if (itemStack3.stackSize <= 1) {
               inventoryPlayer2.setItemStack(null);
            } else {
               itemStack3.stackSize--;
            }
         } else if (itemStack4 != null && itemStack3 == null) {
            inventoryPlayer2.setItemStack(ItemStack.copyItemStack(itemStack4));
            itemStack3 = inventoryPlayer2.getItemStack();
            if (flag) {
               itemStack3.stackSize = itemStack3.getMaxStackSize();
            }
         } else {
            inventoryPlayer2.setItemStack(null);
         }
      } else {
         this.inventorySlots.slotClick(slot == null ? n : slot.slotNumber, n2, n3, this.mc.thePlayer);
         if ((n2 & 3) == 2) {
            for (int j = 0; j < 9; j++) {
               this.mc.playerController.sendSlotPacket(this.inventorySlots.getSlot(45 + j).getStack(), 36 + j);
            }
         } else if (slot != null) {
            ItemStack stack = this.inventorySlots.getSlot(slot.slotNumber).getStack();
            this.mc.playerController.sendSlotPacket(stack, slot.slotNumber - this.inventorySlots.inventorySlots.size() + 9 + 36);
         }
      }
   }

   public static InventoryBasic getCreativeInventory() {
      return creativeInventory;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      boolean flag = Mouse.isButtonDown(0);
      int n3 = this.guiLeft;
      int n4 = this.guiTop;
      int n5 = n3 + 175;
      int n6 = n4 + 18;
      int n7 = n5 + 14;
      int n8 = n6 + 112;
      if (!this.wasClicking && flag && n >= n5 && n2 >= n6 && n < n7 && n2 < n8) {
         this.isScrolling = this.needsScrollBars();
      }

      if (!flag) {
         this.isScrolling = false;
      }

      this.wasClicking = flag;
      if (this.isScrolling) {
         this.currentScroll = (n2 - n6 - 7.5F) / (n8 - n6 - 15.0F);
         this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0F, 1.0F);
         ((GuiContainerCreative.ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }

      super.drawScreen(n, n2, f);

      for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
         if (this.renderCreativeInventoryHoveringText(creativeTabs, n, n2)) {
            break;
         }
      }

      if (this.destroyItemSlot != null
         && selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()
         && this.isPointInRegion(this.destroyItemSlot.xDisplayPosition, this.destroyItemSlot.yDisplayPosition, 16, 16, n, n2)) {
         this.drawCreativeTabHoveringText(I18n.format("inventory.binSlot"), n, n2);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableLighting();
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      if (n3 == 0) {
         int n4 = n - this.guiLeft;
         int n5 = n2 - this.guiTop;

         for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
            if (this.isMouseOverTab(creativeTabs, n4, n5)) {
               this.setCurrentCreativeTab(creativeTabs);
               return;
            }
         }
      }

      super.mouseReleased(n, n2, n3);
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      CreativeTabs creativeTabs = CreativeTabs.creativeTabArray[selectedTabIndex];
      if (creativeTabs.drawInForegroundOfTab()) {
         GlStateManager.disableBlend();
         this.fontRendererObj.drawString(I18n.format(creativeTabs.getTranslatedTabLabel()), 8.0F, 6.0F, 4210752);
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0 && this.needsScrollBars()) {
         int n = ((GuiContainerCreative.ContainerCreative)this.inventorySlots).itemList.size() / 9 - 5;
         if (eventDWheel > 0) {
            eventDWheel = 1;
         }

         if (eventDWheel < 0) {
            eventDWheel = -1;
         }

         this.currentScroll = (float)(this.currentScroll - (double)eventDWheel / n);
         this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0F, 1.0F);
         ((GuiContainerCreative.ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }
   }

   @Override
   public void renderToolTip(ItemStack itemStack, int n, int n2) {
      if (selectedTabIndex == CreativeTabs.tabAllSearch.getTabIndex()) {
         List list = itemStack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);
         CreativeTabs creativeTab = itemStack.getItem().getCreativeTab();
         if (creativeTab == null && itemStack.getItem() == Items.enchanted_book) {
            Map map = EnchantmentHelper.getEnchantments(itemStack);
            if (map.size() == 1) {
               Enchantment enchantment = Enchantment.getEnchantmentById((Integer)map.keySet().iterator().next());

               for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
                  if (creativeTabs.hasRelevantEnchantmentType(enchantment.type)) {
                     creativeTab = creativeTabs;
                     break;
                  }
               }
            }
         }

         if (creativeTab != null) {
            list.add(1, "" + EnumChatFormatting.BOLD + EnumChatFormatting.BLUE + I18n.format(creativeTab.getTranslatedTabLabel()));
         }

         for (int i = 0; i < list.size(); i++) {
            if (i == 0) {
               list.set(i, itemStack.getRarity().rarityColor + (String)list.get(i));
            } else {
               list.set(i, EnumChatFormatting.GRAY + (String)list.get(i));
            }
         }

         this.drawHoveringText(list, n, n2);
      } else {
         super.renderToolTip(itemStack, n, n2);
      }
   }

   public static class ContainerCreative extends Container {
      public List<ItemStack> itemList = Lists.<ItemStack>newArrayList();

      public boolean canScroll() {
         return this.itemList.size() > 45;
      }

      @Override
      public boolean canDragIntoSlot(Slot slot) {
         return slot.inventory instanceof InventoryPlayer || slot.yDisplayPosition > 90 && slot.xDisplayPosition <= 162;
      }

      public void scrollTo(float f) {
         int n = (this.itemList.size() + 9 - 1) / 9 - 5;
         int n2 = (int)(f * n + 0.5);
         if (n2 < 0) {
            n2 = 0;
         }

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 9; j++) {
               int n3 = j + (i + n2) * 9;
               if (n3 >= 0 && n3 < this.itemList.size()) {
                  GuiContainerCreative.getCreativeInventory().setInventorySlotContents(j + i * 9, (ItemStack)this.itemList.get(n3));
               } else {
                  GuiContainerCreative.getCreativeInventory().setInventorySlotContents(j + i * 9, null);
               }
            }
         }
      }

      @Override
      public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
         return slot.yDisplayPosition > 90;
      }

      @Override
      public void retrySlotClick(int n, int n2, boolean flag, EntityPlayer entityPlayer) {
      }

      public ContainerCreative(EntityPlayer entityPlayer) {
         InventoryPlayer inventoryPlayer = entityPlayer.inventory;

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 9; j++) {
               this.addSlotToContainer(new Slot(GuiContainerCreative.getCreativeInventory(), i * 9 + j, 9 + j * 18, 18 + i * 18));
            }
         }

         for (int k = 0; k < 9; k++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, k, 9 + k * 18, 112));
         }

         this.scrollTo(0.0F);
      }

      @Override
      public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
         if (n >= this.inventorySlots.size() - 9 && n < this.inventorySlots.size()) {
            Slot slot = (Slot)this.inventorySlots.get(n);
            if (slot != null && slot.getHasStack()) {
               slot.putStack(null);
            }
         }

         return null;
      }

      @Override
      public boolean canInteractWith(EntityPlayer entityPlayer) {
         return true;
      }
   }

   public class CreativeSlot extends Slot {
      private final Slot slot;

      @Override
      public boolean isItemValid(ItemStack itemStack) {
         return this.slot.isItemValid(itemStack);
      }

      @Override
      public int getItemStackLimit(ItemStack itemStack) {
         return this.slot.getItemStackLimit(itemStack);
      }

      @Override
      public int getSlotStackLimit() {
         return this.slot.getSlotStackLimit();
      }

      @Override
      public ItemStack decrStackSize(int n) {
         return this.slot.decrStackSize(n);
      }

      @Override
      public void onSlotChanged() {
         this.slot.onSlotChanged();
      }

      @Override
      public ItemStack getStack() {
         return this.slot.getStack();
      }

      @Override
      public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
         this.slot.onPickupFromSlot(entityPlayer, itemStack);
      }

      @Override
      public boolean getHasStack() {
         return this.slot.getHasStack();
      }

      public CreativeSlot(Slot slot, int slotIndex) {
         super(slot.inventory, slotIndex, 0, 0);
         this.slot = slot;
      }

      @Override
      public String getSlotTexture() {
         return this.slot.getSlotTexture();
      }

      @Override
      public void putStack(ItemStack itemStack) {
         this.slot.putStack(itemStack);
      }

      @Override
      public boolean isHere(IInventory iInventory, int n) {
         return this.slot.isHere(iInventory, n);
      }
   }
}
