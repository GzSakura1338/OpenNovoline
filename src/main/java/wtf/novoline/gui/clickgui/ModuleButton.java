/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui.clickgui;

import wtf.novoline.Novoline;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.BlurUtil;
import wtf.novoline.utils.render.RenderUtils;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import net.minecraft.util.MathHelper;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.visuals.ClickGUI;

public class ModuleButton {
    private static final Color COLOR = new Color(20, 20, 20);
    private boolean expanded;
    private double enableAnimation;
    private List<SettingComponent> settingComponents = new CopyOnWriteArrayList<SettingComponent>();
    private int settingsIconAlpha;
    private double settingsHeight;
    private double doubleValue3;
    private Module module;
    private double rippleY;
    private double rippleX;
    private double y;
    private boolean iconFadingOut;
    private double hoverAnimation = 0.0;
    private CategoryPanel panel;

    private long getPulseOffset() {
        long l = 500L;
        for (ModuleButton listHolder4 : this.panel.getModuleButtons()) {
            if (listHolder4 == this) break;
            l += 500L;
        }
        return l;
    }

    public void mouseReleased() {
        if (this.expanded) {
            for (SettingComponent colorHolder2 : this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList())) {
                colorHolder2.mouseReleased();
            }
        }
    }

    public ModuleButton(CategoryPanel guiScreenSubHolder, Module module) {
        this.panel = guiScreenSubHolder;
        this.module = module;
        this.rippleX = this.panel.getX() + (double)ThreadLocalRandom.current().nextInt(0, 130);
        this.rippleY = this.computeY() - this.panel.getSmoothScroll() + (double)ThreadLocalRandom.current().nextInt(0, 20);
        List<ModuleSetting> list = ModuleSettings.of(module);
        for (ModuleSetting moduleSetting : list) {
            this.settingComponents.add(new SettingComponent(moduleSetting, this));
        }
    }

    public void mouseClicked(int n, int n2, int n3) {
        if (n3 == 0) {
            if (this.isHovered(n, n2)) {
                this.module.toggle();
                this.rippleX = this.panel.getX() + (double)ThreadLocalRandom.current().nextInt(0, 130);
                this.rippleY = this.computeY() - this.panel.getSmoothScroll() + (double)ThreadLocalRandom.current().nextInt(0, 20);
            }
        } else if (this.isHovered(n, n2) && n3 == 1) {
            if (!this.expanded && ((Boolean)((ClickGUI)Modules.CLICKGUI.getModule()).getClosePrevious().getValue()).booleanValue()) {
                this.panel.getModuleButtons().forEach(listHolder4 -> {
                    if (listHolder4.expanded) {
                        listHolder4.expanded = false;
                    }
                });
            }
            this.module.getStopwatch4().reset();
            boolean bl = this.expanded = !this.expanded;
        }
        if (this.expanded) {
            for (SettingComponent colorHolder2 : this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList())) {
                colorHolder2.mouseClicked(n, n2, n3);
            }
        }
    }

    public Module getModule() {
        return this.module;
    }

    private double computeY() {
        double d = this.panel.getY() + 20.0;
        for (ModuleButton listHolder4 : this.panel.getModuleButtons()) {
            if (listHolder4 == this) break;
            d += 20.0 + listHolder4.settingsHeight;
        }
        return d;
    }

    public void draw(ClickGUI clickGUI, int n, int n2, float f, boolean bl, int n3) {
        if (clickGUI.getDropdownDesign().checkText2("Basic") && Novoline.getInstance().getClickGuiScreen().getScaleAnimation().getScale() != 1.0 && this.module.isEnabled()) {
            RenderUtils.drawRect(this.panel.getX(), this.y, this.panel.getX() + 130.0, this.y + 20.0, n3);
        }
        GL11.glEnable(3089);
        this.y = this.computeY() - this.panel.getSmoothScroll();
        BlurUtil.handleAmount2((float)this.panel.getX(), (float)this.y, (float)(this.panel.getX() + 130.0), (float)(this.y + 20.0));
        if (this.module.isEnabled() && this.enableAnimation < 125.0) {
            this.enableAnimation = this.module.getStopwatch2().progress(300L, 125.0);
        } else if (!this.module.isEnabled() && this.enableAnimation > 0.0) {
            this.enableAnimation = 125.0 - this.module.getStopwatch2().progress(300L, 125.0);
        }
        if (bl && this.hoverAnimation < 3.0) {
            this.hoverAnimation += (3.0 - this.hoverAnimation) * 0.05;
        } else if (!bl && this.hoverAnimation > 0.0) {
            this.hoverAnimation += (0.0 - this.hoverAnimation) * 0.05;
        }
        if (clickGUI.getDropdownDesign().checkText2("Basic") && Novoline.getInstance().getClickGuiScreen().getScaleAnimation().getScale() == 1.0) {
            RenderUtils.drawFilledCircleF((float)(this.panel.getX() + 60.0), (float)(this.y + 20.0), (float)this.enableAnimation, n3);
        }
        GL11.glDisable(3089);
        int n4 = clickGUI.getDropdownDesign().checkText2("Old") ? (this.module.isEnabled() ? n3 : Color.WHITE.getRGB()) : Color.WHITE.getRGB();
        this.panel.getScreen().handleCustomFontRenderer2(SfMediumFont.FAMILY.ofSize(22), this.module.getName(), this.panel.getX() + 3.0, this.y + 6.5, n4, true);
        if (ModuleSettings.of(this.module).size() > 1) {
            if (this.isHovered(n, n2)) {
                if (this.settingsIconAlpha < 255 && !this.iconFadingOut) {
                    this.settingsIconAlpha = MathHelper.clamp_int(this.settingsIconAlpha + 3, 0, 255);
                } else {
                    this.iconFadingOut = true;
                }
                if (this.settingsIconAlpha > 0 && this.iconFadingOut) {
                    this.settingsIconAlpha = MathHelper.clamp_int(this.settingsIconAlpha - 3, 0, 255);
                } else {
                    this.iconFadingOut = false;
                }
            }
            long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
            float f2 = 1.0f - MathHelper.abs(MathHelper.calculateAmount((double)((float)(l - this.getPulseOffset()) % 12000.0f / 12000.0f) * Math.PI * 4.0));
            MathHelper.clamp_int((int)(f2 * 255.0f), 20, 240);
            this.panel.drawArrow(this.panel.getX() + 110.0, this.y + 8.0, 3.5, this.module.getStopwatch4().progress(100L, 1.0), this.expanded);
        }
        if (this.expanded || this.settingsHeight != 0.0) {
            int n5 = 0;
            for (SettingComponent colorHolder2 : this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList())) {
                n5 += colorHolder2.getHeight();
            }
            this.settingsHeight = n5;
            for (SettingComponent colorHolder3 : this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList())) {
                colorHolder3.draw(clickGUI, n, n2, f, n3);
            }
        }
        if (!this.expanded && this.settingsHeight > 0.0) {
            this.settingsHeight = 0.0;
        }
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    public double getSettingsHeight() {
        return this.settingsHeight;
    }

    public CategoryPanel getPanel() {
        return this.panel;
    }

    public boolean isHovered(int n, int n2) {
        return (double)n >= this.panel.getX() && (double)n <= this.panel.getX() + 125.0 && (double)n2 >= this.computeY() - this.panel.getSmoothScroll() + 1.0 && (double)n2 <= this.computeY() - this.panel.getSmoothScroll() + 19.0;
    }

    public void setExpanded(boolean bl) {
        this.expanded = bl;
    }

    public double getAmount3() {
        return this.computeY() - this.panel.getSmoothScroll();
    }

    public void keyTyped(char c, int n) {
        if (this.expanded) {
            for (SettingComponent colorHolder2 : this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList())) {
                colorHolder2.keyTyped(c, n);
            }
        }
    }

    public List<SettingComponent> getList() {
        return this.settingComponents.stream().filter(colorHolder -> colorHolder.getSetting().getVisibleWhen() == null || colorHolder.getSetting().getVisibleWhen().get() != false).collect(Collectors.toList());
    }
}

