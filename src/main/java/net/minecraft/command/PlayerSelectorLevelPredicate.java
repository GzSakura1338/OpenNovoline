package net.minecraft.command;

import com.google.common.base.Predicate;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;

public final class PlayerSelectorLevelPredicate implements Predicate<Entity> {
   public final int intValue;
   public final int intValue2;

   public PlayerSelectorLevelPredicate(int intValue, int intValue2) {
      this.intValue = intValue;
      this.intValue2 = intValue2;
   }

   public boolean apply(Entity entity) {
      int n = PlayerSelector.normalizeAngle((int)Math.floor(entity.rotationYaw));
      return this.intValue > this.intValue2 ? n >= this.intValue || n <= this.intValue2 : n >= this.intValue && n <= this.intValue2;
   }
}
