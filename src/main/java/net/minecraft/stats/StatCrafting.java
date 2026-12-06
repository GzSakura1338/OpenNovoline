package net.minecraft.stats;

import net.minecraft.item.Item;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.util.IChatComponent;

public class StatCrafting extends StatBase {
   private final Item item;

   public Item getItem() {
      return this.item;
   }

   public StatCrafting(String string, String string2, IChatComponent statName, Item item) {
      super(string + string2, statName);
      this.item = item;
      int n = Item.getIdFromItem(item);
      if (n != 0) {
         IScoreObjectiveCriteria.INSTANCES.put(string + n, this.getCriteria());
      }
   }
}
