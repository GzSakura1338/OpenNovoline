package wtf.novoline.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import wtf.novoline.enums.ViaProtocol;
import wtf.novoline.platform.ViaMCP;

public class AttackUtils {
   private static final Minecraft MINECRAFT = Minecraft.getMinecraft();
   private static final int CONSTANT_47 = 47;

   public static void attack(EntityPlayer entityPlayer, Entity entity) {
      if (ViaMCP.getViaMCP().getVersion() <= ViaProtocol.createProtocolVersion(47).getVersion()) {
         swingThenAttack(entityPlayer, entity);
      } else {
         attackThenSwing(entityPlayer, entity);
      }
   }

   public static void swingIfNotEntity(MovingObjectPosition movingObjectPosition) {
      if (movingObjectPosition != null && movingObjectPosition.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
         MINECRAFT.thePlayer.swingItem();
      }
   }

   public static void attackThenSwing(EntityPlayer entityPlayer, Entity entity) {
      MINECRAFT.playerController.attackEntity(entityPlayer, entity);
      MINECRAFT.thePlayer.swingItem();
   }

   public static void swingThenAttack(EntityPlayer entityPlayer, Entity entity) {
      MINECRAFT.thePlayer.swingItem();
      MINECRAFT.playerController.attackEntity(entityPlayer, entity);
   }
}
