package net.minecraft.world;

public enum EnumDifficulty {
   PEACEFUL(0, "options.difficulty.peaceful"),
   EASY(1, "options.difficulty.easy"),
   NORMAL(2, "options.difficulty.normal"),
   HARD(3, "options.difficulty.hard");

   private static final EnumDifficulty[] difficultyEnums = new EnumDifficulty[values().length];
   private final String difficultyResourceKey;
   private final int difficultyId;

   public int getDifficultyId() {
      return this.difficultyId;
   }

   static {
      for (EnumDifficulty enumDifficulty : values()) {
         difficultyEnums[enumDifficulty.difficultyId] = enumDifficulty;
      }
   }

   public String getDifficultyResourceKey() {
      return this.difficultyResourceKey;
   }

   private EnumDifficulty(int difficultyId, String difficultyResourceKey) {
      this.difficultyId = difficultyId;
      this.difficultyResourceKey = difficultyResourceKey;
   }

   public static EnumDifficulty getDifficultyEnum(int n) {
      return difficultyEnums[n % difficultyEnums.length];
   }
}
