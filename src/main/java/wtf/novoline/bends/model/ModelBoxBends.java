package wtf.novoline.bends.model;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.WorldRenderer;

public class ModelBoxBends extends ModelBox {
   public float floatValue = 0.0F;
   public static final int CONSTANT_4 = 4;
   public static final int CONSTANT_5 = 5;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public float floatValue5;
   public float floatValue6;
   public TexturedQuad[] texturedQuadArray;
   public static final int CONSTANT_0 = 0;
   public static final int CONSTANT_1 = 1;
   public float floatValue7;
   public float floatValue8;
   public float floatValue9;
   public float floatValue10;
   public float floatValue11;
   public static final int CONSTANT_3 = 3;
   public PositionTextureVertex[] positionTextureVertexArray;
   public float floatValue12;
   public static final int CONSTANT_2 = 2;

   public void setModelRenderer(ModelRenderer modelRenderer) {
      float f = this.floatValue4 + this.floatValue11;
      float f2 = this.floatValue9 + this.floatValue3;
      float f3 = this.floatValue6 + this.floatValue7;
      int n = (int)this.floatValue10;
      int n2 = (int)this.floatValue5;
      int n3 = (int)this.floatValue2;
      int n4 = (int)this.floatValue8;
      int n5 = (int)this.floatValue12;
      float f4 = this.floatValue4;
      float f5 = this.floatValue9;
      float f6 = this.floatValue6;
      f4 -= this.floatValue;
      f5 -= this.floatValue;
      f6 -= this.floatValue;
      f += this.floatValue;
      f2 += this.floatValue;
      f3 += this.floatValue;
      if (modelRenderer.mirror) {
         float f7 = f;
         f = f4;
         f4 = f7;
      }

      PositionTextureVertex positionTextureVertex = new PositionTextureVertex(f4, f5, f6, 0.0F, 0.0F);
      PositionTextureVertex positionTextureVertex2 = new PositionTextureVertex(f, f5, f6, 0.0F, 8.0F);
      PositionTextureVertex positionTextureVertex3 = new PositionTextureVertex(f, f2, f6, 8.0F, 8.0F);
      PositionTextureVertex positionTextureVertex4 = new PositionTextureVertex(f4, f2, f6, 8.0F, 0.0F);
      PositionTextureVertex positionTextureVertex5 = new PositionTextureVertex(f4, f5, f3, 0.0F, 0.0F);
      PositionTextureVertex positionTextureVertex6 = new PositionTextureVertex(f, f5, f3, 0.0F, 8.0F);
      PositionTextureVertex positionTextureVertex7 = new PositionTextureVertex(f, f2, f3, 8.0F, 8.0F);
      PositionTextureVertex positionTextureVertex8 = new PositionTextureVertex(f4, f2, f3, 8.0F, 0.0F);
      this.positionTextureVertexArray[0] = positionTextureVertex;
      this.positionTextureVertexArray[1] = positionTextureVertex2;
      this.positionTextureVertexArray[2] = positionTextureVertex3;
      this.positionTextureVertexArray[3] = positionTextureVertex4;
      this.positionTextureVertexArray[4] = positionTextureVertex5;
      this.positionTextureVertexArray[5] = positionTextureVertex6;
      this.positionTextureVertexArray[6] = positionTextureVertex7;
      this.positionTextureVertexArray[7] = positionTextureVertex8;
      this.texturedQuadArray[0] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex6, positionTextureVertex2, positionTextureVertex3, positionTextureVertex7},
         n + n5 + n3,
         n2 + n5,
         n + n5 + n3 + n5,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[1] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex, positionTextureVertex5, positionTextureVertex8, positionTextureVertex4}, n, n2 + n5, n + n5, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight
      );
      this.texturedQuadArray[2] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex6, positionTextureVertex5, positionTextureVertex, positionTextureVertex2}, n + n5, n2, n + n5 + n3, n2 + n5, modelRenderer.textureWidth, modelRenderer.textureHeight
      );
      this.texturedQuadArray[3] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex3, positionTextureVertex4, positionTextureVertex8, positionTextureVertex7},
         n + n5 + n3,
         n2 + n5,
         n + n5 + n3 + n3,
         n2,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[4] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex2, positionTextureVertex, positionTextureVertex4, positionTextureVertex3},
         n + n5,
         n2 + n5,
         n + n5 + n3,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[5] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex5, positionTextureVertex6, positionTextureVertex7, positionTextureVertex8},
         n + n5 + n3 + n5,
         n2 + n5,
         n + n5 + n3 + n5 + n3,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      if (modelRenderer.mirror) {
         for (int i = 0; i < this.texturedQuadArray.length; i++) {
            this.texturedQuadArray[i].flipFace();
         }
      }
   }

   public void handleModelRenderer(ModelRenderer modelRenderer, int n, float f, float f2) {
      if (true & n < this.texturedQuadArray.length) {
         this.texturedQuadArray[n].vertexPositions[0].texturePositionX = this.texturedQuadArray[n].vertexPositions[0].texturePositionX
            + f / modelRenderer.textureWidth;
         this.texturedQuadArray[n].vertexPositions[1].texturePositionX = this.texturedQuadArray[n].vertexPositions[1].texturePositionX
            + f / modelRenderer.textureWidth;
         this.texturedQuadArray[n].vertexPositions[2].texturePositionX = this.texturedQuadArray[n].vertexPositions[2].texturePositionX
            + f / modelRenderer.textureWidth;
         this.texturedQuadArray[n].vertexPositions[3].texturePositionX = this.texturedQuadArray[n].vertexPositions[3].texturePositionX
            + f / modelRenderer.textureWidth;
         this.texturedQuadArray[n].vertexPositions[0].texturePositionY = this.texturedQuadArray[n].vertexPositions[0].texturePositionY
            + f2 / modelRenderer.textureHeight;
         this.texturedQuadArray[n].vertexPositions[1].texturePositionY = this.texturedQuadArray[n].vertexPositions[1].texturePositionY
            + f2 / modelRenderer.textureHeight;
         this.texturedQuadArray[n].vertexPositions[2].texturePositionY = this.texturedQuadArray[n].vertexPositions[2].texturePositionY
            + f2 / modelRenderer.textureHeight;
         this.texturedQuadArray[n].vertexPositions[3].texturePositionY = this.texturedQuadArray[n].vertexPositions[3].texturePositionY
            + f2 / modelRenderer.textureHeight;
      }
   }

   public void handleAmount3(float f, float f2, float f3) {
      this.floatValue4 += f;
      this.floatValue9 += f2;
      this.floatValue6 += f3;
   }

   public void handleAmount(float f, float f2, float f3) {
      this.floatValue4 = f;
      this.floatValue9 = f2;
      this.floatValue6 = f3;
   }

   @Override
   public void render(WorldRenderer worldRenderer, float f) {
      for (int i = 0; i < this.texturedQuadArray.length; i++) {
         this.texturedQuadArray[i].draw(worldRenderer, f);
      }
   }

   public void handleAmount2(float f, float f2, float f3) {
      this.floatValue11 = f;
      this.floatValue3 = f2;
      this.floatValue7 = f3;
   }

   public ModelBoxBends(ModelRenderer modelRenderer, int n, int n2, float f, float f2, float f3, int n3, int n4, int n5, float f4) {
      super(modelRenderer, n5, n5, f4, f4, f4, n5, n5, n5, f4);
      this.floatValue4 = f;
      this.floatValue9 = f2;
      this.floatValue6 = f3;
      this.floatValue11 = this.floatValue2 = n3;
      this.floatValue3 = this.floatValue8 = n4;
      this.floatValue7 = this.floatValue12 = n5;
      this.floatValue10 = n;
      this.floatValue5 = n2;
      this.positionTextureVertexArray = new PositionTextureVertex[8];
      this.texturedQuadArray = new TexturedQuad[6];
      float f5 = f + n3;
      float f6 = f2 + n4;
      float f7 = f3 + n5;
      f -= f4;
      f2 -= f4;
      f3 -= f4;
      f5 += f4;
      f6 += f4;
      f7 += f4;
      this.floatValue = f4;
      if (modelRenderer.mirror) {
         float f8 = f5;
         f5 = f;
         f = f8;
      }

      PositionTextureVertex positionTextureVertex = new PositionTextureVertex(f, f2, f3, 0.0F, 0.0F);
      PositionTextureVertex positionTextureVertex2 = new PositionTextureVertex(f5, f2, f3, 0.0F, 8.0F);
      PositionTextureVertex positionTextureVertex3 = new PositionTextureVertex(f5, f6, f3, 8.0F, 8.0F);
      PositionTextureVertex positionTextureVertex4 = new PositionTextureVertex(f, f6, f3, 8.0F, 0.0F);
      PositionTextureVertex positionTextureVertex5 = new PositionTextureVertex(f, f2, f7, 0.0F, 0.0F);
      PositionTextureVertex positionTextureVertex6 = new PositionTextureVertex(f5, f2, f7, 0.0F, 8.0F);
      PositionTextureVertex positionTextureVertex7 = new PositionTextureVertex(f5, f6, f7, 8.0F, 8.0F);
      PositionTextureVertex positionTextureVertex8 = new PositionTextureVertex(f, f6, f7, 8.0F, 0.0F);
      this.positionTextureVertexArray[0] = positionTextureVertex;
      this.positionTextureVertexArray[1] = positionTextureVertex2;
      this.positionTextureVertexArray[2] = positionTextureVertex3;
      this.positionTextureVertexArray[3] = positionTextureVertex4;
      this.positionTextureVertexArray[4] = positionTextureVertex5;
      this.positionTextureVertexArray[5] = positionTextureVertex6;
      this.positionTextureVertexArray[6] = positionTextureVertex7;
      this.positionTextureVertexArray[7] = positionTextureVertex8;
      this.texturedQuadArray[0] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex6, positionTextureVertex2, positionTextureVertex3, positionTextureVertex7},
         n + n5 + n3,
         n2 + n5,
         n + n5 + n3 + n5,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[1] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex, positionTextureVertex5, positionTextureVertex8, positionTextureVertex4}, n, n2 + n5, n + n5, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight
      );
      this.texturedQuadArray[2] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex6, positionTextureVertex5, positionTextureVertex, positionTextureVertex2}, n + n5, n2, n + n5 + n3, n2 + n5, modelRenderer.textureWidth, modelRenderer.textureHeight
      );
      this.texturedQuadArray[3] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex3, positionTextureVertex4, positionTextureVertex8, positionTextureVertex7},
         n + n5 + n3,
         n2 + n5,
         n + n5 + n3 + n3,
         n2,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[4] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex2, positionTextureVertex, positionTextureVertex4, positionTextureVertex3},
         n + n5,
         n2 + n5,
         n + n5 + n3,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      this.texturedQuadArray[5] = new TexturedQuad(
         new PositionTextureVertex[]{positionTextureVertex5, positionTextureVertex6, positionTextureVertex7, positionTextureVertex8},
         n + n5 + n3 + n5,
         n2 + n5,
         n + n5 + n3 + n5 + n3,
         n2 + n5 + n4,
         modelRenderer.textureWidth,
         modelRenderer.textureHeight
      );
      if (modelRenderer.mirror) {
         for (int i = 0; i < this.texturedQuadArray.length; i++) {
            this.texturedQuadArray[i].flipFace();
         }
      }
   }
}
