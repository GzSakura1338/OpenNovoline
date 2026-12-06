/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.render.BackgroundShader;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.font.IconFont2Font;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import java.awt.Color;
import java.io.Closeable;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class NovolineMainMenu
extends GuiScreen
implements GuiYesNoCallback {
    private boolean flag;
    private String text;
    private MainMenuUserPanel mainMenuUserPanel;
    private double doubleValue;
    private BackgroundShader backgroundShader;
    private MainMenuUserPanel mainMenuUserPanel2;
    private MainMenuUserPanel mainMenuUserPanel3;
    private long longValue;
    private double doubleValue2;
    private MainMenuButton mainMenuButton;
    private MainMenuButton mainMenuButton2;
    private MainMenuButton mainMenuButton3;
    private final String text2;
    private MainMenuButton mainMenuButton4;
    private MainMenuButton mainMenuButton5;

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void mouseReleased(int n, int n2, int n3) {
        this.mainMenuUserPanel.run();
        this.mainMenuUserPanel3.run();
        this.mainMenuUserPanel2.run();
        if (!Novoline.getInstance().isNotInitialized()) {
            Novoline.getInstance().getAltManager().mouseReleased(n, n2);
        }
        super.mouseReleased(n, n2, n3);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public NovolineMainMenu() {
        block11: {
            Closeable closeable;
            this.doubleValue2 = -100.0;
            this.doubleValue = 960.0;
            this.text2 = Novoline.getInstance().getDataDirectoryPath() + "shader_properties.novo";
            this.text = "Retrieving user info...";
            this.longValue = System.currentTimeMillis();
            this.mainMenuButton = new MainMenuButton(1, 0, 0, 130, 20, "Singleplayer");
            this.mainMenuButton5 = new MainMenuButton(2, 0, 0, 130, 20, "Multiplayer");
            this.mainMenuButton2 = new MainMenuButton(3, 0, 0, 130, 20, "Alt Repository");
            this.mainMenuButton4 = new MainMenuButton(4, 0, 0, 130, 20, "Options");
            this.mainMenuButton3 = new MainMenuButton(5, 0, 0, 130, 20, "Shutdown");
            this.mainMenuUserPanel = new MainMenuUserPanel(this, 20.0f, 20.0f, 15.0f, "N", "http://novoline.lol/newsv2.html");
            this.mainMenuUserPanel3 = new MainMenuUserPanel(this, 58.0f, 20.0f, 15.0f, "O", "http://novoline.lol/changelogv2.html");
            this.mainMenuUserPanel2 = new MainMenuUserPanel(this, 96.0f, 20.0f, 15.0f, "P", null);
            if (!Files.exists(Paths.get(this.text2, new String[0]), new LinkOption[0])) {
                try {
                    closeable = new FileWriter(this.text2);
                    ((OutputStreamWriter)closeable).append("loginMenu: true \n");
                    ((OutputStreamWriter)closeable).append("mainMenu: true \n");
                    ((OutputStreamWriter)closeable).append("altRepository: true \n");
                    ((OutputStreamWriter)closeable).append("multiplayer: true \n");
                    ((OutputStreamWriter)closeable).close();
                    this.flag = true;
                }
                catch (IOException iOException) {
                    iOException.printStackTrace();
                }
            } else {
                try {
                    closeable = new Scanner(Paths.get(this.text2, new String[0]));
                    while (((Scanner)closeable).hasNextLine()) {
                        String string = ((Scanner)closeable).nextLine();
                        if (!string.startsWith("mainMenu: ")) continue;
                        this.flag = Boolean.parseBoolean(string.split("mainMenu: ")[1].replace(" ", ""));
                    }
                }
                catch (IOException iOException) {
                    iOException.printStackTrace();
                }
            }
            try {
                if (!this.flag) break block11;
                try {
                    this.backgroundShader = new BackgroundShader("/assets/minecraft/shaders/program/novoline_menu.fsh");
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Failed to load backgound shader", iOException);
                }
            }
            catch (IllegalStateException illegalStateException) {
                throw NovolineMainMenu.createException(illegalStateException);
            }
            this.longValue = System.currentTimeMillis();
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        if (this.flag) {
            GlStateManager.disableCull();
            Novoline.getInstance().getLoginScreen().getBackgroundShader().handleNumber(this.width * 2, this.height * 2, n, n2, (float)(System.currentTimeMillis() - Novoline.getInstance().getLoginScreen().getNumber()) / 1000.0f);
            GL11.glBegin(7);
            GL11.glVertex2f(-1.0f, -1.0f);
            GL11.glVertex2f(-1.0f, 1.0f);
            GL11.glVertex2f(1.0f, 1.0f);
            GL11.glVertex2f(1.0f, -1.0f);
            GL11.glEnd();
            GL20.glUseProgram(0);
        } else {
            RenderUtils.drawRect(0.0f, 0.0f, 9999.0f, 9999.0f, Color.BLACK.getRGB());
        }
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        double scaledWidth = scaledResolution.getScaledWidth();
        double scaledHeight = scaledResolution.getScaledHeight();
        this.doubleValue2 = scaledHeight * 0.5;
        this.doubleValue = scaledWidth * 0.5;
        MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(this.doubleValue - 70.0, this.doubleValue2 - 81.0, 140.0, 116.0, 15.0, 3.0, new Color(24, 24, 24, 255), false);
        List<MainMenuButton> list = Arrays.asList(this.mainMenuButton, this.mainMenuButton5, this.mainMenuButton4, this.mainMenuButton3);
        list.forEach(guiButtonSub -> {
            guiButtonSub.handleAmount(this.doubleValue - 65.0, this.doubleValue2 - 75.0 + (double)(list.indexOf(guiButtonSub) * 28));
            guiButtonSub.setNumber2(new Color(23, 50, 80).getRGB());
            guiButtonSub.setNumber(new Color(0, 150, 255, 255).getRGB());
            guiButtonSub.handleMinecraft(this.mc, n, n2, 15.0f);
        });
        CustomFontRenderer hasNumber3 = IconFont2Font.FAMILY.ofSize(55);
        double d = 2.0;
        GL11.glScaled(d, d, d);
        hasNumber3.drawString((CharSequence)"I", this.doubleValue * 1.0 / d - (double)(hasNumber3.getStringWidth("I") / 2) + 1.0, (this.doubleValue2 - 135.0 + 4.0) * 1.0 / d, new Color(24, 24, 24, 255).getRGB(), false, true);
        hasNumber3.drawString((CharSequence)"I", this.doubleValue * 1.0 / d - (double)(hasNumber3.getStringWidth("I") / 2), (this.doubleValue2 - 135.0) * 1.0 / d, new Color(108, 184, 255, 255).getRGB(), false, true);
        GuiScaleUtil.undoScale(d);
        this.mainMenuButton.setNumber(this.mainMenuButton.checkNumber(n, n2) ? this.computeColor(0).getRGB() : Colors.withAlpha(0xFFFFFF, 180));
        this.mainMenuButton5.setNumber(this.mainMenuButton5.checkNumber(n, n2) ? this.computeColor(0).getRGB() : Colors.withAlpha(0xFFFFFF, 180));
        this.mainMenuButton2.setNumber(this.mainMenuButton2.checkNumber(n, n2) ? this.computeColor(0).getRGB() : Colors.withAlpha(0xFFFFFF, 180));
        this.mainMenuButton4.setNumber(this.mainMenuButton4.checkNumber(n, n2) ? this.computeColor(0).getRGB() : Colors.withAlpha(0xFFFFFF, 180));
        this.mainMenuButton3.setNumber(this.mainMenuButton3.checkNumber(n, n2) ? this.computeColor(0).getRGB() : Colors.withAlpha(0xFFFFFF, 180));
        if (!Novoline.getInstance().isNotInitialized()) {
            for (MainMenuUserPanel guiScreenSub8Holder3 : Stream.of(this.mainMenuUserPanel, this.mainMenuUserPanel3, this.mainMenuUserPanel2).sorted((guiScreenSub8Holder, guiScreenSub8Holder2) -> Boolean.compare(guiScreenSub8Holder.isOpen(), guiScreenSub8Holder2.isOpen())).collect(Collectors.toList())) {
                guiScreenSub8Holder3.handleNumber(n, n2, new Color(33, 33, 33, 255), new Color(0, 150, 255));
            }
            Novoline.getInstance().getAltManager().draw(n, n2);
        }
        super.drawScreen(n, n2, f);
    }

    @Override
    public void keyTyped(char c, int n) throws IOException {
        if (!Novoline.getInstance().isNotInitialized()) {
            Novoline.getInstance().getAltManager().keyTyped(c, n);
        }
    }

    public List<MainMenuUserPanel> getList() {
        return Arrays.asList(this.mainMenuUserPanel, this.mainMenuUserPanel3, this.mainMenuUserPanel2);
    }

    @Override
    public void mouseClicked(int n, int n2, int n3) throws IOException {
        Novoline.getInstance().getAltManager().mouseClicked(n, n2, n3);
        if (n3 == 0) {
            this.mainMenuUserPanel.mouseClicked(n, n2, n3);
            this.mainMenuUserPanel3.mouseClicked(n, n2, n3);
            this.mainMenuUserPanel2.mouseClicked(n, n2, n3);
            if (this.mainMenuButton.checkNumber(n, n2)) {
                this.mc.displayGuiScreen(new GuiSelectWorld(this));
            } else if (this.mainMenuButton5.checkNumber(n, n2)) {
                this.mc.displayGuiScreen(new GuiMultiplayer(this));
            } else if (!this.mainMenuButton2.checkNumber(n, n2)) {
                if (this.mainMenuButton4.checkNumber(n, n2)) {
                    this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
                } else if (this.mainMenuButton3.checkNumber(n, n2)) {
                    this.mc.shutdown();
                } else {
                    return;
                }
            }
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0f));
        }
    }

    private int calculateNumber(String string, int n) {
        int n2 = ARBShaderObjects.glCreateShaderObjectARB(n);
        ARBShaderObjects.glShaderSourceARB(n2, string);
        ARBShaderObjects.glCompileShaderARB(n2);
        return n2;
    }

    private Color computeColor(int n) {
        int n2 = Colors.rgba(255, 0, 0, 255);
        int n3 = Colors.rgba(255, 100, 0, 255);
        return new Color(Colors.fade(n2, n3, n));
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        this.doubleValue = scaledResolution.getScaledWidth() / 2;
        this.doubleValue2 = -100.0;
        if (!Novoline.getInstance().isNotInitialized()) {
            Novoline.getInstance().getAltManager().initPanels();
        }
        super.initGui();
    }

    private static <T extends Exception> T createException(T exception) {
        return exception;
    }
}

