package wtf.novoline.module.visuals;

import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.RenderStage;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class Trail extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-mode")
   private final StringValue colorMode;
   private List<PlayerTrail> list = new CopyOnWriteArrayList();
   @ConfigKey("color")
   private final ColorValue color;

   public static StringValue colorModeOf(Trail trail) {
      return trail.colorMode;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      HUD module = Modules.HUD.getModule();
      boolean flag = false;
      if (!this.hasTrail((EntityPlayer)this.minecraft.getRenderViewEntity())) {
         this.list.add(new PlayerTrail(this, (EntityPlayer)this.minecraft.getRenderViewEntity()));
      } else {
         PlayerTrail.pointsOf(this.computePlayerTrail((EntityPlayer)this.minecraft.getRenderViewEntity()))
            .add(
               new TrailPoint(
                  (EntityPlayer)this.minecraft.getRenderViewEntity(),
                  Minecraft.getMinecraft().getRenderManager().renderPosX,
                  Minecraft.getMinecraft().getRenderManager().renderPosY,
                  Minecraft.getMinecraft().getRenderManager().renderPosZ
               )
            );
      }

      for (PlayerTrail playerTrail : this.list) {
         playerTrail.setHUD(module);
      }
   }

   public static Minecraft minecraftOf(Trail trail) {
      return trail.minecraft;
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      Iterator iterator = this.list.iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         PlayerTrail playerTrail = (PlayerTrail)iterator.next();
         if (!this.minecraft.theWorld.getPlayerEntities().contains(playerTrail.getPlayer())) {
            playerTrail.getPoints().clear();
            this.list.remove(playerTrail);
         }
      }
   }

   private boolean hasTrail(EntityPlayer entityPlayer) {
      Iterator iterator = this.list.iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         PlayerTrail playerTrail = (PlayerTrail)iterator.next();
         if (playerTrail.getPlayer() == entityPlayer) {
            return true;
         }
      }

      return false;
   }

   public Trail(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");
      this.color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
      ModuleSettings.register(new ModuleSetting("TRAIL_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("TRAIL_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
   }

   public static Minecraft minecraftOf2(Trail trail) {
      return trail.minecraft;
   }

   public static ColorValue colorOf(Trail trail) {
      return trail.color;
   }

   public static Minecraft minecraftOf3(Trail trail) {
      return trail.minecraft;
   }

   public static Minecraft minecraftOf4(Trail trail) {
      return trail.minecraft;
   }

   public static Minecraft minecraftOf5(Trail trail) {
      return trail.minecraft;
   }

   private PlayerTrail computePlayerTrail(EntityPlayer entityPlayer) {
      Iterator iterator = this.list.iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         PlayerTrail playerTrail = (PlayerTrail)iterator.next();
         if (PlayerTrail.playerOf(playerTrail) == entityPlayer) {
            return playerTrail;
         }
      }

      return null;
   }

   @EventTarget
   public void onRenderLiving(RenderLivingEvent renderLivingEvent) {
      if (renderLivingEvent.getRenderStage() == RenderStage.PRE && renderLivingEvent.getEntity() instanceof EntityPlayer) {
         if (!this.hasTrail((EntityPlayer)renderLivingEvent.getEntity()) && !renderLivingEvent.getEntity().isInvisible()) {
            this.list.add(new PlayerTrail(this, (EntityPlayer)renderLivingEvent.getEntity()));
         } else {
            PlayerTrail playerTrail = this.computePlayerTrail((EntityPlayer)renderLivingEvent.getEntity());
            playerTrail.getPoints()
               .add(
                  new TrailPoint(
                     PlayerTrail.playerOf(playerTrail),
                     renderLivingEvent.getAmount() + Minecraft.getMinecraft().getRenderManager().renderPosX,
                     renderLivingEvent.getAmount3() + Minecraft.getMinecraft().getRenderManager().renderPosY,
                     renderLivingEvent.getAmount2() + Minecraft.getMinecraft().getRenderManager().renderPosZ
                  )
               );
         }
      }
   }
}
