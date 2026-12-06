package wtf.novoline.bends.pack;

import java.util.ArrayList;
import java.util.List;
import wtf.novoline.bends.animation.BendsAxis;
import wtf.novoline.bends.animation.BendsOperation;
import wtf.novoline.bends.animation.BendsOperator;
import wtf.novoline.bends.animation.BendsTrigFunction;

public class BendsAction {
   public String animation;
   public String model;
   public BendsTrigFunction bendsTrigFunction;
   public float floatValue;
   public float floatValue2;
   public BendsAxis bendsAxis;
   public BendsBoxProperty bendsBoxProperty;
   public List<BendsOperation> list = new ArrayList();

   public static BendsOperator createBendsOperator(String string) {
      return string.equalsIgnoreCase("+=")
         ? BendsOperator.ADD
         : (
            string.equalsIgnoreCase("-=")
               ? BendsOperator.SUBSTRACT
               : (string.equalsIgnoreCase("==") ? BendsOperator.SET : (string.equalsIgnoreCase("*=") ? BendsOperator.MULTIPLY : BendsOperator.DIVIDE))
         );
   }

   public BendsAction(String animation, String model, BendsBoxProperty bendsBoxProperty, BendsAxis bendsAxis, float floatValue, float f) {
      this.animation = animation;
      this.model = model;
      this.bendsBoxProperty = bendsBoxProperty;
      this.bendsAxis = bendsAxis;
      this.floatValue = floatValue;
      this.floatValue2 = 0.0F;
   }

   public BendsAction() {
   }

   public BendsAction computeBendsAction(BendsTrigFunction bendsTrigFunction) {
      this.bendsTrigFunction = bendsTrigFunction;
      return this;
   }

   public float calculateAmount(float f) {
      return BendsOperation.calculateAmount(this.bendsTrigFunction, f, this.list);
   }
}
