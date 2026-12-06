package net.minecraft.client.renderer.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.model.ModelZombieVillager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.layers.LayerVillagerArmor;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderZombie extends RenderBiped<EntityZombie> {
   private static final ResourceLocation zombieTextures = new ResourceLocation("textures/entity/zombie/zombie.png");
   private static final ResourceLocation zombieVillagerTextures = new ResourceLocation("textures/entity/zombie/zombie_villager.png");
   private final ModelZombieVillager zombieVillagerModel;
   private final List<LayerRenderer<EntityZombie>> zombieLayerRenderers;
   private final List<LayerRenderer<EntityZombie>> zombieVillagerLayerRenderers;
   private final ModelBiped zombieModel;

   private void setModelForZombieType(EntityZombie entityZombie) {
      if (entityZombie.isVillager()) {
         this.mainModel = this.zombieVillagerModel;
         this.layerRenderers = this.zombieVillagerLayerRenderers;
      } else {
         this.mainModel = this.zombieModel;
         this.layerRenderers = this.zombieLayerRenderers;
      }

      this.modelBipedMain = (ModelBiped)this.mainModel;
   }

   public RenderZombie(RenderManager renderManager) {
      super(renderManager, new ModelZombie(), 0.5F, 1.0F);
      LayerRenderer layerRenderer = (LayerRenderer)this.layerRenderers.get(0);
      this.zombieModel = this.modelBipedMain;
      this.zombieVillagerModel = new ModelZombieVillager();
      this.addLayer(new LayerHeldItem(this));
      LayerBipedArmor layerBipedArmor = new LayerBipedArmor(this) {
         @Override
         public void initArmor() {
            this.modelLeggings = new ModelZombie(0.5F, true);
            this.modelArmor = new ModelZombie(1.0F, true);
         }
      };
      this.addLayer(layerBipedArmor);
      this.zombieLayerRenderers = Lists.<LayerRenderer<EntityZombie>>newArrayList(this.layerRenderers);
      if (layerRenderer instanceof LayerCustomHead) {
         this.removeLayer(layerRenderer);
         this.addLayer(new LayerCustomHead(this.zombieVillagerModel.bipedHead));
      }

      this.removeLayer(layerBipedArmor);
      this.addLayer(new LayerVillagerArmor(this));
      this.zombieVillagerLayerRenderers = Lists.<LayerRenderer<EntityZombie>>newArrayList(this.layerRenderers);
   }

   public void doRender(EntityZombie entityZombie, double d, double d2, double d3, float f, float f2) {
      this.setModelForZombieType(entityZombie);
      super.doRender(entityZombie, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityZombie entityZombie) {
      return entityZombie.isVillager() ? zombieVillagerTextures : zombieTextures;
   }

   public void rotateCorpse(EntityZombie entityZombie, float f, float f2, float f3) {
      if (entityZombie.isConverting()) {
         f2 += (float)(MathHelper.calculateAmount2(entityZombie.ticksExisted * 3.25) * Math.PI * 0.25);
      }

      super.rotateCorpse(entityZombie, f, f2, f3);
   }
}
