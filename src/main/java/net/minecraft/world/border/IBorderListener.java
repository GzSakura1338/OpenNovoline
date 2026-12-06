package net.minecraft.world.border;

public interface IBorderListener {
   void onDamageBufferChanged(WorldBorder worldBorder, double d);

   void onDamageAmountChanged(WorldBorder worldBorder, double d);

   void onWarningDistanceChanged(WorldBorder worldBorder, int n);

   void onWarningTimeChanged(WorldBorder worldBorder, int n);

   void onTransitionStarted(WorldBorder worldBorder, double d, double d2, long l);

   void onCenterChanged(WorldBorder worldBorder, double d, double d2);

   void onSizeChanged(WorldBorder worldBorder, double d);
}
