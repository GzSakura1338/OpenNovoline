package wtf.novoline.utils.render;

public class GaussianKernel {
   private final int radius;
   private final float[] weights;

   public GaussianKernel(int n) {
      this.radius = n;
      this.weights = new float[n];
   }

   public float[] getWeights() {
      return this.weights;
   }

   public void run() {
      float f = this.radius / 2.0F;
      float f2 = 0.0F;
      boolean flag = false;

      for (int i = 0; i < this.radius; i++) {
         float f3 = i / f;
         this.weights[i] = 1.0F / (Math.abs(f) * 2.5066283F) * (float)Math.exp(-0.5 * f3 * f3);
         f2 += i > 0 ? this.weights[i] * 2.0F : this.weights[0];
      }

      for (int j = 0; j < this.radius; j++) {
         this.weights[j] = this.weights[j] / f2;
      }
   }

   public int getRadius() {
      return this.radius;
   }
}
