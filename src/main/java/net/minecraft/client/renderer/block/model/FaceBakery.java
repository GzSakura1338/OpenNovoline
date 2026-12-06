package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.EnumFaceDirection;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class FaceBakery {
   private static final float SCALE_ROTATION_22_5 = 1.0F / MathHelper.calculateAmount2((float) (Math.PI / 8)) - 1.0F;
   private static final float SCALE_ROTATION_GENERAL = 1.0F / MathHelper.calculateAmount2(Math.PI / 4) - 1.0F;

   private int[] makeQuadVertexData(
      BlockPartFace blockPartFace, TextureAtlasSprite textureAtlasSprite, EnumFacing enumFacing, float[] fArray, ITransformation iTransformation, BlockPartRotation blockPartRotation, boolean flag, boolean flag2
   ) {
      int n = 28;
      if (Shaders.shaderPackLoaded) {
         n = 56;
      }

      int[] nArray = new int[n];

      for (int i = 0; i < 4; i++) {
         this.fillVertexData(nArray, i, enumFacing, blockPartFace, fArray, textureAtlasSprite, iTransformation, blockPartRotation, flag, flag2);
      }

      return nArray;
   }

   public void lockUv(int[] nArray, EnumFacing enumFacing, BlockFaceUV blockFaceUV, TextureAtlasSprite textureAtlasSprite) {
      for (int i = 0; i < 4; i++) {
         this.lockVertexUv(i, nArray, enumFacing, blockFaceUV, textureAtlasSprite);
      }
   }

   public BakedQuad makeBakedQuad(
      Vector3f vector3f,
      Vector3f vector3f2,
      BlockPartFace blockPartFace,
      TextureAtlasSprite textureAtlasSprite,
      EnumFacing enumFacing,
      ITransformation iTransformation,
      BlockPartRotation blockPartRotation,
      boolean flag,
      boolean flag2
   ) {
      int[] nArray = this.makeQuadVertexData(blockPartFace, textureAtlasSprite, enumFacing, this.getPositionsDiv16(vector3f, vector3f2), iTransformation, blockPartRotation, flag, flag2);
      EnumFacing enumFacing2 = getFacingFromVertexData(nArray);
      if (flag) {
         this.lockUv(nArray, enumFacing2, blockPartFace.blockFaceUV, textureAtlasSprite);
      }

      if (blockPartRotation == null) {
         this.applyFacing(nArray, enumFacing2);
      }

      if (Reflector.reflectorMethod55.isActive()) {
         Reflector.handleReflectorMethod(Reflector.reflectorMethod55, nArray, enumFacing2);
      }

      return new BakedQuad(nArray, blockPartFace.tintIndex, enumFacing2, textureAtlasSprite);
   }

   private void fillVertexData(
      int[] nArray,
      int n,
      EnumFacing enumFacing,
      BlockPartFace blockPartFace,
      float[] fArray,
      TextureAtlasSprite textureAtlasSprite,
      ITransformation iTransformation,
      BlockPartRotation blockPartRotation,
      boolean flag,
      boolean flag2
   ) {
      EnumFacing enumFacing2 = iTransformation.rotate(enumFacing);
      int n2 = flag2 ? this.getFaceShadeColor(enumFacing2) : -1;
      EnumFaceDirection.VertexInformation vertexInformation = EnumFaceDirection.getFacing(enumFacing).getVertexInformation(n);
      Vector3f vector3f = new Vector3f(fArray[vertexInformation.xIndex], fArray[vertexInformation.yIndex], fArray[vertexInformation.zIndex]);
      this.rotatePart(vector3f, blockPartRotation);
      int n3 = this.rotateVertex(vector3f, enumFacing, n, iTransformation, flag);
      this.storeVertexData(nArray, n3, n, vector3f, n2, textureAtlasSprite, blockPartFace.blockFaceUV);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private float getFaceBrightness(EnumFacing enumFacing) {
      switch (enumFacing) {
         case DOWN:
            if (Shaders.shaderPackLoaded) {
               return Shaders.blockLightLevel05;
            }

            return 0.5F;
         case UP:
            return 1.0F;
         case NORTH:
         case SOUTH:
            if (Shaders.shaderPackLoaded) {
               return Shaders.blockLightLevel08;
            }

            return 0.8F;
         case WEST:
         case EAST:
            if (Shaders.shaderPackLoaded) {
               return Shaders.blockLightLevel06;
            }

            return 0.6F;
         default:
            return 1.0F;
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void rotatePart(Vector3f vector3f, BlockPartRotation blockPartRotation) {
      if (blockPartRotation != null) {
         Matrix4f matrixIdentity = this.getMatrixIdentity();
         Vector3f vector3f2 = new Vector3f(0.0F, 0.0F, 0.0F);
         switch (blockPartRotation.axis) {
            case X:
               Matrix4f.rotate(blockPartRotation.angle * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), matrixIdentity, matrixIdentity);
               vector3f2.set(0.0F, 1.0F, 1.0F);
               break;
            case Y:
               Matrix4f.rotate(blockPartRotation.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), matrixIdentity, matrixIdentity);
               vector3f2.set(1.0F, 0.0F, 1.0F);
               break;
            case Z:
               Matrix4f.rotate(blockPartRotation.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 0.0F, 1.0F), matrixIdentity, matrixIdentity);
               vector3f2.set(1.0F, 1.0F, 0.0F);
         }

         if (blockPartRotation.rescale) {
            if (Math.abs(blockPartRotation.angle) == 22.5F) {
               vector3f2.scale(SCALE_ROTATION_22_5);
            } else {
               vector3f2.scale(SCALE_ROTATION_GENERAL);
            }

            Vector3f.add(vector3f2, new Vector3f(1.0F, 1.0F, 1.0F), vector3f2);
         } else {
            vector3f2.set(1.0F, 1.0F, 1.0F);
         }

         this.rotateScale(vector3f, new Vector3f(blockPartRotation.origin), matrixIdentity, vector3f2);
      }
   }

   public BakedQuad makeBakedQuad(
      Vector3f vector3f,
      Vector3f vector3f2,
      BlockPartFace blockPartFace,
      TextureAtlasSprite textureAtlasSprite,
      EnumFacing enumFacing,
      ModelRotation modelRotation,
      BlockPartRotation blockPartRotation,
      boolean flag,
      boolean flag2
   ) {
      int[] nArray = this.makeQuadVertexData(blockPartFace, textureAtlasSprite, enumFacing, this.getPositionsDiv16(vector3f, vector3f2), modelRotation, blockPartRotation, flag, flag2);
      EnumFacing enumFacing2 = getFacingFromVertexData(nArray);
      if (flag) {
         this.lockUv(nArray, enumFacing2, blockPartFace.blockFaceUV, textureAtlasSprite);
      }

      if (blockPartRotation == null) {
         this.applyFacing(nArray, enumFacing2);
      }

      return new BakedQuad(nArray, blockPartFace.tintIndex, enumFacing2, textureAtlasSprite);
   }

   private Matrix4f getMatrixIdentity() {
      Matrix4f matrix4f = new Matrix4f();
      matrix4f.setIdentity();
      return matrix4f;
   }

   private void storeVertexData(int[] nArray, int n, int n2, Vector3f vector3f, int n3, TextureAtlasSprite textureAtlasSprite, BlockFaceUV blockFaceUV) {
      int n4 = nArray.length / 4;
      int n5 = n * n4;
      nArray[n5] = Float.floatToRawIntBits(vector3f.x);
      nArray[n5 + 1] = Float.floatToRawIntBits(vector3f.y);
      nArray[n5 + 2] = Float.floatToRawIntBits(vector3f.z);
      nArray[n5 + 3] = n3;
      nArray[n5 + 4] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedU(blockFaceUV.getU(n2)));
      nArray[n5 + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedV(blockFaceUV.getV(n2)));
   }

   private float[] getPositionsDiv16(Vector3f vector3f, Vector3f vector3f2) {
      float[] fArray = new float[EnumFacing.values().length];
      fArray[EnumFaceDirection.Constants.WEST_INDEX] = vector3f.x / 16.0F;
      fArray[EnumFaceDirection.Constants.DOWN_INDEX] = vector3f.y / 16.0F;
      fArray[EnumFaceDirection.Constants.NORTH_INDEX] = vector3f.z / 16.0F;
      fArray[EnumFaceDirection.Constants.EAST_INDEX] = vector3f2.x / 16.0F;
      fArray[EnumFaceDirection.Constants.UP_INDEX] = vector3f2.y / 16.0F;
      fArray[EnumFaceDirection.Constants.SOUTH_INDEX] = vector3f2.z / 16.0F;
      return fArray;
   }

   public int rotateVertex(Vector3f vector3f, EnumFacing enumFacing, int n, ITransformation iTransformation, boolean flag) {
      if (iTransformation == ModelRotation.X0_Y0) {
         return n;
      } else {
         if (Reflector.reflectorMethod74.isActive()) {
            Reflector.createObject2(Reflector.reflectorMethod74, vector3f, iTransformation.getMatrix4f());
         } else {
            this.rotateScale(vector3f, new Vector3f(0.5F, 0.5F, 0.5F), ((ModelRotation)iTransformation).getMatrix4d(), new Vector3f(1.0F, 1.0F, 1.0F));
         }

         return iTransformation.rotate(enumFacing, n);
      }
   }

   public static EnumFacing getFacingFromVertexData(int[] nArray) {
      int n = nArray.length / 4;
      int n2 = n * 2;
      int n3 = n * 3;
      Vector3f vector3f = new Vector3f(Float.intBitsToFloat(nArray[0]), Float.intBitsToFloat(nArray[1]), Float.intBitsToFloat(nArray[2]));
      Vector3f vector3f2 = new Vector3f(Float.intBitsToFloat(nArray[n]), Float.intBitsToFloat(nArray[n + 1]), Float.intBitsToFloat(nArray[n + 2]));
      Vector3f vector3f3 = new Vector3f(Float.intBitsToFloat(nArray[n2]), Float.intBitsToFloat(nArray[n2 + 1]), Float.intBitsToFloat(nArray[n2 + 2]));
      Vector3f vector3f4 = new Vector3f();
      Vector3f vector3f5 = new Vector3f();
      Vector3f vector3f6 = new Vector3f();
      Vector3f.sub(vector3f, vector3f2, vector3f4);
      Vector3f.sub(vector3f3, vector3f2, vector3f5);
      Vector3f.cross(vector3f5, vector3f4, vector3f6);
      float f = (float)Math.sqrt(vector3f6.x * vector3f6.x + vector3f6.y * vector3f6.y + vector3f6.z * vector3f6.z);
      vector3f6.x /= f;
      vector3f6.y /= f;
      vector3f6.z /= f;
      EnumFacing enumFacing = null;
      float f2 = 0.0F;

      for (EnumFacing enumFacing2 : EnumFacing.values()) {
         Vec3i directionVec = enumFacing2.getDirectionVec();
         Vector3f vector3f7 = new Vector3f(directionVec.getX(), directionVec.getY(), directionVec.getZ());
         float f3 = Vector3f.dot(vector3f6, vector3f7);
         if (f3 >= 0.0F && f3 > f2) {
            f2 = f3;
            enumFacing = enumFacing2;
         }
      }

      if (f2 < 0.719F) {
         if (enumFacing != EnumFacing.EAST && enumFacing != EnumFacing.WEST && enumFacing != EnumFacing.NORTH && enumFacing != EnumFacing.SOUTH) {
            enumFacing = EnumFacing.UP;
         } else {
            enumFacing = EnumFacing.NORTH;
         }
      }

      return enumFacing == null ? EnumFacing.UP : enumFacing;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void lockVertexUv(int n, int[] nArray, EnumFacing enumFacing, BlockFaceUV blockFaceUV, TextureAtlasSprite textureAtlasSprite) {
      int n2 = nArray.length / 4;
      int n3 = n2 * n;
      float f = Float.intBitsToFloat(nArray[n3]);
      float f2 = Float.intBitsToFloat(nArray[n3 + 1]);
      float f3 = Float.intBitsToFloat(nArray[n3 + 2]);
      if (f < -0.1F || f >= 1.1F) {
         f -= MathHelper.floor_float(f);
      }

      if (f2 < -0.1F || f2 >= 1.1F) {
         f2 -= MathHelper.floor_float(f2);
      }

      if (f3 < -0.1F || f3 >= 1.1F) {
         f3 -= MathHelper.floor_float(f3);
      }

      float f4 = 0.0F;
      float f5 = 0.0F;
      switch (enumFacing) {
         case DOWN:
            f4 = f * 16.0F;
            f5 = (1.0F - f3) * 16.0F;
            break;
         case UP:
            f4 = f * 16.0F;
            f5 = f3 * 16.0F;
            break;
         case NORTH:
            f4 = (1.0F - f) * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case SOUTH:
            f4 = f * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case WEST:
            f4 = f3 * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case EAST:
            f4 = (1.0F - f3) * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
      }

      int n4 = blockFaceUV.getVertexRotatedReverse(n) * n2;
      nArray[n4 + 4] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedU(f4));
      nArray[n4 + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedV(f5));
   }

   private int getFaceShadeColor(EnumFacing enumFacing) {
      float f = this.getFaceBrightness(enumFacing);
      int n = MathHelper.clamp_int((int)(f * 255.0F), 0, 255);
      return 0xFF000000 | n << 16 | n << 8 | n;
   }

   private void rotateScale(Vector3f vector3f, Vector3f vector3f2, Matrix4f matrix4f, Vector3f vector3f3) {
      Vector4f vector4f = new Vector4f(vector3f.x - vector3f2.x, vector3f.y - vector3f2.y, vector3f.z - vector3f2.z, 1.0F);
      Matrix4f.transform(matrix4f, vector4f, vector4f);
      vector4f.x = vector4f.x * vector3f3.x;
      vector4f.y = vector4f.y * vector3f3.y;
      vector4f.z = vector4f.z * vector3f3.z;
      vector3f.set(vector4f.x + vector3f2.x, vector4f.y + vector3f2.y, vector4f.z + vector3f2.z);
   }

   public int calculateNumber(Vector3f vector3f, EnumFacing enumFacing, ModelRotation modelRotation) {
      return this.calculateNumber(vector3f, enumFacing, modelRotation);
   }

   private void applyFacing(int[] nArray, EnumFacing enumFacing) {
      int[] nArray2 = new int[nArray.length];
      System.arraycopy(nArray, 0, nArray2, 0, nArray.length);
      float[] fArray = new float[EnumFacing.values().length];
      fArray[EnumFaceDirection.Constants.WEST_INDEX] = 999.0F;
      fArray[EnumFaceDirection.Constants.DOWN_INDEX] = 999.0F;
      fArray[EnumFaceDirection.Constants.NORTH_INDEX] = 999.0F;
      fArray[EnumFaceDirection.Constants.EAST_INDEX] = -999.0F;
      fArray[EnumFaceDirection.Constants.UP_INDEX] = -999.0F;
      fArray[EnumFaceDirection.Constants.SOUTH_INDEX] = -999.0F;
      int n = nArray.length / 4;

      for (int i = 0; i < 4; i++) {
         int n2 = n * i;
         float f = Float.intBitsToFloat(nArray2[n2]);
         float f2 = Float.intBitsToFloat(nArray2[n2 + 1]);
         float f3 = Float.intBitsToFloat(nArray2[n2 + 2]);
         if (f < fArray[EnumFaceDirection.Constants.WEST_INDEX]) {
            fArray[EnumFaceDirection.Constants.WEST_INDEX] = f;
         }

         if (f2 < fArray[EnumFaceDirection.Constants.DOWN_INDEX]) {
            fArray[EnumFaceDirection.Constants.DOWN_INDEX] = f2;
         }

         if (f3 < fArray[EnumFaceDirection.Constants.NORTH_INDEX]) {
            fArray[EnumFaceDirection.Constants.NORTH_INDEX] = f3;
         }

         if (f > fArray[EnumFaceDirection.Constants.EAST_INDEX]) {
            fArray[EnumFaceDirection.Constants.EAST_INDEX] = f;
         }

         if (f2 > fArray[EnumFaceDirection.Constants.UP_INDEX]) {
            fArray[EnumFaceDirection.Constants.UP_INDEX] = f2;
         }

         if (f3 > fArray[EnumFaceDirection.Constants.SOUTH_INDEX]) {
            fArray[EnumFaceDirection.Constants.SOUTH_INDEX] = f3;
         }
      }

      EnumFaceDirection enumFaceDirection = EnumFaceDirection.getFacing(enumFacing);

      for (int j = 0; j < 4; j++) {
         int n3 = n * j;
         EnumFaceDirection.VertexInformation vertexInformation = enumFaceDirection.getVertexInformation(j);
         float f4 = fArray[vertexInformation.xIndex];
         float f5 = fArray[vertexInformation.yIndex];
         float f6 = fArray[vertexInformation.zIndex];
         nArray[n3] = Float.floatToRawIntBits(f4);
         nArray[n3 + 1] = Float.floatToRawIntBits(f5);
         nArray[n3 + 2] = Float.floatToRawIntBits(f6);

         for (int k = 0; k < 4; k++) {
            int n4 = n * k;
            float f7 = Float.intBitsToFloat(nArray2[n4]);
            float f8 = Float.intBitsToFloat(nArray2[n4 + 1]);
            float f9 = Float.intBitsToFloat(nArray2[n4 + 2]);
            if (MathHelper.epsilonEquals(f4, f7) && MathHelper.epsilonEquals(f5, f8) && MathHelper.epsilonEquals(f6, f9)) {
               nArray[n3 + 4] = nArray2[n4 + 4];
               nArray[n3 + 4 + 1] = nArray2[n4 + 4 + 1];
            }
         }
      }
   }
}
