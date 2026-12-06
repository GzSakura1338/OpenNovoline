package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import cc.novoline.misc.Helper63;
import wtf.novoline.event.LivingUpdateEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.font.SfBold20;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;

public class DamageParticles extends Module {
   private static final Map MAP = new HashMap(13);
   private final HashMap<EntityLivingBase, Float> map = new HashMap();
   @ConfigKey("font")
   private StringValue font;
   private final List<DamageParticle> list = new ArrayList();

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      this.list.forEach(damageParticle -> {
         damageParticle.intValue++;
         boolean flag = false;
         if (damageParticle.intValue <= 10) {
            damageParticle.helper63.computeHelper632(damageParticle.helper63.getAmount() + damageParticle.intValue * 0.005);
         }

         if (damageParticle.intValue > 20) {
            this.list.remove(damageParticle);
         }
      });
   }

   public static double calculateAmount(double d, int n) {
      return new BigDecimal(d).setScale(n, RoundingMode.HALF_UP).doubleValue();
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      Iterator iterator = this.list.iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         DamageParticle damageParticle = (DamageParticle)iterator.next();
         double d = damageParticle.helper63.getAmount2();
         double d2 = d - this.minecraft.getRenderManager().renderPosX;
         double d3 = damageParticle.helper63.getAmount();
         double d4 = d3 - this.minecraft.getRenderManager().renderPosY;
         double d5 = damageParticle.helper63.getAmount4();
         double d6 = d5 - this.minecraft.getRenderManager().renderPosZ;
         GL11.glPushMatrix();
         GlStateManager.enablePolygonOffset();
         GlStateManager.doPolygonOffset(1.0F, -1500000.0F);
         GL11.glTranslatef((float)d2, (float)d4, (float)d6);
         GL11.glRotatef(-this.minecraft.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
         float f = this.minecraft.gameSettings.getNumber() == 2 ? -1.0F : 1.0F;
         GL11.glRotatef(this.minecraft.getRenderManager().playerViewX, f, 0.0F, 0.0F);
         GL11.glScaled(-0.03, -0.03, 0.03);
         GL11.glDisable(2929);
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glDepthMask(true);
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         GL11.glHint(3155, 4354);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glHint(3154, 4352);
         GL11.glHint(3155, 4352);
         GL11.glDepthMask(false);
         if (this.font.checkText2("Vanilla")) {
            this.minecraft
               .fontRendererObj
               .drawString(
                  damageParticle.text, -(this.minecraft.fontRendererObj.calculateNumber(damageParticle.text) / 2), -(this.minecraft.fontRendererObj.getHeight() - 1), 0, true
               );
         } else {
            SfBold20.FONT
               .drawString(
                  damageParticle.text, -(this.minecraft.fontRendererObj.calculateNumber(damageParticle.text) / 2), -(this.minecraft.fontRendererObj.getHeight() - 1), 0, true
               );
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDepthMask(true);
         GlStateManager.doPolygonOffset(1.0F, 1500000.0F);
         GlStateManager.disablePolygonOffset();
         GlStateManager.disableBlend();
         GL11.glPopMatrix();
      }
   }

   public DamageParticles(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.font = StringValue.createStringValue("Vanilla").computeStringValue("Client", "Vanilla");
      ModuleSettings.register(new ModuleSetting("DMG_PARTICLES_FONT", "Font", SettingType.COMBOBOX, this, this.font));
   }

   @EventTarget
   public void onLivingUpdate(LivingUpdateEvent livingUpdateEvent) {
      EntityLivingBase entityLivingBase = (EntityLivingBase)livingUpdateEvent.getEntity();
      if (entityLivingBase != this.minecraft.thePlayer) {
         if (!this.map.containsKey(entityLivingBase)) {
            this.map.put(entityLivingBase, entityLivingBase.getHealth());
         }

         float f = (Float)this.map.get(entityLivingBase);
         float health = entityLivingBase.getHealth();
         if (f != health) {
            boolean flag = health > f;
            boolean flag2 = entityLivingBase.hurtResistantTime < 18 || this.minecraft.thePlayer.motionY < 0.0 && !this.minecraft.thePlayer.onGround;
            String string = flag ? "§a" : (flag2 ? "§c" : "§e");
            String string2 = f - health < 0.0F ? string + calculateAmount((f - health) * -1.0F, 1) : string + calculateAmount(f - health, 1);
            Helper63 helper63 = new Helper63(entityLivingBase);
            helper63.computeHelper632(entityLivingBase.getEntityBoundingBox().minY + (entityLivingBase.getEntityBoundingBox().maxY - entityLivingBase.getEntityBoundingBox().minY) / 2.0);
            helper63.computeHelper633(helper63.getAmount2() - 0.5 + new Random(System.currentTimeMillis()).nextInt(5) * 0.1);
            helper63.computeHelper63(helper63.getAmount4() - 0.5 + new Random(System.currentTimeMillis() + 1L).nextInt(5) * 0.1);
            this.list.add(new DamageParticle(helper63, string2));
            this.map.remove(entityLivingBase);
            this.map.put(entityLivingBase, entityLivingBase.getHealth());
         }
      }
   }
}
