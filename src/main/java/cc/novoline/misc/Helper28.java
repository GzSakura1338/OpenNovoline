package cc.novoline.misc;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;

public class Helper28 {
   private double doubleValue;
   private double doubleValue2;
   private boolean flag;
   private String text;
   private int intValue;
   private double doubleValue3;
   private double doubleValue4;
   private int intValue2 = Color.WHITE.getRGB();

   public void handleAmount(float f, float f2) {
      this.doubleValue2 = f;
      this.doubleValue4 = f2;
   }

   public void handleMinecraft(Minecraft minecraft, int n, int n2, float f) {
      this.flag = n >= this.doubleValue2
         && n2 >= this.doubleValue4
         && n < this.doubleValue2 + this.doubleValue3
         && n2 < this.doubleValue4 + this.doubleValue;
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw((float)this.doubleValue2, (float)this.doubleValue4, this.doubleValue3, this.doubleValue, f, 3.5, new Color(this.intValue), false);
      if (this.flag) {
         this.intValue2 = new Color(this.intValue2).brighter().getRGB();
      }

      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
      customFontRenderer.drawOutlinedString(
         this.text,
         (float)this.doubleValue2 + this.doubleValue3 / 2.0 - customFontRenderer.getStringWidth(this.text) / 2 + 2.0,
         (float)this.doubleValue4 + this.doubleValue / 2.0 - customFontRenderer.getHeight() / 2,
         this.intValue2,
         1.5F
      );
   }

   public void setNumber(int n) {
      this.intValue = n;
   }

   public void setAmount2(double d) {
      this.doubleValue2 = d;
   }

   public Helper28(int doubleValue2, int doubleValue4, int doubleValue3, int doubleValue, String text) {
      this.doubleValue2 = doubleValue2;
      this.doubleValue4 = doubleValue4;
      this.doubleValue3 = doubleValue3;
      this.doubleValue = doubleValue;
      this.text = text;
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue2
         && n2 >= this.doubleValue4
         && n < this.doubleValue2 + this.doubleValue3
         && n2 < this.doubleValue4 + this.doubleValue;
   }

   public void setNumber2(int n) {
      this.intValue2 = n;
   }

   public void run() {
      Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
   }

   public void handleMinecraft(Minecraft minecraft, int n, int n2, float f, Color color, Color color2) {
      this.flag = n >= this.doubleValue2
         && n2 >= this.doubleValue4
         && n < this.doubleValue2 + this.doubleValue3
         && n2 < this.doubleValue4 + this.doubleValue;
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw((float)this.doubleValue2, (float)this.doubleValue4, this.doubleValue3, this.doubleValue, f, 4.0, color, false);
      if (this.flag) {
         color2 = color2.brighter();
      }

      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
      customFontRenderer.drawCenteredString(
         this.text,
         (float)this.doubleValue2 + this.doubleValue3 / 2.0,
         (float)this.doubleValue4 + this.doubleValue / 2.0 - customFontRenderer.getHeight() / 2,
         color2.getRGB(),
         true
      );
   }

   public String getText() {
      return this.text;
   }

   public void setAmount(double d) {
      this.doubleValue4 = d;
   }

   public void setText(String string) {
      this.text = string;
   }
}
