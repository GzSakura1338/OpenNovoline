package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

public class GuiEnchantment extends GuiContainer {
   private static final ResourceLocation ENCHANTMENT_TABLE_GUI_TEXTURE = new ResourceLocation("textures/gui/container/enchanting_table.png");
   private static final ResourceLocation ENCHANTMENT_TABLE_BOOK_TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");
   private static final ModelBook MODEL_BOOK = new ModelBook();
   public float bookOpen;
   public float bookFlip;
   private final InventoryPlayer playerInventory;
   private final Random random = new Random();
   public float bookFlipSpeed;
   private final IWorldNameable displayName;
   public int ticks;
   private final ContainerEnchantment container;
   public float bookOpenPrev;
   public ItemStack lastItemStack;
   public float bookFlipPrev;
   public float targetBookFlip;

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.updateAnimation();
   }

   public GuiEnchantment(InventoryPlayer inventoryPlayer, World world, IWorldNameable displayName) {
      super(new ContainerEnchantment(inventoryPlayer, world));
      this.playerInventory = inventoryPlayer;
      this.container = (ContainerEnchantment)this.inventorySlots;
      this.displayName = displayName;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      boolean creativeMode = this.mc.thePlayer.capabilities.isCreativeMode();
      int lapisAmount = this.container.getLapisAmount();

      for (int i = 0; i < 3; i++) {
         int n4 = this.container.enchantLevels[i];
         int n5 = this.container.enchantmentIds[i];
         int n6 = i + 1;
         if (this.isPointInRegion(60, 14 + 19 * i, 108, 17, n, n2) && n4 > 0 && n5 >= 0) {
            ArrayList arrayList = Lists.newArrayList();
            if (n5 >= 0 && Enchantment.getEnchantmentById(n5 & 0xFF) != null) {
               String string = Enchantment.getEnchantmentById(n5 & 0xFF).getTranslatedName((n5 & 0xFF00) >> 8);
               arrayList.add(EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC.toString() + I18n.format("container.enchant.clue", string));
            }

            if (!creativeMode) {
               if (n5 >= 0) {
                  arrayList.add("");
               }

               if (this.mc.thePlayer.experienceLevel < n4) {
                  arrayList.add(EnumChatFormatting.RED.toString() + "Level Requirement: " + this.container.enchantLevels[i]);
               } else {
                  String string2;
                  if (n6 == 1) {
                     string2 = I18n.format("container.enchant.lapis.one");
                  } else {
                     string2 = I18n.format("container.enchant.lapis.many", n6);
                  }

                  if (lapisAmount >= n6) {
                     arrayList.add(EnumChatFormatting.GRAY.toString() + "" + string2);
                  } else {
                     arrayList.add(EnumChatFormatting.RED.toString() + "" + string2);
                  }

                  if (n6 == 1) {
                     string2 = I18n.format("container.enchant.level.one");
                  } else {
                     string2 = I18n.format("container.enchant.level.many", n6);
                  }

                  arrayList.add(EnumChatFormatting.GRAY.toString() + "" + string2);
               }
            }

            this.drawHoveringText(arrayList, n, n2);
            break;
         }
      }
   }

   public void updateAnimation() {
      ItemStack stack = this.inventorySlots.getSlot(0).getStack();
      if (!ItemStack.areItemStacksEqual(stack, this.lastItemStack)) {
         this.lastItemStack = stack;

         do {
            this.targetBookFlip = this.targetBookFlip + (this.random.nextInt(4) - this.random.nextInt(4));
         } while (!(this.bookFlip > this.targetBookFlip + 1.0F) && !(this.bookFlip < this.targetBookFlip - 1.0F));
      }

      this.ticks++;
      this.bookFlipPrev = this.bookFlip;
      this.bookOpenPrev = this.bookOpen;
      boolean flag = false;

      for (int i = 0; i < 3; i++) {
         if (this.container.enchantLevels[i] != 0) {
            flag = true;
         }
      }

      if (flag) {
         this.bookOpen += 0.2F;
      } else {
         this.bookOpen -= 0.2F;
      }

      this.bookOpen = MathHelper.clamp_float(this.bookOpen, 0.0F, 1.0F);
      float f = (this.targetBookFlip - this.bookFlip) * 0.4F;
      float f2 = 0.2F;
      f = MathHelper.clamp_float(f, -f2, f2);
      this.bookFlipSpeed = this.bookFlipSpeed + (f - this.bookFlipSpeed) * 0.9F;
      this.bookFlip = this.bookFlip + this.bookFlipSpeed;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      this.fontRendererObj.drawString(this.displayName.getDisplayName().getUnformattedText(), 12.0F, 5.0F, 4210752);
      this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      int n4 = (this.width - this.xSize) / 2;
      int n5 = (this.height - this.ySize) / 2;

      for (int i = 0; i < 3; i++) {
         int n6 = n - (n4 + 60);
         int n7 = n2 - (n5 + 14 + 19 * i);
         if (n6 >= 0 && n7 >= 0 && n6 < 108 && n7 < 19 && this.container.enchantItem(this.mc.thePlayer, i)) {
            this.mc.playerController.sendEnchantPacket(this.container.windowId, i);
         }
      }
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
      int n3 = (this.width - this.xSize) / 2;
      int n4 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      GL11.glPushMatrix();
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      GL11.glViewport(
         (scaledResolution.getScaledWidth() - 320) / 2 * scaledResolution.getScaleFactor(),
         (scaledResolution.getScaledHeight() - 240) / 2 * scaledResolution.getScaleFactor(),
         320 * scaledResolution.getScaleFactor(),
         240 * scaledResolution.getScaleFactor()
      );
      GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
      Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
      float f2 = 1.0F;
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      RenderHelper.enableStandardItemLighting();
      GL11.glTranslatef(0.0F, 3.3F, -16.0F);
      GL11.glScalef(f2, f2, f2);
      float f3 = 5.0F;
      GL11.glScalef(f3, f3, f3);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_BOOK_TEXTURE);
      GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
      float f4 = this.bookOpenPrev + (this.bookOpen - this.bookOpenPrev) * f;
      GL11.glTranslatef((1.0F - f4) * 0.2F, (1.0F - f4) * 0.1F, (1.0F - f4) * 0.25F);
      GL11.glRotatef(-(1.0F - f4) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      float f5 = this.bookFlipPrev + (this.bookFlip - this.bookFlipPrev) * f + 0.25F;
      float f6 = this.bookFlipPrev + (this.bookFlip - this.bookFlipPrev) * f + 0.75F;
      f5 = (f5 - ((int)(f5 + 1024.0) - 1024)) * 1.6F - 0.3F;
      f6 = (f6 - ((int)(f6 + 1024.0) - 1024)) * 1.6F - 0.3F;
      if (f5 < 0.0F) {
         f5 = 0.0F;
      }

      if (f6 < 0.0F) {
         f6 = 0.0F;
      }

      if (f5 > 1.0F) {
         f5 = 1.0F;
      }

      if (f6 > 1.0F) {
         f6 = 1.0F;
      }

      GlStateManager.enableRescaleNormal();
      MODEL_BOOK.render(null, 0.0F, f5, f6, f4, 0.0F, 0.0625F);
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GL11.glMatrixMode(5889);
      GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      EnchantmentNameParts.getInstance().reseedRandomGenerator(this.container.xpSeed);
      int lapisAmount = this.container.getLapisAmount();

      for (int i = 0; i < 3; i++) {
         int n6 = n3 + 60;
         int n7 = n6 + 20;
         int n8 = 86;
         String string = EnchantmentNameParts.getInstance().generateNewRandomName();
         Gui.zLevel = 0.0F;
         this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
         int n9 = this.container.enchantLevels[i];
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (n9 == 0) {
            this.drawTexturedModalRect(n6, n4 + 14 + 19 * i, 0, 185, 108, 19);
         } else {
            String string2 = "" + n9;
            FontRenderer fontRenderer = this.mc.fontRenderer;
            int n10 = 6839882;
            if ((lapisAmount < i + 1 || this.mc.thePlayer.experienceLevel < n9) && !this.mc.thePlayer.capabilities.isCreativeMode()) {
               this.drawTexturedModalRect(n6, n4 + 14 + 19 * i, 0, 185, 108, 19);
               this.drawTexturedModalRect(n6 + 1, n4 + 15 + 19 * i, 16 * i, 239, 16, 16);
               fontRenderer.drawSplitString(string, n7, n4 + 16 + 19 * i, n8, (n10 & 16711422) >> 1);
               n10 = 4226832;
            } else {
               int n11 = n - (n3 + 60);
               int n12 = n2 - (n4 + 14 + 19 * i);
               if (n11 >= 0 && n12 >= 0 && n11 < 108 && n12 < 19) {
                  this.drawTexturedModalRect(n6, n4 + 14 + 19 * i, 0, 204, 108, 19);
                  n10 = 16777088;
               } else {
                  this.drawTexturedModalRect(n6, n4 + 14 + 19 * i, 0, 166, 108, 19);
               }

               this.drawTexturedModalRect(n6 + 1, n4 + 15 + 19 * i, 16 * i, 223, 16, 16);
               fontRenderer.drawSplitString(string, n7, n4 + 16 + 19 * i, n8, n10);
               n10 = 8453920;
            }

            fontRenderer = this.mc.fontRendererObj;
            fontRenderer.drawStringWithShadow(string2, n7 + 86 - fontRenderer.calculateNumber(string2), n4 + 16 + 19 * i + 7, n10);
         }
      }
   }
}
