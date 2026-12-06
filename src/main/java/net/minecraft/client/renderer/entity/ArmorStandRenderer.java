package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelArmorStand;
import net.minecraft.client.model.ModelArmorStandArmor;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ArmorStandRenderer extends RendererLivingEntity<EntityArmorStand> {
   public static final ResourceLocation TEXTURE_ARMOR_STAND = new ResourceLocation("textures/entity/armorstand/wood.png");

   public boolean canRenderName(EntityArmorStand entityArmorStand) {
      return entityArmorStand.getAlwaysRenderNameTag();
   }

   public ArmorStandRenderer(RenderManager renderManager) {
      super(renderManager, new ModelArmorStand(), 0.0F);
      LayerBipedArmor layerBipedArmor = new LayerBipedArmor(this) {
         @Override
         public void initArmor() {
            this.modelLeggings = new ModelArmorStandArmor(0.5F);
            this.modelArmor = new ModelArmorStandArmor(1.0F);
         }
      };
      this.addLayer(layerBipedArmor);
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerCustomHead(this.getMainModel().bipedHead));
   }

   public void rotateCorpse(EntityArmorStand entityArmorStand, float f, float f2, float f3) {
      GL11.glRotatef(180.0F - f2, 0.0F, 1.0F, 0.0F);
   }

   public ModelArmorStand getMainModel() {
      return (ModelArmorStand)super.getMainModel();
   }

   public ResourceLocation getEntityTexture(EntityArmorStand entityArmorStand) {
      return TEXTURE_ARMOR_STAND;
   }
}
