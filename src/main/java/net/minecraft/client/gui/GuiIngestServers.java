/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IngestServerTester;
import net.minecraft.util.EnumChatFormatting;
import tv.twitch.broadcast.IngestServer;

public class GuiIngestServers
extends GuiScreen {
    private GuiSlotChild guiSlotChild;
    private final GuiScreen guiScreen;
    private String text;

    @Override
    public void actionPerformed(GuiButton guiButton) throws IOException {
        if (guiButton.enabled) {
            if (guiButton.id == 1) {
                this.mc.displayGuiScreen(this.guiScreen);
            } else {
                this.mc.gameSettings.streamPreferredServer = "";
                this.mc.gameSettings.saveOptions();
            }
        }
    }

    @Override
    public void startClosing() {
        if (this.mc.getIStream().isActive4()) {
            this.mc.getIStream().getIngestServerTester().update5();
        }
    }

    @Override
    public void initGui() {
        this.text = I18n.format("options.stream.ingest.title", new Object[0]);
        this.guiSlotChild = new GuiSlotChild(this.mc);
        if (!this.mc.getIStream().isActive4()) {
            this.mc.getIStream().update13();
        }
        this.buttonList.add(new GuiButton(1, this.width / 2 - 155, this.height - 24 - 6, 150, 20, I18n.format("gui.done", new Object[0])));
        this.buttonList.add(new GuiButton(2, this.width / 2 + 5, this.height - 24 - 6, 150, 20, I18n.format("options.stream.ingest.reset", new Object[0])));
    }

    public GuiIngestServers(GuiScreen guiScreen) {
        this.guiScreen = guiScreen;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.guiSlotChild.handleMouseInput();
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        this.guiSlotChild.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, this.text, this.width / 2, 20, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }

    public class GuiSlotChild
    extends GuiSlot {
        @Override
        public void drawBackground() {
        }

        public GuiSlotChild(Minecraft mc2) {
            super(mc2, GuiIngestServers.this.width, GuiIngestServers.this.height, 32, GuiIngestServers.this.height - 35, (int)((double)mc2.fontRendererObj.getHeight() * 3.5));
            this.setShowSelectionBox(false);
        }

        @Override
        public boolean isSelected(int n) {
            return this.mc2.getIStream().getArray()[n].serverUrl.equals(this.mc2.gameSettings.streamPreferredServer);
        }

        @Override
        public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            IngestServer ingestServer = this.mc2.getIStream().getArray()[n];
            String string = ingestServer.serverUrl.replaceAll("\\{stream_key\\}", "");
            String string2 = (int)ingestServer.bitrateKbps + " kbps";
            String string3 = null;
            IngestServerTester ingestServerTester = this.mc2.getIStream().getIngestServerTester();
            if (ingestServerTester != null) {
                if (ingestServer == ingestServerTester.getIngestServer()) {
                    string = (Object)((Object)EnumChatFormatting.GREEN) + string;
                    string2 = (int)(ingestServerTester.getFloatValue2() * 100.0f) + "%";
                } else if (n < ingestServerTester.getIntValue()) {
                    if (ingestServer.bitrateKbps == 0.0f) {
                        string2 = (Object)((Object)EnumChatFormatting.RED) + "Down!";
                    }
                } else {
                    string2 = (Object)((Object)EnumChatFormatting.OBFUSCATED) + "1234" + (Object)((Object)EnumChatFormatting.RESET) + " kbps";
                }
            } else if (ingestServer.bitrateKbps == 0.0f) {
                string2 = (Object)((Object)EnumChatFormatting.RED) + "Down!";
            }
            n2 -= 15;
            if (this.isSelected(n)) {
                string3 = (Object)((Object)EnumChatFormatting.BLUE) + "(Preferred)";
            } else if (ingestServer.defaultServer) {
                string3 = (Object)((Object)EnumChatFormatting.GREEN) + "(Default)";
            }
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, ingestServer.serverName, n2 + 2, n3 + 5, 0xFFFFFF);
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, string, n2 + 2, n3 + GuiIngestServers.this.fontRendererObj.getHeight() + 5 + 3, 0x303030);
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, string2, this.getScrollBarX() - 5 - GuiIngestServers.this.fontRendererObj.calculateNumber(string2), n3 + 5, 0x808080);
            if (string3 != null) {
                GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, string3, this.getScrollBarX() - 5 - GuiIngestServers.this.fontRendererObj.calculateNumber(string3), n3 + 5 + 3 + GuiIngestServers.this.fontRendererObj.getHeight(), 0x808080);
            }
        }

        @Override
        public int getScrollBarX() {
            return super.getScrollBarX() + 15;
        }

        @Override
        public void elementClicked(int n, boolean bl, int n2, int n3) {
            this.mc2.gameSettings.streamPreferredServer = this.mc2.getIStream().getArray()[n].serverUrl;
            this.mc2.gameSettings.saveOptions();
        }

        @Override
        public int getSize() {
            return this.mc2.getIStream().getArray().length;
        }
    }
}

