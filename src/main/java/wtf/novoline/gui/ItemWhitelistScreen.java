/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.gui;

import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import java.awt.Color;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.optifine.ConnectedTexturesCompact$Dir;

public class ItemWhitelistScreen
extends GuiScreen {
    private List<ItemWhitelistEntry> list;
    private int intValue = 1;
    private Minecraft minecraft = Minecraft.getMinecraft();
    private ItemSearchField itemSearchField;

    public static FontRenderer fontRendererObjOf(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static Minecraft createMinecraft(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.minecraft;
    }

    public ItemWhitelistScreen() {
        this.list = new CopyOnWriteArrayList<ItemWhitelistEntry>();
    }

    @Override
    public void initGui() {
        Minecraft minecraft = this.minecraft;
        ScaledResolution scaledResolution = new ScaledResolution(minecraft);
        float f = scaledResolution.getNumber() / 2;
        float f2 = scaledResolution.getNumber2() / 2;
        this.list.clear();
        this.intValue = 1;
        for (Item item : Item.itemRegistry) {
            this.list.add(new ItemWhitelistEntry(this, item));
        }
        this.itemSearchField = new ItemSearchField(this, 0, this.minecraft.standardGalacticFontRenderer, (int)(f + 20.0f), (int)(f2 - 109.0f + 2.0f), 78, 20);
        super.initGui();
    }

    @Override
    public void keyTyped(char c, int n) throws IOException {
        this.itemSearchField.textboxKeyTyped(c, n);
        if (!this.itemSearchField.getText().isEmpty()) {
            this.list.clear();
            this.intValue = 1;
            for (Item item : Item.itemRegistry) {
                ItemStack itemStack = new ItemStack(item);
                List<String> list = itemStack.getTooltip(this.minecraft.thePlayer, this.minecraft.gameSettings.advancedItemTooltips);
                String string = this.itemSearchField.getText().toLowerCase();
                boolean bl = false;
                for (String string2 : list) {
                    String string3 = EnumChatFormatting.getTextWithoutFormattingCodes(string2).toLowerCase();
                    if (!string3.contains(string)) continue;
                    bl = true;
                }
                if (!bl) continue;
                this.list.add(new ItemWhitelistEntry(this, item));
            }
        } else {
            this.list.clear();
            this.intValue = 1;
            for (Item item : Item.itemRegistry) {
                this.list.add(new ItemWhitelistEntry(this, item));
            }
        }
        super.keyTyped(c, n);
    }

    public static FontRenderer fontRendererObjOf2(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static FontRenderer fontRendererObjOf3(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static FontRenderer fontRendererObjOf4(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static FontRenderer fontRendererObjOf5(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static FontRenderer fontRendererObjOf6(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    @Override
    public void mouseClicked(int n, int n2, int n3) throws IOException {
        int n4 = GuiScaleUtil.scaleXInt(n);
        int n5 = GuiScaleUtil.scaleYInt(n2);
        this.itemSearchField.mouseClicked(n4, n5, n3);
        for (ItemWhitelistEntry guiScreenSub5Holder : this.list) {
            guiScreenSub5Holder.handleAmount(n4, n5, n3);
        }
        super.mouseClicked(n4, n5, n3);
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        Minecraft minecraft = this.minecraft;
        double d = GuiScaleUtil.getInverseScale(true);
        ScaledResolution scaledResolution = new ScaledResolution(minecraft);
        float f2 = scaledResolution.getNumber() / 2;
        float f3 = scaledResolution.getNumber2() / 2;
        float f4 = f2 - 100.0f;
        float f5 = f3 - 90.0f;
        ConnectedTexturesCompact$Dir connectedTexturesCompact$Dir = WelcomeScreen.createDir();
        if (connectedTexturesCompact$Dir != null) {
            switch (SwitchMap1.$SwitchMap$net$optifine$ConnectedTexturesCompact$Dir[connectedTexturesCompact$Dir.ordinal()]) {
                case 1: {
                    if (this.intValue - 10 <= 0) break;
                    this.intValue -= 10;
                    break;
                }
                case 2: {
                    if (this.intValue + 90 > this.list.size()) break;
                    this.intValue += 10;
                }
            }
        }
        RenderUtils.drawRect((double)(f2 - 100.0f) - 0.5, (double)f3 - 104.0, (double)(f2 + 100.0f) + 0.5, (double)(f3 - 90.0f), new Color(29, 29, 29, 255).getRGB());
        this.minecraft.standardGalacticFontRenderer.drawString("Item Whitelist", f2 - 100.0f + 2.0f, f3 - 104.0f + 3.0f, -1, true);
        for (int i = this.intValue; i < MathHelper.clamp_int(this.intValue + 90, this.intValue, this.list.size() + 1); ++i) {
            ItemWhitelistEntry guiScreenSub5Holder = this.list.get(i - 1);
            int n3 = GuiScaleUtil.scaleXInt(n);
            int n4 = GuiScaleUtil.scaleYInt(n2);
            guiScreenSub5Holder.handleAmount(n3, n4, f4, f5);
            f4 += 20.0f;
            if (i % 10 != 0 || i == 0) continue;
            f4 = f2 - 100.0f;
            f5 += 20.0f;
        }
        this.itemSearchField.drawTextBox();
        GuiScaleUtil.undoScale(d);
        super.drawScreen(n, n2, f);
    }

    public static FontRenderer fontRendererObjOf7(ItemWhitelistScreen guiScreenSub5) {
        return guiScreenSub5.fontRendererObj;
    }

    public static class SwitchMap1 {
        public static final int[] $SwitchMap$net$optifine$ConnectedTexturesCompact$Dir = new int[ConnectedTexturesCompact$Dir.values().length];

        static {
            try {
                SwitchMap1.$SwitchMap$net$optifine$ConnectedTexturesCompact$Dir[ConnectedTexturesCompact$Dir.UP.ordinal()] = 1;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
            try {
                SwitchMap1.$SwitchMap$net$optifine$ConnectedTexturesCompact$Dir[ConnectedTexturesCompact$Dir.DOWN.ordinal()] = 2;
            }
            catch (NoSuchFieldError noSuchFieldError) {
                // empty catch block
            }
        }
    }
}

