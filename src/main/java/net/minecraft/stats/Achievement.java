package net.minecraft.stats;

import cc.novoline.misc.HasText2;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.StatCollector;

public class Achievement extends StatBase {
   public final int displayRow;
   private HasText2 statStringFormatter;
   public final ItemStack theItemStack;
   private final String achievementDescription;
   public final Achievement parentAchievement;
   public final int displayColumn;
   private boolean isSpecial;

   public String getDescription() {
      return this.statStringFormatter != null
         ? this.statStringFormatter.computeText(StatCollector.translateToLocal(this.achievementDescription))
         : StatCollector.translateToLocal(this.achievementDescription);
   }

   public Achievement(String statId, String string, int n, int n2, Item item, Achievement parentAchievement) {
      this(statId, string, n, n2, new ItemStack(item), parentAchievement);
   }

   public Achievement setStatStringFormatter(HasText2 hasText2) {
      this.statStringFormatter = hasText2;
      return this;
   }

   @Override
   public IChatComponent getStatName() {
      IChatComponent statName = super.getStatName();
      statName.getChatStyle().setColor(this.getSpecial() ? EnumChatFormatting.DARK_PURPLE : EnumChatFormatting.GREEN);
      return statName;
   }

   public boolean getSpecial() {
      return this.isSpecial;
   }

   public Achievement(String statId, String string, int n, int n2, ItemStack theItemStack, Achievement parentAchievement) {
      super(statId, new ChatComponentTranslation("achievement." + string));
      this.theItemStack = theItemStack;
      this.achievementDescription = "achievement." + string + ".desc";
      this.displayColumn = n;
      this.displayRow = n2;
      if (n < AchievementList.minDisplayColumn) {
         AchievementList.minDisplayColumn = n;
      }

      if (n2 < AchievementList.minDisplayRow) {
         AchievementList.minDisplayRow = n2;
      }

      if (n > AchievementList.maxDisplayColumn) {
         AchievementList.maxDisplayColumn = n;
      }

      if (n2 > AchievementList.maxDisplayRow) {
         AchievementList.maxDisplayRow = n2;
      }

      this.parentAchievement = parentAchievement;
   }

   public Achievement initIndependentStat() {
      this.isIndependent = true;
      return this;
   }

   public Achievement setSpecial() {
      this.isSpecial = true;
      return this;
   }

   @Override
   public boolean isAchievement() {
      return true;
   }

   public Achievement registerStat() {
      super.registerStat();
      AchievementList.achievementList.add(this);
      return this;
   }

   public Achievement(String statId, String string, int n, int n2, Block block, Achievement parentAchievement) {
      this(statId, string, n, n2, new ItemStack(block), parentAchievement);
   }

   public Achievement setSerializableClass(Class<? extends IJsonSerializable> clazz) {
      return (Achievement)super.setSerializableClass(clazz);
   }
}
