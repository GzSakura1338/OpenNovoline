package net.minecraft.client.gui.inventory;

import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.gui.ContainerModuleButton;
import wtf.novoline.module.Modules;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.awt.Color;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.player.AutoArmor;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.player.InventoryManager;
import wtf.novoline.module.visuals.HUD;

public abstract class GuiContainer extends GuiScreen {
   public static final ResourceLocation inventoryBackground = new ResourceLocation("textures/gui/container/inventory.png");
   private ContainerModuleButton containerModuleButton;
   private boolean isRightMouseClick;
   private long dragItemDropDelay;
   private long lastClickTime;
   private boolean doubleClick;
   private boolean ignoreMouseUp;
   private Slot returningStackDestSlot;
   private ItemStack shiftClickedSlot;
   private List<ContainerModuleButton> list;
   private ContainerModuleButton containerModuleButton2;
   private int dragSplittingRemnant;
   private long returningStackTime;
   public boolean dragSplitting;
   private ContainerModuleButton containerModuleButton3;
   private InventoryManager inventoryManager;
   private ContainerModuleButton containerModuleButton4;
   public final Set<Slot> dragSplittingSlots;
   private Slot theSlot;
   public int guiTop;
   public int ySize;
   private Stopwatch stopwatch;
   public int guiLeft;
   private KillAura killAura;
   private int dragSplittingButton;
   private Slot lastClickSlot;
   public int xSize;
   private AutoArmor autoArmor;
   private ChestStealer chestStealer;
   private Slot clickedSlot;
   private int dragSplittingLimit;
   private ItemStack returningStack;
   private int lastClickButton;
   private int touchUpY;
   private ItemStack draggedStack;
   public Container inventorySlots;
   private int touchUpX;
   private Slot currentDragTargetSlot;
   private ScaleAnimation scaleAnimation = new ScaleAnimation();

   @Override
   public void startClosing() {
      if (this.mc.thePlayer != null) {
         this.inventorySlots.onContainerClosed(this.mc.thePlayer);
      }

      this.list.clear();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      int n3 = this.guiLeft;
      int n4 = this.guiTop;
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      if (!this.chestStealer.isStealingSilently()) {
         this.drawDefaultBackground();

         for (ContainerModuleButton containerModuleButton : this.list) {
            ContainerModuleButton.calculateNumber(containerModuleButton, containerModuleButton.checkNumber(n, n2) ? 16777215 : Colors.rgba(150, 150, 150, 255));
            double d = ContainerModuleButton.calculateAmount2(containerModuleButton) + ContainerModuleButton.calculateAmount4(containerModuleButton) / 2.0;
            double d2 = ContainerModuleButton.calculateAmount3(containerModuleButton) + ContainerModuleButton.calculateAmount(containerModuleButton) / 2.0;
            ContainerModuleButton.scaleAnimationOf(containerModuleButton).render(d, d2, 0.03, containerModuleButton::run, 200L);
         }
      }

      HUD module = Modules.HUD.getModule();
      double d3 = scaledResolution.getAmount2() / 2.0;
      double d4 = scaledResolution.getAmount() / 2.0;
      if (module.getInventoryAnimation().checkText2("Slide")) {
         GL11.glPushMatrix();
         double d5 = 0.5 - this.stopwatch.progress(200L, 0.5);
         GL11.glTranslated(0.0, -(this.guiTop + this.ySize) * d5, 0.0);
         this.handleNumber(n, n2, n3, n4, f);
         GL11.glPopMatrix();
      } else if (module.getInventoryAnimation().checkText2("Scale")) {
         this.scaleAnimation.render(d3, d4, 0.03, () -> this.handleNumber(n, n2, n3, n4, f), 200L);
      } else {
         this.handleNumber(n, n2, n3, n4, f);
      }
   }

   private void updateDragSplitting() {
      ItemStack itemStack = this.mc.thePlayer.inventory.getItemStack();
      if (itemStack != null && this.dragSplitting) {
         this.dragSplittingRemnant = itemStack.stackSize;

         for (Slot slot : this.dragSplittingSlots) {
            ItemStack itemStack2 = itemStack.copy();
            int n = slot.getStack() == null ? 0 : slot.getStack().stackSize;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, itemStack2, n);
            if (itemStack2.stackSize > itemStack2.getMaxStackSize()) {
               itemStack2.stackSize = itemStack2.getMaxStackSize();
            }

            if (itemStack2.stackSize > slot.getItemStackLimit(itemStack2)) {
               itemStack2.stackSize = slot.getItemStackLimit(itemStack2);
            }

            this.dragSplittingRemnant = this.dragSplittingRemnant - (itemStack2.stackSize - n);
         }
      }
   }

   private void handleNumber(int n, int n2, int n3, int n4, float f) {
      this.drawGuiContainerBackgroundLayer(f, n, n2);
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableLighting();
      GlStateManager.disableDepth();
      super.drawScreen(n, n2, f);
      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(n3, n4, 0.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableRescaleNormal();
      this.theSlot = null;
      int n5 = 240;
      int n6 = 240;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n5, n6);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      ChestStealer module = Modules.CHESTSTEALER.getModule();
      if (!module.isStealingSilently()) {
         for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            this.drawSlot(slot);
            if (this.isMouseOverSlot(slot, n, n2) && slot.canBeHovered()) {
               this.theSlot = slot;
               GlStateManager.disableLighting();
               GlStateManager.disableDepth();
               int n7 = slot.xDisplayPosition;
               int n8 = slot.yDisplayPosition;
               GlStateManager.colorMask(true, true, true, false);
               this.drawGradientRect(n7, n8, n7 + 16, n8 + 16, -2130706433, -2130706433);
               GlStateManager.colorMask(true, true, true, true);
               GlStateManager.enableLighting();
               GlStateManager.enableDepth();
            }
         }
      }

      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      this.drawGuiContainerForegroundLayer(n, n2);
      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      InventoryPlayer inventoryPlayer = this.mc.thePlayer.inventory;
      ItemStack itemStack = this.draggedStack == null ? inventoryPlayer.getItemStack() : this.draggedStack;
      if (itemStack != null) {
         int n9 = 8;
         int n10 = this.draggedStack == null ? 8 : 16;
         String string = null;
         if (this.draggedStack != null && this.isRightMouseClick) {
            itemStack = itemStack.copy();
            itemStack.stackSize = MathHelper.ceiling_float_int(itemStack.stackSize / 2.0F);
         } else if (this.dragSplitting && this.dragSplittingSlots.size() > 1) {
            itemStack = itemStack.copy();
            itemStack.stackSize = this.dragSplittingRemnant;
            if (itemStack.stackSize == 0) {
               string = "" + EnumChatFormatting.YELLOW + "0";
            }
         }

         this.drawItemStack(itemStack, n - n3 - n9, n2 - n4 - n10, string);
      }

      if (this.returningStack != null) {
         float f2 = (float)(Sys.getTime() * 1000L / Sys.getTimerResolution() - this.returningStackTime) / 100.0F;
         if (f2 >= 1.0F) {
            f2 = 1.0F;
            this.returningStack = null;
         }

         int n11 = this.returningStackDestSlot.xDisplayPosition - this.touchUpX;
         int n12 = this.returningStackDestSlot.yDisplayPosition - this.touchUpY;
         int n13 = this.touchUpX + (int)(n11 * f2);
         int n14 = this.touchUpY + (int)(n12 * f2);
         this.drawItemStack(this.returningStack, n13, n14, null);
      }

      GL11.glPopMatrix();
      if (inventoryPlayer.getItemStack() == null && this.theSlot != null && this.theSlot.getHasStack()) {
         ItemStack stack = this.theSlot.getStack();
         this.renderToolTip(stack, n, n2);
      }

      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      super.mouseReleased(n, n2, n3);
      Slot slot = this.getSlotAtPosition(n, n2);
      int n4 = this.guiLeft;
      int n5 = this.guiTop;
      boolean flag = n < n4 || n2 < n5 || n >= n4 + this.xSize || n2 >= n5 + this.ySize;
      int n6 = -1;
      if (slot != null) {
         n6 = slot.slotNumber;
      }

      if (flag) {
         n6 = -999;
      }

      if (this.doubleClick && slot != null && n3 == 0 && this.inventorySlots.canMergeSlot(null, slot)) {
         if (GuiScreen.isShiftKeyDown()) {
            if (slot.inventory != null && this.shiftClickedSlot != null) {
               for (Slot slot2 : this.inventorySlots.inventorySlots) {
                  if (slot2 != null
                     && slot2.canTakeStack(this.mc.thePlayer)
                     && slot2.getHasStack()
                     && slot2.inventory == slot.inventory
                     && Container.canAddItemToSlot(slot2, this.shiftClickedSlot, true)) {
                     this.handleMouseClick(slot2, slot2.slotNumber, n3, 1);
                  }
               }
            }
         } else {
            this.handleMouseClick(slot, n6, n3, 6);
         }

         this.doubleClick = false;
         this.lastClickTime = 0L;
      } else {
         if (this.dragSplitting && this.dragSplittingButton != n3) {
            this.dragSplitting = false;
            this.dragSplittingSlots.clear();
            this.ignoreMouseUp = true;
            return;
         }

         if (this.ignoreMouseUp) {
            this.ignoreMouseUp = false;
            return;
         }

         if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
            if (n3 == 0 || n3 == 1) {
               if (this.draggedStack == null && slot != this.clickedSlot) {
                  this.draggedStack = this.clickedSlot.getStack();
               }

               boolean flag3 = Container.canAddItemToSlot(slot, this.draggedStack, false);
               if (n6 != -1 && this.draggedStack != null && flag3) {
                  this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, n3, 0);
                  this.handleMouseClick(slot, n6, 0, 0);
                  if (this.mc.thePlayer.inventory.getItemStack() != null) {
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, n3, 0);
                     this.touchUpX = n - n4;
                     this.touchUpY = n2 - n5;
                     this.returningStackDestSlot = this.clickedSlot;
                     this.returningStack = this.draggedStack;
                     this.returningStackTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
                  } else {
                     this.returningStack = null;
                  }
               } else if (this.draggedStack != null) {
                  this.touchUpX = n - n4;
                  this.touchUpY = n2 - n5;
                  this.returningStackDestSlot = this.clickedSlot;
                  this.returningStack = this.draggedStack;
                  this.returningStackTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
               }

               this.draggedStack = null;
               this.clickedSlot = null;
            }
         } else if (this.dragSplitting && !this.dragSplittingSlots.isEmpty()) {
            this.handleMouseClick(null, -999, Container.getQuickcraftMask(0, this.dragSplittingLimit), 5);

            for (Slot slot3 : this.dragSplittingSlots) {
               this.handleMouseClick(slot3, slot3.slotNumber, Container.getQuickcraftMask(1, this.dragSplittingLimit), 5);
            }

            this.handleMouseClick(null, -999, Container.getQuickcraftMask(2, this.dragSplittingLimit), 5);
         } else if (this.mc.thePlayer.inventory.getItemStack() != null) {
            if (n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
               this.handleMouseClick(slot, n6, n3, 3);
            } else {
               boolean flag4 = n6 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
               if (flag4) {
                  this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack() : null;
               }

               this.handleMouseClick(slot, n6, n3, flag4 ? 1 : 0);
            }
         }
      }

      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         this.lastClickTime = 0L;
      }

      this.dragSplitting = false;
   }

   private Slot getSlotAtPosition(int n, int n2) {
      for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
         Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
         if (this.isMouseOverSlot(slot, n, n2)) {
            return slot;
         }
      }

      return null;
   }

   private void drawSlot(Slot slot) {
      int n = slot.xDisplayPosition;
      int n2 = slot.yDisplayPosition;
      ItemStack stack = slot.getStack();
      boolean flag = false;
      boolean flag3 = slot == this.clickedSlot && this.draggedStack != null && !this.isRightMouseClick;
      ItemStack itemStack = this.mc.thePlayer.inventory.getItemStack();
      String string = null;
      if (slot == this.clickedSlot && this.draggedStack != null && this.isRightMouseClick && stack != null) {
         stack = stack.copy();
         stack.stackSize /= 2;
      } else if (this.dragSplitting && this.dragSplittingSlots.contains(slot) && itemStack != null) {
         if (this.dragSplittingSlots.size() == 1) {
            return;
         }

         if (Container.canAddItemToSlot(slot, itemStack, true) && this.inventorySlots.canDragIntoSlot(slot)) {
            stack = itemStack.copy();
            flag = true;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, stack, slot.getStack() == null ? 0 : slot.getStack().stackSize);
            if (stack.stackSize > stack.getMaxStackSize()) {
               string = EnumChatFormatting.YELLOW + "" + stack.getMaxStackSize();
               stack.stackSize = stack.getMaxStackSize();
            }

            if (stack.stackSize > slot.getItemStackLimit(stack)) {
               string = EnumChatFormatting.YELLOW + "" + slot.getItemStackLimit(stack);
               stack.stackSize = slot.getItemStackLimit(stack);
            }
         } else {
            this.dragSplittingSlots.remove(slot);
            this.updateDragSplitting();
         }
      }

      Gui.zLevel = 100.0F;
      this.itemRender.zLevel = 100.0F;
      if (stack == null) {
         String slotTexture = slot.getSlotTexture();
         if (slotTexture != null) {
            TextureAtlasSprite textureAtlasSprite = this.mc.getTextureMapBlocks().getAtlasSprite(slotTexture);
            GlStateManager.disableLighting();
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModalRect(n, n2, textureAtlasSprite, 16, 16);
            GlStateManager.enableLighting();
            flag3 = true;
         }
      }

      if (!flag3) {
         if (flag) {
            this.handleNumber(n, n2, n + 16, n2 + 16, -2130706433);
         }

         GlStateManager.enableDepth();
         this.itemRender.handleItemStack(stack, n, n2);
         this.itemRender.handleFontRenderer(this.fontRendererObj, stack, n, n2, string);
      }

      this.itemRender.zLevel = 0.0F;
      Gui.zLevel = 0.0F;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (!this.mc.thePlayer.isEntityAlive() || this.mc.thePlayer.isDead) {
         this.mc.thePlayer.closeScreen();
      }
   }

   @Override
   public void mouseClickMove(int n, int n2, int n3, long l) {
      Slot slot = this.getSlotAtPosition(n, n2);
      ItemStack itemStack = this.mc.thePlayer.inventory.getItemStack();
      if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
         if (n3 == 0 || n3 == 1) {
            if (this.draggedStack == null) {
               if (slot != this.clickedSlot && this.clickedSlot.getStack() != null) {
                  this.draggedStack = this.clickedSlot.getStack().copy();
               }
            } else if (this.draggedStack.stackSize > 1 && slot != null && Container.canAddItemToSlot(slot, this.draggedStack, false)) {
               long l2 = Sys.getTime() * 1000L / Sys.getTimerResolution();
               if (this.currentDragTargetSlot == slot) {
                  if (l2 - this.dragItemDropDelay > 500L) {
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                     this.handleMouseClick(slot, slot.slotNumber, 1, 0);
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                     this.dragItemDropDelay = l2 + 750L;
                     this.draggedStack.stackSize--;
                  }
               } else {
                  this.currentDragTargetSlot = slot;
                  this.dragItemDropDelay = l2;
               }
            }
         }
      } else if (this.dragSplitting
         && slot != null
         && itemStack != null
         && itemStack.stackSize > this.dragSplittingSlots.size()
         && Container.canAddItemToSlot(slot, itemStack, true)
         && slot.isItemValid(itemStack)
         && this.inventorySlots.canDragIntoSlot(slot)) {
         this.dragSplittingSlots.add(slot);
         this.updateDragSplitting();
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawGuiContainerForegroundLayer(int n, int n2) {
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      boolean flag = n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100;
      Slot slot = this.getSlotAtPosition(n, n2);
      long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.doubleClick = this.lastClickSlot == slot && l - this.lastClickTime < 250L && this.lastClickButton == n3;
      this.ignoreMouseUp = false;
      if (n3 == 0 || n3 == 1 || flag) {
         int n4 = this.guiLeft;
         int n5 = this.guiTop;
         boolean flag3 = n < n4 || n2 < n5 || n >= n4 + this.xSize || n2 >= n5 + this.ySize;
         int n6 = -1;
         if (slot != null) {
            n6 = slot.slotNumber;
         }

         if (flag3) {
            n6 = -999;
         }

         if (this.mc.gameSettings.touchscreen && flag3 && this.mc.thePlayer.inventory.getItemStack() == null) {
            this.mc.displayGuiScreen(null);
            return;
         }

         if (n6 != -1) {
            if (this.mc.gameSettings.touchscreen) {
               if (slot != null && slot.getHasStack()) {
                  this.clickedSlot = slot;
                  this.draggedStack = null;
                  this.isRightMouseClick = n3 == 1;
               } else {
                  this.clickedSlot = null;
               }
            } else if (!this.dragSplitting) {
               if (this.mc.thePlayer.inventory.getItemStack() == null) {
                  if (n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                     this.handleMouseClick(slot, n6, n3, 3);
                  } else {
                     boolean flag4 = n6 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                     int n7 = 0;
                     if (flag4) {
                        this.shiftClickedSlot = slot.getHasStack() ? slot.getStack() : null;
                        n7 = 1;
                     } else if (n6 == -999) {
                        n7 = 4;
                     }

                     this.handleMouseClick(slot, n6, n3, n7);
                  }

                  this.ignoreMouseUp = true;
               } else {
                  this.dragSplitting = true;
                  this.dragSplittingButton = n3;
                  this.dragSplittingSlots.clear();
                  if (n3 == 0) {
                     this.dragSplittingLimit = 0;
                  } else if (n3 == 1) {
                     this.dragSplittingLimit = 1;
                  } else if (n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                     this.dragSplittingLimit = 2;
                  }
               }
            }
         }
      }

      this.lastClickSlot = slot;
      this.lastClickTime = l;
      this.lastClickButton = n3;

      for (ContainerModuleButton containerModuleButton : this.list) {
         containerModuleButton.handleNumber(n, n2);
      }

      super.mouseClicked(n, n2, n3);
   }

   private boolean isMouseOverSlot(Slot slot, int n, int n2) {
      return this.isPointInRegion(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, n, n2);
   }

   public GuiContainer(Container inventorySlots) {
      this.xSize = 176;
      this.ySize = 166;
      this.dragSplittingSlots = Sets.<Slot>newHashSet();
      this.killAura = Modules.KILLAURA.getModule();
      this.autoArmor = Modules.AUTOARMOR.getModule();
      this.chestStealer = Modules.CHESTSTEALER.getModule();
      this.inventoryManager = Modules.INVMANAGER.getModule();
      this.containerModuleButton3 = new ContainerModuleButton(this, this.killAura, 10.0, 8.0, 160.0, 20.0);
      this.containerModuleButton = new ContainerModuleButton(this, this.autoArmor, 10.0, 38.0, 160.0, 20.0);
      this.containerModuleButton4 = new ContainerModuleButton(this, this.chestStealer, 10.0, 68.0, 160.0, 20.0);
      this.containerModuleButton2 = new ContainerModuleButton(this, this.inventoryManager, 10.0, 98.0, 160.0, 20.0);
      this.list = Lists.<ContainerModuleButton>newArrayList(this.containerModuleButton3, this.containerModuleButton, this.containerModuleButton4, this.containerModuleButton2);
      this.stopwatch = new Stopwatch();
      this.inventorySlots = inventorySlots;
      this.ignoreMouseUp = true;
   }

   public void handleMouseClick(Slot slot, int n, int n2, int n3) {
      if (slot != null) {
         n = slot.slotNumber;
      }

      this.mc.playerController.handleNumber2(this.inventorySlots.windowId, n, n2, n3, this.mc.thePlayer);
   }

   private void drawItemStack(ItemStack itemStack, int n, int n2, String string) {
      GL11.glTranslatef(0.0F, 0.0F, 32.0F);
      Gui.zLevel = 200.0F;
      this.itemRender.zLevel = 200.0F;
      this.itemRender.handleItemStack(itemStack, n, n2);
      this.itemRender.handleFontRenderer(this.fontRendererObj, itemStack, n, n2 - (this.draggedStack == null ? 0 : 8), string);
      Gui.zLevel = 0.0F;
      this.itemRender.zLevel = 0.0F;
   }

   public boolean checkHotbarKeys(int n) {
      if (this.mc.thePlayer.inventory.getItemStack() == null && this.theSlot != null) {
         for (int i = 0; i < 9; i++) {
            if (n == this.mc.gameSettings.keyBindsHotbar[i].getKeyCode()) {
               this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, i, 2);
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (n == 1 || n == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }

      this.checkHotbarKeys(n);
      if (this.theSlot != null && this.theSlot.getHasStack()) {
         if (n == this.mc.gameSettings.keyBindPickBlock.getKeyCode()) {
            this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, 0, 3);
         } else if (n == this.mc.gameSettings.keyBindSwapItem.getKeyCode()) {
            this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, GuiScreen.isCtrlKeyDown() ? 1 : 0, 4);
         }
      }
   }

   public abstract void drawGuiContainerBackgroundLayer(float f, int n, int n2);

   @Override
   public void initGui() {
      super.initGui();
      this.mc.thePlayer.openContainer = this.inventorySlots;
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      if (this.mc.guiScreen == null) {
         HUD module = Modules.HUD.getModule();
         if (module.getInventoryAnimation().checkText2("Slide")) {
            this.stopwatch.reset();
         } else if (module.getInventoryAnimation().checkText2("Scale")) {
            this.scaleAnimation.start(0.4);
            this.list.forEach(containerModuleButton -> ContainerModuleButton.scaleAnimationOf(containerModuleButton).start(0.2));
         }
      }
   }

   private int calculateNumber(Color color, Color color2) {
      int n = (int)(color.getRed() + (color2.getRed() - color.getRed()) * 1.0F);
      int n2 = (int)(color.getGreen() + (color2.getGreen() - color.getGreen()) * 1.0F);
      int n3 = (int)(color.getBlue() + (color2.getBlue() - color.getBlue()) * 1.0F);
      int n4 = (int)(color.getAlpha() + (color2.getAlpha() - color.getAlpha()) * 1.0F);

      try {
         return new Color(n, n2, n3, n4).getRGB();
      } catch (Exception exception) {
         return -1;
      }
   }

   public boolean isPointInRegion(int n, int n2, int n3, int n4, int n5, int n6) {
      int n7 = this.guiLeft;
      int n8 = this.guiTop;
      n5 -= n7;
      n6 -= n8;
      return n5 >= n - 1 && n5 < n + n3 + 1 && n6 >= n2 - 1 && n6 < n2 + n4 + 1;
   }
}
