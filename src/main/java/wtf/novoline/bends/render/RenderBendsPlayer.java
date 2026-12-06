package wtf.novoline.bends.render;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerElytra;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.bends.BendsBooleanSetting;
import wtf.novoline.bends.BendsSetting;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.LayerBendsCustomHead;
import wtf.novoline.bends.model.ModelBendsPlayer;

public class RenderBendsPlayer extends RenderPlayer {
   private boolean flag;

   @Override
   public void renderLivingAt(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3) {
      super.renderLivingAt(abstractClientPlayer, d, d2, d3);
   }

   @Override
   public ModelPlayer getMainModel() {
      if (!(this.mainModel instanceof ModelBendsPlayer)) {
         this.mainModel = new ModelBendsPlayer(0.0F, this.flag);
      }

      return (ModelBendsPlayer)this.mainModel;
   }

   public void run2() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   @Override
   public ResourceLocation getEntityTexture(AbstractClientPlayer abstractClientPlayer) {
      return abstractClientPlayer.getLocationSkin();
   }

   private void setAbstractClientPlayer(AbstractClientPlayer abstractClientPlayer) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)this.getMainModel();
      if (abstractClientPlayer.isSpectator()) {
         modelBendsPlayer.setInvisible(false);
         modelBendsPlayer.bipedHead.showModel = true;
         modelBendsPlayer.bipedHeadwear.showModel = true;
      } else {
         ItemStack currentItem = abstractClientPlayer.inventory.getCurrentItem();
         modelBendsPlayer.setInvisible(true);
         modelBendsPlayer.bipedHeadwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.HAT);
         modelBendsPlayer.bipedBodyWear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.JACKET);
         modelBendsPlayer.bipedLeftLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_PANTS_LEG);
         modelBendsPlayer.bipedRightLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_PANTS_LEG);
         modelBendsPlayer.bipedLeftArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_SLEEVE);
         modelBendsPlayer.bipedRightArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_SLEEVE);
         modelBendsPlayer.heldItemLeft = 0;
         modelBendsPlayer.aimedBow = false;
         modelBendsPlayer.isSneak = abstractClientPlayer.isSneaking();
         if (currentItem == null) {
            modelBendsPlayer.heldItemRight = 0;
         } else {
            modelBendsPlayer.heldItemRight = 1;
            if (abstractClientPlayer.getItemInUseCount() > 0) {
               EnumAction itemUseAction = currentItem.getItemUseAction();
               if (itemUseAction == EnumAction.BLOCK) {
                  modelBendsPlayer.heldItemRight = 3;
               } else if (itemUseAction == EnumAction.BOW) {
                  modelBendsPlayer.aimedBow = true;
               }
            }
         }
      }
   }

   @Override
   public void preRenderCallback(AbstractClientPlayer abstractClientPlayer, float f) {
      float f2 = 0.9375F;
      GL11.glScalef(f2, f2, f2);
      ((ModelBendsPlayer)this.getMainModel()).setAbstractClientPlayer(abstractClientPlayer);
      ((ModelBendsPlayer)this.mainModel).setAmount2(0.0625F);
      BendsPlayerData bendsPlayerData = BendsPlayerData.createBendsPlayerData(abstractClientPlayer.getEntityId());
      if (((BendsBooleanSetting)BendsSetting.get("swordTrail")).value) {
         GL11.glPushMatrix();
         float f3 = 0.0625F;
         GL11.glScalef(-f3, -f3, f3);
         bendsPlayerData.swordTrail.render((ModelBendsPlayer)this.getMainModel());
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      ((ModelBendsPlayer)this.getMainModel()).setAmount3(0.0625F);
   }

   @Override
   public void rotateCorpse(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3) {
      super.rotateCorpse(abstractClientPlayer, f, f2, f3);
   }

   @Override
   public void renderLeftArm(AbstractClientPlayer abstractClientPlayer) {
      float f = 1.0F;
      GlStateManager.color(f, f, f, 1.0F);
      ModelPlayer mainModel = this.getMainModel();
      this.setAbstractClientPlayer(abstractClientPlayer);
      mainModel.isSneak = false;
      mainModel.swingProgress = 0.0F;
      mainModel.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, abstractClientPlayer);
      mainModel.renderLeftArm();
   }

   @Override
   public void renderRightArm(AbstractClientPlayer abstractClientPlayer) {
      float f = 1.0F;
      GlStateManager.color(f, f, f, 1.0F);
      ModelPlayer mainModel = this.getMainModel();
      this.setAbstractClientPlayer(abstractClientPlayer);
      mainModel.swingProgress = 0.0F;
      mainModel.isSneak = false;
      mainModel.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, abstractClientPlayer);
      mainModel.renderRightArm();
   }

   public RenderBendsPlayer(RenderManager renderManager) {
      super(renderManager, false);
      this.flag = false;
      this.mainModel = new ModelBendsPlayer(0.0F, false);
      this.layerRenderers.clear();
      this.addLayer(new LayerBendsPlayerArmor(this));
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerElytra(this));
      this.addLayer(new LayerBendsCustomHead((ModelBendsPlayer)this.getMainModel()));
   }

   public RenderBendsPlayer(RenderManager renderManager, boolean flag) {
      super(renderManager, flag);
      this.flag = flag;
      this.mainModel = new ModelBendsPlayer(0.0F, flag);
      this.layerRenderers.clear();
      this.addLayer(new LayerBendsPlayerArmor(this));
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerElytra(this));
      this.addLayer(new LayerBendsCustomHead((ModelBendsPlayer)this.getMainModel()));
   }
}
