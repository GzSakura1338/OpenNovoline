package net.optifine;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.optifine.model.ModelUtils;

public class SmartLeaves {
   private static IBakedModel modelLeavesCullAcacia = null;
   private static IBakedModel modelLeavesCullBirch = null;
   private static IBakedModel modelLeavesCullDarkOak = null;
   private static IBakedModel modelLeavesCullJungle = null;
   private static IBakedModel modelLeavesCullOak = null;
   private static IBakedModel modelLeavesCullSpruce = null;
   private static List generalQuadsCullAcacia = null;
   private static List generalQuadsCullBirch = null;
   private static List generalQuadsCullDarkOak = null;
   private static List generalQuadsCullJungle = null;
   private static List generalQuadsCullOak = null;
   private static List generalQuadsCullSpruce = null;
   private static IBakedModel modelLeavesDoubleAcacia = null;
   private static IBakedModel modelLeavesDoubleBirch = null;
   private static IBakedModel modelLeavesDoubleDarkOak = null;
   private static IBakedModel modelLeavesDoubleJungle = null;
   private static IBakedModel modelLeavesDoubleOak = null;
   private static IBakedModel modelLeavesDoubleSpruce = null;

   public static IBakedModel createIBakedModel(IBakedModel iBakedModel) {
      if (!Config.isShaders()) {
         return iBakedModel;
      } else {
         List generalQuads = iBakedModel.getGeneralQuads();
         return generalQuads == generalQuadsCullAcacia
            ? modelLeavesDoubleAcacia
            : (
               generalQuads == generalQuadsCullBirch
                  ? modelLeavesDoubleBirch
                  : (
                     generalQuads == generalQuadsCullDarkOak
                        ? modelLeavesDoubleDarkOak
                        : (
                           generalQuads == generalQuadsCullJungle
                              ? modelLeavesDoubleJungle
                              : (generalQuads == generalQuadsCullOak ? modelLeavesDoubleOak : (generalQuads == generalQuadsCullSpruce ? modelLeavesDoubleSpruce : iBakedModel))
                        )
                  )
            );
      }
   }

   private static IBakedModel getModelDoubleFace(IBakedModel iBakedModel) {
      if (iBakedModel == null) {
         return null;
      } else if (iBakedModel.getGeneralQuads().size() > 0) {
         Config.warn("SmartLeaves: Model is not cube, general quads: " + iBakedModel.getGeneralQuads().size() + ", model: " + iBakedModel);
         return iBakedModel;
      } else {
         EnumFacing[] enumFacingArray = EnumFacing.VALUES;

         for (int i = 0; i < enumFacingArray.length; i++) {
            EnumFacing enumFacing = enumFacingArray[i];
            List list = iBakedModel.getFaceQuads(enumFacing);
            if (list.size() != 1) {
               Config.warn("SmartLeaves: Model is not cube, side: " + enumFacing + ", quads: " + list.size() + ", model: " + iBakedModel);
               return iBakedModel;
            }
         }

         IBakedModel iBakedModel2 = ModelUtils.duplicateModel(iBakedModel);
         List[] listArray = new List[enumFacingArray.length];

         for (int j = 0; j < enumFacingArray.length; j++) {
            EnumFacing enumFacing2 = enumFacingArray[j];
            List list2 = iBakedModel2.getFaceQuads(enumFacing2);
            BakedQuad bakedQuad = (BakedQuad)list2.get(0);
            BakedQuad bakedQuad2 = new BakedQuad((int[])bakedQuad.getVertexData().clone(), bakedQuad.getTintIndex(), bakedQuad.getFace(), bakedQuad.getSprite());
            int[] vertexData = bakedQuad2.getVertexData();
            int[] nArray = (int[])vertexData.clone();
            int n = vertexData.length / 4;
            System.arraycopy(vertexData, 0 * n, nArray, 3 * n, n);
            System.arraycopy(vertexData, 1 * n, nArray, 2 * n, n);
            System.arraycopy(vertexData, 2 * n, nArray, 1 * n, n);
            System.arraycopy(vertexData, 3 * n, nArray, 0 * n, n);
            System.arraycopy(nArray, 0, vertexData, 0, nArray.length);
            list2.add(bakedQuad2);
         }

         return iBakedModel2;
      }
   }

   public static void updateLeavesModels() {
      ArrayList arrayList = new ArrayList();
      modelLeavesCullAcacia = getModelCull("acacia", arrayList);
      modelLeavesCullBirch = getModelCull("birch", arrayList);
      modelLeavesCullDarkOak = getModelCull("dark_oak", arrayList);
      modelLeavesCullJungle = getModelCull("jungle", arrayList);
      modelLeavesCullOak = getModelCull("oak", arrayList);
      modelLeavesCullSpruce = getModelCull("spruce", arrayList);
      generalQuadsCullAcacia = getGeneralQuadsSafe(modelLeavesCullAcacia);
      generalQuadsCullBirch = getGeneralQuadsSafe(modelLeavesCullBirch);
      generalQuadsCullDarkOak = getGeneralQuadsSafe(modelLeavesCullDarkOak);
      generalQuadsCullJungle = getGeneralQuadsSafe(modelLeavesCullJungle);
      generalQuadsCullOak = getGeneralQuadsSafe(modelLeavesCullOak);
      generalQuadsCullSpruce = getGeneralQuadsSafe(modelLeavesCullSpruce);
      modelLeavesDoubleAcacia = getModelDoubleFace(modelLeavesCullAcacia);
      modelLeavesDoubleBirch = getModelDoubleFace(modelLeavesCullBirch);
      modelLeavesDoubleDarkOak = getModelDoubleFace(modelLeavesCullDarkOak);
      modelLeavesDoubleJungle = getModelDoubleFace(modelLeavesCullJungle);
      modelLeavesDoubleOak = getModelDoubleFace(modelLeavesCullOak);
      modelLeavesDoubleSpruce = getModelDoubleFace(modelLeavesCullSpruce);
      if (arrayList.size() > 0) {
         Config.handleText("Enable face culling: " + Config.arrayToString(arrayList.toArray()));
      }
   }

   public static IBakedModel getModelCull(String string, List list) {
      ModelManager modelManager = Config.getModelManager();
      if (modelManager == null) {
         return null;
      } else {
         ResourceLocation resourceLocation = new ResourceLocation("blockstates/" + string + "_leaves.json");
         if (Config.getDefiningResourcePack(resourceLocation) != Config.getDefaultResourcePack()) {
            return null;
         } else {
            ResourceLocation resourceLocation2 = new ResourceLocation("models/block/" + string + "_leaves.json");
            if (Config.getDefiningResourcePack(resourceLocation2) != Config.getDefaultResourcePack()) {
               return null;
            } else {
               ModelResourceLocation modelResourceLocation = new ModelResourceLocation(string + "_leaves", "normal");
               IBakedModel iBakedModel = modelManager.getModel(modelResourceLocation);
               if (iBakedModel != null && iBakedModel != modelManager.getMissingModel()) {
                  List generalQuads = iBakedModel.getGeneralQuads();
                  if (generalQuads.size() == 0) {
                     return iBakedModel;
                  } else if (generalQuads.size() != 6) {
                     return null;
                  } else {
                     for (Object object : generalQuads) {
                        List list3 = iBakedModel.getFaceQuads(((BakedQuad)object).getFace());
                        if (list3.size() > 0) {
                           return null;
                        }

                        list3.add(object);
                     }

                     generalQuads.clear();
                     list.add(string + "_leaves");
                     return iBakedModel;
                  }
               } else {
                  return null;
               }
            }
         }
      }
   }

   private static List getGeneralQuadsSafe(IBakedModel iBakedModel) {
      return iBakedModel == null ? null : iBakedModel.getGeneralQuads();
   }
}
