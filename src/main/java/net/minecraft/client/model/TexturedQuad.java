package net.minecraft.client.model;

import wtf.novoline.utils.Vec3d;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.optifine.shaders.SVertexFormat;
import net.optifine.shaders.Shaders;

public class TexturedQuad {
   public int nVertices;
   private boolean invertNormal;
   public PositionTextureVertex[] vertexPositions;

   public TexturedQuad(PositionTextureVertex[] positionTextureVertexArray) {
      this.vertexPositions = positionTextureVertexArray;
      this.nVertices = positionTextureVertexArray.length;
   }

   public TexturedQuad(PositionTextureVertex[] positionTextureVertexArray, int n, int n2, int n3, int n4, float f, float f2) {
      this(positionTextureVertexArray);
      float f3 = 0.0F / f;
      float f4 = 0.0F / f2;
      positionTextureVertexArray[0] = positionTextureVertexArray[0].setTexturePosition(n3 / f - f3, n2 / f2 + f4);
      positionTextureVertexArray[1] = positionTextureVertexArray[1].setTexturePosition(n / f + f3, n2 / f2 + f4);
      positionTextureVertexArray[2] = positionTextureVertexArray[2].setTexturePosition(n / f + f3, n4 / f2 - f4);
      positionTextureVertexArray[3] = positionTextureVertexArray[3].setTexturePosition(n3 / f - f3, n4 / f2 - f4);
   }

   public void draw(WorldRenderer worldRenderer, float f) {
      Vec3d vec3d = this.vertexPositions[1].vector3D.computeVec3d4(this.vertexPositions[0].vector3D);
      Vec3d vec3d2 = this.vertexPositions[1].vector3D.computeVec3d4(this.vertexPositions[2].vector3D);
      Vec3d vec3d3 = vec3d2.computeVec3d2(vec3d).getVec3d();
      float f2 = (float)vec3d3.doubleValue;
      float f3 = (float)vec3d3.doubleValue3;
      float f4 = (float)vec3d3.doubleValue2;
      if (this.invertNormal) {
         f2 = -f2;
         f3 = -f3;
         f4 = -f4;
      }

      if (Shaders.shaderPackLoaded) {
         worldRenderer.begin(7, SVertexFormat.defVertexFormatTextured);
      } else {
         worldRenderer.begin(7, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);
      }

      for (int i = 0; i < 4; i++) {
         PositionTextureVertex positionTextureVertex = this.vertexPositions[i];
         worldRenderer.pos(positionTextureVertex.vector3D.doubleValue * f, positionTextureVertex.vector3D.doubleValue3 * f, positionTextureVertex.vector3D.doubleValue2 * f)
            .tex(positionTextureVertex.texturePositionX, positionTextureVertex.texturePositionY)
            .normal(f2, f3, f4)
            .endVertex();
      }

      Tessellator.getInstance().draw();
   }

   public void flipFace() {
      PositionTextureVertex[] positionTextureVertexArray = new PositionTextureVertex[this.vertexPositions.length];

      for (int i = 0; i < this.vertexPositions.length; i++) {
         positionTextureVertexArray[i] = this.vertexPositions[this.vertexPositions.length - i - 1];
      }

      this.vertexPositions = positionTextureVertexArray;
   }
}
