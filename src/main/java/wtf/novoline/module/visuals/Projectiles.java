/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemSnowball;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class Projectiles
extends Module {
    private static final Map MAP = new HashMap(13);
    @ConfigKey(value="color")
    private final ColorValue color;
    @ConfigKey(value="color-mode")
    private final StringValue colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");

    @EventTarget
    public void onRender3D(Render3DEvent marker19Impl7) {
        Item item = this.minecraft.thePlayer.getHeldItem().getItem();
        if (this.minecraft.thePlayer.isUsingItem() && item instanceof ItemBow || item instanceof ItemEnderPearl || item instanceof ItemSnowball || item instanceof ItemEgg || item instanceof ItemFishingRod) {
            int n;
            float f = 1.5f;
            float f2 = 0.99f;
            float f3 = 0.05f;
            float f4 = 0.3f;
            if (item instanceof ItemFishingRod) {
                f3 = 0.04f;
                f4 = 0.25f;
                f2 = 0.92f;
            } else if (item instanceof ItemBow) {
                int n2 = 72000 - this.minecraft.thePlayer.getItemInUseCount();
                float f5 = (float)n2 / 20.0f;
                f = Math.min(3.0f, f5 * 2.0f);
            } else if (item instanceof ItemEnderPearl || item instanceof ItemSnowball || item instanceof ItemEgg) {
                f3 = 0.03f;
                f4 = 0.25f;
            }
            double d = this.minecraft.thePlayer.prevPosX + (this.minecraft.thePlayer.posX - this.minecraft.thePlayer.prevPosX) * (double)marker19Impl7.getPartialTicks();
            double d2 = this.minecraft.thePlayer.prevPosY + (this.minecraft.thePlayer.posY - this.minecraft.thePlayer.prevPosY) * (double)marker19Impl7.getPartialTicks() + (double)this.minecraft.thePlayer.getEyeHeight();
            double d3 = this.minecraft.thePlayer.prevPosZ + (this.minecraft.thePlayer.posZ - this.minecraft.thePlayer.prevPosZ) * (double)marker19Impl7.getPartialTicks();
            float f6 = this.minecraft.thePlayer.prevRotationYaw + (this.minecraft.thePlayer.rotationYaw - this.minecraft.thePlayer.prevRotationYaw) * marker19Impl7.getPartialTicks();
            float f7 = this.minecraft.thePlayer.prevRotationPitch + (this.minecraft.thePlayer.rotationPitch - this.minecraft.thePlayer.prevRotationPitch) * marker19Impl7.getPartialTicks();
            double d4 = -MathHelper.sin(f6 / 180.0f * (float)Math.PI) * MathHelper.cos(f7 / 180.0f * (float)Math.PI);
            double d5 = MathHelper.cos(f6 / 180.0f * (float)Math.PI) * MathHelper.cos(f7 / 180.0f * (float)Math.PI);
            double d6 = -MathHelper.sin(f7 / 180.0f * (float)Math.PI);
            double d7 = d4;
            double d8 = d6;
            double d9 = d5;
            float f8 = (float)Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
            d7 /= (double)f8;
            d8 /= (double)f8;
            d9 /= (double)f8;
            d4 = d7 *= (double)f;
            d6 = d8 *= (double)f;
            d5 = d9 *= (double)f;
            ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
            double d10 = -Math.sin(Math.toRadians(this.minecraft.thePlayer.rotationYaw + 90.0f)) * 2.0;
            double d11 = Math.cos(Math.toRadians(this.minecraft.thePlayer.rotationYaw + 90.0f)) * 2.0;
            arrayList.add(new Vec3d(d + d10, d2 - 1.0, d3 + d11));
            Color color = new Color(255, 255, 255, 170);
            for (n = 0; n < 300; ++n) {
                Object object = new Vec3d(d, d2, d3);
                Vec3d helper19 = new Vec3d(d + d4, d2 + d6, d3 + d5);
                MovingObjectPosition movingObjectPosition = this.minecraft.theWorld.rayTraceBlocks((Vec3d)object, helper19, false, true, false);
                object = new Vec3d(d, d2, d3);
                helper19 = new Vec3d(d + d4, d2 + d6, d3 + d5);
                if (movingObjectPosition != null) {
                    new Vec3d(movingObjectPosition.hitVec.doubleValue, movingObjectPosition.hitVec.doubleValue3, movingObjectPosition.hitVec.doubleValue2);
                    RenderUtils.drawBlockOutline(movingObjectPosition.getBlockPos(), this.getColor().getRGB());
                    break;
                }
                Entity entity = null;
                List<Entity> list = this.minecraft.theWorld.getEntitiesWithinAABBExcludingEntity(this.minecraft.thePlayer, new AxisAlignedBB(d - (double)f4, d2 - (double)f4, d3 - (double)f4, d + (double)f4, d2 + (double)f4, d3 + (double)f4).addCoord(d4, d6, d5).expand(1.0, 1.0, 1.0));
                double d12 = 0.0;
                for (Entity entity2 : list) {
                    double d13;
                    if (!entity2.canBeCollidedWith()) continue;
                    float f9 = 0.3f;
                    AxisAlignedBB axisAlignedBB = entity2.getEntityBoundingBox().expand(f9, f9, f9);
                    MovingObjectPosition movingObjectPosition2 = axisAlignedBB.calculateIntercept((Vec3d)object, helper19);
                    if (movingObjectPosition2 == null || !((d13 = ((Vec3d)object).calculateAmount2(movingObjectPosition2.hitVec)) < d12) && d12 != 0.0) continue;
                    entity = entity2;
                    d12 = d13;
                }
                if (entity != null) {
                    new MovingObjectPosition(entity);
                    if (!(entity instanceof EntityDragonPart)) {
                        RenderUtils.drawTargetRing(entity, this.getColor().getRGB());
                    }
                    color = new Color(0, 255, 3, 255);
                    break;
                }
                d += d4;
                d2 += d6;
                d3 += d5;
                MathHelper.atan2(d4, d5);
                d4 *= (double)f2;
                d6 *= (double)f2;
                d5 *= (double)f2;
                d6 -= (double)f3;
                arrayList.add(new Vec3d(d, d2, d3));
            }
            n = this.minecraft.gameSettings.viewBobbing ? 1 : 0;
            this.minecraft.gameSettings.viewBobbing = false;
            this.minecraft.entityRenderer.setupCameraTransform(this.minecraft.timer.renderPartialTicks, 2);
            this.minecraft.gameSettings.viewBobbing = (n) != 0;
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glShadeModel(7425);
            GL11.glDisable(3553);
            GL11.glEnable(2848);
            GL11.glDisable(2929);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glHint(3154, 4354);
            GL11.glLineWidth(2.0f);
            RenderUtils.glColor(color);
            GL11.glBegin(3);
            for (Vec3d helper19 : arrayList) {
                double d14 = helper19.getAmount3() - this.minecraft.getRenderManager().renderPosX;
                double d15 = helper19.getAmount2() - this.minecraft.getRenderManager().renderPosY;
                double d16 = helper19.getAmount() - this.minecraft.getRenderManager().renderPosZ;
                GL11.glVertex3d(d14, d15, d16);
            }
            GL11.glEnd();
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
            GL11.glDisable(2848);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    public Projectiles(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
        super(moduleManager, moduleCategory, displayName);
        this.color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
        ModuleSettings.register(new ModuleSetting("PROJECTILES_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, (Module)this, this.colorMode));
        ModuleSettings.register(new ModuleSetting("PROJECTILES_COLOR", "Color", SettingType.COLOR_PICKER, (Module)this, this.color, null, () -> this.colorMode.checkText2("Custom")));
    }

    private Color getColor() {
        return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
    }
}

