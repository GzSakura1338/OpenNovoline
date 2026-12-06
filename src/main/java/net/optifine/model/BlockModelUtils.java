package net.optifine.model;

import java.util.ArrayList;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.BlockPartRotation;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import org.lwjgl.util.vector.Vector3f;

public class BlockModelUtils {
   public static IBakedModel makeModelCube(String string, int n) {
      TextureAtlasSprite textureAtlasSprite = Config.getMinecraft().getTextureMapBlocks().getAtlasSprite(string);
      return makeModelCube(textureAtlasSprite, n);
   }

   public static IBakedModel makeModelCube(TextureAtlasSprite textureAtlasSprite, int n) {
      ArrayList arrayList = new ArrayList();
      EnumFacing[] enumFacingArray = EnumFacing.VALUES;
      ArrayList arrayList2 = new ArrayList(enumFacingArray.length);

      for (int i = 0; i < enumFacingArray.length; i++) {
         EnumFacing enumFacing = enumFacingArray[i];
         ArrayList arrayList3 = new ArrayList();
         arrayList3.add(makeBakedQuad(enumFacing, textureAtlasSprite, n));
         arrayList2.add(arrayList3);
      }

      return new SimpleBakedModel(arrayList, arrayList2, true, true, textureAtlasSprite, ItemCameraTransforms.DEFAULT);
   }

   private static BakedQuad makeBakedQuad(EnumFacing enumFacing, TextureAtlasSprite textureAtlasSprite, int n) {
      Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
      Vector3f vector3f2 = new Vector3f(16.0F, 16.0F, 16.0F);
      BlockFaceUV blockFaceUV = new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0);
      BlockPartFace blockPartFace = new BlockPartFace(enumFacing, n, "#" + enumFacing.getName(), blockFaceUV);
      ModelRotation modelRotation = ModelRotation.X0_Y0;
      Object object = null;
      boolean flag = false;
      boolean flag2 = true;
      FaceBakery faceBakery = new FaceBakery();
      return faceBakery.makeBakedQuad(vector3f, vector3f2, blockPartFace, textureAtlasSprite, enumFacing, modelRotation, (BlockPartRotation)object, flag, flag2);
   }
}
