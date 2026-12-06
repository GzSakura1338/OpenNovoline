/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui.dashboard;

import wtf.novoline.gui.clickgui.ConfigsPanel;
import wtf.novoline.gui.component.ActionButton;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.Novoline;
import wtf.novoline.font.IconFont;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import wtf.novoline.command.ConfigsCommand;
import wtf.novoline.gui.dashboard.DashboardMenu;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.ClickGUI;

public class ConfigList {
    private double smoothScroll;
    private double scrollTarget;
    private ConfigEntry configEntry;
    private ConfigEntry configEntry2;
    private boolean flag;
    private ClickGuiScreen clickGuiScreen;
    private double lastMouseY;
    private ActionButton actionButton;
    private ConfigEntry configEntry3;
    private boolean draggingScrollbar;
    private boolean flag3;
    private ConfigEntry configEntry4;
    private ActionButton actionButton2;
    private boolean flag4;
    private double y;
    private ConfigEntry configEntry5;
    private boolean flag5;
    private List<ConfigListTab> tabs = new CopyOnWriteArrayList<ConfigListTab>();
    private ConfigsPanel configsPanel;
    private double scrollbarPosition;
    private double x;
    private DashboardMenu dashboardMenu;
    private ConfigEntry configEntry6;

    public void mouseReleased(int n, int n2, int n3) {
        this.draggingScrollbar = false;
    }

    public ConfigListTab getConfigListTab() {
        return this.tabs.stream().filter(ConfigListTab::isEnabled).findFirst().orElse(null);
    }

    public void draw(ClickGUI clickGUI, int n, int n2, double d, double d2, int n3) {
        this.x = d;
        this.y = d2;
        StencilUtil.beginWrite(false);
        RenderUtils.drawRect(d, d2, d + 130.0, d2 + this.configsPanel.getHeight(), -1);
        StencilUtil.beginRead(true);
        double opacity = clickGUI.getOpacity();
        StringValue dropdownDesign = clickGUI.getDropdownDesign();
        if (dropdownDesign.checkText2("Basic")) {
            RenderUtils.drawRect(d, d2, d + 130.0, d2 + this.configsPanel.getHeight(), new Color(55, 55, 55).getRGB());
        } else {
            RenderUtils.drawRect(d, d2, d + 125.0, d2 + this.configsPanel.getHeight(), new Color(0, 0, 0, (int)(180.0 * opacity)).getRGB());
        }
        double d4 = this.configsPanel.getHeight();
        double height = this.configsPanel.getHeight();
        double d6 = this.tabs.size() * 20;
        double d7 = height / d6 * d4;
        double d8 = d4 - d7;
        double d9 = d6 - d4;
        double d10 = d9 / d8;
        this.scrollTarget = (int)(this.scrollbarPosition * d10);
        this.smoothScroll += (this.scrollTarget - this.smoothScroll) * 0.1;
        double d11 = d2;
        for (ConfigListTab helper46 : this.tabs) {
            helper46.handleNumber(n, n2, d, d11 - this.smoothScroll, new Color(n3));
            d11 += 20.0;
        }
        GL11.glDisable(2960);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        if (dropdownDesign.checkText2("Basic")) {
            RenderUtils.drawRect(d, d2 + this.configsPanel.getHeight(), d + 130.0, d2 + this.configsPanel.getHeight() + 60.0, new Color(45, 45, 45).getRGB());
        } else {
            RenderUtils.drawRect(d, d2 + this.configsPanel.getHeight(), d + 125.0, d2 + this.configsPanel.getHeight() + 60.0, new Color(0, 0, 0, (int)(170.0 * opacity)).getRGB());
        }
        if (dropdownDesign.checkText2("Basic")) {
            this.actionButton.handleClickGuiScreen(this.clickGuiScreen, n, n2, d + 2.0, d2 + this.configsPanel.getHeight() + 20.0);
            this.actionButton2.handleClickGuiScreen(this.clickGuiScreen, n, n2, d + 64.0, d2 + this.configsPanel.getHeight() + 20.0);
        } else {
            this.actionButton.handleClickGuiScreen(this.clickGuiScreen, n, n2, d + 2.0, d2 + this.configsPanel.getHeight() + 20.0, new Color(0, 0, 0, 50).getRGB(), new Color(0, 0, 0, 70).getRGB());
            this.actionButton2.handleClickGuiScreen(this.clickGuiScreen, n, n2, d + 64.0, d2 + this.configsPanel.getHeight() + 20.0, new Color(0, 0, 0, 50).getRGB(), new Color(0, 0, 0, 70).getRGB());
        }
        ArrayList<ConfigEntry> arrayList = Lists.newArrayList(this.configEntry2, this.configEntry, this.configEntry5, this.configEntry6, this.configEntry3, this.configEntry4);
        double d12 = d + 2.0;
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            ConfigEntry helper36 = (ConfigEntry)iterator.next();
            if (dropdownDesign.checkText2("Basic")) {
                helper36.handleFontFamily(IconFont.FAMILY, n, n2, d12, d2 + this.configsPanel.getHeight() + 40.0);
            } else {
                helper36.handleFontFamily(IconFont.FAMILY, n, n2, d12, d2 + this.configsPanel.getHeight() + 40.0, new Color(0, 0, 0, 50).getRGB(), new Color(0, 0, 0, 70).getRGB());
            }
            d12 += helper36.getAmount() + 1.5;
        }
        if (dropdownDesign.checkText2("Basic")) {
            this.dashboardMenu.handleAmount(d + 2.0, d2 + this.configsPanel.getHeight() + 2.5, 15.0, 121.5, this.dashboardMenu.isHovered(n, n2) ? new Color(60, 60, 60).getRGB() : new Color(54, 54, 54).getRGB(), new Color(50, 50, 50).getRGB(), n, n);
        } else {
            this.dashboardMenu.handleAmount(d + 2.0, d2 + this.configsPanel.getHeight() + 2.5, 15.0, 121.5, this.dashboardMenu.isHovered(n, n2) ? new Color(0, 0, 0, 70).getRGB() : new Color(0, 0, 0, 50).getRGB(), new Color(0, 0, 0, 50).getRGB(), n, n);
        }
        if (dropdownDesign.checkText2("Basic")) {
            RenderUtils.drawRoundedRectF((float)d + 130.0f - 5.0f, (float)d2, 5.0f, (float)this.configsPanel.getHeight(), 0.0f, new Color(45, 45, 45).getRGB());
        } else {
            RenderUtils.drawRoundedRectF((float)d + 125.0f, (float)d2, 5.0f, (float)this.configsPanel.getHeight() + 60.0f, 0.0f, new Color(0, 0, 0, (int)(200.0 * opacity)).getRGB());
        }
        if (d6 > height) {
            if (dropdownDesign.checkText2("Basic")) {
                RenderUtils.drawRoundedRectF((float)(d + 130.0 - 4.0), (float)(d2 + this.scrollbarPosition), 3.0f, (float)d7 - 1.0f, 0.0f, new Color(50, 50, 50, 255).getRGB());
            } else {
                RenderUtils.drawRoundedRectF((float)(d + 130.0 - 4.0), (float)(d2 + this.scrollbarPosition), 3.0f, (float)d7 - 1.0f, 0.0f, new Color(0, 0, 0, (int)(100.0 * opacity)).getRGB());
            }
            if ((double)n >= d && (double)n <= d + 130.0 && (double)n2 >= d2 && (double)n2 <= d2 + this.configsPanel.getHeight()) {
                int dWheel = Mouse.getDWheel();
                this.scrollbarPosition = dWheel < 0 ? (this.scrollbarPosition += 10.0) : (this.scrollbarPosition -= 10.0);
                this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d4 - d7);
            }
        } else {
            this.scrollTarget = 0.0;
            this.scrollbarPosition = 0.0;
        }
        if (this.draggingScrollbar && (double)n2 - this.lastMouseY != 0.0) {
            this.scrollbarPosition += (double)n2 - this.lastMouseY;
            this.scrollbarPosition = (int)MathHelper.clamp_double(this.scrollbarPosition, 0.0, d4 - d7);
            this.lastMouseY = n2;
        }
    }

    public ConfigList(ClickGuiScreen guiScreenSub, ConfigsPanel baseSub30) {
        this.configsPanel = baseSub30;
        this.clickGuiScreen = guiScreenSub;
        this.actionButton = new ActionButton("Load", string -> {
            if (this.getConfigListTab() != null) {
                ConfigsCommand.handleConfigManager(Novoline.getInstance().getModuleManager().getConfigManager(), this.getConfigListTab().getText(), this.getModuleCategoryArray());
            }
        }, 59.5, 18.0);
        this.actionButton2 = new ActionButton("Save", string -> {
            if (this.getConfigListTab() != null) {
                ConfigsCommand.handleConfigManager3(Novoline.getInstance().getModuleManager().getConfigManager(), this.getConfigListTab().getText());
            } else if (!this.dashboardMenu.getText().isEmpty()) {
                ConfigsCommand.handleConfigManager3(Novoline.getInstance().getModuleManager().getConfigManager(), this.dashboardMenu.getText());
            }
            this.reloadConfigs();
        }, 59.5, 18.0);
        this.configEntry2 = new ConfigEntry("D", 19.0, 18.0, true);
        this.configEntry = new ConfigEntry("A", 19.0, 18.0, true);
        this.configEntry5 = new ConfigEntry("F", 19.0, 18.0, true);
        this.configEntry6 = new ConfigEntry("B", 19.0, 18.0, true);
        this.configEntry3 = new ConfigEntry("C", 19.0, 18.0, true);
        this.configEntry4 = new ConfigEntry("G", 19.0, 18.0, true);
        this.dashboardMenu = new DashboardMenu();
        this.reloadConfigs();
    }

    public ClickGuiScreen getClickGuiScreen() {
        return this.clickGuiScreen;
    }

    public List<ConfigListTab> getTabs() {
        return this.tabs;
    }

    private ModuleCategory[] getModuleCategoryArray() {
        return new ModuleCategory[]{this.configEntry2.isEnabled() ? ModuleCategory.COMBAT : null, this.configEntry.isEnabled() ? ModuleCategory.MOVEMENT : null, this.configEntry3.isEnabled() ? ModuleCategory.VISUALS : null, this.configEntry5.isEnabled() ? ModuleCategory.MISC : null, this.configEntry6.isEnabled() ? ModuleCategory.PLAYER : null, this.configEntry4.isEnabled() ? ModuleCategory.EXPLOITS : null};
    }

    public void mouseClicked(int n, int n2, int n3) {
        if ((double)n2 > this.y && (double)n2 < this.y + this.configsPanel.getHeight() && (double)n < this.x + 125.0) {
            for (ConfigListTab helper46 : this.tabs) {
                helper46.handleNumber(n, n2, n3);
            }
        }
        this.actionButton2.handleNumber(n, n2, n3);
        this.actionButton.handleNumber(n, n2, n3);
        this.configEntry2.handleNumber(n, n2, n3);
        this.configEntry.handleNumber(n, n2, n3);
        this.configEntry6.handleNumber(n, n2, n3);
        this.configEntry4.handleNumber(n, n2, n3);
        this.configEntry5.handleNumber(n, n2, n3);
        this.configEntry3.handleNumber(n, n2, n3);
        this.dashboardMenu.handleNumber2(n3, n, n2);
        if ((double)n >= this.x + 130.0 - 8.0 && (double)n <= this.x + 130.0 && (double)n2 >= this.y && (double)n2 <= this.y + this.configsPanel.getHeight()) {
            this.draggingScrollbar = true;
            this.lastMouseY = n2;
        }
    }

    public void reloadConfigs() {
        this.tabs.clear();
        Novoline.getInstance().getModuleManager().getConfigManager().listConfigs().forEach(string -> this.tabs.add(new ConfigListTab((String)string, this)));
    }

    public void keyTyped(char c, int n) {
        this.dashboardMenu.keyTyped(c, n);
    }
}

