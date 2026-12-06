package net.minecraft.client.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public abstract class ModelBase {
   public int textureHeight;
   public float swingProgress;
   private Map<String, TextureOffset> modelTextureMap;
   public List<ModelRenderer> boxList;
   public boolean isRiding;
   public boolean isChild = true;
   public int textureWidth;

   public ModelRenderer getRandomModelBox(Random random) {
      return (ModelRenderer)this.boxList.get(random.nextInt(this.boxList.size()));
   }

   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
   }

   public void setLivingAnimations(EntityLivingBase entityLivingBase, float f, float f2, float f3) {
   }

   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
   }

   public void setTextureOffset(String string, int n, int n2) {
      this.modelTextureMap.put(string, new TextureOffset(n, n2));
   }

   public TextureOffset getTextureOffset(String string) {
      return (TextureOffset)this.modelTextureMap.get(string);
   }

   public static void copyModelAngles(ModelRenderer modelRenderer, ModelRenderer modelRenderer2) {
      modelRenderer2.rotateAngleX = modelRenderer.rotateAngleX;
      modelRenderer2.rotateAngleY = modelRenderer.rotateAngleY;
      modelRenderer2.rotateAngleZ = modelRenderer.rotateAngleZ;
      modelRenderer2.rotationPointX = modelRenderer.rotationPointX;
      modelRenderer2.rotationPointY = modelRenderer.rotationPointY;
      modelRenderer2.rotationPointZ = modelRenderer.rotationPointZ;
   }

   public void setModelAttributes(ModelBase modelBase) {
      this.swingProgress = modelBase.swingProgress;
      this.isRiding = modelBase.isRiding;
      this.isChild = modelBase.isChild;
   }

   public ModelBase() {
      this.boxList = Lists.<ModelRenderer>newArrayList();
      this.modelTextureMap = Maps.<String, TextureOffset>newHashMap();
      this.textureWidth = 64;
      this.textureHeight = 32;
   }
}
