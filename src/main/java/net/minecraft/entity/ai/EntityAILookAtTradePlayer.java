package net.minecraft.entity.ai;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAILookAtTradePlayer extends EntityAIWatchClosest {
   private final EntityVillager theMerchant;

   public EntityAILookAtTradePlayer(EntityVillager theWatcher) {
      super(theWatcher, EntityPlayer.class, 8.0F);
      this.theMerchant = theWatcher;
   }

   @Override
   public boolean shouldExecute() {
      if (this.theMerchant.isTrading()) {
         this.closestEntity = this.theMerchant.getCustomer();
         return true;
      } else {
         return false;
      }
   }
}
