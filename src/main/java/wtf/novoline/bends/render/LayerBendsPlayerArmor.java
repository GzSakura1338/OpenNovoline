package wtf.novoline.bends.render;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import wtf.novoline.bends.model.ModelBendsPlayerArmor;

public class LayerBendsPlayerArmor extends LayerArmorBase<ModelBiped> {
   public LayerBendsPlayerArmor(RendererLivingEntity<?> renderer) {
      super(renderer);
   }

   public void setModelPartVisible(ModelBiped modelBiped, int n) {
      this.setModelBiped(modelBiped);
      switch (n) {
         case 1:
            modelBiped.bipedRightLeg.showModel = true;
            modelBiped.bipedLeftLeg.showModel = true;
            break;
         case 2:
            modelBiped.bipedBody.showModel = true;
            modelBiped.bipedRightLeg.showModel = true;
            modelBiped.bipedLeftLeg.showModel = true;
            break;
         case 3:
            modelBiped.bipedBody.showModel = true;
            modelBiped.bipedRightArm.showModel = true;
            modelBiped.bipedLeftArm.showModel = true;
            break;
         case 4:
            modelBiped.bipedHead.showModel = true;
            modelBiped.bipedHeadwear.showModel = true;
      }
   }

   public void setModelBiped(ModelBiped modelBiped) {
      modelBiped.setInvisible(false);
   }

   public ModelBiped getArmorModelHook(EntityLivingBase entityLivingBase, ItemStack itemStack, int n, ModelBiped modelBiped) {
      ModelBiped modelBiped2 = itemStack.getItem().computeModelBiped(entityLivingBase, itemStack);
      return modelBiped2 == null ? modelBiped : modelBiped2;
   }

   @Override
   public void initArmor() {
      this.modelLeggings = new ModelBendsPlayerArmor(0.5F);
      this.modelArmor = new ModelBendsPlayerArmor(1.0F);
   }
}
