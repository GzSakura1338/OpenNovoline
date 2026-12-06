package cc.novoline.synthetic;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.EnumParticleTypes;

public class SpawnParticleCall {
   public static void spawnParticle(
      WorldClient worldClient, EnumParticleTypes enumParticleTypes, double d, double d2, double d3, double d4, double d5, double d6, int[] nArray
   ) {
      worldClient.spawnParticle(enumParticleTypes, d, d2, d3, d4, d5, d6, nArray);
   }
}
