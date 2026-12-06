package net.minecraft.client.model;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.optifine.model.ModelSprite;
import org.lwjgl.opengl.GL11;

public class ModelRenderer {
   public float offsetX;
   public boolean showModel;
   public List<ModelSprite> spriteList = new ArrayList();
   public float rotateAngleZ;
   public float rotationPointZ;
   public float rotateAngleY;
   public List cubeList;
   public final String boxName;
   public boolean mirror;
   public List childModels;
   public float textureHeight;
   public boolean mirrorV = false;
   private int displayList;
   public float offsetZ;
   public float rotationPointX;
   public float textureWidth = 64.0F;
   public float rotateAngleX;
   public float rotationPointY;
   public float offsetY;
   public boolean isHidden;
   private int textureOffsetX;
   public float floatValue4;
   private int textureOffsetY;
   private final ModelBase baseModel;
   private boolean compiled;

   public void setRotationPoint(float f, float f2, float f3) {
      this.rotationPointX = f;
      this.rotationPointY = f2;
      this.rotationPointZ = f3;
   }

   public void addBox(float f, float f2, float f3, int n, int n2, int n3, float f4) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, f, f2, f3, n, n2, n3, f4));
   }

   public void addSprite(float f, float f2, float f3, int n, int n2, int n3, float f4) {
      this.spriteList.add(new ModelSprite(this, this.textureOffsetX, this.textureOffsetY, f, f2, f3, n, n2, n3, f4));
   }

   private void compileDisplayList(float f) {
      if (this.displayList == 0) {
         this.floatValue4 = f;
         this.displayList = GLAllocation.generateDisplayLists(1);
      }

      GL11.glNewList(this.displayList, 4864);
      WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();

      for (Object object : this.cubeList) {
         ((ModelBox)object).render(worldRenderer, f);
      }

      for (Object object2 : this.spriteList) {
         ModelSprite modelSprite = (ModelSprite)object2;
         modelSprite.render(Tessellator.getInstance(), f);
      }

      GL11.glEndList();
      this.compiled = true;
   }

   private void run2() {
      if (this.rotateAngleY != 0.0F) {
         GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
      }

      if (this.rotateAngleX != 0.0F) {
         GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
      }
   }

   public int getDisplayList() {
      return this.displayList;
   }

   public ModelRenderer(ModelBase modelBase, String boxName) {
      this.textureHeight = 32.0F;
      this.showModel = true;
      this.cubeList = Lists.newArrayList();
      this.baseModel = modelBase;
      modelBase.boxList.add(this);
      this.boxName = boxName;
      this.setTextureSize(modelBase.textureWidth, modelBase.textureHeight);
   }

   public ModelRenderer setTextureOffset(int n, int n2) {
      this.textureOffsetX = n;
      this.textureOffsetY = n2;
      return this;
   }

   public boolean getCompiled() {
      return this.compiled;
   }

   public ModelRenderer(ModelBase modelBase, int n, int n2) {
      this(modelBase);
      this.setTextureOffset(n, n2);
   }

   public void renderWithRotation(float f) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(f);
         }

         GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (Object object : this.childModels) {
                     ((ModelRenderer)object).renderWithRotation(f);
                  }
               }
            } else {
               GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (Object object2 : this.childModels) {
                     ((ModelRenderer)object2).renderWithRotation(f);
                  }
               }

               GL11.glTranslatef(-this.rotationPointX * f, -this.rotationPointY * f, -this.rotationPointZ * f);
            }
         } else {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
            this.run();
            GL11.glCallList(this.displayList);
            if (this.childModels != null) {
               for (Object object3 : this.childModels) {
                  ((ModelRenderer)object3).renderWithRotation(f);
               }
            }

            GL11.glPopMatrix();
         }

         GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
      }
   }

   public ModelRenderer addBox(String string, float f, float f2, float f3, int n, int n2, int n3) {
      string = this.boxName + "." + string;
      TextureOffset textureOffset = this.baseModel.getTextureOffset(string);
      this.setTextureOffset(textureOffset.textureOffsetX, textureOffset.textureOffsetY);
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, f, f2, f3, n, n2, n3, 0.0F).setBoxName(string));
      return this;
   }

   public ModelRenderer addBox(float f, float f2, float f3, int n, int n2, int n3) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, f, f2, f3, n, n2, n3, 0.0F));
      return this;
   }

   public ModelRenderer computeModelRenderer(float f, float f2, float f3, int n, int n2, int n3, boolean flag) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, f, f2, f3, n, n2, n3, 0.0F, flag));
      return this;
   }

   public void checkResetDisplayList() {
      if (this.compiled) {
         this.compiled = false;
         this.compileDisplayList(this.floatValue4);
      }
   }

   public void render(float f) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(f);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
         this.run2();
         if (this.rotateAngleZ != 0.0F) {
            GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glCallList(this.displayList);
         GL11.glPopMatrix();
      }
   }

   private void run() {
      if (this.rotateAngleZ != 0.0F) {
         GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
      }

      this.run2();
   }

   public ModelRenderer(ModelBase modelBase) {
      this(modelBase, null);
   }

   public void postRender(float f) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(f);
         }

         if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
            this.run();
         } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * f, this.rotationPointY * f, this.rotationPointZ * f);
         }
      }
   }

   public void addChild(ModelRenderer modelRenderer) {
      if (this.childModels == null) {
         this.childModels = Lists.newArrayList();
      }

      this.childModels.add(modelRenderer);
   }

   public ModelRenderer setTextureSize(int n, int n2) {
      this.textureWidth = n;
      this.textureHeight = n2;
      return this;
   }
}
