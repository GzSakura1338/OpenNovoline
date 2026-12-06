/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import wtf.novoline.utils.Timer;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.font.SfBold26;
import wtf.novoline.font.SfRegular20;
import wtf.novoline.font.Icon35;
import wtf.novoline.font.SfRegular16;
import wtf.novoline.font.Icon24;
import java.awt.Color;
import java.util.List;
import net.minecraft.util.ChatAllowedCharacters;
import net.optifine.ConnectedTexturesCompact$Dir;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Keyboard;
import wtf.novoline.command.ConfigsCommand;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.utils.notification.NotificationType;

public final class WelcomeConfigPanel {
    public static int intValue = 5;
    private static String text2 = "";
    private static final Timer timer = new Timer();
    private static String text;
    public static boolean flag;

    public static void handleNumber(int n, int n2, int n3) {
        WelcomeConfigPanel.createText();
        if (n3 == 0) {
            Novoline listHolder8Holder = Novoline.getInstance();
            ModuleManager moduleManager = listHolder8Holder.getModuleManager();
            moduleManager.getConfigManager();
            WelcomeScreen guiScreenSub7 = listHolder8Holder.getWelcomeScreen();
            List<WelcomeConfigEntry> configEntries = guiScreenSub7.getConfigEntries();
            boolean bl = false;
            for (WelcomeConfigEntry helper76 : configEntries) {
                if (helper76.isHovered(n, n2)) {
                    for (WelcomeConfigEntry helper762 : configEntries) {
                        helper762.setSelected(false);
                    }
                    helper76.setSelected(true);
                    continue;
                }
                if (!helper76.isSelected()) continue;
                if (WelcomeConfigPanel.checkNumber4(n, n2)) {
                    ConfigsCommand.handleConfigManager(moduleManager.getConfigManager(), helper76.getName());
                    guiScreenSub7.reloadConfigEntries();
                    continue;
                }
                if (WelcomeConfigPanel.checkNumber2(n, n2)) {
                    ConfigsCommand.handleConfigManager2(moduleManager.getConfigManager(), helper76.getName());
                    guiScreenSub7.reloadConfigEntries();
                    continue;
                }
                if (!WelcomeConfigPanel.checkNumber6(n, n2)) continue;
                ConfigsCommand.handleConfigManager3(moduleManager.getConfigManager(), helper76.getName());
                guiScreenSub7.reloadConfigEntries();
                bl = true;
            }
            if (!bl && WelcomeConfigPanel.checkNumber6(n, n2)) {
                if (text2.length() > 25) {
                    Novoline.getInstance().getNotificationManager().show("Name is too long!", 2000, NotificationType.ERROR);
                } else {
                    ConfigsCommand.handleConfigManager3(moduleManager.getConfigManager(), text2);
                    guiScreenSub7.reloadConfigEntries();
                }
            } else if (WelcomeConfigPanel.checkNumber3(n, n2)) {
                guiScreenSub7.reloadConfigEntries();
            }
            if (WelcomeConfigPanel.checkNumber5(n, n2)) {
                flag = !flag;
            } else if (flag) {
                flag = false;
            }
        }
    }

    public static boolean checkNumber3(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 44 && n <= guiScreenSub7.getPanelX() + 45 + 110 && n2 >= guiScreenSub7.getPanelY() + 80 && n2 <= guiScreenSub7.getPanelY() + 94;
    }

    public static String createText() {
        return text;
    }

    static {
        WelcomeConfigPanel.handleText("WQV1jc");
    }

    public static void handleChar(char c, int n) {
        WelcomeConfigPanel.createText();
        if (n == 63) {
            Novoline.getInstance().getWelcomeScreen().reloadConfigEntries();
            return;
        }
        if (flag) {
            if (n == 1) {
                flag = false;
            } else if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                text2 = text2 + Character.toString(c);
            }
        }
    }

    public static boolean checkNumber2(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 44 && n <= guiScreenSub7.getPanelX() + 45 + 110 && n2 >= guiScreenSub7.getPanelY() + 44 && n2 <= guiScreenSub7.getPanelY() + 58;
    }

    public static void handleText(String string) {
        text = string;
    }

    private static boolean checkWelcomeScreen(@NonNull WelcomeScreen guiScreenSub7) {
        return guiScreenSub7.getConfigEntries().stream().anyMatch(WelcomeConfigEntry::isSelected);
    }

    public static void handleNumber(int n, int n2) {
        WelcomeConfigPanel.createText();
        Novoline listHolder8Holder = Novoline.getInstance();
        WelcomeScreen guiScreenSub7 = listHolder8Holder.getWelcomeScreen();
        ConnectedTexturesCompact$Dir connectedTexturesCompact$Dir = WelcomeScreen.createDir();
        int panelX = guiScreenSub7.getPanelX();
        int panelY = guiScreenSub7.getPanelY();
        if (connectedTexturesCompact$Dir != null && !guiScreenSub7.getConfigEntries().isEmpty()) {
            switch (connectedTexturesCompact$Dir) {
                case DOWN: {
                    if (guiScreenSub7.getConfigEntries().get(guiScreenSub7.getConfigEntries().size() - 1).getY() <= panelY + guiScreenSub7.getPanelHeight() - 14) break;
                    for (WelcomeConfigEntry object : guiScreenSub7.getConfigEntries()) {
                        object.setOffset(object.getOffset() - 7);
                    }
                    break;
                }
                case UP: {
                    if (guiScreenSub7.getConfigEntries().get(0).getOffset() >= 30) break;
                    for (WelcomeConfigEntry helper76 : guiScreenSub7.getConfigEntries()) {
                        helper76.setOffset(helper76.getOffset() + 7);
                    }
                    break;
                }
            }
        }
        if (guiScreenSub7.isConfigTabSelected() && intValue <= 10) {
            ++intValue;
        } else if (!guiScreenSub7.isConfigTabSelected()) {
            intValue = 5;
        }
        ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
        int textColor = clickGUI.getTextColor();
        if (WelcomeConfigPanel.checkNumber(n, n2)) {
            if (guiScreenSub7.isConfigTabSelected()) {
                RenderUtils.drawRect(panelX, panelY + 274 - intValue, panelX + 2, panelY + 274 + intValue, -1);
            } else {
                RenderUtils.drawRect(panelX, panelY + 269, panelX + 2, panelY + 279, -1);
            }
        } else if (guiScreenSub7.isConfigTabSelected()) {
            RenderUtils.drawRect(panelX, panelY + 274 - intValue, panelX + 2, panelY + 274 + intValue, -1);
        }
        RenderUtils.drawFilledCircleF(panelX + 22, panelY + 274, 15.0f, -13223617);
        Icon35.FONT.drawString((CharSequence)"E", panelX + 16, panelY + 268, WelcomeConfigPanel.checkNumber(n, n2) ? textColor : -1);
        if (guiScreenSub7.isConfigTabSelected()) {
            boolean bl = WelcomeConfigPanel.checkWelcomeScreen(guiScreenSub7);
            if (bl && WelcomeConfigPanel.checkNumber4(n, n2)) {
                RenderUtils.drawRect(panelX + 44, panelY + 26, panelX + 45 + 110, panelY + 40, -13223618);
            } else if (bl && WelcomeConfigPanel.checkNumber2(n, n2)) {
                RenderUtils.drawRect(panelX + 44, panelY + 44, panelX + 45 + 110, panelY + 58, -13223618);
            } else if (bl && WelcomeConfigPanel.checkNumber6(n, n2)) {
                RenderUtils.drawRect(panelX + 44, panelY + 62, panelX + 45 + 110, panelY + 76, -13223618);
            } else if (WelcomeConfigPanel.checkNumber3(n, n2)) {
                RenderUtils.drawRect(panelX + 44, panelY + 80, panelX + 45 + 110, panelY + 94, -13223618);
            }
            Icon24.FONT.drawString((CharSequence)"I", panelX + 50, panelY + 7, -1);
            SfRegular20.FONT.drawString((CharSequence)"Configs", panelX + 63, panelY + 7, -1);
            int n6 = bl ? -7961722 : new Color(0x4E4B4E).getRGB();
            SfBold26.FONT.drawString((CharSequence)"#", panelX + 50, panelY + 28, n6);
            SfBold26.FONT.drawString((CharSequence)"#", panelX + 50, panelY + 46, n6);
            SfBold26.FONT.drawString((CharSequence)"#", panelX + 50, panelY + 64, -7961722);
            SfBold26.FONT.drawString((CharSequence)"#", panelX + 50, panelY + 82, -7961722);
            SfRegular20.FONT.drawString((CharSequence)"Load", panelX + 63, panelY + 30, n6);
            SfRegular20.FONT.drawString((CharSequence)"Delete", panelX + 63, panelY + 48, n6);
            SfRegular20.FONT.drawString((CharSequence)"Save", panelX + 63, panelY + 66, -7961722);
            SfRegular20.FONT.drawString((CharSequence)"Refresh", panelX + 63, panelY + 84, -7961722);
            if (flag && Keyboard.isKeyDown(14) && timer.hasElapsed(100L) && text2.length() >= 1) {
                text2 = text2.substring(0, text2.length() - 1);
                timer.reset();
            }
            RenderUtils.drawBorderedRect((float)(panelX + 50), (float)(panelY + 100), (float)(panelX + 120), (float)(panelY + 110), 1.0f, WelcomeConfigPanel.checkNumber5(n, n2) || flag ? -8225316 : 0x64000000, -13684945);
            if (text2.isEmpty()) {
                SfRegular16.FONT.drawString((CharSequence)"Config name", panelX + 52, panelY + 102, 0x64FFFFFF);
            } else if (SfRegular16.FONT.getStringWidth(text2) > 65) {
                SfRegular16.FONT.drawString((CharSequence)SfRegular16.FONT.trimToWidth(text2, 60, true), panelX + 52, panelY + 102, -1);
            } else {
                SfRegular16.FONT.drawString((CharSequence)text2, panelX + 52, panelY + 102, -1);
            }
            for (WelcomeConfigEntry helper76 : guiScreenSub7.getConfigEntries()) {
                helper76.updatePosition();
                if (helper76.isOutOfView()) continue;
                helper76.draw(n, n2);
            }
        }
    }

    public static boolean checkNumber6(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 44 && n <= guiScreenSub7.getPanelX() + 45 + 110 && n2 >= guiScreenSub7.getPanelY() + 62 && n2 <= guiScreenSub7.getPanelY() + 76;
    }

    public static boolean checkNumber5(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 50 && n <= guiScreenSub7.getPanelX() + 120 && n2 >= guiScreenSub7.getPanelY() + 100 && n2 <= guiScreenSub7.getPanelY() + 110;
    }

    public static boolean checkNumber4(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 44 && n <= guiScreenSub7.getPanelX() + 45 + 110 && n2 >= guiScreenSub7.getPanelY() + 26 && n2 <= guiScreenSub7.getPanelY() + 40;
    }

    public static boolean checkNumber(int n, int n2) {
        WelcomeConfigPanel.createText();
        WelcomeScreen guiScreenSub7 = Novoline.getInstance().getWelcomeScreen();
        return n >= guiScreenSub7.getPanelX() + 8 && n <= guiScreenSub7.getPanelX() + 35 && n2 >= guiScreenSub7.getPanelY() + 259 && n2 <= guiScreenSub7.getPanelY() + 289;
    }
}

