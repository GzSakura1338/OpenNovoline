package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public class EntityFirework$Factory implements IParticleFactory {
   @Override
   public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      EntityFirework$SparkFX entityFirework$SparkFX = new EntityFirework$SparkFX(world, d, d2, d3, d4, d5, d6, Minecraft.getMinecraft().effectRenderer);
      entityFirework$SparkFX.setAlphaF(0.99F);
      return entityFirework$SparkFX;
   }
}
