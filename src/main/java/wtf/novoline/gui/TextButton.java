package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.utils.render.RenderUtils;

public class TextButton {
   private final float top;
   private final float left;
   private final float right;
   private final String text;
   private final int color;
   private CustomFontRenderer font = SfMediumFont.FAMILY.ofSize(20);
   private final float bottom;

   public void playPressSound(@NotNull SoundHandler soundHandler) {
      soundHandler.playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
   }

   public float getRight() {
      return this.right;
   }

   public void draw(int n, int n2) {
      RenderUtils.drawRect(this.left, this.top, this.right, this.bottom, this.color);
      this.font
         .drawString(
            this.text,
            this.left + (this.right - this.left) / 2.0F - this.font.getStringWidth(this.text) / 2,
            this.top + (this.bottom - this.top) / 2.0F - 3.0F,
            this.isHovered(n, n2) ? 16777215 : new Color(16777215).darker().getRGB(),
            true
         );
   }

   public boolean isHovered(int n, int n2) {
      return n >= this.left && n <= this.right && n2 >= this.top && n2 <= this.bottom;
   }

   public float getTop() {
      return this.top;
   }

   public float getBottom() {
      return this.bottom;
   }

   public float getLeft() {
      return this.left;
   }

   public TextButton(String text, float left, float top, float right, float bottom, int color) {
      this.left = left;
      this.right = right;
      this.top = top;
      this.bottom = bottom;
      this.text = text;
      this.color = color;
   }
}
