package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityCritFX$Factory implements IParticleFactory {
   @Override
   public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      return new EntityBubbleFX(world, d, d2, d3, d4, d5, d6);
   }
}
