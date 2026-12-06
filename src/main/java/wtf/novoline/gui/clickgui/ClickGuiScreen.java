/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui.clickgui;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import com.google.common.collect.Lists;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.visuals.ClickGUI;

public class ClickGuiScreen
extends GuiScreen {
    public final int[] miscPanelPos;
    public final int[] playerPanelPos;
    public final int[] movementPanelPos;
    private ScaleAnimation scaleAnimation;
    private List<CategoryPanel> categoryPanels = new CopyOnWriteArrayList<CategoryPanel>();
    private ScriptsPanel scriptsPanel;
    public final int[] exploitsPanelPos;
    private Novoline novoline;
    public final int[] scriptsPanelPos;
    public final int[] visualsPanelPos;
    public final int[] combatPanelPos = new int[]{75, 105};
    private ConfigsPanel configsPanel;
    public final int[] configsPanelPos;

    public ClickGuiScreen(Novoline listHolder8Holder) {
        this.miscPanelPos = new int[]{339, 105};
        this.playerPanelPos = new int[]{75, 331};
        this.visualsPanelPos = new int[]{207, 331};
        this.exploitsPanelPos = new int[]{339, 331};
        this.movementPanelPos = new int[]{207, 105};
        this.configsPanelPos = new int[]{471, 75};
        this.scriptsPanelPos = new int[]{603, 85};
        this.scaleAnimation = new ScaleAnimation();
        this.novoline = listHolder8Holder;
        block10: for (ModuleCategory stringArray2 : ModuleCategory.values()) {
            switch (stringArray2) {
                case COMBAT: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.combatPanelPos[0], this.combatPanelPos[1]));
                    continue block10;
                }
                case MISC: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.miscPanelPos[0], this.miscPanelPos[1]));
                    continue block10;
                }
                case PLAYER: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.playerPanelPos[0], this.playerPanelPos[1]));
                    continue block10;
                }
                case VISUALS: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.visualsPanelPos[0], this.visualsPanelPos[1]));
                    continue block10;
                }
                case EXPLOITS: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.exploitsPanelPos[0], this.exploitsPanelPos[1]));
                    continue block10;
                }
                case MOVEMENT: {
                    this.categoryPanels.add(new CategoryPanel(this, stringArray2, this.movementPanelPos[0], this.movementPanelPos[1]));
                }
            }
        }
        this.configsPanel = new ConfigsPanel(this, this.configsPanelPos[0], this.configsPanelPos[1]);
        this.scriptsPanel = new ScriptsPanel(this, this.scriptsPanelPos[0], this.scriptsPanelPos[1]);
        for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
            guiScreenSubHolder.setExpanded(true);
        }
        this.scriptsPanel.setExpanded(true);
        this.configsPanel.setExpanded(true);
        if (Files.exists(Paths.get(Novoline.getInstance().getDataDirectoryPath() + "\\dropdown_layout.novo", new String[0]), new LinkOption[0])) {
            try {
                String[] stringArray;
                JSONObject jSONObject = new JSONObject(IOUtils.toString(new FileReader(Novoline.getInstance().getDataDirectoryPath() + "\\dropdown_layout.novo")));
                for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
                    String string = guiScreenSubHolder.getModuleCategory().name();
                    String layout = (String)jSONObject.get(string);
                    String[] stringArray2 = layout.split("/");
                    guiScreenSubHolder.setHeight(Double.parseDouble(stringArray2[0]));
                    guiScreenSubHolder.setX(Double.parseDouble(stringArray2[1]));
                    guiScreenSubHolder.setY(Double.parseDouble(stringArray2[2]));
                    guiScreenSubHolder.setExpanded(Boolean.parseBoolean(stringArray2[3]));
                }
                String string = (String)jSONObject.get("config");
                String string2 = (String)jSONObject.get("script");
                String[] stringArray3 = string.split("/");
                stringArray = string2.split("/");
                this.configsPanel.setHeight(Double.parseDouble(stringArray3[0]));
                this.configsPanel.setX(Double.parseDouble(stringArray3[1]));
                this.configsPanel.setY(Double.parseDouble(stringArray3[2]));
                this.configsPanel.setExpanded(Boolean.parseBoolean(stringArray3[3]));
                this.scriptsPanel.setHeight(Double.parseDouble(stringArray[0]));
                this.scriptsPanel.setX(Double.parseDouble(stringArray[1]));
                this.scriptsPanel.setY(Double.parseDouble(stringArray[2]));
                this.scriptsPanel.setExpanded(Boolean.parseBoolean(stringArray[3]));
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        this.scriptsPanel.reloadScripts();
    }

    @Override
    public void keyTyped(char c, int n) throws IOException {
        for (CategoryPanel guiScreenSubHolder2 : this.categoryPanels) {
            for (ModuleButton listHolder4 : guiScreenSubHolder2.getModuleButtons()) {
                for (SettingComponent colorHolder : listHolder4.getList()) {
                    if (colorHolder.isTyping() || colorHolder.isBinding()) break;
                }
            }
        }
        this.categoryPanels.stream().filter(CategoryPanel::isExpanded).forEach(guiScreenSubHolder -> guiScreenSubHolder.keyTyped(c, n));
        this.configsPanel.keyTyped(c, n);
        for (CategoryPanel guiScreenSubHolder2 : this.categoryPanels) {
            for (ModuleButton listHolder4 : guiScreenSubHolder2.getModuleButtons()) {
                for (SettingComponent colorHolder : listHolder4.getList()) {
                    ModuleSetting setting = colorHolder.getSetting();
                    if (setting.getSettingType() != SettingType.BINDABLE || !colorHolder.flag6) continue;
                    colorHolder.flag6 = false;
                    return;
                }
            }
        }
        if (((ClickGUI)Modules.CLICKGUI.getModule()).getOpenAnimation().checkText2("None")) {
            super.keyTyped(c, n);
        } else if (n == 1 && !this.scaleAnimation.isPulsing()) {
            this.scaleAnimation.pulse();
            this.mc.mouseHelper.grabMouseCursor();
            this.mc.inGameHasFocus = true;
        }
    }

    @Override
    public void startClosing() {
        if (this.mc.entityRenderer.theShaderGroup != null) {
            this.mc.entityRenderer.theShaderGroup.deleteShaderGroup();
            this.mc.entityRenderer.theShaderGroup = null;
        }
        JSONObject jSONObject = new JSONObject();
        for (CategoryPanel object : this.categoryPanels) {
            jSONObject.put(object.getModuleCategory().name(), object.getHeight() + "/" + object.getX() + "/" + object.getY() + "/" + object.isExpanded());
        }
        jSONObject.put("config", this.configsPanel.getHeight() + "/" + this.configsPanel.getX() + "/" + this.configsPanel.getY() + "/" + this.configsPanel.isExpanded());
        jSONObject.put("script", this.scriptsPanel.getHeight() + "/" + this.scriptsPanel.getX() + "/" + this.scriptsPanel.getY() + "/" + this.scriptsPanel.isExpanded());
        try {
            FileWriter fileWriter = new FileWriter(Paths.get(Novoline.getInstance().getDataDirectoryPath() + "\\dropdown_layout.novo", new String[0]).toFile());
            Throwable throwable = null;
            try {
                fileWriter.append(jSONObject.toString());
            }
            catch (Throwable throwable2) {
                try {
                    Throwable throwable3 = throwable2;
                    throw throwable2;
                }
                catch (Throwable throwable4) {
                    if (throwable != null) {
                        try {
                            fileWriter.close();
                        }
                        catch (Throwable throwable5) {
                            throwable.addSuppressed(throwable5);
                        }
                    } else {
                        fileWriter.close();
                    }
                    throw throwable4;
                }
            }
            fileWriter.close();
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double appliedDpiScale = clickGUI.getAppliedDpiScale();
        if (this.scaleAnimation.isPulsing() && this.scaleAnimation.getScale() < 0.4) {
            this.mc.displayGuiScreen(null);
        }
        double d2 = GuiScaleUtil.getInverseScale(false) * appliedDpiScale;
        GL11.glScaled(d2, d2, d2);
        n = GuiScaleUtil.scaleXInt(n, appliedDpiScale);
        n2 = GuiScaleUtil.scaleYInt(n2, appliedDpiScale);
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        double d = scaledResolution.getAmount2() / 2.0;
        double d4 = scaledResolution.getAmount() / 2.0;
        if (clickGUI.getOpenAnimation().checkText2("None")) {
            this.handleClickGUI(clickGUI, n, n2, f);
        } else {
            int n3 = n;
            int n4 = n2;
            this.scaleAnimation.render(d, d4, clickGUI.getOpenAnimation().checkText2("Linear") ? 0.0 : 0.05, () -> this.handleClickGUI(clickGUI, n3, n4, f), 200L);
        }
        GuiScaleUtil.undoScale(d2);
    }

    public void run2() {
        for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
            for (Module module : Novoline.getInstance().getScriptManager().getScriptModules()) {
                if (guiScreenSubHolder.getModuleCategory() != module.getModuleCategory() || guiScreenSubHolder.contains(module)) continue;
                guiScreenSubHolder.getModuleButtons().add(new ModuleButton(guiScreenSubHolder, module));
            }
        }
    }

    public void setModule(Module module) {
        for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
            guiScreenSubHolder.getModuleButtons().removeIf(listHolder4 -> listHolder4 != null && listHolder4.getModule() == module);
        }
    }

    public ConfigsPanel getConfigsPanel() {
        return this.configsPanel;
    }

    public void handleCustomFontRenderer2(CustomFontRenderer hasNumber3, String string, double d, double d2, int n, boolean bl) {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double appliedDpiScale = clickGUI.getAppliedDpiScale();
        hasNumber3.drawString((CharSequence)string, d, d2, n, bl, appliedDpiScale != 1.0);
    }

    public ScriptsPanel getScriptsPanel() {
        return this.scriptsPanel;
    }

    @Override
    public void mouseClicked(int n, int n2, int n3) throws IOException {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double appliedDpiScale = clickGUI.getAppliedDpiScale();
        n = GuiScaleUtil.scaleXInt(n, appliedDpiScale);
        n2 = GuiScaleUtil.scaleYInt(n2, appliedDpiScale);
        for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
            for (ModuleButton listHolder4 : guiScreenSubHolder.getModuleButtons()) {
                for (SettingComponent colorHolder : listHolder4.getList()) {
                    if (colorHolder.getSetting().getSettingType() == SettingType.TEXTBOX) {
                        if (!colorHolder.isTyping()) continue;
                        colorHolder.setTyping(false);
                        continue;
                    }
                    if (colorHolder.getSetting().getSettingType() != SettingType.BINDABLE || !colorHolder.isBinding()) continue;
                    colorHolder.setBinding(false);
                }
            }
            guiScreenSubHolder.mouseClicked(n, n2, n3);
        }
        this.scriptsPanel.mouseClicked(n, n2, n3);
        this.configsPanel.mouseClicked(n, n2, n3);
        super.mouseClicked(n, n2, n3);
    }

    private void handleClickGUI(ClickGUI clickGUI, int n, int n2, float f) {
        ArrayList<CategoryPanel> arrayList = Lists.newArrayList(this.categoryPanels.get(0), this.categoryPanels.get(1), this.categoryPanels.get(2), this.categoryPanels.get(3), this.categoryPanels.get(4), this.categoryPanels.get(5), this.configsPanel, this.scriptsPanel);
        int n3 = 0;
        for (CategoryPanel guiScreenSubHolder2 : arrayList.stream().sorted(Comparator.comparingInt(guiScreenSubHolder -> (int)guiScreenSubHolder.getX())).collect(Collectors.toList())) {
            guiScreenSubHolder2.draw(clickGUI, n, n2, f, Colors.getHudColor((long)n3));
            n3 -= 180;
        }
    }

    @Override
    public void initGui() {
        this.run2();
        this.scaleAnimation.start(0.4);
    }

    public void handleCustomFontRenderer(CustomFontRenderer hasNumber3, String string, double d, double d2, int n, boolean bl) {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double appliedDpiScale = clickGUI.getAppliedDpiScale();
        hasNumber3.drawString((CharSequence)string, d - (double)(hasNumber3.getStringWidth(string) / 2), d2, n, bl, appliedDpiScale != 1.0);
    }

    @Override
    public void onGuiClosed() {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        if (((Boolean)clickGUI.getBlur().getValue()).booleanValue()) {
            double d = GuiScaleUtil.getInverseScale(true);
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            double d2 = scaledResolution.getAmount2();
            double d3 = scaledResolution.getAmount();
            if (clickGUI.getOpenAnimation().checkText2("None")) {
                RenderUtils.drawRect(0.0, 0.0, d2, d3, Colors.BLACK.getColor());
            } else {
                this.scaleAnimation.render(d2 / 2.0, d3 / 2.0, clickGUI.getOpenAnimation().checkText2("Linear") ? 0.0 : 0.05, () -> RenderUtils.drawRect(0.0, 0.0, d2, d3, Colors.BLACK.getColor()), 200L);
            }
            GuiScaleUtil.undoScale(d);
        }
    }

    public List<CategoryPanel> getCategoryPanels() {
        return this.categoryPanels;
    }

    public Novoline getNovoline() {
        return this.novoline;
    }

    public ScaleAnimation getScaleAnimation() {
        return this.scaleAnimation;
    }

    @Override
    public void mouseReleased(int n, int n2, int n3) {
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        double appliedDpiScale = clickGUI.getAppliedDpiScale();
        n = GuiScaleUtil.scaleXInt(n, appliedDpiScale);
        n2 = GuiScaleUtil.scaleYInt(n2, appliedDpiScale);
        for (CategoryPanel guiScreenSubHolder : this.categoryPanels) {
            guiScreenSubHolder.mouseReleased(n, n2, n3);
        }
        this.configsPanel.mouseReleased(n, n2, n3);
        this.scriptsPanel.mouseReleased(n, n2, n3);
        super.mouseReleased(n, n2, n3);
    }
}

