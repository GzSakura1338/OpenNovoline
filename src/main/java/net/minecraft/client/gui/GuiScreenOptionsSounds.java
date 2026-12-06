package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.checkerframework.checker.nullness.qual.NonNull;

public class GuiScreenOptionsSounds extends GuiScreen {
   public String screenTitle = "Options";
   private final GuiScreen parentScreen;
   private final GameSettings game_settings_4;
   private String offLabel;

   @Override
   public void initGui() {
      int n = 0;
      this.screenTitle = I18n.format("options.sounds.title");
      this.offLabel = I18n.format("options.off");
      this.buttonList
         .add(
            new GuiScreenOptionsSounds.Button(
               SoundCategory.MASTER.getCategoryId(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), SoundCategory.MASTER, true
            )
         );
      n += 2;

      for (SoundCategory soundCategory : SoundCategory.values()) {
         if (soundCategory != SoundCategory.MASTER) {
            this.buttonList
               .add(
                  new GuiScreenOptionsSounds.Button(
                     soundCategory.getCategoryId(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), soundCategory, false
                  )
               );
            n++;
         }
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done")));
   }

   public String getSoundVolume(SoundCategory soundCategory) {
      float f = this.game_settings_4.getSoundLevel(soundCategory);
      return f == 0.0F ? this.offLabel : (int)(f * 100.0F) + "%";
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 15, 16777215);
      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled && guiButton.id == 200) {
         this.mc.gameSettings.saveOptions();
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   public GuiScreenOptionsSounds(GuiScreen parentScreen, GameSettings game_settings_4) {
      this.parentScreen = parentScreen;
      this.game_settings_4 = game_settings_4;
   }

   public static GameSettings game_settings_4Of(GuiScreenOptionsSounds guiScreenOptionsSounds) {
      return guiScreenOptionsSounds.game_settings_4;
   }

   public class Button extends GuiButton {
      private final String categoryName;
      public float sliderValue = 1.0F;
      private final SoundCategory soundCategory;
      public boolean dragging;

      @Override
      public void mouseDragged(Minecraft minecraft, int n, int n2) {
         if (this.visible) {
            if (this.dragging) {
               this.sliderValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
               this.sliderValue = MathHelper.clamp_float(this.sliderValue, 0.0F, 1.0F);
               minecraft.gameSettings.setSoundLevel(this.soundCategory, this.sliderValue);
               minecraft.gameSettings.saveOptions();
               this.displayString = this.categoryName + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.soundCategory);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderValue * (this.intValue - 8)), (int)this.doubleValue, 0, 66, 4, 20);
            this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderValue * (this.intValue - 8)) + 4, (int)this.doubleValue, 196, 66, 4, 20);
         }
      }

      @Override
      public int getHoverState(boolean flag) {
         return 0;
      }

      @Override
      public void mouseReleased(int n, int n2) {
         if (this.dragging) {
            if (this.soundCategory != SoundCategory.MASTER) {
               GuiScreenOptionsSounds.game_settings_4Of(GuiScreenOptionsSounds.this).getSoundLevel(this.soundCategory);
            }

            GuiScreenOptionsSounds.this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
         }

         this.dragging = false;
      }

      public Button(int id, int doubleValue2, int doubleValue, SoundCategory soundCategory, boolean flag) {
         super(id, doubleValue2, doubleValue, flag ? 310 : 150, 20, "");
         this.soundCategory = soundCategory;
         this.categoryName = I18n.format("soundCategory." + soundCategory.getCategoryName());
         this.displayString = this.categoryName + ": " + GuiScreenOptionsSounds.this.getSoundVolume(soundCategory);
         this.sliderValue = GuiScreenOptionsSounds.game_settings_4Of(GuiScreenOptionsSounds.this).getSoundLevel(soundCategory);
      }

      @Override
      public boolean mousePressed(Minecraft minecraft, int n, int n2) {
         if (super.mousePressed(minecraft, n, n2)) {
            this.sliderValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
            this.sliderValue = MathHelper.clamp_float(this.sliderValue, 0.0F, 1.0F);
            minecraft.gameSettings.setSoundLevel(this.soundCategory, this.sliderValue);
            minecraft.gameSettings.saveOptions();
            this.displayString = this.categoryName + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.soundCategory);
            this.dragging = true;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void playPressSound(@NonNull SoundHandler soundHandler) {
      }
   }
}
