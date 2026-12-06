/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import wtf.novoline.utils.render.KawaseBlur;
import wtf.novoline.Novoline;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.event.EventBus;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiOverlayDebug;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.GuiStreamIndicator;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.border.WorldBorder;
import net.optifine.CustomColors;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.platform.ViaMCP;

public class GuiIngame
extends Gui {
    private static final ResourceLocation vignetteTexPath = new ResourceLocation("textures/misc/vignette.png");
    private static final ResourceLocation widgetsTexPath = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation pumpkinBlurTexPath = new ResourceLocation("textures/misc/pumpkinblur.png");
    private final RenderItem itemRenderer;
    private int titleFadeOut;
    public float prevVignetteBrightness = 1.0f;
    private int titleFadeIn;
    private boolean recordIsPlaying;
    private KawaseBlur kawaseBlur;
    private final Minecraft mc;
    private final Random rand = new Random();
    private int intValue;
    private final GuiStreamIndicator guiStreamIndicator;
    private int remainingHighlightTicks;
    private int playerHealth = 0;
    private int titlesTimer;
    private final GuiOverlayDebug overlayDebug;
    private int lastPlayerHealth = 0;
    private final GuiPlayerTabOverlay overlayPlayerList;
    private final GuiSpectator spectatorGui;
    private double doubleValue;
    private String recordPlaying = "";
    private int recordPlayingUpFor;
    private int updateCounter;
    private double doubleValue2;
    private int titleDisplayTime;
    public final GuiNewChat persistantChatGUI;
    private ScoreObjective scoreObjective;
    private String displayedTitle = "";
    private String displayedSubTitle = "";
    private double doubleValue3;
    private long healthUpdateCounter = 0L;
    private ItemStack highlightingItemStack;
    private long lastSystemTime = 0L;

    public void setRecordPlaying(IChatComponent iChatComponent, boolean bl) {
        this.setRecordPlaying(iChatComponent.getUnformattedText(), bl);
    }

    private void renderPlayerStats(ScaledResolution scaledResolution) {
        if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
            int n;
            int n2;
            int n3;
            int n4;
            int n5;
            int n6;
            int n7;
            boolean bl;
            EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
            int n8 = MathHelper.ceiling_float_int(entityPlayer.getHealth());
            boolean bl2 = bl = this.healthUpdateCounter > (long)this.updateCounter && (this.healthUpdateCounter - (long)this.updateCounter) / 3L % 2L == 1L;
            if (n8 < this.playerHealth && entityPlayer.hurtResistantTime > 0) {
                this.lastSystemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
                this.healthUpdateCounter = this.updateCounter + 20;
            } else if (n8 > this.playerHealth && entityPlayer.hurtResistantTime > 0) {
                this.lastSystemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
                this.healthUpdateCounter = this.updateCounter + 10;
            }
            if (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.lastSystemTime > 1000L) {
                this.playerHealth = n8;
                this.lastPlayerHealth = n8;
                this.lastSystemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
            }
            HUD hUD = (HUD)Modules.HUD.getModule();
            this.playerHealth = n8;
            int n9 = this.lastPlayerHealth;
            this.rand.setSeed((long)this.updateCounter * 312871L);
            FoodStats foodStats = entityPlayer.getFoodStats();
            int foodLevel = foodStats.getFoodLevel();
            foodStats.getPrevFoodLevel();
            IAttributeInstance iAttributeInstance = entityPlayer.getEntityAttribute(SharedMonsterAttributes.maxHealth);
            int n11 = scaledResolution.getScaledWidth() / 2 - 91;
            int n12 = scaledResolution.getScaledWidth() / 2 + 91;
            int n13 = scaledResolution.getScaledHeight() - (hUD.isHotbarEnabled() && hUD.getHotbarStyleName().equals("New") ? 46 : 39);
            float f = (float)iAttributeInstance.getAttributeValue();
            float absorptionAmount = entityPlayer.getAbsorptionAmount();
            int n14 = MathHelper.ceiling_float_int((f + absorptionAmount) / 2.0f / 10.0f);
            int n15 = Math.max(10 - (n14 - 2), 3);
            int n16 = n13 - (n14 - 1) * n15 - 10;
            float f3 = absorptionAmount;
            int totalArmorValue = entityPlayer.getTotalArmorValue();
            int n18 = -1;
            if (entityPlayer.isPotionActive(Potion.regeneration)) {
                n18 = this.updateCounter % MathHelper.ceiling_float_int(f + 5.0f);
            }
            this.mc.mcProfiler.startSection("armor");
            for (n7 = 0; n7 < 10; ++n7) {
                if (totalArmorValue <= 0) continue;
                n6 = n11 + n7 * 8;
                if (n7 * 2 + 1 < totalArmorValue) {
                    this.handleNumber(n6, n16, 34, 9, 9, 9);
                }
                if (n7 * 2 + 1 == totalArmorValue) {
                    this.handleNumber(n6, n16, 25, 9, 9, 9);
                }
                if (n7 * 2 + 1 <= totalArmorValue) continue;
                this.handleNumber(n6, n16, 16, 9, 9, 9);
            }
            this.mc.mcProfiler.endStartSection("health");
            for (n7 = MathHelper.ceiling_float_int((f + absorptionAmount) / 2.0f) - 1; n7 >= 0; --n7) {
                n6 = 16;
                if (entityPlayer.isPotionActive(Potion.poison)) {
                    n6 += 36;
                } else if (entityPlayer.isPotionActive(Potion.wither)) {
                    n6 += 72;
                }
                n5 = 0;
                if (bl) {
                    n5 = 1;
                }
                n4 = MathHelper.ceiling_float_int((float)(n7 + 1) / 10.0f) - 1;
                n3 = n11 + n7 % 10 * 8;
                n2 = n13 - n4 * n15;
                if (n8 <= 4) {
                    n2 += this.rand.nextInt(2);
                }
                if (n7 == n18) {
                    n2 -= 2;
                }
                n = 0;
                if (entityPlayer.worldObj.getWorldInfo().isHardcoreModeEnabled()) {
                    n = 5;
                }
                this.handleNumber(n3, n2, 16 + n5 * 9, 9 * n, 9, 9);
                if (bl) {
                    if (n7 * 2 + 1 < n9) {
                        this.handleNumber(n3, n2, n6 + 54, 9 * n, 9, 9);
                    }
                    if (n7 * 2 + 1 == n9) {
                        this.handleNumber(n3, n2, n6 + 63, 9 * n, 9, 9);
                    }
                }
                if (f3 <= 0.0f) {
                    if (n7 * 2 + 1 < n8) {
                        this.handleNumber(n3, n2, n6 + 36, 9 * n, 9, 9);
                    }
                    if (n7 * 2 + 1 != n8) continue;
                    this.handleNumber(n3, n2, n6 + 45, 9 * n, 9, 9);
                    continue;
                }
                if (f3 == absorptionAmount && absorptionAmount % 2.0f == 1.0f) {
                    this.handleNumber(n3, n2, n6 + 153, 9 * n, 9, 9);
                } else {
                    this.handleNumber(n3, n2, n6 + 144, 9 * n, 9, 9);
                }
                f3 -= 2.0f;
            }
            Entity entity = entityPlayer.ridingEntity;
            if (entity == null) {
                this.mc.mcProfiler.endStartSection("food");
                for (n6 = 0; n6 < 10; ++n6) {
                    n5 = n13;
                    n4 = 16;
                    n3 = 0;
                    if (entityPlayer.isPotionActive(Potion.hunger)) {
                        n4 += 36;
                        n3 = 13;
                    }
                    if (entityPlayer.getFoodStats().getSaturationLevel() <= 0.0f && this.updateCounter % (foodLevel * 3 + 1) == 0) {
                        n5 = n13 + this.rand.nextInt(3) - 1;
                    }
                    n2 = n12 - n6 * 8 - 9;
                    this.handleNumber(n2, n5, 16 + n3 * 9, 27, 9, 9);
                    if (n6 * 2 + 1 < foodLevel) {
                        this.handleNumber(n2, n5, n4 + 36, 27, 9, 9);
                    }
                    if (n6 * 2 + 1 != foodLevel) continue;
                    this.handleNumber(n2, n5, n4 + 45, 27, 9, 9);
                }
            } else if (entity instanceof EntityLivingBase) {
                this.mc.mcProfiler.endStartSection("mountHealth");
                EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
                n5 = (int)Math.ceil(entityLivingBase.getHealth());
                float maxHealth = entityLivingBase.getMaxHealth();
                n3 = (int)(maxHealth + 0.5f) / 2;
                if (n3 > 30) {
                    n3 = 30;
                }
                n2 = n13;
                n = 0;
                while (n3 > 0) {
                    int n19 = Math.min(n3, 10);
                    n3 -= n19;
                    for (int i = 0; i < n19; ++i) {
                        int n20 = 52;
                        int n21 = 0;
                        int n22 = n12 - i * 8 - 9;
                        this.handleNumber(n22, n2, n20 + n21 * 9, 9, 9, 9);
                        if (i * 2 + 1 + n < n5) {
                            this.handleNumber(n22, n2, n20 + 36, 9, 9, 9);
                        }
                        if (i * 2 + 1 + n != n5) continue;
                        this.handleNumber(n22, n2, n20 + 45, 9, 9, 9);
                    }
                    n2 -= 10;
                    n += 20;
                }
            }
            this.mc.mcProfiler.endStartSection("air");
            if (entityPlayer.isInsideOfMaterial(Material.water)) {
                int air = this.mc.thePlayer.getAir();
                n5 = MathHelper.ceiling_double_int((double)(air - 2) * 10.0 / 300.0);
                int n24 = MathHelper.ceiling_double_int((double)air * 10.0 / 300.0) - n5;
                for (n3 = 0; n3 < n5 + n24; ++n3) {
                    if (n3 < n5) {
                        this.handleNumber(n12 - n3 * 8 - 9, n16, 16, 18, 9, 9);
                        continue;
                    }
                    this.handleNumber(n12 - n3 * 8 - 9, n16, 25, 18, 9, 9);
                }
            }
            this.mc.mcProfiler.endSection();
        }
    }

    public void setRecordPlayingMessage(String string) {
        this.setRecordPlaying(I18n.format("record.nowPlaying", string), true);
    }

    public GuiPlayerTabOverlay getTabList() {
        return this.overlayPlayerList;
    }

    public void setDefaultTitlesTimes() {
        this.titleFadeIn = 10;
        this.titleDisplayTime = 70;
        this.titleFadeOut = 20;
    }

    public void setRecordPlaying(String string, boolean bl) {
        this.recordPlaying = string;
        this.recordPlayingUpFor = 60;
        this.recordIsPlaying = bl;
    }

    private void renderPortal(float f, ScaledResolution scaledResolution) {
        if (f < 1.0f) {
            f *= f;
            f *= f;
            f = f * 0.8f + 0.2f;
        }
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0f, 1.0f, 1.0f, f);
        this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        TextureAtlasSprite textureAtlasSprite = this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(Blocks.portal.getDefaultState());
        float minU = textureAtlasSprite.getMinU();
        float minV = textureAtlasSprite.getMinV();
        float maxU = textureAtlasSprite.getMaxU();
        float maxV = textureAtlasSprite.getMaxV();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(minU, maxV).endVertex();
        worldRenderer.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(maxU, maxV).endVertex();
        worldRenderer.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(maxU, minV).endVertex();
        worldRenderer.pos(0.0, 0.0, -90.0).tex(minU, minV).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void renderHorseJumpBar(ScaledResolution scaledResolution, int n) {
        this.mc.mcProfiler.startSection("jumpBar");
        this.mc.getTextureManager().bindTexture(Gui.icons);
        float horseJumpPower = this.mc.thePlayer.getHorseJumpPower();
        int n2 = 182;
        int n3 = (int)(horseJumpPower * (float)(n2 + 1));
        int n4 = scaledResolution.getScaledHeight() - 32 + 3;
        this.drawTexturedModalRect(n, n4, 0, 84, n2, 5);
        if (n3 > 0) {
            this.drawTexturedModalRect(n, n4, 0, 89, n3, 5);
        }
        this.mc.mcProfiler.endSection();
    }

    public FontRenderer getFontRenderer() {
        return this.mc.fontRendererObj;
    }

    private void renderPumpkinOverlay(ScaledResolution scaledResolution) {
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableAlpha();
        this.mc.getTextureManager().bindTexture(pumpkinBlurTexPath);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(0.0, 1.0).endVertex();
        worldRenderer.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(1.0, 1.0).endVertex();
        worldRenderer.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(1.0, 0.0).endVertex();
        worldRenderer.pos(0.0, 0.0, -90.0).tex(0.0, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void setKawaseBlur(KawaseBlur framebufferHolder4) {
        this.kawaseBlur = framebufferHolder4;
    }

    public GuiSpectator getSpectatorGui() {
        return this.spectatorGui;
    }

    private void renderVignette(float f, ScaledResolution scaledResolution) {
        if (!Config.isVignetteEnabled()) {
            GlStateManager.enableDepth();
        } else {
            f = 1.0f - f;
            f = MathHelper.clamp_float(f, 0.0f, 1.0f);
            WorldBorder worldBorder = this.mc.theWorld.getWorldBorder();
            float f2 = (float)worldBorder.getClosestDistance(this.mc.thePlayer);
            double d = Math.min(worldBorder.getResizeSpeed() * (double)worldBorder.getWarningTime() * 1000.0, Math.abs(worldBorder.getTargetSize() - worldBorder.getDiameter()));
            double d2 = Math.max((double)worldBorder.getWarningDistance(), d);
            f2 = (double)f2 < d2 ? 1.0f - (float)((double)f2 / d2) : 0.0f;
            this.prevVignetteBrightness = (float)((double)this.prevVignetteBrightness + (double)(f - this.prevVignetteBrightness) * 0.01);
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0);
            if (f2 > 0.0f) {
                GlStateManager.color(0.0f, f2, f2, 1.0f);
            } else {
                GlStateManager.color(this.prevVignetteBrightness, this.prevVignetteBrightness, this.prevVignetteBrightness, 1.0f);
            }
            this.mc.getTextureManager().bindTexture(vignetteTexPath);
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
            worldRenderer.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(0.0, 1.0).endVertex();
            worldRenderer.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(1.0, 1.0).endVertex();
            worldRenderer.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(1.0, 0.0).endVertex();
            worldRenderer.pos(0.0, 0.0, -90.0).tex(0.0, 0.0).endVertex();
            tessellator.draw();
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        }
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    public void renderSelectedItem(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("selectedItemName");
        if (this.remainingHighlightTicks > 0 && this.highlightingItemStack != null) {
            int n;
            String displayName = this.highlightingItemStack.getDisplayName();
            if (this.highlightingItemStack.hasDisplayName()) {
                displayName = (Object)((Object)EnumChatFormatting.ITALIC) + displayName;
            }
            int n2 = (scaledResolution.getScaledWidth() - this.getFontRenderer().calculateNumber(displayName)) / 2;
            int n3 = scaledResolution.getScaledHeight() - 59;
            if (!this.mc.playerController.shouldDrawHUD()) {
                n3 += 14;
            }
            if ((n = (int)((float)this.remainingHighlightTicks * 256.0f / 10.0f)) > 255) {
                n = 255;
            }
            if (n > 0) {
                GL11.glPushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                this.getFontRenderer().drawStringWithShadow(displayName, n2, (float)n3 - 12.0f, 0xFFFFFF + (n << 24));
                GlStateManager.disableBlend();
                GL11.glPopMatrix();
            }
        }
        this.mc.mcProfiler.endSection();
    }

    public boolean showCrosshair() {
        if (this.mc.gameSettings.showDebugInfo && !this.mc.thePlayer.hasReducedDebug() && !this.mc.gameSettings.reducedDebugInfo) {
            return false;
        }
        if (this.mc.playerController.isSpectator()) {
            if (this.mc.pointedEntity != null) {
                return true;
            }
            if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                BlockPos blockPos = this.mc.objectMouseOver.getBlockPos();
                return this.mc.theWorld.getTileEntity(blockPos) instanceof IInventory;
            }
            return false;
        }
        return true;
    }

    public void handleNumber(int n, int n2, int n3, int n4, int n5, int n6) {
        this.drawTexturedModalRect(n, n2, n3, n4, n5, n6);
    }

    public void setScaledResolution2(ScaledResolution scaledResolution) {
        this.guiStreamIndicator.handleNumber(scaledResolution.getScaledWidth() - 10, 10);
    }

    public GuiIngame(Minecraft minecraft) {
        this.mc = minecraft;
        this.itemRenderer = minecraft.getRenderItem();
        this.overlayDebug = new GuiOverlayDebug(minecraft);
        this.spectatorGui = new GuiSpectator(minecraft);
        this.persistantChatGUI = new GuiNewChat(minecraft);
        this.guiStreamIndicator = new GuiStreamIndicator(minecraft);
        this.overlayPlayerList = new GuiPlayerTabOverlay(minecraft, this);
        this.setDefaultTitlesTimes();
    }

    private void renderTooltip(ScaledResolution scaledResolution, float f) {
        if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            this.mc.getTextureManager().bindTexture(widgetsTexPath);
            EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
            int n = scaledResolution.getScaledWidth() / 2;
            float f2 = Gui.zLevel;
            Gui.zLevel = -90.0f;
            this.drawTexturedModalRect(n - 91, scaledResolution.getScaledHeight() - 22, 0, 0, 182, 22);
            this.drawTexturedModalRect(n - 91 - 1 + entityPlayer.inventory.currentItem * 20, scaledResolution.getScaledHeight() - 22 - 1, 0, 22, 24, 22);
            Gui.zLevel = f2;
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GL11.glPushMatrix();
            GL11.glRotatef(-30.0f, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(165.0f, 1.0f, 0.0f, 0.0f);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
            for (int i = 0; i < 9; ++i) {
                int n2 = scaledResolution.getScaledWidth() / 2 - 90 + i * 20 + 2;
                int n3 = scaledResolution.getScaledHeight() - 16 - 3;
                this.renderHotbarItem(i, n2, n3, f, entityPlayer);
            }
            GlStateManager.disableLighting();
            GlStateManager.matrixMode(0);
            GlStateManager.matrixMode(1);
            GlStateManager.disableColorMaterial();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
        }
    }

    public void setScaledResolution(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("demo");
        String string = this.mc.theWorld.getTotalWorldTime() >= 120500L ? I18n.format("demo.demoExpired", new Object[0]) : I18n.format("demo.remainingTime", ColorCodes.createText2((int)(120500L - this.mc.theWorld.getTotalWorldTime())));
        int n = this.getFontRenderer().calculateNumber(string);
        this.getFontRenderer().drawStringWithShadow(string, scaledResolution.getScaledWidth() - n - 10, 5.0f, 0xFFFFFF);
        this.mc.mcProfiler.endSection();
    }

    public void renderGameOverlay(float f) {
        ScoreObjective scoreObjective;
        int n;
        int n2;
        float f2;
        float f3;
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        int scaledWidth = scaledResolution.getScaledWidth();
        int scaledHeight = scaledResolution.getScaledHeight();
        this.mc.entityRenderer.setupOverlayRendering();
        GlStateManager.enableBlend();
        if (Config.isVignetteEnabled()) {
            this.renderVignette(this.mc.thePlayer.getBrightness(f), scaledResolution);
        } else {
            GlStateManager.enableDepth();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }
        ItemStack itemStack = this.mc.thePlayer.inventory.armorItemInSlot(3);
        if (this.mc.gameSettings.getNumber() == 0 && itemStack != null && itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
            this.renderPumpkinOverlay(scaledResolution);
        }
        if (!this.mc.thePlayer.isPotionActive(Potion.confusion) && (f3 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * f) > 0.0f) {
            this.renderPortal(f3, scaledResolution);
        }
        if (this.mc.playerController.isSpectator()) {
            this.spectatorGui.renderTooltip(scaledResolution, f);
        } else {
            HUD hUD = (HUD)Modules.HUD.getModule();
            if (!hUD.isEnabled() || !hUD.isHotbarEnabled()) {
                this.renderTooltip(scaledResolution, f);
            }
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(Gui.icons);
        GlStateManager.enableBlend();
        if (this.showCrosshair() && this.mc.gameSettings.getNumber() < 1 && !((Module)Modules.CROSSHAIR.getModule()).isEnabled()) {
            GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
            GlStateManager.enableAlpha();
            this.drawTexturedModalRect(scaledWidth / 2 - 7, scaledHeight / 2 - 7, 0, 0, 16, 16);
        }
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        this.mc.mcProfiler.startSection("bossHealth");
        this.renderBossHealth();
        this.mc.mcProfiler.endSection();
        if (this.mc.playerController.shouldDrawHUD()) {
            this.renderPlayerStats(scaledResolution);
        }
        GlStateManager.disableBlend();
        if (this.mc.thePlayer.getSleepTimer() > 0) {
            this.mc.mcProfiler.startSection("sleep");
            GlStateManager.disableDepth();
            GlStateManager.disableAlpha();
            int sleepTimer = this.mc.thePlayer.getSleepTimer();
            f2 = (float)sleepTimer / 100.0f;
            if (f2 > 1.0f) {
                f2 = 1.0f - (float)(sleepTimer - 100) / 10.0f;
            }
            n2 = (int)(220.0f * f2) << 24 | 0x101020;
            this.handleNumber(0, 0, scaledWidth, scaledHeight, n2);
            GlStateManager.enableAlpha();
            GlStateManager.enableDepth();
            this.mc.mcProfiler.endSection();
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        int n6 = scaledWidth / 2 - 91;
        if (this.mc.thePlayer.isRidingHorse()) {
            this.renderHorseJumpBar(scaledResolution, n6);
        } else if (this.mc.playerController.gameIsSurvivalOrAdventure()) {
            this.renderExpBar(scaledResolution, n6);
        }
        if (this.mc.gameSettings.heldItemTooltips && !this.mc.playerController.isSpectator()) {
            this.renderSelectedItem(scaledResolution);
        } else if (this.mc.thePlayer.isSpectator()) {
            this.spectatorGui.renderSelectedItem(scaledResolution);
        }
        if (this.mc.isDemo()) {
            this.setScaledResolution(scaledResolution);
        }
        if (this.mc.gameSettings.showDebugInfo) {
            this.overlayDebug.renderDebugInfo(scaledResolution);
        }
        if (this.recordPlayingUpFor > 0) {
            this.mc.mcProfiler.startSection("overlayMessage");
            f2 = (float)this.recordPlayingUpFor - f;
            n2 = (int)(f2 * 255.0f / 20.0f);
            if (n2 > 255) {
                n2 = 255;
            }
            if (n2 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(scaledWidth / 2, scaledHeight - 68, 0.0f);
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                int n7 = 0xFFFFFF;
                if (this.recordIsPlaying) {
                    n7 = MathHelper.hsvToRGB(f2 / 50.0f, 0.7f, 0.6f) & 0xFFFFFF;
                }
                this.getFontRenderer().drawString(this.recordPlaying, -this.getFontRenderer().calculateNumber(this.recordPlaying) / 2, -4.0f, n7 + (n2 << 24 & 0xFF000000));
                GlStateManager.disableBlend();
                GL11.glPopMatrix();
            }
            this.mc.mcProfiler.endSection();
        }
        if (this.titlesTimer > 0) {
            this.mc.mcProfiler.startSection("titleAndSubtitle");
            f2 = (float)this.titlesTimer - f;
            n2 = 255;
            if (this.titlesTimer > this.titleFadeOut + this.titleDisplayTime) {
                float f4 = (float)(this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut) - f2;
                n2 = (int)(f4 * 255.0f / (float)this.titleFadeIn);
            }
            if (this.titlesTimer <= this.titleFadeOut) {
                n2 = (int)(f2 * 255.0f / (float)this.titleFadeOut);
            }
            this.intValue = n2 = MathHelper.clamp_int(n2, 0, 255);
            if (n2 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(scaledWidth / 2, scaledHeight / 2, 0.0f);
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GL11.glPushMatrix();
                GL11.glScalef(4.0f, 4.0f, 4.0f);
                int n8 = n2 << 24 & 0xFF000000;
                this.getFontRenderer().drawString(this.displayedTitle, -this.getFontRenderer().calculateNumber(this.displayedTitle) / 2, -10.0f, 0xFFFFFF | n8, true);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(2.0f, 2.0f, 2.0f);
                this.getFontRenderer().drawString(this.displayedSubTitle, -this.getFontRenderer().calculateNumber(this.displayedSubTitle) / 2, 5.0f, 0xFFFFFF | n8, true);
                GL11.glPopMatrix();
                GlStateManager.disableBlend();
                GL11.glPopMatrix();
            }
            this.mc.mcProfiler.endSection();
        }
        Scoreboard scoreboard = this.mc.theWorld.getScoreboard();
        ScoreObjective scoreObjective2 = null;
        ScorePlayerTeam scorePlayerTeam = scoreboard.getPlayersTeam(this.mc.thePlayer.getName());
        if (scorePlayerTeam != null && ViaMCP.getViaMCP().getVersion() == 47 && (n = scorePlayerTeam.getChatFormat().getColorIndex()) >= 0) {
            scoreObjective2 = scoreboard.getObjectiveInDisplaySlot(3 + n);
        }
        this.scoreObjective = scoreObjective = scoreObjective2 != null ? scoreObjective2 : scoreboard.getObjectiveInDisplaySlot(1);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        GL11.glPushMatrix();
        this.mc.mcProfiler.startSection("chat");
        this.persistantChatGUI.drawChat(this.updateCounter);
        this.mc.mcProfiler.endSection();
        GL11.glPopMatrix();
        scoreObjective = scoreboard.getObjectiveInDisplaySlot(0);
        if (!this.mc.gameSettings.keyBindChat.isKeyDown() || this.mc.isIntegratedServerRunning() && this.mc.thePlayer.sendQueue.getPlayerInfoMap().size() <= 1 && scoreObjective == null) {
            this.overlayPlayerList.updatePlayerList(true);
        } else {
            this.overlayPlayerList.updatePlayerList(true);
            this.overlayPlayerList.renderPlayerlist(scaledWidth, scoreboard, scoreObjective);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableLighting();
        GlStateManager.enableAlpha();
        if (Novoline.getInstance().isNotInitialized()) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        if (this.doubleValue3 != (double)this.mc.displayWidth || this.doubleValue != (double)this.mc.displayHeight || this.doubleValue2 != (double)this.mc.gameSettings.guiScale) {
            this.kawaseBlur.run();
        }
        GL11.glPushMatrix();
        GL11.glPushAttrib(8256);
        this.kawaseBlur.render();
        GL11.glPopAttrib();
        GL11.glPopMatrix();
        if (this.mc.theWorld != null) {
            EventBus.post(new Render2DEvent(scaledResolution, f));
        }
        this.mc.getNovoline().getTaskScheduler().getTasks().stream().filter(uPDATEKindHolder -> uPDATEKindHolder.getTiming() == TaskTiming.RENDER).forEach(uPDATEKindHolder -> {
            if (uPDATEKindHolder.isDue()) {
                uPDATEKindHolder.execute();
                this.mc.getNovoline().getTaskScheduler().getTasks().remove(uPDATEKindHolder);
                EventBus.unregister(uPDATEKindHolder);
            } else {
                uPDATEKindHolder.tick();
            }
        });
        this.doubleValue3 = this.mc.displayWidth;
        this.doubleValue = this.mc.displayHeight;
        this.doubleValue2 = this.mc.gameSettings.guiScale;
        GlStateManager.enableBlend();
        GL11.glPopMatrix();
    }

    public int getNumber() {
        return this.intValue;
    }

    public void updateTick() {
        if (this.recordPlayingUpFor > 0) {
            --this.recordPlayingUpFor;
        }
        if (this.titlesTimer > 0) {
            --this.titlesTimer;
            if (this.titlesTimer <= 0) {
                this.displayedTitle = "";
                this.displayedSubTitle = "";
            }
        }
        ++this.updateCounter;
        this.guiStreamIndicator.update();
        if (this.mc.thePlayer != null) {
            ItemStack currentItem = this.mc.thePlayer.inventory.getCurrentItem();
            if (currentItem == null) {
                this.remainingHighlightTicks = 0;
            } else if (this.highlightingItemStack != null && currentItem.getItem() == this.highlightingItemStack.getItem() && ItemStack.areItemStackTagsEqual(currentItem, this.highlightingItemStack) && (currentItem.isItemStackDamageable() || currentItem.getMetadata() == this.highlightingItemStack.getMetadata())) {
                if (this.remainingHighlightTicks > 0) {
                    --this.remainingHighlightTicks;
                }
            } else {
                this.remainingHighlightTicks = 40;
            }
            this.highlightingItemStack = currentItem;
        }
    }

    private void renderBossHealth() {
        if (BossStatus.bossName != null && BossStatus.statusBarTime > 0) {
            --BossStatus.statusBarTime;
            FontRenderer cfr_ignored_0 = this.mc.fontRendererObj;
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            int scaledWidth = scaledResolution.getScaledWidth();
            int n2 = 182;
            int n = scaledWidth / 2 - n2 / 2;
            int n4 = (int)(BossStatus.healthScale * (float)(n2 + 1));
            int n5 = 12;
            this.drawTexturedModalRect(n, n5, 0, 74, n2, 5);
            this.drawTexturedModalRect(n, n5, 0, 74, n2, 5);
            if (n4 > 0) {
                this.drawTexturedModalRect(n, n5, 0, 79, n4, 5);
            }
            String string = BossStatus.bossName;
            int n6 = 0xFFFFFF;
            if (Config.isCustomColors()) {
                n6 = CustomColors.getBossTextColor(n6);
            }
            this.getFontRenderer().drawStringWithShadow(string, scaledWidth / 2 - this.getFontRenderer().calculateNumber(string) / 2, n5 - 10, n6);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            this.mc.getTextureManager().bindTexture(Gui.icons);
        }
    }

    public ScoreObjective getScoreObjective() {
        return this.scoreObjective;
    }

    public void renderExpBar(ScaledResolution scaledResolution, int n) {
        int n2;
        this.mc.mcProfiler.startSection("expBar");
        this.mc.getTextureManager().bindTexture(Gui.icons);
        int n3 = this.mc.thePlayer.xpBarCap();
        if (n3 > 0) {
            n2 = 182;
            int n4 = (int)(this.mc.thePlayer.experience * (float)(n2 + 1));
            HUD hUD = (HUD)Modules.HUD.getModule();
            int n5 = scaledResolution.getScaledHeight() - (hUD.isHotbarEnabled() && hUD.getHotbarStyleName().equals("New") ? 36 : 29);
            this.handleNumber(n, n5, 0, 64, n2, 5);
            if (n4 > 0) {
                this.handleNumber(n, n5, 0, 69, n4, 5);
            }
        }
        this.mc.mcProfiler.endSection();
        if (this.mc.thePlayer.experienceLevel > 0) {
            this.mc.mcProfiler.startSection("expLevel");
            n2 = 8453920;
            if (Config.isCustomColors()) {
                n2 = CustomColors.getExpBarTextColor(n2);
            }
            String string = "" + this.mc.thePlayer.experienceLevel;
            int n6 = (scaledResolution.getScaledWidth() - this.getFontRenderer().calculateNumber(string)) / 2;
            HUD hUD = (HUD)Modules.HUD.getModule();
            int n7 = scaledResolution.getScaledHeight() - (hUD.isHotbarEnabled() && hUD.getHotbarStyleName().equals("New") ? 46 : 38);
            this.getFontRenderer().drawString(string, n6 + 1, n7, 0);
            this.getFontRenderer().drawString(string, n6 - 1, n7, 0);
            this.getFontRenderer().drawString(string, n6, n7 + 1, 0);
            this.getFontRenderer().drawString(string, n6, n7 - 1, 0);
            this.getFontRenderer().drawString(string, n6, n7, n2);
            this.mc.mcProfiler.endSection();
        }
    }

    public GuiNewChat getChatGUI() {
        return this.persistantChatGUI;
    }

    public int getUpdateCounter() {
        return this.updateCounter;
    }

    public void displayTitle(String string, String string2, int n, int n2, int n3) {
        if (string == null && string2 == null && n < 0 && n2 < 0 && n3 < 0) {
            this.displayedTitle = "";
            this.displayedSubTitle = "";
            this.titlesTimer = 0;
        } else if (string != null) {
            this.displayedTitle = string;
            this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
        } else if (string2 != null) {
            this.displayedSubTitle = string2;
        } else {
            if (n >= 0) {
                this.titleFadeIn = n;
            }
            if (n2 >= 0) {
                this.titleDisplayTime = n2;
            }
            if (n3 >= 0) {
                this.titleFadeOut = n3;
            }
            if (this.titlesTimer > 0) {
                this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
            }
        }
    }

    public void resetPlayersOverlayFooterHeader() {
        this.overlayPlayerList.resetFooterHeader();
    }

    private void renderHotbarItem(int n, int n2, int n3, float f, EntityPlayer entityPlayer) {
        ItemStack itemStack = entityPlayer.inventory.mainInventory[n];
        if (itemStack != null) {
            float f2 = (float)itemStack.animationsToGo - f;
            if (f2 > 0.0f) {
                GL11.glPushMatrix();
                float f3 = 1.0f + f2 / 5.0f;
                GL11.glTranslatef(n2 + 8, n3 + 12, 0.0f);
                GL11.glScalef(1.0f / f3, (f3 + 1.0f) / 2.0f, 1.0f);
                GL11.glTranslatef(-(n2 + 8), -(n3 + 12), 0.0f);
            }
            this.itemRenderer.handleItemStack(itemStack, n2, (float)n3);
            if (f2 > 0.0f) {
                GL11.glPopMatrix();
            }
            GlStateManager.disableColorMaterial();
            this.itemRenderer.handleFontRenderer(this.mc.fontRendererObj, itemStack, n2, n3);
        }
    }
}

