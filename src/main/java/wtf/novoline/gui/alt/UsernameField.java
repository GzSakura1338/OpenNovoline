package wtf.novoline.gui.alt;

import com.sun.javafx.geom.Vec2d;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class UsernameField extends ProfileComponent<UsernamePanel> {
   private int maxLines;
   private String value = "";
   private final String label;
   private Vec2d size;
   private Vec2d position;
   private float hoverAnimation;

   public Vec2d getPosition() {
      return this.position;
   }

   public UsernameField(UsernamePanel t, String text2, int intValue) {
      super(t);
      this.label = text2;
      this.maxLines = intValue;
   }

   public void setSize(Vec2d vec2d) {
      this.size = vec2d;
   }

   public String getValue() {
      return this.value;
   }

   public List<String> wrapLines(CustomFontRenderer customFontRenderer, String string) {
      ArrayList arrayList = new ArrayList();
      StringBuilder stringBuilder = new StringBuilder();
      float f = 0.0F;

      for (char c : string.toCharArray()) {
         if (f + customFontRenderer.getStringWidth(c + "") >= this.size.x - 25.0) {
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

      return arrayList.subList(0, Math.min(this.maxLines, Math.max(0, arrayList.size())));
   }

   @Override
   public void draw(int n, int n2) {
      PosteramaFont.FAMILY.ofSize(25).drawString(this.label, this.position.x, this.position.y, -1, true);
      CustomFontRenderer customFontRenderer = SfMediumFont.FAMILY.ofSize(20);
      double d = this.position.y + 22.0;

      for (String string : this.wrapLines(customFontRenderer, this.value)) {
         customFontRenderer.drawString(string, this.position.x + 3.0, d, new Color(200, 200, 200).getRGB(), true);
         d += 15.0;
      }
   }

   public boolean isHovered(int n, int n2) {
      return n > this.position.x && n < this.position.x + this.size.x && n2 > this.position.y + 18.0 && n2 < this.position.y + 18.0 + this.size.y;
   }

   public void setPosition(Vec2d vec2d) {
      this.position = vec2d;
   }

   @Override
   public void update(int n, int n2) {
      if (!this.isHovered(n, n2) && !this.isActive()) {
         this.hoverAnimation = this.hoverAnimation - this.hoverAnimation * 0.04F;
      } else {
         this.hoverAnimation = this.hoverAnimation + (1.0F - this.hoverAnimation) * 0.04F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.position.x,
            this.position.y + 18.0,
            this.size.x,
            this.size.y,
            6.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.hoverAnimation)),
            this.getParent().getParent().getParent().getParent().getBounds(),
            true
         );
   }

   public Vec2d getSize() {
      return this.size;
   }

   public void setValue(String string) {
      this.value = string;
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void keyTyped(char c, int n) {
      if (this.isActive()) {
         if (n == 14) {
            if (this.value.length() != 0) {
               this.value = this.value.substring(0, this.value.length() - 1);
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
            this.value = this.value + c;
            StringBuilder stringBuilder = new StringBuilder();

            for (String string : this.wrapLines(SfMediumFont.FAMILY.ofSize(20), this.value)) {
               stringBuilder.append(string);
            }

            this.value = stringBuilder.toString();
         }
      }
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (!this.isActive()) {
         if (this.isHovered(n, n2) && n3 == 0) {
            this.setActive(!this.isActive());
         }
      } else if (n3 == 0) {
         this.setActive(false);
      }
   }
}
