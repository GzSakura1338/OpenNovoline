/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.misc;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.gui.UhcRecipe;
import wtf.novoline.Novoline;
import wtf.novoline.gui.UhcRecipeBook;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.render.StencilUtil;
import wtf.novoline.utils.TeamUtils;
import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.lwjgl.opengl.GL11;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.utils.notification.NotificationType;

public class UHCCrafts
extends Module {
    private static final Map MAP = new HashMap(13);
    private String statsKey = "stats";
    private String playerKey = "player";
    private Timer requestTimer;
    private UhcRecipeBook uhcRecipeBook;
    private boolean pendingUnlockNotice;
    private final UhcRecipeOverlay uhcRecipeOverlay;
    private String successKey = "success";
    private Timer noticeTimer;
    private String uhcKey = "UHC";
    private final List<UhcRecipes> list = new ArrayList<UhcRecipes>();
    private String packagesKey = "packages";
    @ConfigKey(value="stop-moving")
    private BooleanValue stopMoving;
    private boolean pendingRequest;

    public static void handleUHCCrafts4(UHCCrafts uHCCrafts, String string, String string2, int n, NotificationType notificationType) {
        uHCCrafts.notify(string, string2, n, notificationType);
    }

    public static Minecraft minecraftOf(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf2(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public List<UhcRecipes> getList() {
        return this.list;
    }

    public static Minecraft minecraftOf3(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf4(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf5(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf6(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    @EventTarget
    public void onUpdate(UpdateEvent updateEvent) {
        if (this.pendingRequest && this.requestTimer.hasElapsed(1200L)) {
            ClickGUI clickGUI = (ClickGUI)Modules.CLICKGUI.getModule();
            String clickGuiText = clickGUI.getHypixelApiKey();
            CompletableFuture<JSONObject> completableFuture = this.requestPlayerData(clickGuiText);
            completableFuture.whenCompleteAsync((jSONObject, throwable) -> {
                JSONObject jSONObject2;
                JSONObject jSONObject3;
                JSONObject jSONObject4;
                if (!(!jSONObject.getBoolean(this.successKey) || jSONObject.isNull(this.playerKey) || (jSONObject4 = jSONObject.getJSONObject(this.playerKey)).isNull(this.statsKey) || (jSONObject3 = jSONObject4.getJSONObject(this.statsKey)).isNull(this.uhcKey) || (jSONObject2 = jSONObject3.getJSONObject(this.uhcKey)).isNull(this.packagesKey))) {
                    JSONArray jSONArray = jSONObject2.getJSONArray(this.packagesKey);
                    for (Object object : jSONArray) {
                        String string = (String)object;
                        if ((string = string.replace("_", " ")).equals("iron ingots")) {
                            string = "iron pack";
                        } else if (string.equals("arrows economy")) {
                            string = "arrow economy";
                        } else if (string.equals("enchant bottles")) {
                            string = "enlightening pack";
                        } else if (string.equals("eight leather")) {
                            string = "leather economy";
                        } else if (string.equals("eight steaks")) {
                            string = "delicious meal";
                        } else if (string.equals("resist pot")) {
                            string = "potion of toughness";
                        } else if (string.equals("pandoras box")) {
                            string = "pandora's box";
                        } else if (string.equals("power one book")) {
                            string = "book of power";
                        } else if (string.equals("apples")) {
                            string = "eve's temptation";
                        } else if (string.equals("eight glowstone")) {
                            string = "dust of light";
                        } else if (string.equals("egen potion")) {
                            string = "nectar";
                        } else if (string.equals("philosopher pick")) {
                            string = "philosopher's pickaxe";
                        } else if (string.equals("prot book")) {
                            string = "book of protection";
                        } else if (string.equals("sharp one book")) {
                            string = "book of sharpening";
                        } else if (string.equals("light enchanting")) {
                            string = "light Enchantment table";
                        } else if (string.equals("melon")) {
                            string = "healing fruit";
                        } else if (string.equals("proj prot book")) {
                            string = "artemis' book";
                        } else if (string.equals("absorption pot")) {
                            string = "holy water";
                        } else if (string.equals("cupids bow")) {
                            string = "cupid's bow";
                        } else if (string.equals("green armor")) {
                            string = "spiked armor";
                        } else if (string.equals("seven league boots")) {
                            string = "seven-league boots";
                        } else if (string.equals("kings rod")) {
                            string = "king's rod";
                        } else if (string.equals("nether wart")) {
                            string = "brewing artifact";
                        } else if (string.equals("blaze rod")) {
                            string = "flaming artifact";
                        } else if (string.equals("anduril")) {
                            string = "and\u016bril";
                        } else if (string.equals("artemis bow")) {
                            string = "artemis' bow";
                        } else if (string.equals("efficiency pickaxe")) {
                            string = "quick pick";
                        } else if (string.equals("lumberjack axe")) {
                            string = "lumberjack's axe";
                        } else if (string.equals("masters compass")) {
                            string = "master's compass";
                        } else if (string.equals("miners blessing")) {
                            string = "miner's blessing";
                        } else if (string.equals("deaths scythe")) {
                            string = "death's scythe";
                        } else if (string.equals("sugar cane")) {
                            string = "sugar rush";
                        } else if (string.equals("el dorado")) {
                            string = "treasure of el dorado";
                        }
                        if (string.contains("prestige")) {
                            if (string.contains("working tools")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Toolsmithing").setState(true);
                            } else if (string.contains("looter")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Invention").setState(true);
                            } else if (string.contains("archery tools")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Hunter").setState(true);
                            } else if (string.contains("lunch box")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Survivalism").setState(true);
                            } else if (string.contains("leather armor")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Armorsmithing").setState(true);
                            } else if (string.contains("magic tools")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Enchanting").setState(true);
                            } else if (string.contains("horseman")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Bloodcraft").setState(true);
                            } else if (string.contains("ecologist")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Strategist").setState(true);
                            } else if (string.contains("trapper")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Engineering").setState(true);
                            } else if (string.contains("farmer")) {
                                this.uhcRecipeBook.computeUhcRecipeCategory("Cooking").setState(true);
                            }
                        }
                        for (UhcRecipe itemHolder : this.uhcRecipeBook.getList2()) {
                            if (!itemHolder.getName().toLowerCase().equals(string) || itemHolder.isEnabled2()) continue;
                            itemHolder.setState(true);
                        }
                        this.pendingRequest = false;
                        this.noticeTimer.reset();
                        this.pendingUnlockNotice = true;
                    }
                }
            });
            this.requestTimer.reset();
        }
    }

    @EventTarget
    public void onRunTick(RunTickEvent runTickEvent) {
        if (this.pendingUnlockNotice && this.noticeTimer.hasElapsed(50L)) {
            long l = this.uhcRecipeBook.getList2().stream().filter(UhcRecipe::isEnabled2).count();
            this.notify(this.getDisplayName(), l + " recipes unlocked", 3000, NotificationType.INFO);
            this.pendingUnlockNotice = false;
        }
        if (this.minecraft.currentScreen == null && !this.list.isEmpty()) {
            this.list.clear();
        }
    }

    public boolean isEnabled3() {
        return this.isEnabled() && (Boolean)this.stopMoving.getValue() != false && this.minecraft.currentScreen instanceof GuiCrafting;
    }

    public static Minecraft minecraftOf7(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf8(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public UHCCrafts(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.uhcRecipeOverlay = new UhcRecipeOverlay(this, this);
        this.requestTimer = new Timer();
        this.noticeTimer = new Timer();
        this.uhcRecipeBook = new UhcRecipeBook(this.minecraft);
        this.stopMoving = BooleanValue.createBooleanValue(true);
        ModuleSettings.register(new ModuleSetting("UHC_CRAFTS_STOP_MOVING", "Stop Moving", SettingType.CHECKBOX, (Module)this, this.stopMoving));
        ModuleSettings.register(new ModuleSetting("UHC_CRAFTS_REINITIALIZE", "Reinitialize", SettingType.BUTTON, (Module)this, string -> {
            Novoline.getInstance().getNotificationManager().show(this.getDisplayName(), "Requesting Info", 2000, NotificationType.WARNING);
            this.uhcRecipeBook = new UhcRecipeBook(this.minecraft);
            this.requestTimer.reset();
            this.pendingRequest = true;
        }));
    }

    public static Minecraft minecraftOf9(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static void handleUHCCrafts2(UHCCrafts uHCCrafts, String string, String string2, int n, NotificationType notificationType) {
        uHCCrafts.notify(string, string2, n, notificationType);
    }

    public boolean isEnabled2() {
        Iterator<NetworkPlayerInfo> iterator = this.minecraft.ingameGUI.getTabList().getList().iterator();
        int n = 9;
        while (iterator.hasNext()) {
            NetworkPlayerInfo networkPlayerInfo = iterator.next();
            if (ServerUtils.isPlaying(HypixelGame.PRE) || ServerUtils.isPlaying(HypixelGame.LOBBY) || this.minecraft.thePlayer.getGameProfile().getName().equals(networkPlayerInfo.getGameProfile().getName()) || !TeamUtils.hasMyTeamColor(this.minecraft.ingameGUI.getTabList().getPlayerName(networkPlayerInfo))) continue;
            return true;
        }
        return false;
    }

    public static Minecraft minecraftOf10(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf11(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf12(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf13(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf14(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf15(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public void run() {
        this.list.addAll(this.uhcRecipeBook.getList3().stream().map(itemHolder -> new UhcRecipes(this, this, (UhcRecipe)itemHolder)).collect(Collectors.toList()));
    }

    @EventTarget
    public void onGuiScreen(GuiScreenEvent guiScreenHolder) {
        if (guiScreenHolder.getGuiScreen() instanceof GuiCrafting) {
            GuiCrafting guiCrafting = (GuiCrafting)guiScreenHolder.getGuiScreen();
            int n = (guiCrafting.width - guiCrafting.xSize) / 2;
            int n2 = (guiCrafting.height - guiCrafting.ySize) / 2;
            float f = 145.0f;
            float f2 = guiCrafting.ySize - 3;
            float f3 = 7.0f;
            float f4 = (float)n - f3 - f;
            float f5 = n2 + 1;
            if (guiScreenHolder.getAction() == GuiScreenAction.RENDER) {
                if (this.list.isEmpty()) {
                    this.run();
                    return;
                }
                RenderUtils.drawRectSized(f4, f5, f4 + f, f5 + f2, new Color(23, 23, 23).getRGB());
                double[] dArray = new double[]{f4, f5, f4 + f, f5 + f2 - 1.0f};
                this.uhcRecipeOverlay.setPosition(f4 + f - 7.5f, f5 + 5.0f);
                this.uhcRecipeOverlay.draw(guiScreenHolder.getNumber2(), guiScreenHolder.getNumber3(), f2 - 10.0f, dArray);
                this.uhcRecipeOverlay.handleMouseWheel(true);
                float f6 = f5 + 3.5f;
                for (UhcRecipes uHCCraftsHolder : this.list) {
                    if (uHCCraftsHolder.checkNumber(guiScreenHolder.getNumber2(), guiScreenHolder.getNumber3()) && (float)guiScreenHolder.getNumber3() > f5 && (float)guiScreenHolder.getNumber3() < f5 + f2) {
                        double d = n;
                        for (int i = 0; i < 9; ++i) {
                            ItemStack itemStack;
                            Item item = UhcRecipes.uhcRecipeOf(uHCCraftsHolder).getIngredients()[i];
                            ItemStack itemStack2 = itemStack = item == null ? null : uHCCraftsHolder.computeItemStack(item);
                            if (itemStack != null) {
                                String name = UhcRecipes.uhcRecipeOf(uHCCraftsHolder).getName();
                                if (name.equals("Flaming Artifact")) {
                                    if (item == Item.getItemFromBlock(Blocks.stained_glass)) {
                                        itemStack.setItemDamage(1);
                                    }
                                } else if (name.equals("Eve's Temptation") || name.equals("Healing Fruit")) {
                                    if (item == Items.dye) {
                                        itemStack.setItemDamage(15);
                                    }
                                } else if (name.equals("Potion of Velocity")) {
                                    if (item == Items.dye) {
                                        itemStack.setItemDamage(3);
                                    }
                                } else if (name.equals("Sugar Rush")) {
                                    if (item == Item.getItemFromBlock(Blocks.sapling)) {
                                        itemStack.setItemDamage(0);
                                    }
                                } else if (name.equals("Treasure of El Dorado")) {
                                    if (item == Item.getItemFromBlock(Blocks.wool)) {
                                        if (i == 1) {
                                            itemStack.setItemDamage(14);
                                        } else if (i == 3 || i == 5) {
                                            itemStack.setItemDamage(0);
                                        }
                                    }
                                } else if (name.equals("Flask of Ichor")) {
                                    if (item == Items.skull) {
                                        itemStack.setItemDamage(3);
                                    } else if (item == Items.dye) {
                                        itemStack.setItemDamage(0);
                                    }
                                }
                            }
                            int n3 = 255;
                            int n4 = 0;
                            List<Item> list = Arrays.asList(UhcRecipes.uhcRecipeOf(uHCCraftsHolder).getIngredients());
                            for (int j = 0; j < list.size(); ++j) {
                                int n5;
                                Item item2 = list.get(j);
                                if (item2 != item) continue;
                                int n6 = n5 = itemStack == null ? this.minecraft.thePlayer.countItem(item2) : this.minecraft.thePlayer.countItem(item2, itemStack.getItemDamage());
                                if (j == i && n4 > n5 - 1) {
                                    n3 = 50;
                                }
                                ++n4;
                            }
                            RenderUtils.renderItem(itemStack, d + 30.0 - (double)(i > 5 ? 108 : (i > 2 ? 54 : 0)), (double)n2 + 17.5 * (double)(i > 5 ? 3 : (i > 2 ? 2 : 1)), n3);
                            d += 18.0;
                        }
                    }
                    uHCCraftsHolder.handleAmount(f4 + 3.0f, f6 - this.uhcRecipeOverlay.getSmoothScroll());
                    if ((uHCCraftsHolder.getAmount() > f5 || uHCCraftsHolder.getAmount() + 22.0f > f5) && uHCCraftsHolder.getAmount() < f5 + f2) {
                        uHCCraftsHolder.setAmountArray(dArray);
                    }
                    f6 += 22.0f + 4.0f;
                }
                StencilUtil.beginWrite(false);
                RenderUtils.drawRectSized(dArray[0], dArray[1], dArray[2], dArray[3], new Color(255, 255, 255).getRGB());
                StencilUtil.beginRead(true);
                for (UhcRecipes uHCCraftsHolder : this.list) {
                    uHCCraftsHolder.handleNumber(guiScreenHolder.getNumber2(), guiScreenHolder.getNumber3());
                }
                GL11.glDisable(2960);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            } else if (guiScreenHolder.getAction() == GuiScreenAction.CLICK) {
                this.uhcRecipeOverlay.mouseClicked(guiScreenHolder.getNumber2(), guiScreenHolder.getNumber3(), guiScreenHolder.getNumber(), guiCrafting.ySize - 3);
                if ((float)guiScreenHolder.getNumber3() > f5 && (float)guiScreenHolder.getNumber3() < f5 + f2) {
                    for (UhcRecipes uHCCraftsHolder : this.list) {
                        uHCCraftsHolder.handleNumber(guiScreenHolder.getNumber2(), guiScreenHolder.getNumber3(), guiScreenHolder.getNumber());
                    }
                }
            } else if (guiScreenHolder.getAction() == GuiScreenAction.RELEASE) {
                this.uhcRecipeOverlay.run();
            }
        }
    }

    public static Minecraft minecraftOf16(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent marker19Impl15) {
        this.notify(this.getDisplayName(), "Requesting Info", 2000, NotificationType.WARNING);
        this.requestTimer.reset();
        this.pendingRequest = true;
    }

    private CompletableFuture<JSONObject> requestPlayerData(String string) {
        return CompletableFuture.supplyAsync(() -> {
            CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
            HttpGet httpGet = new HttpGet("https://api.hypixel.net/player?key=" + string + "&uuid=" + this.minecraft.thePlayer.getGameProfile().getId().toString());
            httpGet.setHeader("xf-api-key", string);
            httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:47.0) Gecko/20100101 Firefox/47.0");
            CloseableHttpResponse closeableHttpResponse = null;
            try {
                closeableHttpResponse = closeableHttpClient.execute(httpGet);
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
            String string2 = null;
            try {
                string2 = IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
            return new JSONObject(string2);
        }, ForkJoinPool.commonPool());
    }

    public static void handleUHCCrafts3(UHCCrafts uHCCrafts, String string, String string2, int n, NotificationType notificationType) {
        uHCCrafts.notify(string, string2, n, notificationType);
    }

    public static Minecraft minecraftOf17(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static Minecraft minecraftOf18(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }

    public static void handleUHCCrafts(UHCCrafts uHCCrafts, String string, String string2, int n, NotificationType notificationType) {
        uHCCrafts.notify(string, string2, n, notificationType);
    }

    public static Minecraft minecraftOf19(UHCCrafts uHCCrafts) {
        return uHCCrafts.minecraft;
    }
}

