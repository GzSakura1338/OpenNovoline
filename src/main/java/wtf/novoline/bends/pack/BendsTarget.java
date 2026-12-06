package wtf.novoline.bends.pack;

import java.util.ArrayList;
import java.util.List;
import wtf.novoline.bends.SmoothVector3f;
import wtf.novoline.bends.animation.BendsAxis;
import wtf.novoline.bends.model.ModelRendererBends;

public class BendsTarget {
   public List<BendsAction> actions = new ArrayList();
   public String mobName;
   public float floatValue;

   public void applyToRenderer(ModelRendererBends modelRendererBends, String string, String string2) {
      for (int i = 0; i < this.actions.size(); i++) {
         if ((
               ((BendsAction)this.actions.get(i)).animation.equalsIgnoreCase(string)
                  | ((BendsAction)this.actions.get(i)).animation.equalsIgnoreCase("all")
            )
            & ((BendsAction)this.actions.get(i)).model.equalsIgnoreCase(string2)) {
            if (((BendsAction)this.actions.get(i)).bendsBoxProperty == BendsBoxProperty.ROT) {
               modelRendererBends.rotation
                  .setSmooth(
                     ((BendsAction)this.actions.get(i)).bendsAxis,
                     ((BendsAction)this.actions.get(i))
                        .calculateAmount(
                           ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.X
                              ? modelRendererBends.rotation.end.x
                              : (
                                 ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.Y
                                    ? modelRendererBends.rotation.end.y
                                    : modelRendererBends.rotation.end.z
                              )
                        ),
                     ((BendsAction)this.actions.get(i)).floatValue
                  );
            } else if (((BendsAction)this.actions.get(i)).bendsBoxProperty == BendsBoxProperty.PREROT) {
               modelRendererBends.preRotation
                  .setSmooth(
                     ((BendsAction)this.actions.get(i)).bendsAxis,
                     ((BendsAction)this.actions.get(i))
                        .calculateAmount(
                           ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.X
                              ? modelRendererBends.preRotation.end.x
                              : (
                                 ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.Y
                                    ? modelRendererBends.preRotation.end.y
                                    : modelRendererBends.preRotation.end.z
                              )
                        ),
                     ((BendsAction)this.actions.get(i)).floatValue
                  );
            } else if (((BendsAction)this.actions.get(i)).bendsBoxProperty == BendsBoxProperty.SCALE) {
               if (((BendsAction)this.actions.get(i)).bendsAxis == null
                  | ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.X) {
                  modelRendererBends.floatValue3 = ((BendsAction)this.actions.get(i)).calculateAmount(modelRendererBends.floatValue3);
               }

               if (((BendsAction)this.actions.get(i)).bendsAxis == null
                  | ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.Y) {
                  modelRendererBends.floatValue2 = ((BendsAction)this.actions.get(i)).calculateAmount(modelRendererBends.floatValue2);
               }

               if (((BendsAction)this.actions.get(i)).bendsAxis == null
                  | ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.Z) {
                  modelRendererBends.floatValue = ((BendsAction)this.actions.get(i)).calculateAmount(modelRendererBends.floatValue);
               }
            }
         }
      }
   }

   public BendsTarget(String mobName) {
      this.mobName = mobName;
      this.floatValue = 0.0F;
   }

   public void applyToVector(SmoothVector3f smoothVector3f, String string, String string2) {
      for (int i = 0; i < this.actions.size(); i++) {
         if ((
                  ((BendsAction)this.actions.get(i)).animation.equalsIgnoreCase(string)
                     | ((BendsAction)this.actions.get(i)).animation.equalsIgnoreCase("all")
               )
               & ((BendsAction)this.actions.get(i)).model.equalsIgnoreCase(string2)
            && ((BendsAction)this.actions.get(i)).bendsBoxProperty == BendsBoxProperty.ROT) {
            smoothVector3f.setSmooth(
               ((BendsAction)this.actions.get(i)).bendsAxis,
               ((BendsAction)this.actions.get(i))
                  .calculateAmount(
                     ((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.X
                        ? smoothVector3f.end.x
                        : (((BendsAction)this.actions.get(i)).bendsAxis == BendsAxis.Y ? smoothVector3f.end.y : smoothVector3f.end.z)
                  ),
               ((BendsAction)this.actions.get(i)).floatValue
            );
         }
      }
   }
}
