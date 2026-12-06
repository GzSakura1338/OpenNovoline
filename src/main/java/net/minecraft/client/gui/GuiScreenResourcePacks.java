/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;


import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiResourcePackAvailable;
import net.minecraft.client.gui.GuiResourcePackSelected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.client.resources.ResourcePackListEntryDefault;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

public class GuiScreenResourcePacks
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private final GuiScreen parentScreen;
    private List<ResourcePackListEntry> availableResourcePacks;
    private GuiResourcePackSelected selectedResourcePacksList;
    private GuiResourcePackAvailable availableResourcePacksList;
    private List<ResourcePackListEntry> selectedResourcePacks;
    private boolean changed = false;

    @Override
    public void initGui() {
        this.buttonList.add(new GuiOptionButton(2, this.width / 2 - 154, this.height - 48, I18n.format("resourcePack.openFolder", new Object[0])));
        this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 4, this.height - 48, I18n.format("gui.done", new Object[0])));
        if (!this.changed) {
            this.availableResourcePacks = Lists.newArrayList();
            this.selectedResourcePacks = Lists.newArrayList();
            ResourcePackRepository resourcePackRepository = this.mc.getResourcePackRepository();
            resourcePackRepository.updateRepositoryEntriesAll();
            ArrayList<ResourcePackRepository.Entry> arrayList = Lists.newArrayList(resourcePackRepository.getRepositoryEntriesAll());
            arrayList.removeAll(resourcePackRepository.getRepositoryEntries());
            for (ResourcePackRepository.Entry entry : arrayList) {
                this.availableResourcePacks.add(new ResourcePackListEntryFound(this, entry));
            }
            for (ResourcePackRepository.Entry entry : Lists.reverse(resourcePackRepository.getRepositoryEntries())) {
                this.selectedResourcePacks.add(new ResourcePackListEntryFound(this, entry));
            }
            this.selectedResourcePacks.add(new ResourcePackListEntryDefault(this));
        }
        this.availableResourcePacksList = new GuiResourcePackAvailable(this.mc, 200, this.height, this.availableResourcePacks);
        this.availableResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 - 4 - 200);
        this.availableResourcePacksList.registerScrollButtons(7, 8);
        this.selectedResourcePacksList = new GuiResourcePackSelected(this.mc, 200, this.height, this.selectedResourcePacks);
        this.selectedResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 + 4);
        this.selectedResourcePacksList.registerScrollButtons(7, 8);
    }

    public List<ResourcePackListEntry> getSelectedResourcePacks() {
        return this.selectedResourcePacks;
    }

    public boolean hasResourcePackEntry(ResourcePackListEntry resourcePackListEntry) {
        return this.selectedResourcePacks.contains(resourcePackListEntry);
    }

    @Override
    public void mouseReleased(int n, int n2, int n3) {
        super.mouseReleased(n, n2, n3);
    }

    @Override
    public void actionPerformed(GuiButton guiButton) throws IOException {
        if (guiButton.enabled) {
            if (guiButton.id == 2) {
                boolean bl;
                File dirResourcepacks = this.mc.getResourcePackRepository().getDirResourcepacks();
                String absolutePath = dirResourcepacks.getAbsolutePath();
                if (Util.getOSType() == Util.EnumOS.OSX) {
                    try {
                        logger.info(absolutePath);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", absolutePath});
                        return;
                    }
                    catch (IOException iOException) {
                        logger.error("Couldn't open file", (Throwable)iOException);
                    }
                } else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
                    String string = String.format("cmd.exe /C start \"Open file\" \"%s\"", absolutePath);
                    try {
                        Runtime.getRuntime().exec(string);
                        return;
                    }
                    catch (IOException iOException) {
                        logger.error("Couldn't open file", (Throwable)iOException);
                    }
                }
                bl = false;
                try {
                    Class<?> clazz = Class.forName("java.awt.Desktop");
                    Class[] classArray = new Class[]{};
                    Class<?> clazz2 = clazz;
                    Object object = clazz2.getMethod("getDesktop", classArray).invoke(null, new Object[0]);
                    Class[] classArray2 = new Class[]{URI.class};
                    Class<?> clazz3 = clazz;
                    clazz3.getMethod("browse", classArray2).invoke(object, dirResourcepacks.toURI());
                }
                catch (Throwable throwable) {
                    logger.error("Couldn't open link", throwable);
                    bl = true;
                }
                if (bl) {
                    logger.info("Opening via system class!");
                    Sys.openURL("file://" + absolutePath);
                }
            } else if (guiButton.id == 1) {
                if (this.changed) {
                    ArrayList<ResourcePackRepository.Entry> arrayList = Lists.newArrayList();
                    for (ResourcePackListEntry resourcePackListEntry : this.selectedResourcePacks) {
                        if (!(resourcePackListEntry instanceof ResourcePackListEntryFound)) continue;
                        arrayList.add(((ResourcePackListEntryFound)resourcePackListEntry).getResourcePackEntry());
                    }
                    Collections.reverse(arrayList);
                    this.mc.getResourcePackRepository().setRepositories(arrayList);
                    this.mc.gameSettings.resourcePacks.clear();
                    this.mc.gameSettings.incompatibleResourcePacks.clear();
                    for (ResourcePackRepository.Entry entry : arrayList) {
                        this.mc.gameSettings.resourcePacks.add(entry.getResourcePackName());
                        if (entry.getCompatibility() == 1) continue;
                        this.mc.gameSettings.incompatibleResourcePacks.add(entry.getResourcePackName());
                    }
                    this.mc.gameSettings.saveOptions();
                    this.mc.refreshResources();
                }
                this.mc.displayGuiScreen(this.parentScreen);
            }
        }
    }

    @Override
    public void mouseClicked(int n, int n2, int n3) throws IOException {
        super.mouseClicked(n, n2, n3);
        this.availableResourcePacksList.mouseClicked(n, n2, n3);
        this.selectedResourcePacksList.mouseClicked(n, n2, n3);
    }

    public List<ResourcePackListEntry> getListContaining(ResourcePackListEntry resourcePackListEntry) {
        return this.hasResourcePackEntry(resourcePackListEntry) ? this.selectedResourcePacks : this.availableResourcePacks;
    }

    public void markChanged() {
        this.changed = true;
    }

    public GuiScreenResourcePacks(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.selectedResourcePacksList.handleMouseInput();
        this.availableResourcePacksList.handleMouseInput();
    }

    public List<ResourcePackListEntry> getAvailableResourcePacks() {
        return this.availableResourcePacks;
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawBackground(0);
        this.availableResourcePacksList.drawScreen(n, n2, f);
        this.selectedResourcePacksList.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.title", new Object[0]), this.width / 2, 16, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.folderInfo", new Object[0]), this.width / 2 - 77, this.height - 26, 0x808080);
        super.drawScreen(n, n2, f);
    }
}

