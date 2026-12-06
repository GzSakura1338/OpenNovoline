package wtf.novoline.bends.model;

import net.minecraft.client.model.ModelBase;
import org.lwjgl.opengl.GL11;

public class ModelRendererBendsChild extends ModelRendererBends {
   public ModelRendererBends modelRendererBends;
   public ModelRendererBends modelRendererBends2;

   public ModelRendererBendsChild computeModelRendererBendsChild2(ModelRendererBends modelRendererBends) {
      this.modelRendererBends = modelRendererBends;
      return this;
   }

   public ModelRendererBendsChild computeModelRendererBendsChild(ModelRendererBends modelRendererBends) {
      this.modelRendererBends2 = modelRendererBends;
      return this;
   }

   public ModelRendererBendsChild(ModelBase modelBase, String boxName) {
      super(modelBase, boxName);
   }

   public ModelRendererBendsChild(ModelBase modelBase, int n, int n2) {
      super(modelBase, n, n2);
   }

   @Override
   public void postRender(float f) {
      this.setAmount2(f);
      this.modelRendererBends2.postRender(f);
      if (!this.isHidden && this.showModel) {
         if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
            GL11.glRotatef(-this.preRotation.getY(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.preRotation.getX(), 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(this.preRotation.getZ(), 0.0F, 0.0F, 1.0F);
            if (this.rotateAngleZ != 0.0F) {
               GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }
         } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
            GL11.glRotatef(-this.preRotation.getY(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.preRotation.getX(), 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(this.preRotation.getZ(), 0.0F, 0.0F, 1.0F);
         }
      }

      this.modelRendererBends.postRender(f);
      GL11.glTranslatef(
         -this.modelRendererBends.rotationPointX * f, -this.modelRendererBends.rotationPointY * f, -this.modelRendererBends.rotationPointZ * f
      );
   }

   public ModelRendererBendsChild(ModelBase modelBase) {
      super(modelBase);
   }
}
