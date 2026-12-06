package net.minecraft.potion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.src.Config;
import net.optifine.CustomColors;

public class PotionHelper {
   private static final String[] potionPrefixes = new String[]{
      "potion.prefix.mundane",
      "potion.prefix.uninteresting",
      "potion.prefix.bland",
      "potion.prefix.clear",
      "potion.prefix.milky",
      "potion.prefix.diffuse",
      "potion.prefix.artless",
      "potion.prefix.thin",
      "potion.prefix.awkward",
      "potion.prefix.flat",
      "potion.prefix.bulky",
      "potion.prefix.bungling",
      "potion.prefix.buttered",
      "potion.prefix.smooth",
      "potion.prefix.suave",
      "potion.prefix.debonair",
      "potion.prefix.thick",
      "potion.prefix.elegant",
      "potion.prefix.fancy",
      "potion.prefix.charming",
      "potion.prefix.dashing",
      "potion.prefix.refined",
      "potion.prefix.cordial",
      "potion.prefix.sparkling",
      "potion.prefix.potent",
      "potion.prefix.foul",
      "potion.prefix.odorless",
      "potion.prefix.rank",
      "potion.prefix.harsh",
      "potion.prefix.acrid",
      "potion.prefix.gross",
      "potion.prefix.stinky"
   };
   private static final Map potionRequirements = Maps.newHashMap();
   private static final Map potionAmplifiers = Maps.newHashMap();
   private static final Map DATAVALUE_COLORS = Maps.newHashMap();

   public static void run() {
      DATAVALUE_COLORS.clear();
   }

   static {
      potionRequirements.put(Potion.regeneration.getId(), "0 & !1 & !2 & !3 & 0+6");
      potionRequirements.put(Potion.moveSpeed.getId(), "!0 & 1 & !2 & !3 & 1+6");
      potionRequirements.put(Potion.fireResistance.getId(), "0 & 1 & !2 & !3 & 0+6");
      potionRequirements.put(Potion.heal.getId(), "0 & !1 & 2 & !3");
      potionRequirements.put(Potion.poison.getId(), "!0 & !1 & 2 & !3 & 2+6");
      potionRequirements.put(Potion.weakness.getId(), "!0 & !1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.harm.getId(), "!0 & !1 & 2 & 3");
      potionRequirements.put(Potion.moveSlowdown.getId(), "!0 & 1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.damageBoost.getId(), "0 & !1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.nightVision.getId(), "!0 & 1 & 2 & !3 & 2+6");
      potionRequirements.put(Potion.invisibility.getId(), "!0 & 1 & 2 & 3 & 2+6");
      potionRequirements.put(Potion.waterBreathing.getId(), "0 & !1 & 2 & 3 & 2+6");
      potionRequirements.put(Potion.jump.getId(), "0 & 1 & !2 & 3 & 3+6");
      potionAmplifiers.put(Potion.moveSpeed.getId(), "5");
      potionAmplifiers.put(Potion.digSpeed.getId(), "5");
      potionAmplifiers.put(Potion.damageBoost.getId(), "5");
      potionAmplifiers.put(Potion.regeneration.getId(), "5");
      potionAmplifiers.put(Potion.harm.getId(), "5");
      potionAmplifiers.put(Potion.heal.getId(), "5");
      potionAmplifiers.put(Potion.resistance.getId(), "5");
      potionAmplifiers.put(Potion.poison.getId(), "5");
      potionAmplifiers.put(Potion.jump.getId(), "5");
   }

   public static String getPotionPrefix(int n) {
      int n2 = getPotionPrefixIndexFlags(n, 5, 4, 3, 2, 1);
      return potionPrefixes[n2];
   }

   private static int isFlagUnset(int n, int n2) {
      return checkFlag(n, n2) ? 0 : 1;
   }

   public static int getLiquidColor(int n, boolean flag) {
      Integer integer = PotionIntegerCache.getInteger(n);
      if (!flag) {
         if (DATAVALUE_COLORS.containsKey(integer)) {
            return (Integer)DATAVALUE_COLORS.get(integer);
         } else {
            int n2 = calcPotionLiquidColor(getPotionEffects(integer, false));
            DATAVALUE_COLORS.put(integer, n2);
            return n2;
         }
      } else {
         return calcPotionLiquidColor(getPotionEffects(integer, true));
      }
   }

   public static int calcPotionLiquidColor(Collection collection) {
      int n = 3694022;
      if (collection != null && !collection.isEmpty()) {
         float f = 0.0F;
         float f2 = 0.0F;
         float f3 = 0.0F;
         float f4 = 0.0F;

         for (Object object : collection) {
            PotionEffect potionEffect = (PotionEffect)object;
            if (potionEffect.getIsShowParticles()) {
               int liquidColor = Potion.potionTypes[potionEffect.getPotionID()].getLiquidColor();
               if (Config.isCustomColors()) {
                  liquidColor = CustomColors.getPotionColor(potionEffect.getPotionID(), liquidColor);
               }

               for (int i = 0; i <= potionEffect.getAmplifier(); i++) {
                  f += (liquidColor >> 16 & 0xFF) / 255.0F;
                  f2 += (liquidColor >> 8 & 0xFF) / 255.0F;
                  f3 += (liquidColor & 0xFF) / 255.0F;
                  f4++;
               }
            }
         }

         if (f4 == 0.0F) {
            return 0;
         } else {
            f = f / f4 * 255.0F;
            f2 = f2 / f4 * 255.0F;
            f3 = f3 / f4 * 255.0F;
            return (int)f << 16 | (int)f2 << 8 | (int)f3;
         }
      } else {
         if (Config.isCustomColors()) {
            n = CustomColors.getPotionColor(0, n);
         }

         return n;
      }
   }

   private static int countSetFlags(int n) {
      int n2;
      for (n2 = 0; n > 0; n2++) {
         n &= n - 1;
      }

      return n2;
   }

   public static int getPotionPrefixIndexFlags(int n, int n2, int n3, int n4, int n5, int n6) {
      return (checkFlag(n, n2) ? 16 : 0)
         | (checkFlag(n, n3) ? 8 : 0)
         | (checkFlag(n, n4) ? 4 : 0)
         | (checkFlag(n, n5) ? 2 : 0)
         | (checkFlag(n, n6) ? 1 : 0);
   }

   public static List getPotionEffects(int n, boolean flag) {
      ArrayList arrayList = null;

      for (Potion potion : Potion.potionTypes) {
         if (potion != null && (!potion.isUsable() || flag)) {
            String string = (String)potionRequirements.get(potion.getId());
            if (string != null) {
               int n2 = parsePotionEffects(string, 0, string.length(), n);
               if (n2 > 0) {
                  int n3 = 0;
                  String string2 = (String)potionAmplifiers.get(potion.getId());
                  if (string2 != null) {
                     n3 = parsePotionEffects(string2, 0, string2.length(), n);
                     if (n3 < 0) {
                        n3 = 0;
                     }
                  }

                  if (potion.isInstant()) {
                     n2 = 1;
                  } else {
                     n2 = 1200 * (n2 * 3 + (n2 - 1) * 2);
                     n2 >>= n3;
                     n2 = (int)Math.round(n2 * potion.getEffectiveness());
                     if ((n & 16384) != 0) {
                        n2 = (int)Math.round(n2 * 0.75 + 0.5);
                     }
                  }

                  if (arrayList == null) {
                     arrayList = Lists.newArrayList();
                  }

                  PotionEffect potionEffect = new PotionEffect(potion.getId(), n2, n3);
                  if ((n & 16384) != 0) {
                     potionEffect.setSplashPotion(true);
                  }

                  arrayList.add(potionEffect);
               }
            }
         }
      }

      return arrayList;
   }

   public static int applyIngredient(int n, String string) {
      int n2 = 0;
      int n3 = string.length();
      boolean flag = false;
      boolean flag2 = false;
      boolean flag3 = false;
      boolean flag4 = false;
      int n4 = 0;

      for (int i = n2; i < n3; i++) {
         char c = string.charAt(i);
         if (c >= '0' && c <= '9') {
            n4 *= 10;
            n4 = n4 + c - 48;
            flag = true;
         } else if (c == '!') {
            if (flag) {
               n = brewBitOperations(n, n4, flag3, flag2, flag4);
               flag4 = false;
               flag3 = false;
               flag = false;
               n4 = 0;
            }

            flag2 = true;
         } else if (c == '-') {
            if (flag) {
               n = brewBitOperations(n, n4, flag3, flag2, flag4);
               flag4 = false;
               flag2 = false;
               flag = false;
               n4 = 0;
            }

            flag3 = true;
         } else if (c == '+') {
            if (flag) {
               n = brewBitOperations(n, n4, flag3, flag2, flag4);
               flag4 = false;
               flag2 = false;
               flag3 = false;
               flag = false;
               n4 = 0;
            }
         } else if (c == '&') {
            if (flag) {
               n = brewBitOperations(n, n4, flag3, flag2, flag4);
               flag2 = false;
               flag3 = false;
               flag = false;
               n4 = 0;
            }

            flag4 = true;
         }
      }

      if (flag) {
         n = brewBitOperations(n, n4, flag3, flag2, flag4);
      }

      return n & 32767;
   }

   public static boolean checkFlag(int n, int n2) {
      return (n & 1 << n2) != 0;
   }

   public static boolean getAreAmbient(Collection collection) {
      for (Object object : collection) {
         if (!((PotionEffect)object).getIsAmbient()) {
            return false;
         }
      }

      return true;
   }

   private static int parsePotionEffects(String string, int n, int n2, int n3) {
      if (n < string.length() && n2 >= 0 && n < n2) {
         int n4 = string.indexOf(124, n);
         if (n4 >= 0 && n4 < n2) {
            int n5 = parsePotionEffects(string, n, n4 - 1, n3);
            if (n5 > 0) {
               return n5;
            } else {
               int n6 = parsePotionEffects(string, n4 + 1, n2, n3);
               return n6 > 0 ? n6 : 0;
            }
         } else {
            int n7 = string.indexOf(38, n);
            if (n7 >= 0 && n7 < n2) {
               int n8 = parsePotionEffects(string, n, n7 - 1, n3);
               if (n8 <= 0) {
                  return 0;
               } else {
                  int n9 = parsePotionEffects(string, n7 + 1, n2, n3);
                  return n9 <= 0 ? 0 : (n8 > n9 ? n8 : n9);
               }
            } else {
               boolean flag = false;
               boolean flag2 = false;
               boolean flag3 = false;
               boolean flag4 = false;
               boolean flag5 = false;
               int n10 = -1;
               int n11 = 0;
               int n12 = 0;
               int n13 = 0;

               for (int i = n; i < n2; i++) {
                  char c = string.charAt(i);
                  if (c >= '0' && c <= '9') {
                     if (flag) {
                        n12 = c - '0';
                        flag2 = true;
                     } else {
                        n11 *= 10;
                        n11 = n11 + c - 48;
                        flag3 = true;
                     }
                  } else if (c == '*') {
                     flag = true;
                  } else if (c == '!') {
                     if (flag3) {
                        n13 += getPotionEffect(flag4, flag2, flag5, n10, n11, n12, n3);
                        flag5 = false;
                        flag = false;
                        flag2 = false;
                        flag3 = false;
                        n12 = 0;
                        n11 = 0;
                        n10 = -1;
                     }

                     flag4 = true;
                  } else if (c == '-') {
                     if (flag3) {
                        n13 += getPotionEffect(flag4, flag2, flag5, n10, n11, n12, n3);
                        flag4 = false;
                        flag = false;
                        flag2 = false;
                        flag3 = false;
                        n12 = 0;
                        n11 = 0;
                        n10 = -1;
                     }

                     flag5 = true;
                  } else if (c != '=' && c != '<' && c != '>') {
                     if (c == '+' && flag3) {
                        n13 += getPotionEffect(flag4, flag2, flag5, n10, n11, n12, n3);
                        flag4 = false;
                        flag5 = false;
                        flag = false;
                        flag2 = false;
                        flag3 = false;
                        n12 = 0;
                        n11 = 0;
                        n10 = -1;
                     }
                  } else {
                     if (flag3) {
                        n13 += getPotionEffect(flag4, flag2, flag5, n10, n11, n12, n3);
                        flag4 = false;
                        flag5 = false;
                        flag = false;
                        flag2 = false;
                        flag3 = false;
                        n12 = 0;
                        n11 = 0;
                        n10 = -1;
                     }

                     if (c == '=') {
                        n10 = 0;
                     } else if (c == '<') {
                        n10 = 2;
                     } else if (c == '>') {
                        n10 = 1;
                     }
                  }
               }

               if (flag3) {
                  n13 += getPotionEffect(flag4, flag2, flag5, n10, n11, n12, n3);
               }

               return n13;
            }
         }
      } else {
         return 0;
      }
   }

   private static int brewBitOperations(int n, int n2, boolean flag, boolean flag2, boolean flag3) {
      if (flag3) {
         if (!checkFlag(n, n2)) {
            return 0;
         }
      } else if (flag) {
         n &= ~(1 << n2);
      } else if (flag2) {
         if ((n & 1 << n2) == 0) {
            n |= 1 << n2;
         } else {
            n &= ~(1 << n2);
         }
      } else {
         n |= 1 << n2;
      }

      return n;
   }

   private static int getPotionEffect(boolean flag, boolean flag2, boolean flag3, int n, int n2, int n3, int n4) {
      int n5 = 0;
      if (flag) {
         n5 = isFlagUnset(n4, n2);
      } else if (n != -1) {
         if (n == 0 && countSetFlags(n4) == n2) {
            n5 = 1;
         } else if (n == 1 && countSetFlags(n4) > n2) {
            n5 = 1;
         } else if (n == 2 && countSetFlags(n4) < n2) {
            n5 = 1;
         }
      } else {
         n5 = isFlagSet(n4, n2);
      }

      if (flag2) {
         n5 *= n3;
      }

      if (flag3) {
         n5 *= -1;
      }

      return n5;
   }

   private static int isFlagSet(int n, int n2) {
      return checkFlag(n, n2) ? 1 : 0;
   }
}
