package net.optifine.player;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.src.Config;

public class PlayerConfiguration {
   private boolean initialized;
   private PlayerItemModel[] playerItemModels = new PlayerItemModel[0];

   public void addPlayerItemModel(PlayerItemModel playerItemModel) {
      this.playerItemModels = (PlayerItemModel[])Config.addObjectToArray(this.playerItemModels, playerItemModel);
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public PlayerItemModel[] getPlayerItemModels() {
      return this.playerItemModels;
   }

   public PlayerConfiguration() {
      this.initialized = false;
   }

   public void setInitialized(boolean flag) {
      this.initialized = flag;
   }

   public void renderPlayerItems(ModelBiped modelBiped, AbstractClientPlayer abstractClientPlayer, float f, float f2) {
      if (this.initialized) {
         for (int i = 0; i < this.playerItemModels.length; i++) {
            PlayerItemModel playerItemModel = this.playerItemModels[i];
            playerItemModel.render(modelBiped, abstractClientPlayer, f, f2);
         }
      }
   }
}
