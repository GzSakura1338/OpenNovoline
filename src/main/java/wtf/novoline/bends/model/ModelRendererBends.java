package wtf.novoline.bends.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import org.lwjgl.opengl.GL11;
import wtf.novoline.bends.SmoothVector3f;

public class ModelRendererBends extends ModelRenderer {
   public int intValue;
   public float floatValue;
   public int intValue2;
   public float floatValue2;
   public boolean flag;
   public SmoothVector3f rotation = new SmoothVector3f();
   public boolean flag2;
   private int intValue3;
   public float floatValue3;
   public SmoothVector3f preRotation = new SmoothVector3f();

   public ModelRendererBends computeModelRendererBends2(float f, float f2, float f3) {
      this.offsetX = f;
      this.offsetY = f2;
      this.offsetZ = f3;
      return this;
   }

   public ModelRendererBends computeModelRendererBends4(float f, float f2, float f3) {
      this.getModelBoxBends().handleAmount(f, f2, f3);
      return this;
   }

   public ModelRendererBends getModelRendererBends() {
      this.floatValue3 = this.floatValue2 = this.floatValue = 1.0F;
      return this;
   }

   @Override
   public void render(float f) {
      this.setAmount2(f);
      super.render(f);
   }

   public ModelRendererBends computeModelRendererBends5(float f, float f2, float f3) {
      this.getModelBoxBends().handleAmount2(f, f2, f3);
      return this;
   }

   @Override
   public void renderWithRotation(float f) {
      this.setAmount2(f);
      if (!this.flag) {
         this.setAmount3(f);
      }

      GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
      if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
         GL11.glPushMatrix();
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
         if (!this.isHidden & this.showModel) {
            GL11.glCallList(this.intValue3);
         }

         if ((this.flag2 || !this.isHidden & this.showModel) && this.childModels != null) {
            for (int i = 0; i < this.childModels.size(); i++) {
               ((ModelRenderer)this.childModels.get(i)).renderWithRotation(f);
            }
         }

         GL11.glPopMatrix();
      } else if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
         GL11.glRotatef(-this.preRotation.getY(), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getX(), 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getZ(), 0.0F, 0.0F, 1.0F);
         GL11.glScalef(this.floatValue3, this.floatValue2, this.floatValue);
         if (!this.isHidden & this.showModel) {
            GL11.glCallList(this.intValue3);
         }

         if ((this.flag2 || !this.isHidden & this.showModel) && this.childModels != null) {
            for (int j = 0; j < this.childModels.size(); j++) {
               ((ModelRenderer)this.childModels.get(j)).renderWithRotation(f);
            }
         }
      } else {
         GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
         GL11.glRotatef(-this.preRotation.getY(), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getX(), 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(this.preRotation.getZ(), 0.0F, 0.0F, 1.0F);
         GL11.glScalef(this.floatValue3, this.floatValue2, this.floatValue);
         if (!this.isHidden & this.showModel) {
            GL11.glCallList(this.intValue3);
         }

         if ((this.flag2 || !this.isHidden & this.showModel) && this.childModels != null) {
            for (int k = 0; k < this.childModels.size(); k++) {
               ((ModelRenderer)this.childModels.get(k)).renderWithRotation(f);
            }
         }

         GL11.glTranslatef(-this.rotationPointX * f, -this.rotationPointY * f, -this.rotationPointZ * f);
      }

      GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
   }

   public ModelRendererBends computeModelRendererBends(boolean flag) {
      this.flag2 = flag;
      return this;
   }

   public void setAmount2(float f) {
      this.rotateAngleX = (float)(this.rotation.getX() / 180.0F * Math.PI);
      this.rotateAngleY = (float)(this.rotation.getY() / 180.0F * Math.PI);
      this.rotateAngleZ = (float)(this.rotation.getZ() / 180.0F * Math.PI);
   }

   public ModelBoxBends getModelBoxBends() {
      return (ModelBoxBends)this.cubeList.get(0);
   }

   public void setAmount(float f) {
      this.rotation.update(f);
      this.preRotation.update(f);
      this.setAmount2(f);
   }

   public ModelRendererBends(ModelBase modelBase, int n, int n2) {
      super(modelBase, n, n2);
      this.flag2 = false;
      this.intValue2 = n;
      this.intValue = n2;
      this.floatValue3 = this.floatValue2 = this.floatValue = 1.0F;
   }

   public ModelRendererBends(ModelBase modelBase, String boxName) {
      super(modelBase, boxName);
      this.flag2 = false;
      this.floatValue3 = this.floatValue2 = this.floatValue = 1.0F;
   }

   public ModelRendererBends computeModelRendererBends3(float f, float f2, float f3) {
      this.getModelBoxBends().handleAmount3(f, f2, f3);
      return this;
   }

   public ModelRendererBends computeModelRendererBends(float f, float f2, float f3) {
      this.rotationPointX = f;
      this.rotationPointY = f2;
      this.rotationPointZ = f3;
      return this;
   }

   public void setModelRendererBends(ModelRendererBends modelRendererBends) {
      if (modelRendererBends != null) {
         this.rotateAngleX = modelRendererBends.rotateAngleX;
         this.rotateAngleY = modelRendererBends.rotateAngleY;
         this.rotateAngleZ = modelRendererBends.rotateAngleZ;
         this.rotation.start.set(modelRendererBends.rotation.start);
         this.rotation.completion.set(modelRendererBends.rotation.completion);
         this.rotation.end.set(modelRendererBends.rotation.end);
         this.rotation.current.set(modelRendererBends.rotation.current);
         this.rotation.smoothness.set(modelRendererBends.rotation.smoothness);
         this.preRotation.start.set(modelRendererBends.preRotation.start);
         this.preRotation.completion.set(modelRendererBends.preRotation.completion);
         this.preRotation.end.set(modelRendererBends.preRotation.end);
         this.preRotation.current.set(modelRendererBends.preRotation.current);
         this.preRotation.smoothness.set(modelRendererBends.preRotation.smoothness);
         this.floatValue3 = modelRendererBends.floatValue3;
         this.floatValue2 = modelRendererBends.floatValue2;
         this.floatValue = modelRendererBends.floatValue;
      }
   }

   public ModelRendererBends(ModelBase modelBase) {
      super(modelBase);
      this.flag2 = false;
      this.floatValue3 = this.floatValue2 = this.floatValue = 1.0F;
   }

   @Override
   public void postRender(float f) {
      this.setAmount2(f);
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

   public void setAmount3(float f) {
      this.intValue3 = GLAllocation.generateDisplayLists(1);
      GL11.glNewList(this.intValue3, 4864);
      WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();

      for (int i = 0; i < this.cubeList.size(); i++) {
         ((ModelBox)this.cubeList.get(i)).render(worldRenderer, f);
      }

      GL11.glEndList();
      this.flag = true;
   }

   public ModelRendererBends computeModelRendererBends6(float f, float f2, float f3) {
      this.floatValue3 = f;
      this.floatValue2 = f2;
      this.floatValue = f3;
      return this;
   }

   public ModelRendererBends getModelRendererBends2() {
      this.getModelBoxBends().setModelRenderer(this);
      this.flag = false;
      return this;
   }

   @Override
   public void addBox(float f, float f2, float f3, int n, int n2, int n3, float f4) {
      this.cubeList.add(new ModelBoxBends(this, this.intValue2, this.intValue, f, f2, f3, n, n2, n3, f4));
   }
}
