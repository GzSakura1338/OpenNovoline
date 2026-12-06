package net.minecraft.client.model;

import wtf.novoline.utils.Vec3d;

public class PositionTextureVertex {
   public float texturePositionX;
   public float texturePositionY;
   public Vec3d vector3D;

   public PositionTextureVertex(float f, float f2, float f3, float texturePositionX, float texturePositionY) {
      this(new Vec3d(f, f2, f3), texturePositionX, texturePositionY);
   }

   public PositionTextureVertex setTexturePosition(float f, float f2) {
      return new PositionTextureVertex(this, f, f2);
   }

   public PositionTextureVertex(PositionTextureVertex positionTextureVertex, float texturePositionX, float texturePositionY) {
      this.vector3D = positionTextureVertex.vector3D;
      this.texturePositionX = texturePositionX;
      this.texturePositionY = texturePositionY;
   }

   public PositionTextureVertex(Vec3d vector3D, float texturePositionX, float texturePositionY) {
      this.vector3D = vector3D;
      this.texturePositionX = texturePositionX;
      this.texturePositionY = texturePositionY;
   }
}
