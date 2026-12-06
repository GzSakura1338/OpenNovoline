package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.TeamUtils;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class SimsESP extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-mode")
   private StringValue colorMode = StringValue.createStringValue("Static").computeStringValue("Team", "Health", "Static", "Synced", "Rainbow");
   private double doubleValue;
   @ConfigKey("color")
   private ColorValue color = ColorValue.createColorValue(new Color(0, 255, 0, 255).getRGB());

   public SimsESP(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("SESP_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("SESP_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Static"))
      );
   }

   private Color computeColor(Color color) {
      return new Color(Math.max(0, color.getRed() - 15), Math.max(0, color.getGreen() - 15), Math.max(0, color.getBlue() - 15));
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (!this.getList().isEmpty()) {
         this.doubleValue += 0.5;
         long l = 0L;

         for (int i = 0; i < this.getList().size(); i++) {
            EntityPlayer entityPlayer = (EntityPlayer)this.getList().get(i);
            if (entityPlayer != this.minecraft.thePlayer && !entityPlayer.isInvisible()) {
               Color color = this.color.getColor();
               if (this.colorMode.checkText2("Health")) {
                  double d = entityPlayer.getHealth() / (entityPlayer.getMaxHealth() / 100.0F) / 100.0F;
                  color = new Color(RenderUtils.interpolateColor(new Color(255, 93, 93), new Color(44, 255, 90), (float)d));
               } else if (this.colorMode.checkText2("Team")) {
                  color = TeamUtils.getTeamColor(entityPlayer);
               } else if (this.colorMode.checkText2("Synced")) {
                  color = new Color(Colors.getHudColor(l));
                  l -= 120L;
               } else if (this.colorMode.checkText2("Rainbow")) {
                  color = new Color(Colors.hudRainbow(l));
                  l -= 120L;
               }

               this.handleRender3DEvent(render3DEvent, entityPlayer, color);
            }
         }
      }
   }

   private List<EntityPlayer> getList() {
      return (List<EntityPlayer>)this.minecraft
         .theWorld
         .getPlayerEntities()
         .stream()
         .filter(entityPlayer -> entityPlayer != this.minecraft.thePlayer)
         .sorted(Comparator.comparing(entityPlayer2 -> entityPlayer2.getDistanceToEntity(this.minecraft.thePlayer)))
         .collect(Collectors.toList());
   }

   private void handleRender3DEvent(Render3DEvent render3DEvent, Entity entity, Color color2) {
      double d = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosX;
      double d2 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
      double d3 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosZ;
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GlStateManager.disableCull();
      GlStateManager.enableDepth();
      GL11.glDepthMask(true);
      GL11.glShadeModel(7424);
      double d4 = 0.2;
      double d5 = entity.height + 0.7;
      GL11.glBegin(5);
      int n = 0;

      for (boolean flag = true; n < 420; n++) {
         if (n % 60 == 0) {
            RenderUtils.glColor(color2);
            GL11.glVertex3d(d, d2 + d5 + 0.35, d3);
            GL11.glVertex3d(
               d + -Math.sin(Math.toRadians(this.doubleValue + n)) * d4,
               d2 + d5,
               d3 + Math.cos(Math.toRadians(this.doubleValue + n)) * d4
            );
            color2 = this.computeColor(color2);
         }
      }

      GL11.glEnd();
      Color color = color2.darker();
      GL11.glBegin(5);

      for (int i = 0; i < 420; i++) {
         if (i % 60 == 0) {
            RenderUtils.glColor(color);
            GL11.glVertex3d(d, d2 + d5 - 0.35, d3);
            GL11.glVertex3d(
               d + -Math.sin(Math.toRadians(this.doubleValue + i)) * d4,
               d2 + d5,
               d3 + Math.cos(Math.toRadians(this.doubleValue + i)) * d4
            );
            color = this.computeColor(color);
         }
      }

      GL11.glEnd();
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }
}
