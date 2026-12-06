package wtf.novoline.bends;

import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.animation.BendsAxis;
import wtf.novoline.bends.util.GUtil;

public class SmoothVector3f {
   public Vector3f start = new Vector3f(0.0F, 0.0F, 0.0F);
   public Vector3f smoothness;
   public Vector3f end;
   public Vector3f current = new Vector3f(0.0F, 0.0F, 0.0F);
   public Vector3f completion;

   public void update(float f) {
      this.completion.x = this.completion.x + f * this.smoothness.x;
      this.completion.y = this.completion.y + f * this.smoothness.y;
      this.completion.z = this.completion.z + f * this.smoothness.z;
      this.completion = GUtil.clampMax(this.completion, 1.0F);
      if (this.completion.x >= 1.0F) {
         this.start.x = this.current.x = this.end.x;
      } else {
         this.current.x = this.start.x + (this.end.x - this.start.x) * this.completion.x;
      }

      if (this.completion.y >= 1.0F) {
         this.start.y = this.current.y = this.end.y;
      } else {
         this.current.y = this.start.y + (this.end.y - this.start.y) * this.completion.y;
      }

      if (this.completion.z >= 1.0F) {
         this.start.z = this.current.z = this.end.z;
      } else {
         this.current.z = this.start.z + (this.end.z - this.start.z) * this.completion.z;
      }

      this.setSmooth(new Vector3f(0.0F, 0.0F, 0.0F), 0.5F);
   }

   public void setSmooth(Vector3f vector3f, float f) {
      if (this.end != vector3f) {
         this.end = vector3f;
         this.start = this.current;
         this.completion = new Vector3f(0.0F, 0.0F, 0.0F);
         this.smoothness = new Vector3f(f, f, f);
      }
   }

   public void setSmoothZ(float f) {
      this.setSmoothZ(f, 0.6F);
   }

   public SmoothVector3f() {
      this.end = new Vector3f(0.0F, 0.0F, 0.0F);
      this.smoothness = new Vector3f(1.0F, 1.0F, 1.0F);
      this.completion = new Vector3f(0.0F, 0.0F, 0.0F);
   }

   public void setSmoothX(float f, float f2) {
      if (this.end.x != f) {
         this.end.x = f;
         this.start.x = this.current.x;
         this.completion.x = 0.0F;
      }

      this.smoothness.x = f2;
   }

   public float getZ() {
      return this.current.z;
   }

   public float getY() {
      return this.current.y;
   }

   public void setSmoothZ(float f, float f2) {
      if (this.end.z != f) {
         this.end.z = f;
         this.start.z = this.current.z;
         this.completion.z = 0.0F;
      }

      this.smoothness.z = f2;
   }

   public void set(SmoothVector3f smoothVector3f) {
      this.completion = smoothVector3f.completion;
      this.smoothness = smoothVector3f.smoothness;
      this.end = smoothVector3f.end;
      this.start = smoothVector3f.start;
      this.current = smoothVector3f.current;
   }

   public void setY(float f) {
      this.start.y = f;
      this.current.y = f;
      this.end.y = f;
      this.completion.y = 1.0F;
   }

   public void setX(float f) {
      this.start.x = f;
      this.current.x = f;
      this.end.x = f;
      this.completion.x = 1.0F;
   }

   public void setSmoothY(float f) {
      this.setSmoothY(f, 0.6F);
   }

   public void setSmoothZero(float f) {
      this.setSmooth(new Vector3f(0.0F, 0.0F, 0.0F), f);
   }

   public void setSmooth(BendsAxis bendsAxis, float f, float f2) {
      if ((bendsAxis == BendsAxis.X ? this.end.x : (bendsAxis == BendsAxis.Y ? this.end.y : this.end.z)) != f) {
         if (bendsAxis == BendsAxis.X) {
            this.end.x = f;
         }

         if (bendsAxis == BendsAxis.Y) {
            this.end.y = f;
         }

         if (bendsAxis == BendsAxis.Z) {
            this.end.z = f;
         }

         if (bendsAxis == BendsAxis.X) {
            this.start.x = this.current.x;
         }

         if (bendsAxis == BendsAxis.Y) {
            this.start.y = this.current.y;
         }

         if (bendsAxis == BendsAxis.Z) {
            this.start.z = this.current.z;
         }

         if (bendsAxis == BendsAxis.X) {
            this.completion.x = 0.0F;
         }

         if (bendsAxis == BendsAxis.Y) {
            this.completion.y = 0.0F;
         }

         if (bendsAxis == BendsAxis.Z) {
            this.completion.z = 0.0F;
         }
      }

      if (bendsAxis == BendsAxis.X) {
         this.smoothness.x = f2;
      }

      if (bendsAxis == BendsAxis.Y) {
         this.smoothness.y = f2;
      }

      if (bendsAxis == BendsAxis.Z) {
         this.smoothness.z = f2;
      }
   }

   public void setSmoothZero() {
      this.setSmoothZero(1.0F);
   }

   public void setSmoothX(float f) {
      this.setSmoothX(f, 0.6F);
   }

   public void setSmooth(Vector3f vector3f) {
      this.setSmooth(vector3f, 1.0F);
   }

   public void setZ(float f) {
      this.start.z = f;
      this.current.z = f;
      this.end.z = f;
      this.completion.z = 1.0F;
   }

   public void setSmoothY(float f, float f2) {
      if (this.end.y != f) {
         this.end.y = f;
         this.start.y = this.current.y;
         this.completion.y = 0.0F;
      }

      this.smoothness.y = f2;
   }

   public float getX() {
      return this.current.x;
   }
}
