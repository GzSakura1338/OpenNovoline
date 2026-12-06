package wtf.novoline.utils.render;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.MathHelper;
import wtf.novoline.utils.Stopwatch;

public class Particle {
   public final ParticleSystem particleSystem;
   public double doubleValue;
   public Stopwatch stopwatch;
   public Stopwatch stopwatch2;
   public double doubleValue2;
   public double doubleValue3;
   public long longValue;
   public double doubleValue4;
   public double doubleValue5;
   public double doubleValue6;
   public int intValue;
   public double doubleValue7;
   public long longValue2;
   public double doubleValue8;

   public Particle(ParticleSystem particleSystem, double doubleValue7, double doubleValue5, double doubleValue2) {
      this.particleSystem = particleSystem;
      this.stopwatch = new Stopwatch();
      this.stopwatch2 = new Stopwatch();
      this.doubleValue7 = doubleValue7;
      this.doubleValue5 = doubleValue5;
      this.doubleValue4 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.doubleValue8 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.intValue = Colors.getHudColor((long)ThreadLocalRandom.current().nextInt());
      this.doubleValue3 = this.doubleValue = MathHelper.calculateAmount(3.0, 5.0);
      this.doubleValue6 = MathHelper.calculateAmount(36.0, 54.0);
      this.doubleValue2 = doubleValue2;
      this.stopwatch.reset();
      this.stopwatch2.reset();
      this.longValue = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(800, 1600), 100.0);
      this.longValue2 = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(1600, 2100), 100.0);
   }

   public Particle(ParticleSystem particleSystem, double doubleValue7, double doubleValue5, int n, int n2, double doubleValue2) {
      this.particleSystem = particleSystem;
      this.stopwatch = new Stopwatch();
      this.stopwatch2 = new Stopwatch();
      this.doubleValue7 = doubleValue7;
      this.doubleValue5 = doubleValue5;
      this.doubleValue4 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.doubleValue8 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.intValue = Colors.fade(n, n2, (long)ThreadLocalRandom.current().nextInt());
      this.doubleValue3 = this.doubleValue = MathHelper.calculateAmount(3.0, 5.0);
      this.doubleValue6 = MathHelper.calculateAmount(36.0, 54.0);
      this.doubleValue2 = doubleValue2;
      this.stopwatch.reset();
      this.stopwatch2.reset();
      this.longValue = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(800, 1600), 100.0);
      this.longValue2 = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(1600, 2100), 100.0);
   }

   public Particle(ParticleSystem particleSystem, double doubleValue7, double doubleValue5) {
      this.particleSystem = particleSystem;
      this.stopwatch = new Stopwatch();
      this.stopwatch2 = new Stopwatch();
      this.doubleValue7 = doubleValue7;
      this.doubleValue5 = doubleValue5;
      this.doubleValue4 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.doubleValue8 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.intValue = Colors.getHudColor((long)ThreadLocalRandom.current().nextInt());
      this.doubleValue3 = this.doubleValue = MathHelper.calculateAmount(3.0, 5.0);
      this.doubleValue6 = MathHelper.calculateAmount(36.0, 54.0);
      this.doubleValue2 = MathHelper.calculateAmount(18.0, 20.0);
      this.stopwatch.reset();
      this.stopwatch2.reset();
      this.longValue = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(800, 1600), 100.0);
      this.longValue2 = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(1600, 2100), 100.0);
   }

   public Particle(ParticleSystem particleSystem, double doubleValue7, double doubleValue5, int intValue, double doubleValue2) {
      this.particleSystem = particleSystem;
      this.stopwatch = new Stopwatch();
      this.stopwatch2 = new Stopwatch();
      this.doubleValue7 = doubleValue7;
      this.doubleValue5 = doubleValue5;
      this.doubleValue4 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.doubleValue8 = -Math.sin(Math.toRadians(ThreadLocalRandom.current().nextDouble(-90.0, 90.0)));
      this.intValue = intValue;
      this.doubleValue3 = this.doubleValue = MathHelper.calculateAmount(3.0, 5.0);
      this.doubleValue6 = MathHelper.calculateAmount(36.0, 54.0);
      this.doubleValue2 = doubleValue2;
      this.stopwatch.reset();
      this.stopwatch2.reset();
      this.longValue = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(800, 1600), 100.0);
      this.longValue2 = (long)MathHelper.clamp((double)ThreadLocalRandom.current().nextInt(1600, 2100), 100.0);
   }

   public void draw(double d, boolean flag) {
      double d2 = this.stopwatch.progress(this.longValue, this.doubleValue6);
      double d3 = this.doubleValue7 + (this.doubleValue2 + d2) * this.doubleValue4;
      double d4 = this.doubleValue5 + (this.doubleValue2 + d2) * this.doubleValue8;
      if (flag) {
         RenderUtils.drawCenteredSquare(d3, d4, this.doubleValue3 + d, this.intValue);
      } else {
         RenderUtils.drawPoint(d3, d4, this.doubleValue3 + d, this.intValue);
      }

      this.doubleValue3 = this.doubleValue - this.stopwatch2.progress(this.longValue2, this.doubleValue);
   }

   public void draw(boolean flag) {
      double d = this.stopwatch.progress(this.longValue, this.doubleValue6);
      double d2 = this.doubleValue7 + (this.doubleValue2 + d) * this.doubleValue4;
      double d3 = this.doubleValue5 + (this.doubleValue2 + d) * this.doubleValue8;
      if (flag) {
         RenderUtils.drawCenteredSquare(d2, d3, this.doubleValue3, this.intValue);
      } else {
         RenderUtils.drawPoint(d2, d3, this.doubleValue3, this.intValue);
      }

      this.doubleValue3 = this.doubleValue - this.stopwatch2.progress(this.longValue2, this.doubleValue);
   }

   public void draw(int n, boolean flag) {
      double d = this.stopwatch.progress(this.longValue, this.doubleValue6);
      double d2 = this.doubleValue7 + (this.doubleValue2 + d) * this.doubleValue4;
      double d3 = this.doubleValue5 + (this.doubleValue2 + d) * this.doubleValue8;
      if (flag) {
         RenderUtils.drawCenteredSquare(d2, d3, this.doubleValue3, Colors.breath(n));
      } else {
         RenderUtils.drawPoint(d2, d3, this.doubleValue3, Colors.breath(n));
      }

      this.doubleValue3 = this.doubleValue - this.stopwatch2.progress(this.longValue2, this.doubleValue);
   }

   public void draw(double d, int n, boolean flag) {
      double d2 = this.stopwatch.progress(this.longValue, this.doubleValue6);
      double d3 = this.doubleValue7 + (this.doubleValue2 + d2) * this.doubleValue4;
      double d4 = this.doubleValue5 + (this.doubleValue2 + d2) * this.doubleValue8;
      if (flag) {
         RenderUtils.drawCenteredSquare(d3, d4, this.doubleValue3 + d, Colors.breath(n));
      } else {
         RenderUtils.drawPoint(d3, d4, this.doubleValue3 + d, Colors.breath(n));
      }

      this.doubleValue3 = this.doubleValue - this.stopwatch2.progress(this.longValue2, this.doubleValue);
   }
}
