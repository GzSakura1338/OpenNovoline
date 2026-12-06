package wtf.novoline.gui.alt;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import javax.vecmath.Vector2d;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class CookieFileField extends ProfileComponent<CookieLoginPanel> {
   private final String text;
   private float floatValue3;
   private String text2 = "";
   private int intValue;
   private Vector2d vector2d;
   private Vector2d vector2d2;

   public List<String> computeList(CustomFontRenderer customFontRenderer, String string) {
      ArrayList arrayList = new ArrayList();
      StringBuilder stringBuilder = new StringBuilder();
      float f = 0.0F;

      for (char c : string.toCharArray()) {
         if (f + customFontRenderer.getStringWidth(c + "") >= this.vector2d2.x - 25.0) {
            arrayList.add(stringBuilder.toString() + c);
            stringBuilder = new StringBuilder(c);
            f = 0.0F;
         } else {
            stringBuilder.append(c);
         }

         f += customFontRenderer.getStringWidth(c + "");
      }

      if (!stringBuilder.toString().isEmpty()) {
         arrayList.add(stringBuilder.toString());
      }

      return arrayList.subList(0, Math.min(this.intValue, Math.max(0, arrayList.size())));
   }

   public void setText(String string) {
      this.text2 = string;
   }

   @Override
   public void draw(int n, int n2) {
      PosteramaFont.FAMILY.ofSize(25).drawString(this.text, this.vector2d.x, this.vector2d.y, -1, true);
      CustomFontRenderer customFontRenderer = SfMediumFont.FAMILY.ofSize(20);
      double d = this.vector2d.y + 22.0;

      for (String string : this.computeList(customFontRenderer, this.text2)) {
         customFontRenderer.drawString(string, this.vector2d.x + 3.0, d, new Color(200, 200, 200).getRGB(), true);
         d += 15.0;
      }
   }

   public CookieFileField(CookieLoginPanel t, String text, int intValue) {
      super(t);
      this.text = text;
      this.intValue = intValue;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (!this.isActive()) {
         if (this.checkNumber(n, n2) && n3 == 0) {
            this.setActive(!this.isActive());
         }
      } else if (n3 == 0) {
         this.setActive(false);
      }
   }

   public void setVector2d2(Vector2d vector2d) {
      this.vector2d = vector2d;
   }

   @Override
   public void keyTyped(char c, int n) {
      if (this.isActive()) {
         if (n == 14) {
            if (this.text2.length() != 0) {
               this.text2 = this.text2.substring(0, this.text2.length() - 1);
            }
         } else if (n == 1 || n == 28) {
            this.setActive(false);
         } else if (n != 14
            && n != 219
            && n != 157
            && n != 29
            && n != 54
            && n != 42
            && n != 15
            && n != 58
            && n != 211
            && n != 199
            && n != 210
            && n != 200
            && n != 208
            && n != 205
            && n != 203
            && n != 56
            && n != 184
            && n != 197
            && n != 70
            && n != 207
            && n != 201
            && n != 209
            && n != 221
            && n != 59
            && n != 60
            && n != 61
            && n != 62
            && n != 63
            && n != 64
            && n != 65
            && n != 66
            && n != 67
            && n != 68
            && n != 87
            && n != 88) {
            this.text2 = this.text2 + c;
            StringBuilder stringBuilder = new StringBuilder();

            for (String string : this.computeList(SfMediumFont.FAMILY.ofSize(20), this.text2)) {
               stringBuilder.append(string);
            }

            this.text2 = stringBuilder.toString();
         }
      }
   }

   @Override
   public void update(int n, int n2) {
      if (!this.checkNumber(n, n2) && !this.isActive()) {
         this.floatValue3 = this.floatValue3 - this.floatValue3 * 0.04F;
      } else {
         this.floatValue3 = this.floatValue3 + (1.0F - this.floatValue3) * 0.04F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.vector2d.x,
            this.vector2d.y + 18.0,
            this.vector2d2.x,
            this.vector2d2.y,
            6.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.floatValue3)),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   public void setVector2d(Vector2d vector2d) {
      this.vector2d2 = vector2d;
   }

   public Vector2d getVector2d() {
      return this.vector2d2;
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.vector2d.x
         && n < this.vector2d.x + this.vector2d2.x
         && n2 > this.vector2d.y + 18.0
         && n2 < this.vector2d.y + 18.0 + this.vector2d2.y;
   }

   public Vector2d getVector2d2() {
      return this.vector2d;
   }

   public String getText() {
      return this.text2;
   }
}
