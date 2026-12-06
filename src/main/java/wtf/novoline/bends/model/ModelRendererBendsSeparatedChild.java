package wtf.novoline.bends.model;

import net.minecraft.client.model.ModelBase;
import org.lwjgl.opengl.GL11;

public class ModelRendererBendsSeparatedChild extends ModelRendererBends {
   public ModelRendererBends parent;

   public ModelRendererBendsSeparatedChild(ModelBase modelBase) {
      super(modelBase);
   }

   public ModelRendererBendsSeparatedChild(ModelBase modelBase, int n, int n2) {
      super(modelBase, n, n2);
   }

   public ModelRendererBendsSeparatedChild setParent(ModelRendererBends modelRendererBends) {
      this.parent = modelRendererBends;
      return this;
   }

   @Override
   public void postRender(float f) {
      this.setAmount2(f);
      this.parent.postRender(f);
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

         GL11.glScalef(this.floatValue3, this.floatValue2, this.floatValue);
      } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
         GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
         GL11.glRotatef(-this.preRotation.getY(), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getX(), 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getZ(), 0.0F, 0.0F, 1.0F);
         GL11.glScalef(this.floatValue3, this.floatValue2, this.floatValue);
      }
   }

   public ModelRendererBendsSeparatedChild(ModelBase modelBase, String boxName) {
      super(modelBase, boxName);
   }
}
