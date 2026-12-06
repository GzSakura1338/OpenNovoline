package wtf.novoline.module.visuals;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.bends.BendsBooleanSetting;
import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.bends.BendsLogLevel;
import wtf.novoline.bends.BendsEntityRegistry;
import wtf.novoline.event.EventTarget;
import wtf.novoline.bends.BendsSetting;
import wtf.novoline.bends.pack.BendsPack;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.RenderStage;
import wtf.novoline.bends.render.RenderBendsPlayer;
import wtf.novoline.bends.data.BendsPlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public class MoreBends extends Module {
   public static float floatValue;

   @Override
   public void onDisable() {
      BendsEntityRegistry.list.clear();
      BendsEntityRegistry.map.clear();
   }

   @Override
   public void onEnable() {
      BendsPack.run3();
      ((BendsBooleanSetting)BendsSetting.get("swordTrail")).value = true;
      BendsEntityRegistry.run();
   }

   public MoreBends(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }

   @EventTarget
   public void onRenderLiving(RenderLivingEvent renderLivingEvent) {
      if (renderLivingEvent.getRenderStage() == RenderStage.PRE) {
         if (!(renderLivingEvent.getEntity() instanceof EntityPlayer)
            || this.minecraft.theWorld == null
            || renderLivingEvent.getEntity() instanceof EntityPlayerSP && this.minecraft.gameSettings.getNumber() == 0
            || renderLivingEvent.getRendererLivingEntity() instanceof RenderBendsPlayer) {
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
   public void onRunTick(RunTickEvent runTickEvent) {
      if (Minecraft.getMinecraft().theWorld != null) {
         for (int i = 0; i < BendsPlayerData.list.size(); i++) {
            BendsPlayerData bendsPlayerData = (BendsPlayerData)BendsPlayerData.list.get(i);
            Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(bendsPlayerData.entityId);
            if (entity != null) {
               if (!bendsPlayerData.text.equalsIgnoreCase(entity.getName())) {
                  BendsPlayerData.list.remove(bendsPlayerData);
                  BendsPlayerData.handleBendsPlayerData(new BendsPlayerData(entity.getEntityId()));
                  BendsLogLevel.handleText("Reset entity", BendsLogLevel.DEBUG);
               } else {
                  bendsPlayerData.vector3f2.set(bendsPlayerData.vector3f3);
                  bendsPlayerData.vector3f3.x = (float)entity.posX - bendsPlayerData.vector3f.x;
                  bendsPlayerData.vector3f3.y = (float)entity.posY - bendsPlayerData.vector3f.y;
                  bendsPlayerData.vector3f3.z = (float)entity.posZ - bendsPlayerData.vector3f.z;
                  bendsPlayerData.vector3f = new Vector3f((float)entity.posX, (float)entity.posY, (float)entity.posZ);
               }
            } else {
               BendsPlayerData.list.remove(bendsPlayerData);
               BendsLogLevel.handleText("No entity", BendsLogLevel.DEBUG);
            }
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Minecraft.getMinecraft().theWorld != null) {
         for (int i = 0; i < BendsPlayerData.list.size(); i++) {
            ((BendsPlayerData)BendsPlayerData.list.get(i)).update(render3DEvent.getPartialTicks());
         }

         floatValue = render3DEvent.getPartialTicks();
      }
   }
}
