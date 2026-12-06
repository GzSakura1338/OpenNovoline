package net.minecraft.client.renderer.entity;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.module.Modules;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerArrow;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerDeadmau5Head;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.KillAura;

public class RenderPlayer extends RendererLivingEntity<AbstractClientPlayer> {
   private boolean smallArms;

   public ResourceLocation getEntityTexture(AbstractClientPlayer abstractClientPlayer) {
      return abstractClientPlayer.getLocationSkin();
   }

   public void renderLivingAt(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3) {
      if (abstractClientPlayer.isEntityAlive() && abstractClientPlayer.isPlayerSleeping()) {
         super.renderLivingAt(abstractClientPlayer, d + abstractClientPlayer.renderOffsetX, d2 + abstractClientPlayer.renderOffsetY, d3 + abstractClientPlayer.renderOffsetZ);
      } else {
         super.renderLivingAt(abstractClientPlayer, d, d2, d3);
      }
   }

   public ModelPlayer getMainModel() {
      return (ModelPlayer)super.getMainModel();
   }

   public void rotateCorpse(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3) {
      if (abstractClientPlayer.isEntityAlive() && abstractClientPlayer.isPlayerSleeping()) {
         GL11.glRotatef(abstractClientPlayer.getBedOrientationInDegrees(), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.getDeathMaxRotation(abstractClientPlayer), 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      } else {
         super.rotateCorpse(abstractClientPlayer, f, f2, f3);
      }
   }

   public void preRenderCallback(AbstractClientPlayer abstractClientPlayer, float f) {
      float f2 = 0.9375F;
      GL11.glScalef(f2, f2, f2);
   }

   public void renderRightArm(AbstractClientPlayer abstractClientPlayer) {
      float f = 1.0F;
      GlStateManager.color(f, f, f, 1.0F);
      ModelPlayer mainModel = this.getMainModel();
      this.setModelVisibilities(abstractClientPlayer);
      mainModel.swingProgress = 0.0F;
      mainModel.isSneak = false;
      mainModel.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, abstractClientPlayer);
      mainModel.renderRightArm();
   }

   public RenderPlayer(RenderManager renderManager) {
      this(renderManager, false);
   }

   @Override
   public void transformHeldFull3DItemLayer() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   public void renderLeftArm(AbstractClientPlayer abstractClientPlayer) {
      float f = 1.0F;
      GlStateManager.color(f, f, f, 1.0F);
      ModelPlayer mainModel = this.getMainModel();
      this.setModelVisibilities(abstractClientPlayer);
      mainModel.isSneak = false;
      mainModel.swingProgress = 0.0F;
      mainModel.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, abstractClientPlayer);
      mainModel.renderLeftArm();
   }

   public void doRender(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3, float f, float f2) {
      if (!abstractClientPlayer.isUser() || this.renderManager.livingPlayer == abstractClientPlayer) {
         double d4 = d2;
         if (abstractClientPlayer.isSneaking() && !(abstractClientPlayer instanceof EntityPlayerSP)) {
            d4 = d2 - 0.125;
         }

         this.setModelVisibilities(abstractClientPlayer);
         super.doRender(abstractClientPlayer, d, d4, d3, f, f2);
      }
   }

   public void renderOffsetLivingLabel(AbstractClientPlayer abstractClientPlayer, double d, double d2, double d3, String string, float f, double d4) {
      if (d4 < 100.0) {
         Scoreboard worldScoreboard = abstractClientPlayer.getWorldScoreboard();
         ScoreObjective scoreObjective = worldScoreboard.getObjectiveInDisplaySlot(2);
         if (scoreObjective != null) {
            Score score = worldScoreboard.getValueFromObjective(abstractClientPlayer.getName(), scoreObjective);
            this.renderLivingLabel(abstractClientPlayer, score.getScorePoints() + " " + scoreObjective.getDisplayName(), d, d2, d3, 64);
            d2 += this.getFontRendererFromRenderManager().getHeight() * 1.15F * f;
         }
      }

      super.renderOffsetLivingLabel(abstractClientPlayer, d, d2, d3, string, f, d4);
   }

   private void setModelVisibilities(AbstractClientPlayer abstractClientPlayer) {
      ModelPlayer mainModel = this.getMainModel();
      if (abstractClientPlayer.isSpectator()) {
         mainModel.setInvisible(false);
         mainModel.bipedHead.showModel = true;
         mainModel.bipedHeadwear.showModel = true;
      } else {
         ItemStack currentItem = abstractClientPlayer.inventory.getCurrentItem();
         mainModel.setInvisible(true);
         mainModel.bipedHeadwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.HAT);
         mainModel.bipedBodyWear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.JACKET);
         mainModel.bipedLeftLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_PANTS_LEG);
         mainModel.bipedRightLegwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_PANTS_LEG);
         mainModel.bipedLeftArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.LEFT_SLEEVE);
         mainModel.bipedRightArmwear.showModel = abstractClientPlayer.isWearing(EnumPlayerModelParts.RIGHT_SLEEVE);
         mainModel.heldItemLeft = 0;
         mainModel.aimedBow = false;
         mainModel.isSneak = abstractClientPlayer.isSneaking();
         if (currentItem == null) {
            mainModel.heldItemRight = 0;
         } else {
            mainModel.heldItemRight = 1;
            KillAura module = Modules.KILLAURA.getModule();
            if (abstractClientPlayer instanceof EntityPlayerSP && module.shouldAutoblock()) {
               mainModel.heldItemRight = 3;
            } else if (abstractClientPlayer.getItemInUseCount() > 0) {
               EnumAction itemUseAction = currentItem.getItemUseAction();
               if (itemUseAction == EnumAction.BLOCK) {
                  mainModel.heldItemRight = 3;
               } else if (itemUseAction == EnumAction.BOW) {
                  mainModel.aimedBow = true;
               }
            }
         }
      }
   }

   public RenderPlayer(RenderManager renderManager, boolean flag) {
      super(renderManager, new ModelPlayer(0.0F, flag), 0.5F);
      this.smallArms = flag;
      this.addLayer(new LayerBipedArmor(this));
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerArrow(this));
      this.addLayer(new LayerDeadmau5Head(this));
      this.addLayer(new LayerCape(this));
      this.addLayer(new LayerCustomHead(this.getMainModel().bipedHead));
   }
}
