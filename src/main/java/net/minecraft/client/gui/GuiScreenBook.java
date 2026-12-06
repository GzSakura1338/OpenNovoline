/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class GuiScreenBook
extends GuiScreen {
    private static final ResourceLocation bookGuiTextures = new ResourceLocation("textures/gui/book.png");
    private final EntityPlayer editingPlayer;
    private NBTTagList bookPages;
    private boolean bookGettingSigned;
    private String bookTitle = "";
    private GuiButton buttonDone;
    private final ItemStack bookObj;
    private int currPage;
    private final int bookImageHeight = 192;
    private final boolean bookIsUnsigned;
    private boolean bookIsModified;
    private List<IChatComponent> cachedPageComponents;
    private NextPageButton buttonPreviousPage;
    private GuiButton buttonCancel;
    private int cachedPageIndex = -1;
    private int bookTotalPages = 1;
    private NextPageButton buttonNextPage;
    private int updateCount;
    private final int bookImageWidth = 192;
    private GuiButton buttonFinalize;
    private GuiButton buttonSign;

    private void sendBookToServer(boolean bl) throws IOException {
        if (this.bookIsUnsigned && this.bookIsModified && this.bookPages != null) {
            Object object;
            while (this.bookPages.tagCount() > 1 && ((String)(object = this.bookPages.getStringTagAt(this.bookPages.tagCount() - 1))).isEmpty()) {
                this.bookPages.removeTag(this.bookPages.tagCount() - 1);
            }
            if (this.bookObj.hasTagCompound()) {
                object = this.bookObj.getTagCompound();
                ((NBTTagCompound)object).setTag("pages", this.bookPages);
            } else {
                this.bookObj.setTagInfo("pages", this.bookPages);
            }
            object = "MC|BEdit";
            if (bl) {
                object = "MC|BSign";
                this.bookObj.setTagInfo("author", new NBTTagString(this.editingPlayer.getName()));
                this.bookObj.setTagInfo("title", new NBTTagString(this.bookTitle.trim()));
                for (int i = 0; i < this.bookPages.tagCount(); ++i) {
                    String string = this.bookPages.getStringTagAt(i);
                    ChatComponentText chatComponentText = new ChatComponentText(string);
                    string = IChatComponent.Serializer.componentToJson(chatComponentText);
                    this.bookPages.set(i, new NBTTagString(string));
                }
                this.bookObj.setItem(Items.written_book);
            }
            PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
            packetBuffer.computePacketBuffer(this.bookObj);
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload((String)object, packetBuffer));
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ++this.updateCount;
    }

    @Override
    public void startClosing() {
        Keyboard.enableRepeatEvents(false);
    }

    public IChatComponent getClickedComponentAt(int n, int n2) {
        if (this.cachedPageComponents == null) {
            return null;
        }
        this.getClass();
        int n3 = n - (this.width - 192) / 2 - 36;
        int n4 = n2 - 2 - 16 - 16;
        if (n3 >= 0 && n4 >= 0) {
            int n5;
            int n6 = Math.min(128 / this.fontRendererObj.getHeight(), this.cachedPageComponents.size());
            if (n3 <= 116 && n4 < this.mc.fontRendererObj.getHeight() * n6 + n6 && (n5 = n4 / this.mc.fontRendererObj.getHeight()) >= 0 && n5 < this.cachedPageComponents.size()) {
                IChatComponent iChatComponent = this.cachedPageComponents.get(n5);
                int n7 = 0;
                for (IChatComponent iChatComponent2 : iChatComponent) {
                    if (!(iChatComponent2 instanceof ChatComponentText) || (n7 += this.mc.fontRendererObj.calculateNumber(((ChatComponentText)iChatComponent2).getText2())) <= n3) continue;
                    return iChatComponent2;
                }
            }
            return null;
        }
        return null;
    }

    private void keyTypedInBook(char c, int n) {
        if (GuiScreen.isKeyComboCtrlV(n)) {
            this.pageInsertIntoCurrent(GuiScreen.getClipboardString());
        } else {
            switch (n) {
                case 14: {
                    String string = this.pageGetCurrent();
                    if (!string.isEmpty()) {
                        this.pageSetCurrent(string.substring(0, string.length() - 1));
                    }
                    return;
                }
                case 28: 
                case 156: {
                    this.pageInsertIntoCurrent("\n");
                    return;
                }
            }
            if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                this.pageInsertIntoCurrent(Character.toString(c));
            }
        }
    }

    private void keyTypedInTitle(char c, int n) throws IOException {
        switch (n) {
            case 14: {
                if (!this.bookTitle.isEmpty()) {
                    this.bookTitle = this.bookTitle.substring(0, this.bookTitle.length() - 1);
                    this.updateButtons();
                }
                return;
            }
            case 28: 
            case 156: {
                if (!this.bookTitle.isEmpty()) {
                    this.sendBookToServer(true);
                    this.mc.displayGuiScreen(null);
                }
                return;
            }
        }
        if (this.bookTitle.length() < 16 && ChatAllowedCharacters.isAllowedCharacter(c)) {
            this.bookTitle = this.bookTitle + c;
            this.updateButtons();
            this.bookIsModified = true;
        }
    }

    @Override
    public boolean handleComponentClick(IChatComponent iChatComponent) {
        ClickEvent clickEvent;
        ClickEvent clickEvent2 = clickEvent = iChatComponent == null ? null : iChatComponent.getChatStyle().getChatClickEvent();
        if (clickEvent == null) {
            return false;
        }
        if (clickEvent.getAction() == ClickEvent.Action.CHANGE_PAGE) {
            String string = clickEvent.getValue();
            try {
                int n = Integer.parseInt(string) - 1;
                if (n >= 0 && n < this.bookTotalPages && n != this.currPage) {
                    this.currPage = n;
                    this.updateButtons();
                    return true;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return false;
        }
        boolean bl = super.handleComponentClick(iChatComponent);
        if (bl && clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
            this.mc.displayGuiScreen(null);
        }
        return bl;
    }

    private void pageInsertIntoCurrent(String string) {
        String string2 = this.pageGetCurrent();
        String string3 = string2 + string;
        int n = this.fontRendererObj.splitStringWidth(string3 + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_", 118);
        if (n <= 128 && string3.length() < 256) {
            this.pageSetCurrent(string3);
        }
    }

    private void addNewPage() {
        if (this.bookPages != null && this.bookPages.tagCount() < 50) {
            this.bookPages.appendTag(new NBTTagString(""));
            ++this.bookTotalPages;
            this.bookIsModified = true;
        }
    }

    public static ResourceLocation getBookGuiTextures() {
        return bookGuiTextures;
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(bookGuiTextures);
        this.getClass();
        int n3 = (this.width - 192) / 2;
        this.getClass();
        this.getClass();
        this.drawTexturedModalRect(n3, 2, 0, 0, 192, 192);
        if (this.bookGettingSigned) {
            String string = this.bookTitle;
            if (this.bookIsUnsigned) {
                string = this.updateCount / 6 % 2 == 0 ? string + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_" : string + "" + (Object)((Object)EnumChatFormatting.GRAY) + "_";
            }
            String string2 = I18n.format("book.editTitle", new Object[0]);
            int n4 = this.fontRendererObj.calculateNumber(string2);
            this.fontRendererObj.drawString(string2, n3 + 36 + (116 - n4) / 2, 34.0f, 0);
            int n5 = this.fontRendererObj.calculateNumber(string);
            this.fontRendererObj.drawString(string, n3 + 36 + (116 - n5) / 2, 50.0f, 0);
            String string3 = I18n.format("book.byAuthor", this.editingPlayer.getName());
            int n6 = this.fontRendererObj.calculateNumber(string3);
            this.fontRendererObj.drawString((Object)((Object)EnumChatFormatting.DARK_GRAY) + string3, n3 + 36 + (116 - n6) / 2, 60.0f, 0);
            String string4 = I18n.format("book.finalizeWarning", new Object[0]);
            this.fontRendererObj.drawSplitString(string4, n3 + 36, 82, 116, 0);
        } else {
            String string = I18n.format("book.pageIndicator", this.currPage + 1, this.bookTotalPages);
            String string5 = "";
            if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
                string5 = this.bookPages.getStringTagAt(this.currPage);
            }
            if (this.bookIsUnsigned) {
                string5 = this.fontRendererObj.getBidiFlag() ? string5 + "_" : (this.updateCount / 6 % 2 == 0 ? string5 + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_" : string5 + "" + (Object)((Object)EnumChatFormatting.GRAY) + "_");
            } else if (this.cachedPageIndex != this.currPage) {
                IChatComponent iChatComponent;
                if (ItemEditableBook.validBookTagContents(this.bookObj.getTagCompound())) {
                    try {
                        iChatComponent = IChatComponent.Serializer.jsonToComponent(string5);
                        this.cachedPageComponents = iChatComponent != null ? GuiUtilRenderComponents.splitText(iChatComponent, 116, this.fontRendererObj, true, true) : null;
                    }
                    catch (JsonParseException jsonParseException) {
                        this.cachedPageComponents = null;
                    }
                } else {
                    iChatComponent = new ChatComponentText(EnumChatFormatting.DARK_RED.toString() + "* Invalid book tag *");
                    this.cachedPageComponents = Lists.newArrayList(iChatComponent);
                }
                this.cachedPageIndex = this.currPage;
            }
            int n7 = this.fontRendererObj.calculateNumber(string);
            this.getClass();
            this.fontRendererObj.drawString(string, n3 - n7 + 192 - 44, 18.0f, 0);
            if (this.cachedPageComponents == null) {
                this.fontRendererObj.drawSplitString(string5, n3 + 36, 34, 116, 0);
            } else {
                int n8 = Math.min(128 / this.fontRendererObj.getHeight(), this.cachedPageComponents.size());
                for (int i = 0; i < n8; ++i) {
                    IChatComponent iChatComponent = this.cachedPageComponents.get(i);
                    this.fontRendererObj.drawString(iChatComponent.getUnformattedText(), n3 + 36, 34 + i * this.fontRendererObj.getHeight(), 0);
                }
                IChatComponent iChatComponent = this.getClickedComponentAt(n, n2);
                if (iChatComponent != null) {
                    this.handleComponentHover(iChatComponent, n, n2);
                }
            }
        }
        super.drawScreen(n, n2, f);
    }

    private String pageGetCurrent() {
        return this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount() ? this.bookPages.getStringTagAt(this.currPage) : "";
    }

    public GuiScreenBook(EntityPlayer editingPlayer, ItemStack itemStack, boolean bl) {
        this.editingPlayer = editingPlayer;
        this.bookObj = itemStack;
        this.bookIsUnsigned = bl;
        if (itemStack.hasTagCompound()) {
            NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
            this.bookPages = nBTTagCompound.getTagList("pages", 8);
            if (this.bookPages != null) {
                this.bookPages = (NBTTagList)this.bookPages.copy();
                this.bookTotalPages = this.bookPages.tagCount();
                if (this.bookTotalPages < 1) {
                    this.bookTotalPages = 1;
                }
            }
        }
        if (this.bookPages == null && bl) {
            this.bookPages = new NBTTagList();
            this.bookPages.appendTag(new NBTTagString(""));
            this.bookTotalPages = 1;
        }
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true);
        if (this.bookIsUnsigned) {
            int n = this.width / 2 - 100;
            this.getClass();
            this.buttonSign = new GuiButton(3, n, 4 + 192, 98, 20, I18n.format("book.signButton", new Object[0]));
            this.buttonList.add(this.buttonSign);
            int n2 = this.width / 2 + 2;
            this.getClass();
            this.buttonDone = new GuiButton(0, n2, 4 + 192, 98, 20, I18n.format("gui.done", new Object[0]));
            this.buttonList.add(this.buttonDone);
            int n3 = this.width / 2 - 100;
            this.getClass();
            this.buttonFinalize = new GuiButton(5, n3, 4 + 192, 98, 20, I18n.format("book.finalizeButton", new Object[0]));
            this.buttonList.add(this.buttonFinalize);
            int n4 = this.width / 2 + 2;
            this.getClass();
            this.buttonCancel = new GuiButton(4, n4, 4 + 192, 98, 20, I18n.format("gui.cancel", new Object[0]));
            this.buttonList.add(this.buttonCancel);
        } else {
            int n = this.width / 2 - 100;
            this.getClass();
            this.buttonDone = new GuiButton(0, n, 4 + 192, 200, 20, I18n.format("gui.done", new Object[0]));
            this.buttonList.add(this.buttonDone);
        }
        this.getClass();
        int n = (this.width - 192) / 2;
        this.buttonNextPage = new NextPageButton(1, n + 120, 156, true);
        this.buttonList.add(this.buttonNextPage);
        this.buttonPreviousPage = new NextPageButton(2, n + 38, 156, false);
        this.buttonList.add(this.buttonPreviousPage);
        this.updateButtons();
    }

    @Override
    public void actionPerformed(GuiButton guiButton) throws IOException {
        if (guiButton.enabled) {
            if (guiButton.id == 0) {
                this.mc.displayGuiScreen(null);
                this.sendBookToServer(false);
            } else if (guiButton.id == 3 && this.bookIsUnsigned) {
                this.bookGettingSigned = true;
            } else if (guiButton.id == 1) {
                if (this.currPage < this.bookTotalPages - 1) {
                    ++this.currPage;
                } else if (this.bookIsUnsigned) {
                    this.addNewPage();
                    if (this.currPage < this.bookTotalPages - 1) {
                        ++this.currPage;
                    }
                }
            } else if (guiButton.id == 2) {
                if (this.currPage > 0) {
                    --this.currPage;
                }
            } else if (guiButton.id == 5 && this.bookGettingSigned) {
                this.sendBookToServer(true);
                this.mc.displayGuiScreen(null);
            } else if (guiButton.id == 4 && this.bookGettingSigned) {
                this.bookGettingSigned = false;
            }
            this.updateButtons();
        }
    }

    @Override
    public void mouseClicked(int n, int n2, int n3) throws IOException {
        IChatComponent iChatComponent;
        if (n3 == 0 && this.handleComponentClick(iChatComponent = this.getClickedComponentAt(n, n2))) {
            return;
        }
        super.mouseClicked(n, n2, n3);
    }

    private void pageSetCurrent(String string) {
        if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
            this.bookPages.set(this.currPage, new NBTTagString(string));
            this.bookIsModified = true;
        }
    }

    @Override
    public void keyTyped(char c, int n) throws IOException {
        super.keyTyped(c, n);
        if (this.bookIsUnsigned) {
            if (this.bookGettingSigned) {
                this.keyTypedInTitle(c, n);
            } else {
                this.keyTypedInBook(c, n);
            }
        }
    }

    private void updateButtons() {
        this.buttonNextPage.visible = !this.bookGettingSigned && (this.currPage < this.bookTotalPages - 1 || this.bookIsUnsigned);
        this.buttonPreviousPage.visible = !this.bookGettingSigned && this.currPage > 0;
        boolean bl = this.buttonDone.visible = !this.bookIsUnsigned || !this.bookGettingSigned;
        if (this.bookIsUnsigned) {
            this.buttonSign.visible = !this.bookGettingSigned;
            this.buttonCancel.visible = this.bookGettingSigned;
            this.buttonFinalize.visible = this.bookGettingSigned;
            this.buttonFinalize.enabled = !this.bookTitle.trim().isEmpty();
        }
    }

    public static class NextPageButton
    extends GuiButton {
        private final boolean isNextButton;

        @Override
        public void drawButton(Minecraft minecraft, int n, int n2) {
            if (this.visible) {
                boolean bl = (double)n >= this.doubleValue2 && (double)n2 >= this.doubleValue && (double)n < this.doubleValue2 + (double)this.intValue && (double)n2 < this.doubleValue + (double)this.yPosition;
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                minecraft.getTextureManager().bindTexture(GuiScreenBook.getBookGuiTextures());
                int n3 = 0;
                int n4 = 192;
                if (bl) {
                    n3 += 23;
                }
                if (!this.isNextButton) {
                    n4 += 13;
                }
                this.drawTexturedModalRect((int)this.doubleValue2, (int)this.doubleValue, n3, n4, 23, 13);
            }
        }

        public NextPageButton(int id, int doubleValue2, int doubleValue, boolean bl) {
            super(id, doubleValue2, doubleValue, 23, 13, "");
            this.isNextButton = bl;
        }
    }
}

