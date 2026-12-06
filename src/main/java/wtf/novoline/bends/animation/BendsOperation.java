package wtf.novoline.bends.animation;

import java.util.List;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.BendsVar;

public class BendsOperation {
   public BendsOperator bendsOperator;
   public float floatValue;
   public String text = null;

   public float calculateAmount(float f) {
      float f2 = this.text != null ? BendsVar.getNumber(this.text) : this.floatValue;
      float f3 = 0.0F;
      if (this.bendsOperator == BendsOperator.ADD) {
         f3 = f + f2;
      }

      if (this.bendsOperator == BendsOperator.SET) {
         f3 = f2;
      }

      if (this.bendsOperator == BendsOperator.SUBSTRACT) {
         f3 = f - f2;
      }

      if (this.bendsOperator == BendsOperator.MULTIPLY) {
         f3 = f * f2;
      }

      if (this.bendsOperator == BendsOperator.DIVIDE) {
         f3 = f / f2;
      }

      return f3;
   }

   public static float calculateAmount(BendsTrigFunction bendsTrigFunction, float f, List<BendsOperation> list) {
      float f2 = f;

      for (int i = 0; i < list.size(); i++) {
         f2 = ((BendsOperation)list.get(i)).calculateAmount(f2);
      }

      if (bendsTrigFunction == BendsTrigFunction.COS) {
         f2 = MathHelper.cos(f2);
      }

      if (bendsTrigFunction == BendsTrigFunction.SIN) {
         f2 = MathHelper.sin(f2);
      }

      return f2;
   }

   public BendsOperation(BendsOperator bendsOperator, float floatValue) {
      this.bendsOperator = bendsOperator;
      this.floatValue = floatValue;
   }

   public BendsOperation computeBendsOperation(String string) {
      this.text = string;
      return this;
   }
}
