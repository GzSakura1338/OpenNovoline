/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.font.SfRegular12;
import wtf.novoline.font.SfBold26;
import wtf.novoline.font.SfRegular20;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.MathHelper;
import net.optifine.ConnectedTexturesCompact$Dir;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.visuals.ClickGUI;

public class ModuleSettingsWindow {
    private boolean flag;
    private boolean flag2;
    private int intValue;
    private final @NonNull Module module;

    public void handleChar(char c, int n) {
        Novoline.getInstance().getWelcomeScreen();
        if (this.flag) {
            if (n != 1) {
                this.module.setBind(KeyboardKeybind.of(n));
                this.module.getNovoline().getModuleManager().getBindManager().save();
            }
            this.flag = false;
        }
        if (this.flag2) {
            for (ModuleSetting moduleSetting : ModuleSettings.all()) {
                if (!this.module.equals(moduleSetting.getModule())) continue;
                moduleSetting.keyTyped(c, n);
            }
        }
    }

    public void handleNumber(int n, int n2, int n3) {
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        if (n2 >= guiScreenSub7.getPanelY() + 20 && n2 <= guiScreenSub7.getPanelY() + guiScreenSub7.getPanelHeight() && this.checkNumber(n, n2) && n3 == 2) {
            WelcomeCategoryTab listHolder3 = Novoline.getInstance().getWelcomeScreen().getSelectedCategoryTab();
            if (listHolder3 == null) {
                return;
            }
            for (ModuleSettingsWindow moduleHolder3 : listHolder3.getModuleEntries()) {
                if (!moduleHolder3.flag) continue;
                moduleHolder3.flag = false;
            }
            this.flag = true;
        }
        if (this.flag2) {
            for (ModuleSetting moduleSetting : ModuleSettings.all()) {
                if (n2 < guiScreenSub7.getPanelY() + 20 || n2 > guiScreenSub7.getPanelY() + guiScreenSub7.getPanelHeight() || !this.module.equals(moduleSetting.getModule()) || !moduleSetting.mouseClicked(n, n2, n3)) continue;
                return;
            }
        }
    }

    public ModuleSettingsWindow(@NonNull Module module, int intValue) {
        this.module = module;
        this.intValue = intValue;
    }

    public void handleNumber(int n, int n2) {
        ConnectedTexturesCompact$Dir connectedTexturesCompact$Dir;
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        List<ModuleSetting> list = ModuleSettings.of(this.module);
        if (this.flag2 && (connectedTexturesCompact$Dir = WelcomeScreen.createDir()) != null && list != null && !list.isEmpty()) {
            switch (connectedTexturesCompact$Dir) {
                case DOWN: {
                    if (list.get(list.size() - 1).getY() <= guiScreenSub7.getPanelY() + guiScreenSub7.getPanelHeight() - 14) break;
                    for (ModuleSetting moduleSetting3 : list) {
                        moduleSetting3.setYOffset(moduleSetting3.getYOffset() - 5);
                    }
                    break;
                }
                case UP: {
                    if (list.get(0).getY() >= guiScreenSub7.getPanelY() + 30) break;
                    for (ModuleSetting moduleSetting4 : list) {
                        moduleSetting4.setYOffset(moduleSetting4.getYOffset() + 5);
                    }
                    break;
                }
            }
        }
        if (this.flag2) {
            SfRegular20.FONT.drawString((CharSequence)(this.module.getName() + " Settings"), guiScreenSub7.getPanelX() + 165, guiScreenSub7.getPanelY() + 6, -1);
            if (list == null || list.isEmpty()) {
                FontRenderer fontRenderer = Minecraft.getMinecraft().fontRendererObj;
                fontRenderer.drawStringWithShadow("NO SETTINGS ;(", (float)(guiScreenSub7.getPanelX() + 150) + (float)(guiScreenSub7.getPanelWidth() - fontRenderer.calculateNumber("NO SETTINGS ;(")) / 2.0f, (float)guiScreenSub7.getPanelY() + (float)(guiScreenSub7.getPanelHeight() - fontRenderer.getHeight()) / 2.0f, -9801351);
            }
        }
        GL11.glPushMatrix();
        GL11.glScissor(0, guiScreenSub7.getNumber6() - guiScreenSub7.getPanelY() * 2 - guiScreenSub7.getPanelHeight() * 2, 1920, guiScreenSub7.getPanelHeight() * 2 - 42);
        GL11.glEnable(3089);
        ModuleSettings.all().stream().filter(moduleSetting -> moduleSetting.getVisibleWhen() != null ? moduleSetting.getVisibleWhen().get() : true).filter(moduleSetting -> moduleSetting.getModule().equals(this.module) && this.flag2).sorted((moduleSetting, moduleSetting2) -> Boolean.compare(moduleSetting.isDropdownOpen(), moduleSetting2.isDropdownOpen())).forEach(moduleSetting -> {
            moduleSetting.updatePosition();
            moduleSetting.draw(n, n2);
        });
        GL11.glDisable(3089);
        GL11.glPopMatrix();
    }

    public boolean isEnabled() {
        return this.flag2;
    }

    public boolean isEnabled3() {
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        int panelY = guiScreenSub7.getPanelY();
        return panelY + this.intValue <= panelY + guiScreenSub7.getPanelHeight() - 9 && panelY + this.intValue >= panelY + 23;
    }

    public @NonNull Module getModule() {
        return this.module;
    }

    public int getNumber() {
        return this.intValue;
    }

    public void setNumber(int n) {
        this.intValue = n;
    }

    public void setState(boolean bl) {
        this.flag2 = bl;
    }

    public boolean checkNumber(int n, int n2) {
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        int panelX = guiScreenSub7.getPanelX();
        int panelY = guiScreenSub7.getPanelY();
        return n >= panelX + 45 && n <= panelX + 45 + 110 && n2 >= panelY + this.intValue - 4 && n2 <= panelY + this.intValue + SfRegular20.FONT.getHeight() + 4;
    }

    public void handleNumber2(int n, int n2, int n3) {
        if (this.flag2) {
            ModuleSettings.all().stream().filter(moduleSetting -> moduleSetting.getModule().equals(this.module) && moduleSetting.isVisibleInPanel()).forEach(moduleSetting -> moduleSetting.mouseReleased(n, n2, n3));
        }
    }

    public void handleNumber2(int n, int n2) {
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        int panelX = guiScreenSub7.getPanelX();
        int panelY = guiScreenSub7.getPanelY();
        if (this.checkNumber(n, n2) || this.flag2) {
            RenderUtils.drawRect(panelX + 45, panelY + this.intValue - 4, panelX + 45 + 110, panelY + this.intValue + SfRegular20.FONT.getHeight() + 4 > panelY + guiScreenSub7.getPanelHeight() ? MathHelper.clamp_float(panelY + this.intValue + SfRegular20.FONT.getHeight() + 4, panelY + this.intValue - 4, panelY + guiScreenSub7.getPanelHeight()) : (float)(panelY + this.intValue + SfRegular20.FONT.getHeight() + 4), -13223618);
        }
        SfBold26.FONT.drawString((CharSequence)"#", panelX + 50, panelY + this.intValue - 2, -10461856);
        if (this.module.isEnabled()) {
            SfRegular20.FONT.drawString((CharSequence)this.module.getName(), panelX + 63, panelY + this.intValue, -1843229);
        } else {
            SfRegular20.FONT.drawString((CharSequence)this.module.getName(), panelX + 63, panelY + this.intValue, -7961722);
        }
        try {
            WelcomeCategoryTab listHolder3 = guiScreenSub7.getSelectedCategoryTab();
            if (this.checkNumber(n, n2) && (listHolder3 == null || listHolder3.getModuleEntries().stream().noneMatch(ModuleSettingsWindow::isEnabled2)) && StringUtils.isNotBlank(this.getModule().getDescription())) {
                String description = this.getModule().getDescription();
                SfRegular12.FONT.drawString((CharSequence)description, (double)(panelX + 147 + guiScreenSub7.getPanelWidth() - SfRegular12.FONT.getStringWidth(description)), (double)(panelY - 6), 0xFFFFFF, true);
            }
        }
        catch (NullPointerException nullPointerException) {
            // empty catch block
        }
    }

    public boolean isEnabled2() {
        return this.flag;
    }
}

