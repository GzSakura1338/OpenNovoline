package cc.novoline.misc;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.render.RenderUtils;

public class GuiButtonSub3 extends GuiButton {
   private final int intValue2;
   private final CustomFontRenderer customFontRenderer;

   public int getNumber2() {
      return this.intValue2;
   }

   @Override
   public void playPressSound(@NotNull SoundHandler soundHandler) {
      super.playPressSound(soundHandler);
   }

   public GuiButtonSub3(String displayString, int id, int doubleValue2, int doubleValue, int intValue, int yPosition, int intValue2, @NotNull CustomFontRenderer customFontRenderer) {
      super(id, doubleValue2, doubleValue, intValue, yPosition, displayString);
      this.intValue2 = intValue2;
      this.customFontRenderer = customFontRenderer;
   }

   @Override
   public void drawButton(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         double d = this.doubleValue2;
         double d2 = this.doubleValue;
         int n3 = this.intValue;
         int n4 = this.yPosition;
         this.hovered = n >= d && n2 >= d2 && n < d + n3 && n2 < d2 + n4;
         int n5 = this.hovered ? 150 : 120;
         RenderUtils.drawRoundedRectF((float)((int)d), (float)((int)d2 + 1), (float)n3, (float)n4, 0.0F, new Color(0, 0, 0, n5));
         this.mouseDragged(minecraft, n, n2);
         this.customFontRenderer
            .drawString(
               this.displayString,
               (int)d + (n3 - this.customFontRenderer.getStringWidth(this.displayString)) / 2.0F,
               (int)d2 + 2 + (n4 - this.customFontRenderer.getHeight()) / 2.0F,
               new Color(198, 198, 198).getRGB(),
               false
            );
      }
   }

   public GuiButtonSub3(String displayString, int id, int doubleValue2, int doubleValue, int intValue2, @NotNull CustomFontRenderer customFontRenderer) {
      this(displayString, id, doubleValue2, doubleValue, 200, 20, intValue2, customFontRenderer);
   }
}
