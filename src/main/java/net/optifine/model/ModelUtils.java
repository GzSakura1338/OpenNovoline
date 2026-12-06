package net.optifine.model;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;

public class ModelUtils {
   public static BakedQuad duplicateQuad(BakedQuad bakedQuad) {
      return new BakedQuad((int[])bakedQuad.getVertexData().clone(), bakedQuad.getTintIndex(), bakedQuad.getFace(), bakedQuad.getSprite());
   }

   public static void dbgQuad(String string, BakedQuad bakedQuad, String string2) {
      Config.handleText(
         string2
            + "Quad: "
            + bakedQuad.getClass().getName()
            + ", type: "
            + string
            + ", face: "
            + bakedQuad.getFace()
            + ", tint: "
            + bakedQuad.getTintIndex()
            + ", sprite: "
            + bakedQuad.getSprite()
      );
      dbgVertexData(bakedQuad.getVertexData(), "  " + string2);
   }

   public static List duplicateQuadList(List list) {
      ArrayList arrayList = new ArrayList();

      for (Object object : list) {
         BakedQuad bakedQuad = duplicateQuad((BakedQuad)object);
         arrayList.add(bakedQuad);
      }

      return arrayList;
   }

   public static void dbgVertexData(int[] nArray, String string) {
      int n = nArray.length / 4;
      Config.handleText(string + "Length: " + nArray.length + ", step: " + n);

      for (int i = 0; i < 4; i++) {
         int n2 = i * n;
         float f = Float.intBitsToFloat(nArray[n2 + 0]);
         float f2 = Float.intBitsToFloat(nArray[n2 + 1]);
         float f3 = Float.intBitsToFloat(nArray[n2 + 2]);
         int n3 = nArray[n2 + 3];
         float f4 = Float.intBitsToFloat(nArray[n2 + 4]);
         float f5 = Float.intBitsToFloat(nArray[n2 + 5]);
         Config.handleText(string + i + " xyz: " + f + "," + f2 + "," + f3 + " col: " + n3 + " u,v: " + f4 + "," + f5);
      }
   }

   private static void dbgQuads(String string, List list, String string2) {
      for (Object object : list) {
         dbgQuad(string, (BakedQuad)object, string2);
      }
   }

   public static void dbgModel(IBakedModel iBakedModel) {
      if (iBakedModel != null) {
         Config.handleText(
            "Model: "
               + iBakedModel
               + ", ao: "
               + iBakedModel.isAmbientOcclusion()
               + ", gui3d: "
               + iBakedModel.isGui3d()
               + ", builtIn: "
               + iBakedModel.isBuiltInRenderer()
               + ", particle: "
               + iBakedModel.getParticleTexture()
         );
         EnumFacing[] enumFacingArray = EnumFacing.VALUES;

         for (int i = 0; i < enumFacingArray.length; i++) {
            EnumFacing enumFacing = enumFacingArray[i];
            List list = iBakedModel.getFaceQuads(enumFacing);
            dbgQuads(enumFacing.getName(), list, "  ");
         }

         List generalQuads = iBakedModel.getGeneralQuads();
         dbgQuads("General", generalQuads, "  ");
      }
   }

   public static IBakedModel duplicateModel(IBakedModel iBakedModel) {
      List list = duplicateQuadList(iBakedModel.getGeneralQuads());
      EnumFacing[] enumFacingArray = EnumFacing.VALUES;
      ArrayList arrayList = new ArrayList();

      for (int i = 0; i < enumFacingArray.length; i++) {
         EnumFacing enumFacing = enumFacingArray[i];
         List list2 = iBakedModel.getFaceQuads(enumFacing);
         List list3 = duplicateQuadList(list2);
         arrayList.add(list3);
      }

      return new SimpleBakedModel(list, arrayList, iBakedModel.isAmbientOcclusion(), iBakedModel.isGui3d(), iBakedModel.getParticleTexture(), iBakedModel.getItemCameraTransforms());
   }
}
