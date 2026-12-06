package net.optifine.player;

import java.util.Map;
import java.util.Set;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.src.Config;

public class PlayerItemsLayer implements LayerRenderer {
   private RenderPlayer renderPlayer = null;

   public PlayerItemsLayer(RenderPlayer renderPlayer) {
      this.renderPlayer = renderPlayer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public void renderEquippedItems(EntityLivingBase entityLivingBase, float f, float f2) {
      if (Config.isShowCapes() && entityLivingBase instanceof AbstractClientPlayer) {
         AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)entityLivingBase;
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableRescaleNormal();
         GlStateManager.enableCull();
         ModelPlayer mainModel = this.renderPlayer.getMainModel();
         PlayerConfigurations.renderPlayerItems(mainModel, abstractClientPlayer, f, f2);
         GlStateManager.disableCull();
      }
   }

   public static void register(Map map) {
      Set set = map.keySet();
      boolean flag = false;

      for (Object object : set) {
         Object object2 = map.get(object);
         if (object2 instanceof RenderPlayer) {
            RenderPlayer renderPlayer = (RenderPlayer)object2;
            renderPlayer.addLayer(new PlayerItemsLayer(renderPlayer));
            flag = true;
         }
      }

      if (!flag) {
         Config.warn("PlayerItemsLayer not registered");
      }
   }

   @Override
   public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.renderEquippedItems(entityLivingBase, f7, f3);
   }
}
