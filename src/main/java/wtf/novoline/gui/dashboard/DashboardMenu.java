package wtf.novoline.gui.dashboard;

import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.font.Verdana20;
import java.awt.Color;

public class DashboardMenu {
   private double doubleValue;
   private double doubleValue2;
   private boolean dragging;
   private double doubleValue3;
   private double doubleValue4;
   private String text = "";
   private double doubleValue5;
   private Timer timer = new Timer();

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2, int n3, int n4) {
      this.doubleValue5 = d;
      this.doubleValue = d2;
      this.doubleValue2 = d4;
      this.doubleValue3 = d3;
      RenderUtils.drawRect(d, d2, d + d4, d2 + d3, n);
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + d4 - 1.0, d2 + d3 - 1.0, n2);
      Verdana20.FONT
         .drawString(
            Verdana20.FONT.trimToWidth(this.text + (this.dragging ? "..." : ""), (int)d4 / 2 - 15, true), d + 3.0, d2 + 3.0, -1, true
         );
   }

   public void keyTyped(char c, int n) {
      if (this.dragging) {
         if (n == 14) {
            if (this.text.length() != 0) {
               this.text = this.text.substring(0, this.text.length() - 1);
            }
         } else if (n == 1 || n == 28) {
            this.dragging = false;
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
            this.text = this.text + c;
         }
      }
   }

   public boolean isHeaderHovered(int n, int n2) {
      return n >= this.doubleValue5 + 3.5
         && n <= this.doubleValue5 + 3.0 + this.doubleValue4 + 2.0 + this.doubleValue4
         && n2 >= this.doubleValue + this.doubleValue3 - 18.0
         && n2 <= this.doubleValue + this.doubleValue3 - 3.0;
   }

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2) {
      this.doubleValue5 = d;
      this.doubleValue = d2;
      this.doubleValue2 = d4;
      this.doubleValue3 = d3;
      RenderUtils.drawRect(
         d, d2, d + d4, d2 + d3, this.isHovered(n, n2) ? new Color(58, 58, 58).getRGB() : new Color(38, 38, 38).getRGB()
      );
      RenderUtils.drawRect(d + 0.5, d2 + 0.5, d + d4 - 0.5, d2 + d3 - 0.5, new Color(15, 15, 15).getRGB());
      Verdana20.FONT
         .drawString(
            Verdana20.FONT.trimToWidth(this.text + (this.dragging ? "..." : ""), (int)d4 / 2 - 15, true), d + 3.0, d2 + 3.0, -1, true
         );
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n == 0) {
         if (this.isHeaderHovered(n2, n3)) {
            this.dragging = !this.dragging;
         } else {
            this.dragging = false;
         }
      }
   }

   public void handleAmount(double d, double d2, double d3, double d4, double d5, int n, int n2) {
      this.doubleValue5 = d;
      this.doubleValue = d2;
      this.doubleValue2 = d4;
      this.doubleValue3 = d3;
      this.doubleValue4 = d5;
      RenderUtils.drawRect(
         d + 3.5,
         d2 + d3 - 18.0,
         d + 3.0 + d5 + 2.0 + d5,
         d2 + d3 - 3.0,
         this.isHeaderHovered(n, n2) ? new Color(58, 58, 58).getRGB() : new Color(38, 38, 38).getRGB()
      );
      RenderUtils.drawRect(d + 4.0, d2 + d3 - 17.5, d + 3.0 + d5 + 2.0 + d5 - 0.5, d2 + d3 - 3.5, new Color(15, 15, 15).getRGB());
      Verdana20.FONT
         .drawString(
            Verdana20.FONT.trimToWidth(this.text + (this.dragging ? "..." : ""), (int)d5 * 2 - 15, true), d + 6.0, d2 + d3 - 15.0, -1, true
         );
   }

   public String getText() {
      return this.text;
   }

   public void handleNumber2(int n, int n2, int n3) {
      if (n == 0) {
         if (this.isHovered(n2, n3)) {
            this.dragging = !this.dragging;
         } else {
            this.dragging = false;
         }
      }
   }

   public boolean isHovered(int n, int n2) {
      return n >= this.doubleValue5
         && n <= this.doubleValue5 + this.doubleValue2
         && n2 >= this.doubleValue
         && n2 <= this.doubleValue + this.doubleValue3;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public void setText(String string) {
      this.text = string;
   }
}
