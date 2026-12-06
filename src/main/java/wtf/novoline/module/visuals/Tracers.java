package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public class Tracers extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("only-tar")
   public BooleanValue onlyTar = BooleanValue.createBooleanValue(false);

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      Iterator iterator = ((List)this.minecraft
            .theWorld
            .getPlayerEntities()
            .stream()
            .filter(entityPlayer -> !this.onlyTar.getValue() || this.novoline.getRelationManager().checkText2(entityPlayer.getName(), RelationType.TARGET))
            .collect(Collectors.toList()))
         .iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         EntityPlayer entityPlayer2 = (EntityPlayer)iterator.next();
         if (entityPlayer2.isEntityAlive() && entityPlayer2 != this.minecraft.thePlayer && !entityPlayer2.isInvisible()) {
            double d = entityPlayer2.lastTickPosX + (entityPlayer2.posX - entityPlayer2.lastTickPosX) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosX;
            double d2 = entityPlayer2.lastTickPosY + (entityPlayer2.posY - entityPlayer2.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
            double d3 = entityPlayer2.lastTickPosZ + (entityPlayer2.posZ - entityPlayer2.lastTickPosZ) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosZ;
            boolean flag2 = this.minecraft.gameSettings.viewBobbing;
            RenderUtils.setupCamera();
            this.minecraft.gameSettings.viewBobbing = false;
            this.minecraft.entityRenderer.setupCameraTransform(this.minecraft.timer.renderPartialTicks, 2);
            this.minecraft.gameSettings.viewBobbing = flag2;
            boolean flag3 = this.novoline.getRelationManager().checkText2(entityPlayer2.getName(), RelationType.TARGET);
            double[] dArray = flag3 ? new double[]{1.0, 0.0, 0.0} : new double[]{1.0, 1.0, 1.0};
            RenderUtils.drawTracer(entityPlayer2, dArray, d, d2 + entityPlayer2.getEyeHeight(), d3);
            GL11.glDisable(3042);
            GL11.glEnable(3553);
            GL11.glDisable(2848);
            GL11.glDisable(3042);
            GL11.glEnable(2929);
            GlStateManager.disableBlend();
         }
      }
   }

   public Tracers(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("TC_ONLY_TAR", "Targets Only", SettingType.CHECKBOX, this, this.onlyTar));
   }
}
