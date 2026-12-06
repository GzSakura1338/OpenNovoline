package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import wtf.novoline.bends.animation.attack.AttackCombo0;
import wtf.novoline.bends.animation.attack.AttackCombo1;
import wtf.novoline.bends.animation.attack.AttackCombo2;
import wtf.novoline.bends.animation.attack.AttackStance;
import wtf.novoline.bends.animation.attack.Punch;
import wtf.novoline.bends.animation.attack.PunchStance;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.pack.BendsPack;

public class AttackAnimation extends BendsAnimation {
   @Override
   public String getName() {
      return "attack";
   }

   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      boolean flag = false;
      EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
      if (entityPlayer.getCurrentEquippedItem() != null) {
         if (bendsPlayerData.ticksAfterPunch < 10.0F) {
            if (bendsPlayerData.intValue2 == 1) {
               AttackCombo0.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack");
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack_0");
            } else if (bendsPlayerData.intValue2 == 2) {
               AttackCombo1.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack");
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack_1");
            } else if (bendsPlayerData.intValue2 == 3) {
               AttackCombo2.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack");
               BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack_2");
            }
         } else if (bendsPlayerData.ticksAfterPunch < 60.0F) {
            AttackStance.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
            BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack_stance");
         }
      } else if (bendsPlayerData.ticksAfterPunch < 10.0F) {
         Punch.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
         BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "attack");
         BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "punch");
      } else if (bendsPlayerData.ticksAfterPunch < 60.0F) {
         PunchStance.animate((EntityPlayer)entityLivingBase, modelBendsPlayer, bendsPlayerData);
         BendsPack.handleModelBendsPlayer(modelBendsPlayer, "player", "punch_stance");
      }
   }
}
