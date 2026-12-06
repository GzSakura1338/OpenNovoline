/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.AutoArmor;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public final class ItemESP
extends Module {
    private static final Map MAP = new HashMap(13);
    private final FloatBuffer floatBuffer;
    private final FloatBuffer floatBuffer2;
    @ConfigKey(value="needed-only")
    private final BooleanValue neededOnly;
    private final FloatBuffer floatBuffer3;
    private final IntBuffer intBuffer;
    @ConfigKey(value="names")
    private final BooleanValue names = BooleanValue.createBooleanValue(false);

    private boolean isUseful(EntityItem entityItem) {
        boolean bl;
        boolean bl2 = bl = entityItem.getEntityItem().getItem() instanceof ItemArmor || entityItem.getEntityItem().getItem() == Items.skull && !entityItem.getEntityItem().getDisplayName().equalsIgnoreCase("Zombie Head") && !entityItem.getEntityItem().getDisplayName().equalsIgnoreCase("Creeper Head") && !entityItem.getEntityItem().getDisplayName().equalsIgnoreCase("Skeleton Skull") && !entityItem.getEntityItem().getDisplayName().equalsIgnoreCase("Wither Skeleton Skull") && !entityItem.getEntityItem().getDisplayName().equalsIgnoreCase((Object)((Object)EnumChatFormatting.GREEN) + "Frog's Hat") || entityItem.getEntityItem().getItem() instanceof ItemAppleGold;
        if (entityItem.getEntityItem().getItem() instanceof ItemArmor) {
            AutoArmor cfr_ignored_0 = (AutoArmor)Modules.AUTOARMOR.getModule();
            for (int i = 1; i < 5; ++i) {
                ItemStack itemStack;
                String string = "";
                switch (i) {
                    case 1: {
                        string = "helmet";
                        break;
                    }
                    case 2: {
                        string = "chestplate";
                        break;
                    }
                    case 3: {
                        string = "leggings";
                        break;
                    }
                    case 4: {
                        string = "boots";
                    }
                }
                if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(4 + i).getHasStack() || !(itemStack = this.minecraft.thePlayer.getSlotFromPlayerContainer(4 + i).getStack()).getItem().getUnlocalizedName().contains(string) || !entityItem.getEntityItem().getItem().getUnlocalizedName().contains(string)) continue;
                return this.getArmorScore(entityItem.getEntityItem()) > this.getArmorScore(this.minecraft.thePlayer.getSlotFromPlayerContainer(4 + i).getStack());
            }
            return !this.isBetterThanWornArmor(entityItem.getEntityItem());
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemSword) {
            for (int i = 9; i < 45; ++i) {
                if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack() || !(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack().getItem() instanceof ItemSword)) continue;
                return this.getDamageScore(entityItem.getEntityItem()) > this.getDamageScore(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack());
            }
            return !this.isBetterThanWornArmor(entityItem.getEntityItem());
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemPickaxe) {
            for (int i = 9; i < 45; ++i) {
                if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack() || !(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack().getItem() instanceof ItemPickaxe)) continue;
                return this.getToolScore(entityItem.getEntityItem()) > this.getToolScore(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack());
            }
            return !this.isBetterThanWornArmor(entityItem.getEntityItem());
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemSpade) {
            for (int i = 9; i < 45; ++i) {
                if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack() || !(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack().getItem() instanceof ItemSpade)) continue;
                return this.getToolScore(entityItem.getEntityItem()) > this.getToolScore(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack());
            }
            return !this.isBetterThanWornArmor(entityItem.getEntityItem());
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemAxe) {
            for (int i = 9; i < 45; ++i) {
                if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack() || !(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack().getItem() instanceof ItemAxe)) continue;
                return this.getToolScore(entityItem.getEntityItem()) > this.getToolScore(this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack());
            }
            return !this.isBetterThanWornArmor(entityItem.getEntityItem());
        }
        return bl;
    }

    private float getToolScore(@NonNull ItemStack itemStack) {
        float f;
        Item item = itemStack.getItem();
        if (!(item instanceof ItemTool)) {
            return 0.0f;
        }
        String unlocalizedName = item.getUnlocalizedName();
        ItemTool itemTool = (ItemTool)item;
        if (item instanceof ItemPickaxe) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.stone);
            if (unlocalizedName.toLowerCase().contains("gold")) {
                f -= 5.0f;
            }
        } else if (item instanceof ItemSpade) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.dirt);
            if (unlocalizedName.toLowerCase().contains("gold")) {
                f -= 5.0f;
            }
        } else if (item instanceof ItemAxe) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.log);
            if (unlocalizedName.toLowerCase().contains("gold")) {
                f -= 5.0f;
            }
        } else {
            return 1.0f;
        }
        f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack) * 0.0075);
        f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 100.0);
        return f;
    }

    private Color getItemColor(EntityItem entityItem) {
        String displayName = entityItem.getEntityItem().getDisplayName();
        boolean bl = false;
        if (displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.GOLD) + "Excalibur") || displayName.equalsIgnoreCase("aDragon Sword") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.GREEN) + "Cornucopia") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.RED) + "Bloodlust") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.RED) + "Artemis' Bow") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.GREEN) + "Miner's Blessing") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.GOLD) + "Axe of Perun") || displayName.equalsIgnoreCase((Object)((Object)EnumChatFormatting.GOLD) + "Cornucopia")) {
            return new Color(255, 255, 255);
        }
        if (!this.isUseful(entityItem)) {
            return new Color(255, 255, 255);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemArmor) {
            return new Color(75, 189, 193);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemAppleGold) {
            return new Color(255, 199, 71);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemSkull && this.isUseful(entityItem)) {
            return new Color(255, 199, 71);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemSword) {
            return new Color(255, 117, 117);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemPickaxe) {
            return new Color(130, 219, 82);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemSpade) {
            return new Color(130, 219, 82);
        }
        if (entityItem.getEntityItem().getItem() instanceof ItemAxe) {
            return new Color(130, 219, 82);
        }
        return new Color(255, 255, 255);
    }

    @EventTarget
    public void onRender2D(Render2DEvent marker19Impl22) {
        for (Entity entity : this.minecraft.theWorld.getLoadedEntityList()) {
            if (!(entity instanceof EntityItem)) continue;
            IBakedModel iBakedModel = this.minecraft.getRenderItem().getItemModelMesher().getItemModel(((EntityItem)entity).getEntityItem());
            float f = MathHelper.sin(((float)((EntityItem)entity).getAge() + marker19Impl22.getPartialTicks()) / 10.0f + ((EntityItem)entity).hoverStart) * 0.1f + 0.1f;
            float cfr_ignored_0 = iBakedModel.getItemCameraTransforms().getTransform((ItemCameraTransforms.TransformType)ItemCameraTransforms.TransformType.GROUND).scale.y;
            double d = RenderUtils.interpolate(entity.posX, entity.lastTickPosX, marker19Impl22.getPartialTicks());
            double d2 = RenderUtils.interpolate(entity.posY + (double)f, entity.lastTickPosY + (double)f, marker19Impl22.getPartialTicks());
            double d3 = RenderUtils.interpolate(entity.posZ, entity.lastTickPosZ, marker19Impl22.getPartialTicks());
            double d4 = (double)entity.width / 1.4;
            double d5 = (double)entity.height + 0.2;
            AxisAlignedBB axisAlignedBB = new AxisAlignedBB(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4);
            List<Vector3d> list = Arrays.asList(new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ), new Vector3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ));
            this.minecraft.entityRenderer.setupCameraTransform(marker19Impl22.getPartialTicks(), 0);
            Vector4d vector4d = null;
            for (Vector3d vector3d : list) {
                vector3d = this.projectToScreen(marker19Impl22.getScaledResolution(), vector3d.x - this.minecraft.getRenderManager().viewerPosX, vector3d.y - this.minecraft.getRenderManager().viewerPosY, vector3d.z - this.minecraft.getRenderManager().viewerPosZ);
                if (vector3d == null || !(vector3d.z >= 0.0) || !(vector3d.z < 1.0)) continue;
                if (vector4d == null) {
                    vector4d = new Vector4d(vector3d.x, vector3d.y, vector3d.z, 0.0);
                }
                vector4d.x = Math.min(vector3d.x, vector4d.x);
                vector4d.y = Math.min(vector3d.y, vector4d.y);
                vector4d.z = Math.max(vector3d.x, vector4d.z);
                vector4d.w = Math.max(vector3d.y, vector4d.w);
            }
            this.minecraft.entityRenderer.setupOverlayRendering();
            if (vector4d == null || ((Boolean)this.neededOnly.getValue()).booleanValue() && !this.isUseful((EntityItem)entity)) continue;
            double d6 = vector4d.x;
            double d7 = vector4d.y;
            double d8 = vector4d.z;
            double d9 = vector4d.w;
            RenderUtils.drawCornerBrackets(d6, d7, d8, d9, this.isUseful((EntityItem)entity) ? 4.0 : 3.0, Color.BLACK);
            RenderUtils.drawCornerBrackets(d6, d7, d8, d9, this.isUseful((EntityItem)entity) ? 2.0 : 1.0, this.getItemColor((EntityItem)entity));
            if (!((Boolean)this.names.getValue()).booleanValue()) continue;
            float f2 = 1.0f;
            switch (this.minecraft.gameSettings.guiScale) {
                case 0: {
                    f2 = 0.5f;
                    break;
                }
                case 1: {
                    f2 = 2.0f;
                    break;
                }
                case 3: {
                    f2 = 0.6666667f;
                }
            }
            double[] dArray = GuiScaleUtil.scaleMouse(d6, d7);
            double[] dArray2 = GuiScaleUtil.scaleMouse(d8, d9);
            double[] dArray3 = new double[]{dArray[0] * 2.0, dArray[1] * 2.0, dArray2[0] * 2.0, dArray2[1] * 2.0};
            GL11.glPushMatrix();
            GL11.glScalef(0.5f * f2, 0.5f * f2, 0.5f * f2);
            double d10 = Math.abs(dArray3[2] - dArray3[0]);
            float f3 = (float)(this.minecraft.standardGalacticFontRenderer.getHeight() * 2) - (float)(this.minecraft.standardGalacticFontRenderer.getHeight() / 2);
            this.minecraft.standardGalacticFontRenderer.drawStringWithShadow(((EntityItem)entity).getEntityItem().getDisplayName(), (float)(dArray3[0] + d10 / 2.0 - (double)(this.minecraft.standardGalacticFontRenderer.calculateNumber(((EntityItem)entity).getEntityItem().getDisplayName()) / 2)), (float)dArray2[1] * 2.0f + f3, this.getItemColor((EntityItem)entity).brighter().getRGB());
            GL11.glPopMatrix();
        }
    }

    private float getArmorScore(@NonNull ItemStack itemStack) {
        float f = 0.0f;
        if (itemStack.getItem() instanceof ItemArmor) {
            ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
            f = (float)((double)f + ((double)itemArmor.damageReduceAmount + (double)((100 - itemArmor.damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack)) * 0.0075));
            f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 100.0);
            f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 100.0);
            f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 100.0);
            f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 50.0);
            f = (float)((double)f + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 100.0);
        }
        return f;
    }

    private boolean isBetterThanWornArmor(ItemStack itemStack) {
        int n;
        for (n = 0; n < 3; ++n) {
            if (this.minecraft.thePlayer.inventory.armorInventory[n] == null || this.minecraft.thePlayer.inventory.armorInventory[n].getItem() != itemStack.getItem()) continue;
            return true;
        }
        for (n = 9; n < 45; ++n) {
            if (!this.minecraft.thePlayer.getSlotFromPlayerContainer(n).getHasStack()) continue;
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(n).getStack();
            if (itemStack.getItem() != stack.getItem()) continue;
            return true;
        }
        return false;
    }

    private float getDamageScore(@NonNull ItemStack itemStack) {
        float f = 0.0f;
        Item item = itemStack.getItem();
        if (item instanceof ItemTool) {
            f += ((ItemTool)item).getDamageVsEntity2();
        } else if (item instanceof ItemSword) {
            f += ((ItemSword)item).getAttackDamage();
        }
        return f += (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, itemStack) * 1.25f + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, itemStack) * 0.01f;
    }

    private Vector3d projectToScreen(ScaledResolution scaledResolution, double d, double d2, double d3) {
        GL11.glGetFloat(2982, this.floatBuffer);
        GL11.glGetFloat(2983, this.floatBuffer3);
        GL11.glGetInteger(2978, this.intBuffer);
        if (GLU.gluProject((float)d, (float)d2, (float)d3, this.floatBuffer, this.floatBuffer3, this.intBuffer, this.floatBuffer2)) {
            return new Vector3d(this.floatBuffer2.get(0) / (float)scaledResolution.getScaleFactor(), ((float)Display.getHeight() - this.floatBuffer2.get(1)) / (float)scaledResolution.getScaleFactor(), this.floatBuffer2.get(2));
        }
        return null;
    }

    public ItemESP(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
        super(moduleManager, moduleCategory, name, displayName);
        this.neededOnly = BooleanValue.createBooleanValue(false);
        this.intBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
        this.floatBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer3 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.floatBuffer2 = ByteBuffer.allocateDirect(4 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
        ModuleSettings.register(new ModuleSetting("NAMES", "Names", SettingType.CHECKBOX, (Module)this, this.names));
        ModuleSettings.register(new ModuleSetting("NEEDED_ONLY", "Needed Only", SettingType.CHECKBOX, (Module)this, this.neededOnly));
    }
}

