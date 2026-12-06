package wtf.novoline.utils.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class ParticleSystem {
   private Minecraft minecraft = Minecraft.getMinecraft();
   public double spawnY;
   private List<Particle> particles = new ArrayList();
   public double spawnX;

   public void spawn(double d, double d2, int n) {
      int n2 = 0;

      for (boolean flag = false; n2 < n; n2++) {
         this.particles.add(new Particle(this, d, d2));
      }
   }

   public void draw(boolean flag, int n, boolean flag2) {
      if (!this.particles.isEmpty()) {
         double d = GuiScaleUtil.getInverseScale(true);
         this.particles.removeIf(particle -> particle.doubleValue3 <= 0.45);
         if (flag) {
            GlowShaderHolder.get(GlowShaderHolder.INSTANCE)
               .handleNumber(9, 400, true, () -> this.particles.forEach(var2xx -> var2xx.draw(-0.4, n, flag2)), null);
         }

         this.particles.forEach(particle2 -> particle2.draw(n, flag2));
         GuiScaleUtil.undoScale(d);
      }
   }

   public void spawn(double d, double d2, double d3, int n) {
      int n2 = 0;

      for (boolean flag = false; n2 < n; n2++) {
         this.particles.add(new Particle(this, d, d2, d3));
      }
   }

   public void spawn(int n, int n2, double d, int n3) {
      for (int i = 0; i < n3; i++) {
         this.particles.add(new Particle(this, this.spawnX, this.spawnY, n, n2, d));
      }
   }

   public void draw(boolean flag, boolean flag2) {
      if (!this.particles.isEmpty()) {
         double d = GuiScaleUtil.getInverseScale(true);
         this.particles.removeIf(particle -> particle.doubleValue3 <= 0.45);
         if (flag) {
            GlowShaderHolder.get(GlowShaderHolder.INSTANCE)
               .handleNumber(9, 400, true, () -> this.particles.forEach(var1xx -> var1xx.draw(-0.4, flag2)), null);
         }

         this.particles.forEach(particle2 -> particle2.draw(flag2));
         GuiScaleUtil.undoScale(d);
      }
   }

   public void spawn(int n) {
      int n2 = 0;

      for (boolean flag = false; n2 < n; n2++) {
         this.particles.add(new Particle(this, this.spawnX, this.spawnY));
      }
   }

   public void spawn(int n, double d, int n2) {
      for (int i = 0; i < n2; i++) {
         this.particles.add(new Particle(this, this.spawnX, this.spawnY, n, d));
      }
   }

   public void spawn(double d, int n) {
      for (int i = 0; i < n; i++) {
         this.particles.add(new Particle(this, this.spawnX, this.spawnY, d));
      }
   }

   public void clear() {
      this.particles.clear();
   }
}
