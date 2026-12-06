package net.minecraft.client.gui.achievement;

import java.io.IOException;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiAchievements extends GuiScreen implements IProgressMeter {
   private static final int minDisplayColumn = AchievementList.minDisplayColumn * 24 - 112;
   private static final int minDisplayRow = AchievementList.minDisplayRow * 24 - 112;
   private static final int maxDisplayColumn = AchievementList.maxDisplayColumn * 24 - 77;
   private static final int maxDisplayRow = AchievementList.maxDisplayRow * 24 - 77;
   private static final ResourceLocation ACHIEVEMENT_BACKGROUND = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   public double targetDisplayY;
   private int dragState;
   public double displayX;
   public int lastMouseX;
   public double displayY;
   public float scale;
   public int lastMouseY;
   public GuiScreen parentScreen;
   private StatFileWriter statFileWriter;
   public int guiWidth = 256;
   public int guiHeight = 202;
   private boolean loadingAchievements;
   public double prevDisplayX;
   public double targetDisplayX;
   public double prevDisplayY;

   public void drawTitle() {
      int n = (this.width - this.guiWidth) / 2;
      int n2 = (this.height - this.guiHeight) / 2;
      this.fontRendererObj.drawString(I18n.format("gui.achievements"), n + 15, n2 + 5, 4210752);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return !this.loadingAchievements;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (!this.loadingAchievements && guiButton.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   @Override
   public void doneLoading() {
      if (this.loadingAchievements) {
         this.loadingAchievements = false;
      }
   }

   @Override
   public void initGui() {
      this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
      this.buttonList.clear();
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.format("gui.done")));
   }

   @Override
   public void updateScreen() {
      if (!this.loadingAchievements) {
         this.prevDisplayX = this.displayX;
         this.prevDisplayY = this.displayY;
         double d = this.targetDisplayX - this.displayX;
         double d2 = this.targetDisplayY - this.displayY;
         if (d * d + d2 * d2 < 4.0) {
            this.displayX += d;
            this.displayY += d2;
         } else {
            this.displayX += d * 0.85;
            this.displayY += d2 * 0.85;
         }
      }
   }

   public void drawAchievementScreen(int n, int n2, float f) {
      int n3 = MathHelper.floor_double(this.prevDisplayX + (this.displayX - this.prevDisplayX) * f);
      int n4 = MathHelper.floor_double(this.prevDisplayY + (this.displayY - this.prevDisplayY) * f);
      if (n3 < minDisplayColumn) {
         n3 = minDisplayColumn;
      }

      if (n4 < minDisplayRow) {
         n4 = minDisplayRow;
      }

      if (n3 >= maxDisplayColumn) {
         n3 = maxDisplayColumn - 1;
      }

      if (n4 >= maxDisplayRow) {
         n4 = maxDisplayRow - 1;
      }

      int n5 = (this.width - this.guiWidth) / 2;
      int n6 = (this.height - this.guiHeight) / 2;
      int n7 = n5 + 16;
      int n8 = n6 + 17;
      Gui.zLevel = 0.0F;
      GlStateManager.depthFunc(518);
      GL11.glPushMatrix();
      GL11.glTranslatef(n7, n8, -200.0F);
      GL11.glScalef(1.0F / this.scale, 1.0F / this.scale, 0.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      int n9 = n3 + 288 >> 4;
      int n10 = n4 + 288 >> 4;
      int n11 = (n3 + 288) % 16;
      int n12 = (n4 + 288) % 16;
      Random random = new Random();
      float f2 = 16.0F / this.scale;
      float f3 = 16.0F / this.scale;

      for (int i = 0; i * f2 - n12 < 155.0F; i++) {
         float f4 = 0.6F - (n10 + i) / 25.0F * 0.3F;
         GlStateManager.color(f4, f4, f4, 1.0F);

         for (int j = 0; j * f3 - n11 < 224.0F; j++) {
            random.setSeed(this.mc.getSession().getPlayerID().hashCode() + n9 + j + (n10 + i) * 16);
            int n13 = random.nextInt(1 + n10 + i) + (n10 + i) / 2;
            TextureAtlasSprite textureAtlasSprite = this.getBlockTexture(Blocks.sand);
            if (n13 > 37 || n10 + i == 35) {
               Block block = Blocks.bedrock;
               textureAtlasSprite = this.getBlockTexture(block);
            } else if (n13 == 22) {
               if (random.nextInt(2) == 0) {
                  textureAtlasSprite = this.getBlockTexture(Blocks.diamond_ore);
               } else {
                  textureAtlasSprite = this.getBlockTexture(Blocks.redstone_ore);
               }
            } else if (n13 == 10) {
               textureAtlasSprite = this.getBlockTexture(Blocks.iron_ore);
            } else if (n13 == 8) {
               textureAtlasSprite = this.getBlockTexture(Blocks.coal_ore);
            } else if (n13 > 4) {
               textureAtlasSprite = this.getBlockTexture(Blocks.stone);
            } else if (n13 > 0) {
               textureAtlasSprite = this.getBlockTexture(Blocks.dirt);
            }

            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModalRect(j * 16 - n11, i * 16 - n12, textureAtlasSprite, 16, 16);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);

      for (int k = 0; k < AchievementList.achievementList.size(); k++) {
         Achievement achievement = (Achievement)AchievementList.achievementList.get(k);
         if (achievement.parentAchievement != null) {
            int n14 = achievement.displayColumn * 24 - n3 + 11;
            int n15 = achievement.displayRow * 24 - n4 + 11;
            int n16 = achievement.parentAchievement.displayColumn * 24 - n3 + 11;
            int n17 = achievement.parentAchievement.displayRow * 24 - n4 + 11;
            boolean flag = this.statFileWriter.hasAchievementUnlocked(achievement);
            boolean flag3 = this.statFileWriter.canUnlockAchievement(achievement);
            int n18 = this.statFileWriter.getDistanceToUnlock(achievement);
            if (n18 <= 4) {
               int n19 = -16777216;
               if (flag) {
                  n19 = -6250336;
               } else if (flag3) {
                  n19 = -16711936;
               }

               this.drawHorizontalLine(n14, n16, n15, n19);
               this.drawVerticalLine(n16, n15, n17, n19);
               if (n14 > n16) {
                  this.drawTexturedModalRect(n14 - 11 - 7, n15 - 5, 114, 234, 7, 11);
               } else if (n14 < n16) {
                  this.drawTexturedModalRect(n14 + 11, n15 - 5, 107, 234, 7, 11);
               } else if (n15 > n17) {
                  this.drawTexturedModalRect(n14 - 5, n15 - 11 - 7, 96, 234, 11, 7);
               } else if (n15 < n17) {
                  this.drawTexturedModalRect(n14 - 5, n15 + 11, 96, 241, 11, 7);
               }
            }
         }
      }

      Achievement achievement2 = null;
      float f5 = (n - n7) * this.scale;
      float f6 = (n2 - n8) * this.scale;
      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for (int l = 0; l < AchievementList.achievementList.size(); l++) {
         Achievement achievement3 = (Achievement)AchievementList.achievementList.get(l);
         int n20 = achievement3.displayColumn * 24 - n3;
         int n21 = achievement3.displayRow * 24 - n4;
         if (n20 >= -24 && n21 >= -24 && n20 <= 224.0F * this.scale && n21 <= 155.0F * this.scale) {
            int n22 = this.statFileWriter.getDistanceToUnlock(achievement3);
            if (this.statFileWriter.hasAchievementUnlocked(achievement3)) {
               float f7 = 0.75F;
               GlStateManager.color(f7, f7, f7, 1.0F);
            } else if (this.statFileWriter.canUnlockAchievement(achievement3)) {
               float f8 = 1.0F;
               GlStateManager.color(f8, f8, f8, 1.0F);
            } else if (n22 < 3) {
               float f9 = 0.3F;
               GlStateManager.color(f9, f9, f9, 1.0F);
            } else if (n22 == 3) {
               float f10 = 0.2F;
               GlStateManager.color(f10, f10, f10, 1.0F);
            } else {
               if (n22 != 4) {
                  continue;
               }

               float f11 = 0.1F;
               GlStateManager.color(f11, f11, f11, 1.0F);
            }

            this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
            if (achievement3.getSpecial()) {
               this.drawTexturedModalRect(n20 - 2, n21 - 2, 26, 202, 26, 26);
            } else {
               this.drawTexturedModalRect(n20 - 2, n21 - 2, 0, 202, 26, 26);
            }

            if (!this.statFileWriter.canUnlockAchievement(achievement3)) {
               float f12 = 0.1F;
               GlStateManager.color(f12, f12, f12, 1.0F);
               this.itemRender.isNotRenderingEffectsInGUI(false);
            }

            GlStateManager.enableLighting();
            GlStateManager.enableCull();
            this.itemRender.handleItemStack(achievement3.theItemStack, n20 + 3, n21 + 3);
            GlStateManager.blendFunc(770, 771);
            GlStateManager.disableLighting();
            if (!this.statFileWriter.canUnlockAchievement(achievement3)) {
               this.itemRender.isNotRenderingEffectsInGUI(true);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (f5 >= n20 && f5 <= n20 + 22 && f6 >= n21 && f6 <= n21 + 22) {
               achievement2 = achievement3;
            }
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GL11.glPopMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
      this.drawTexturedModalRect(n5, n6, 0, 0, this.guiWidth, this.guiHeight);
      Gui.zLevel = 0.0F;
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      super.drawScreen(n, n2, f);
      if (achievement2 != null) {
         String string = achievement2.getStatName().getUnformattedText();
         String description = achievement2.getDescription();
         int n23 = n + 12;
         int n24 = n2 - 4;
         int n25 = this.statFileWriter.getDistanceToUnlock(achievement2);
         if (this.statFileWriter.canUnlockAchievement(achievement2)) {
            int n26 = Math.max(this.fontRendererObj.calculateNumber(string), 120);
            int n27 = this.fontRendererObj.splitStringWidth(description, n26);
            if (this.statFileWriter.hasAchievementUnlocked(achievement2)) {
               n27 += 12;
            }

            this.drawGradientRect(n23 - 3, n24 - 3, n23 + n26 + 3, n24 + n27 + 3 + 12, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(description, n23, n24 + 12, n26, -6250336);
            if (this.statFileWriter.hasAchievementUnlocked(achievement2)) {
               this.fontRendererObj.drawStringWithShadow(I18n.format("achievement.taken"), n23, n24 + n27 + 4, -7302913);
            }
         } else if (n25 == 3) {
            string = I18n.format("achievement.unknown");
            int n28 = Math.max(this.fontRendererObj.calculateNumber(string), 120);
            String unformattedText = new ChatComponentTranslation("achievement.requires", achievement2.parentAchievement.getStatName()).getUnformattedText();
            int n29 = this.fontRendererObj.splitStringWidth(unformattedText, n28);
            this.drawGradientRect(n23 - 3, n24 - 3, n23 + n28 + 3, n24 + n29 + 12 + 3, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(unformattedText, n23, n24 + 12, n28, -9416624);
         } else if (n25 < 3) {
            int n30 = Math.max(this.fontRendererObj.calculateNumber(string), 120);
            String string4 = new ChatComponentTranslation("achievement.requires", achievement2.parentAchievement.getStatName()).getUnformattedText();
            int n31 = this.fontRendererObj.splitStringWidth(string4, n30);
            this.drawGradientRect(n23 - 3, n24 - 3, n23 + n30 + 3, n24 + n31 + 12 + 3, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(string4, n23, n24 + 12, n30, -9416624);
         } else {
            string = null;
         }

         if (string != null) {
            this.fontRendererObj
               .drawStringWithShadow(
                  string,
                  n23,
                  n24,
                  this.statFileWriter.canUnlockAchievement(achievement2) ? (achievement2.getSpecial() ? -128 : -1) : (achievement2.getSpecial() ? -8355776 : -8355712)
               );
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
   }

   private TextureAtlasSprite getBlockTexture(Block block) {
      return Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(block.getDefaultState());
   }

   public GuiAchievements(GuiScreen parentScreen, StatFileWriter statFileWriter) {
      this.scale = 1.0F;
      this.loadingAchievements = true;
      this.parentScreen = parentScreen;
      this.statFileWriter = statFileWriter;
      int n = 141;
      int n2 = 141;
      this.prevDisplayX = this.displayX = this.targetDisplayX = AchievementList.openInventory.displayColumn * 24 - n / 2 - 12;
      this.prevDisplayY = this.displayY = this.targetDisplayY = AchievementList.openInventory.displayRow * 24 - n2 / 2;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (n == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen(null);
         this.mc.setIngameFocus();
      } else {
         super.keyTyped(c, n);
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      if (this.loadingAchievements) {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
         this.drawCenteredString(
            this.fontRendererObj,
            lanSearchStates[(int)(Sys.getTime() * 1000L / Sys.getTimerResolution() / 150L % lanSearchStates.length)],
            this.width / 2,
            this.height / 2 + this.fontRendererObj.getHeight() * 2,
            16777215
         );
      } else {
         if (Mouse.isButtonDown(0)) {
            int n3 = (this.width - this.guiWidth) / 2;
            int n4 = (this.height - this.guiHeight) / 2;
            int n5 = n3 + 8;
            int n6 = n4 + 17;
            if ((this.dragState == 0 || this.dragState == 1) && n >= n5 && n < n5 + 224 && n2 >= n6 && n2 < n6 + 155) {
               if (this.dragState == 0) {
                  this.dragState = 1;
               } else {
                  this.displayX = this.displayX - (n - this.lastMouseX) * this.scale;
                  this.displayY = this.displayY - (n2 - this.lastMouseY) * this.scale;
                  this.targetDisplayX = this.prevDisplayX = this.displayX;
                  this.targetDisplayY = this.prevDisplayY = this.displayY;
               }

               this.lastMouseX = n;
               this.lastMouseY = n2;
            }
         } else {
            this.dragState = 0;
         }

         int dWheel = Mouse.getDWheel();
         float f2 = this.scale;
         if (dWheel < 0) {
            this.scale += 0.25F;
         } else if (dWheel > 0) {
            this.scale -= 0.25F;
         }

         this.scale = MathHelper.clamp_float(this.scale, 1.0F, 2.0F);
         if (this.scale != f2) {
            float f3 = f2 * this.guiWidth;
            float f4 = f2 * this.guiHeight;
            float f5 = this.scale * this.guiWidth;
            float f6 = this.scale * this.guiHeight;
            this.displayX -= (f5 - f3) * 0.5F;
            this.displayY -= (f6 - f4) * 0.5F;
            this.targetDisplayX = this.prevDisplayX = this.displayX;
            this.targetDisplayY = this.prevDisplayY = this.displayY;
         }

         if (this.targetDisplayX < minDisplayColumn) {
            this.targetDisplayX = minDisplayColumn;
         }

         if (this.targetDisplayY < minDisplayRow) {
            this.targetDisplayY = minDisplayRow;
         }

         if (this.targetDisplayX >= maxDisplayColumn) {
            this.targetDisplayX = maxDisplayColumn - 1;
         }

         if (this.targetDisplayY >= maxDisplayRow) {
            this.targetDisplayY = maxDisplayRow - 1;
         }

         this.drawDefaultBackground();
         this.drawAchievementScreen(n, n2, f);
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         this.drawTitle();
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
      }
   }
}
