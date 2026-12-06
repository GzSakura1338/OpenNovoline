package net.minecraft.entity.boss;

public final class BossStatus {
   public static int statusBarTime;
   public static float healthScale;
   public static String bossName;
   public static boolean hasColorModifier;

   public static void setBossStatus(IBossDisplayData iBossDisplayData, boolean flag) {
      healthScale = iBossDisplayData.getHealth() / iBossDisplayData.getMaxHealth();
      statusBarTime = 100;
      bossName = iBossDisplayData.getDisplayName().getFormattedText();
      hasColorModifier = flag;
   }
}
