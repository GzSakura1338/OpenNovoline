package net.minecraft.client.particle;

import cc.novoline.misc.EntityFXSub;
import net.minecraft.world.World;

public class EntityBubbleFX extends EntitySmokeFX {
   public EntityBubbleFX(World world, double d, double d2, double d3, double d4, double d5, double d6) {
      super(world, d, d2, d3, d4, d5, d6, 2.5F);
   }

   public static class Factory implements IParticleFactory {
      @Override
      public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
         return new EntityFXSub(world, d, d2, d3, d4, d5, d6);
      }
   }
}
