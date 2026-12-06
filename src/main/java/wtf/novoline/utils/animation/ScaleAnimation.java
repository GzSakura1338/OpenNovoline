package wtf.novoline.utils.animation;

import org.lwjgl.opengl.GL11;
import wtf.novoline.utils.Stopwatch;

public class ScaleAnimation {
   private Stopwatch timer = new Stopwatch();
   private boolean pulsing;
   private boolean growing;
   private double startScale;
   private double scale;

   public void setScale(double d) {
      this.scale = d;
   }

   public double getScale() {
      return this.scale;
   }

   public void pulse() {
      this.timer.reset();
      this.growing = true;
      this.pulsing = true;
   }

   public void render(double d, double d2, double d3, Runnable runnable, long l) {
      if (this.pulsing) {
         if (this.growing) {
            this.scale = 1.0 + this.timer.progress(l, d3);
            if (this.scale >= 1.0 + d3) {
               this.timer.reset();
               this.growing = false;
            }
         } else {
            this.scale = 1.0 + d3 - this.timer.progress(l, 1.0 + d3);
         }
      } else if (this.growing) {
         this.scale = this.startScale + this.timer.progress(l, 1.0 + d3 - this.startScale);
         if (this.scale >= 1.0 + d3) {
            this.timer.reset();
            this.growing = false;
         }
      } else {
         this.scale = 1.0 + d3 - this.timer.progress(l, d3);
      }

      GL11.glPushMatrix();
      GL11.glTranslated(d, d2, 0.0);
      GL11.glScaled(this.scale, this.scale, 1.0);
      GL11.glTranslated(-d, -d2, 0.0);
      runnable.run();
      GL11.glPopMatrix();
   }

   public void render(double d, double d2, double d3, Runnable runnable, long l, long l2) {
      if (this.pulsing) {
         if (this.growing) {
            this.scale = 1.0 + this.timer.progress(l2, d3);
            if (this.scale >= 1.0 + d3) {
               this.timer.reset();
               this.growing = false;
            }
         } else {
            this.scale = 1.0 + d3 - this.timer.progress(l2, 1.0 + d3);
         }
      } else if (this.growing) {
         this.scale = this.startScale + this.timer.progress(l, 1.0 + d3 - this.startScale);
         if (this.scale >= 1.0 + d3) {
            this.timer.reset();
            this.growing = false;
         }
      } else {
         this.scale = 1.0 + d3 - this.timer.progress(l, d3);
      }

      GL11.glPushMatrix();
      GL11.glTranslated(d, d2, 0.0);
      GL11.glScaled(this.scale, this.scale, 1.0);
      GL11.glTranslated(-d, -d2, 0.0);
      runnable.run();
      GL11.glPopMatrix();
   }

   public void start(double d) {
      this.timer.reset();
      this.startScale = d;
      this.scale = d;
      this.growing = true;
      this.pulsing = false;
   }

   public boolean isGrowing() {
      return this.growing;
   }

   public boolean isPulsing() {
      return this.pulsing;
   }
}
