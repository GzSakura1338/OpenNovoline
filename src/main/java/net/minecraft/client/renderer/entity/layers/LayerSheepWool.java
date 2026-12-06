package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.ModelSheep1;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomColors;

public class LayerSheepWool implements LayerRenderer<EntitySheep> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/sheep/sheep_fur.png");
   private final ModelSheep1 sheepModel = new ModelSheep1();
   private final RenderSheep sheepRenderer;

   public LayerSheepWool(RenderSheep sheepRenderer) {
      this.sheepRenderer = sheepRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }

   public void doRenderLayer(EntitySheep entitySheep, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (!entitySheep.getSheared() && !entitySheep.isInvisible()) {
         this.sheepRenderer.bindTexture(TEXTURE);
         if (entitySheep.hasCustomName() && "jeb_".equals(entitySheep.getCustomNameTag())) {
            int n = entitySheep.ticksExisted / 25 + entitySheep.getEntityId();
            int n2 = EnumDyeColor.values().length;
            int n3 = n % n2;
            int n4 = (n + 1) % n2;
            float f8 = (entitySheep.ticksExisted % 25 + f3) / 25.0F;
            float[] fArray = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata(n3));
            float[] fArray2 = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata(n4));
            if (Config.isCustomColors()) {
               fArray = CustomColors.getSheepColors(EnumDyeColor.byMetadata(n3), fArray);
               fArray2 = CustomColors.getSheepColors(EnumDyeColor.byMetadata(n4), fArray2);
            }

            GlStateManager.color(
               fArray[0] * (1.0F - f8) + fArray2[0] * f8, fArray[1] * (1.0F - f8) + fArray2[1] * f8, fArray[2] * (1.0F - f8) + fArray2[2] * f8, 1.0F
            );
         } else {
            float[] fArray3 = EntitySheep.getDyeRgb(entitySheep.getFleeceColor());
            if (Config.isCustomColors()) {
               fArray3 = CustomColors.getSheepColors(entitySheep.getFleeceColor(), fArray3);
            }

            GlStateManager.color(fArray3[0], fArray3[1], fArray3[2], 1.0F);
         }

         this.sheepModel.setModelAttributes(this.sheepRenderer.getMainModel());
         this.sheepModel.setLivingAnimations(entitySheep, f, f2, f3);
         this.sheepModel.render(entitySheep, f, f2, f4, f5, f6, f7);
      }
   }
}
