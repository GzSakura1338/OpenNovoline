/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiSnooper
extends GuiScreen {
    private final GameSettings settings;
    private final List<String> list = Lists.newArrayList();
    private StatsList statsList;
    private String[] textArray;
    private final List<String> values = Lists.newArrayList();
    private GuiButton toggleButton;
    private final GuiScreen parent;
    private String text;

    public GuiSnooper(GuiScreen parent, GameSettings settings) {
        this.parent = parent;
        this.settings = settings;
    }

    public static List createList(GuiSnooper guiSnooper) {
        return guiSnooper.list;
    }

    @Override
    public void initGui() {
        this.text = I18n.format("options.snooper.title", new Object[0]);
        String string = I18n.format("options.snooper.desc", new Object[0]);
        ArrayList<String> arrayList = Lists.newArrayList();
        for (Object object : this.fontRendererObj.listFormattedStringToWidth(string, this.width - 30)) {
            arrayList.add((String)object);
        }
        this.textArray = arrayList.toArray(new String[arrayList.size()]);
        this.list.clear();
        this.values.clear();
        this.toggleButton = new GuiButton(1, this.width / 2 - 152, this.height - 30, 150, 20, this.settings.getKeyBinding(GameSettings.Options.SNOOPER_ENABLED));
        this.buttonList.add(this.toggleButton);
        this.buttonList.add(new GuiButton(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.format("gui.done", new Object[0])));
        boolean bl = this.mc.getIntegratedServer() != null && this.mc.getIntegratedServer().getPlayerUsageSnooper() != null;
        for (Map.Entry entry : new TreeMap<String, String>(this.mc.getPlayerUsageSnooper().getCurrentStats()).entrySet()) {
            this.list.add((bl ? "C " : "") + (String)entry.getKey());
            this.values.add(this.fontRendererObj.trimStringToWidth((String)entry.getValue(), this.width - 220));
        }
        if (bl) {
            for (Map.Entry entry : new TreeMap<String, String>(this.mc.getIntegratedServer().getPlayerUsageSnooper().getCurrentStats()).entrySet()) {
                this.list.add("S " + (String)entry.getKey());
                this.values.add(this.fontRendererObj.trimStringToWidth((String)entry.getValue(), this.width - 220));
            }
        }
        this.statsList = new StatsList();
    }

    @Override
    public void actionPerformed(GuiButton guiButton) throws IOException {
        if (guiButton.enabled) {
            if (guiButton.id == 2) {
                this.settings.saveOptions();
                this.settings.saveOptions();
                this.mc.displayGuiScreen(this.parent);
            }
            if (guiButton.id == 1) {
                this.settings.setOptionValue(GameSettings.Options.SNOOPER_ENABLED, 1);
                this.toggleButton.displayString = this.settings.getKeyBinding(GameSettings.Options.SNOOPER_ENABLED);
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.statsList.handleMouseInput();
    }

    public static List valuesOf(GuiSnooper guiSnooper) {
        return guiSnooper.values;
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        this.statsList.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, this.text, this.width / 2, 8, 0xFFFFFF);
        int n3 = 22;
        for (String string : this.textArray) {
            this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n3, 0x808080);
            n3 += this.fontRendererObj.getHeight();
        }
        super.drawScreen(n, n2, f);
    }

    public class StatsList
    extends GuiSlot {
        @Override
        public void drawBackground() {
        }

        @Override
        public void elementClicked(int n, boolean bl, int n2, int n3) {
        }

        @Override
        public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            GuiSnooper.this.fontRendererObj.drawString((String)GuiSnooper.createList(GuiSnooper.this).get(n), 10.0f, n3, 0xFFFFFF);
            GuiSnooper.this.fontRendererObj.drawString((String)GuiSnooper.valuesOf(GuiSnooper.this).get(n), 230.0f, n3, 0xFFFFFF);
        }

        @Override
        public boolean isSelected(int n) {
            return false;
        }

        @Override
        public int getScrollBarX() {
            return this.width - 10;
        }

        public StatsList() {
            super(GuiSnooper.this.mc, GuiSnooper.this.width, GuiSnooper.this.height, 80, GuiSnooper.this.height - 40, GuiSnooper.this.fontRendererObj.getHeight() + 1);
        }

        @Override
        public int getSize() {
            return GuiSnooper.createList(GuiSnooper.this).size();
        }
    }
}

