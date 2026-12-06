package wtf.novoline.bends;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import wtf.novoline.bends.BendsEntityRegistry;
import wtf.novoline.bends.render.RenderBendsPlayer;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.event.RenderStage;

public class BendsPlayerRenderListener {
   public static Frustum frustum = new Frustum();
   public static float floatValue;

   @EventTarget
   public void onRenderLiving(RenderLivingEvent renderLivingEvent) {
      if (renderLivingEvent.getRenderStage() == RenderStage.PRE) {
         if (!(renderLivingEvent.getEntity() instanceof EntityPlayer)) {
            return;
         }

         if (renderLivingEvent.getRendererLivingEntity() instanceof RenderBendsPlayer) {
            return;
         }

         if (BendsEntityRegistry.createBendsEntityRegistry(renderLivingEvent.getEntity()).flag) {
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)renderLivingEvent.getEntity();
            renderLivingEvent.setCancelled(true);
            BendsEntityRegistry.createRenderBendsPlayer(abstractClientPlayer).doRender(abstractClientPlayer, renderLivingEvent.getAmount(), renderLivingEvent.getAmount3(), renderLivingEvent.getAmount2(), 0.0F, floatValue);
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      floatValue = render3DEvent.getPartialTicks();
   }

   public static boolean checkAxisAlignedBB(AxisAlignedBB axisAlignedBB) {
      Entity renderViewEntity = Minecraft.getMinecraft().getRenderViewEntity();
      frustum.setPosition(renderViewEntity.posX, renderViewEntity.posY, renderViewEntity.posZ);
      boolean flag = false;
      return frustum.isBoundingBoxInFrustum(axisAlignedBB);
   }
}
