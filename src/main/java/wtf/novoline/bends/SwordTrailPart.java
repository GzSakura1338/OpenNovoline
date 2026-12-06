package wtf.novoline.bends;

import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class SwordTrailPart {
   public Vector3f vector3f;
   public Vector3f vector3f2;
   public float floatValue;
   public final SwordTrail swordTrail;
   public ModelRendererBends modelRendererBends;
   public Vector3f vector3f3;
   public ModelRendererBends modelRendererBends2;
   public ModelRendererBends modelRendererBends3;

   public SwordTrailPart(SwordTrail swordTrail, ModelBendsPlayer modelBendsPlayer) {
      this.swordTrail = swordTrail;
      this.vector3f3 = new Vector3f();
      this.vector3f2 = new Vector3f();
      this.vector3f = new Vector3f();
      this.modelRendererBends2 = new ModelRendererBends(modelBendsPlayer);
      this.modelRendererBends = new ModelRendererBends(modelBendsPlayer);
      this.modelRendererBends3 = new ModelRendererBends(modelBendsPlayer);
   }
}
