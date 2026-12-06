/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.visuals.Trail;

public class PlayerTrail {
    private EntityPlayer player;
    private List<TrailPoint> points;
    public final Trail trail;

    public EntityPlayer getPlayer() {
        return this.player;
    }

    public void setHUD(HUD hUD) {
        long l = 0L;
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
        GlStateManager.enableDepth();
        GL11.glEnable(2929);
        GL11.glDisable(3553);
        GL11.glShadeModel(7425);
        GL11.glLineWidth(2.0f);
        List<TrailPoint> list = this.points;
        if (!this.points.isEmpty() && this.player == Trail.minecraftOf((Trail)this.trail).thePlayer && Trail.minecraftOf4((Trail)this.trail).gameSettings.getNumber() == 0) {
            int n = this.points.size() - Math.min(30, this.points.size() - 1);
            list = this.points.subList(0, n);
        }
        GlStateManager.disableCull();
        GL11.glBegin(5);
        for (TrailPoint util79 : list) {
            Color color = Trail.colorModeOf(this.trail).checkText2("Custom") ? Trail.colorOf(this.trail).getColor() : new Color(Colors.getHudColor(l));
            RenderUtils.glColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)TrailPoint.calculateAmount(util79)));
            double d = TrailPoint.vec3dOf(util79).getAmount3() - Trail.minecraftOf2((Trail)this.trail).getRenderManager().renderPosX;
            double d2 = TrailPoint.vec3dOf(util79).getAmount2() - Trail.minecraftOf3((Trail)this.trail).getRenderManager().renderPosY;
            double d3 = TrailPoint.vec3dOf(util79).getAmount() - Trail.minecraftOf5((Trail)this.trail).getRenderManager().renderPosZ;
            GL11.glVertex3d(d, d2 + 0.7, d3);
            GL11.glVertex3d(d, d2 + (double)this.player.height, d3);
            TrailPoint util792 = util79;
            TrailPoint.calculateAmount(util792, TrailPoint.calculateAmount(util792) - 1.0f);
            if (TrailPoint.calculateAmount(util79) <= 0.0f) {
                list.remove(util79);
            }
            l -= 20L;
        }
        GL11.glEnd();
        GL11.glShadeModel(7424);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glDisable(2848);
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public List<TrailPoint> getPoints() {
        return this.points;
    }

    public PlayerTrail(Trail trail, EntityPlayer player) {
        this.trail = trail;
        this.points = new CopyOnWriteArrayList<TrailPoint>();
        this.player = player;
    }

    public static List pointsOf(PlayerTrail entityPlayerHolder2) {
        return entityPlayerHolder2.points;
    }

    public static EntityPlayer playerOf(PlayerTrail entityPlayerHolder2) {
        return entityPlayerHolder2.player;
    }
}

