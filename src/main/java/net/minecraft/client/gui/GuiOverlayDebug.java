/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3i;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.optifine.reflect.Reflector;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class GuiOverlayDebug
extends Gui {
    private final Minecraft mc;
    private final FontRenderer fontRenderer;

    public List getDebugInfoRight() {
        Object object;
        long l = Runtime.getRuntime().maxMemory();
        long l2 = Runtime.getRuntime().totalMemory();
        long l3 = Runtime.getRuntime().freeMemory();
        long l4 = l2 - l3;
        ArrayList<String> arrayList = Lists.newArrayList(String.format("Java: %s %dbit", System.getProperty("java.version"), this.mc.isJava64bit() ? 64 : 32), String.format("Mem: % 2d%% %03d/%03dMB", l4 * 100L / l, l4 / 1024L / 1024L, l / 1024L / 1024L), String.format("Allocated: % 2d%% %03dMB", l2 * 100L / l, l2 / 1024L / 1024L), "", String.format("CPU: %s", OpenGlHelper.getCpu()), "", String.format("Display: %dx%d (%s)", Display.getWidth(), Display.getHeight(), GL11.glGetString(7936)), GL11.glGetString(7937), GL11.glGetString(7938));
        if (Reflector.reflectorMethod14.isActive()) {
            object = Reflector.createObject2(Reflector.reflectorMethod17, new Object[0]);
            arrayList.add("");
            arrayList.addAll((Collection)Reflector.createObject4(object, Reflector.reflectorMethod14, Boolean.FALSE));
        }
        if (!this.isReducedDebug() && this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.mc.objectMouseOver.getBlockPos() != null) {
            object = this.mc.objectMouseOver.getBlockPos();
            IBlockState iBlockState = this.mc.theWorld.getBlockState((BlockPos)object);
            if (this.mc.theWorld.getWorldType() != WorldType.DEBUG_WORLD) {
                iBlockState = iBlockState.getBlock().getActualState(iBlockState, this.mc.theWorld, (BlockPos)object);
            }
            arrayList.add("");
            arrayList.add(String.valueOf(Block.blockRegistry.getNameForObject(iBlockState.getBlock())));
            for (Map.Entry entry : iBlockState.getProperties().entrySet()) {
                String string = entry.getValue().toString();
                if (entry.getValue() == Boolean.TRUE) {
                    string = (Object)((Object)EnumChatFormatting.GREEN) + string;
                } else if (entry.getValue() == Boolean.FALSE) {
                    string = (Object)((Object)EnumChatFormatting.RED) + string;
                }
                arrayList.add(((IProperty)entry.getKey()).getName() + ": " + string);
            }
        }
        return arrayList;
    }

    public void renderDebugInfoRight(ScaledResolution scaledResolution) {
        List debugInfoRight = this.getDebugInfoRight();
        for (int i = 0; i < debugInfoRight.size(); ++i) {
            String string = (String)debugInfoRight.get(i);
            if (Strings.isNullOrEmpty(string)) continue;
            int height = this.fontRenderer.getHeight();
            int n = this.fontRenderer.calculateNumber(string);
            int n3 = scaledResolution.getScaledWidth() - 2 - n;
            int n4 = 2 + height * i;
            this.handleNumber(n3 - 1, n4 - 1, n3 + n + 1, n4 + height - 1, -1873784752);
            this.fontRenderer.drawString(string, n3, n4, 0xE0E0E0);
        }
    }

    public void renderDebugInfo(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("debug");
        GL11.glPushMatrix();
        this.renderDebugInfoLeft();
        this.renderDebugInfoRight(scaledResolution);
        GL11.glPopMatrix();
        this.mc.mcProfiler.endSection();
    }

    public void renderDebugInfoLeft() {
        List list = this.call();
        for (int i = 0; i < list.size(); ++i) {
            String string = (String)list.get(i);
            if (Strings.isNullOrEmpty(string)) continue;
            int height = this.fontRenderer.getHeight();
            int n2 = this.fontRenderer.calculateNumber(string);
            int n = 2 + height * i;
            this.handleNumber(1, n - 1, 2 + n2 + 1, n + height - 1, -1873784752);
            this.fontRenderer.drawString(string, 2.0f, n, 0xE0E0E0);
        }
    }

    public List call() {
        Object object;
        BlockPos blockPos = new BlockPos(this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().getEntityBoundingBox().minY, this.mc.getRenderViewEntity().posZ);
        if (this.isReducedDebug()) {
            return Lists.newArrayList("Minecraft 1.8.8 (" + this.mc.getVersion() + "/" + "vanilla" + ")", this.mc.debug, this.mc.renderGlobal.getDebugInfoRenders(), this.mc.renderGlobal.getDebugInfoEntities(), "P: " + this.mc.effectRenderer.getStatistics() + ". T: " + this.mc.theWorld.getDebugLoadedEntities(), this.mc.theWorld.getProviderName(), "", String.format("Chunk-relative: %d %d %d", blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF));
        }
        Entity renderViewEntity = this.mc.getRenderViewEntity();
        EnumFacing horizontalFacing = renderViewEntity.getHorizontalFacing();
        String string = "Invalid";
        switch (horizontalFacing) {
            case NORTH: {
                string = "Towards negative Z";
                break;
            }
            case SOUTH: {
                string = "Towards positive Z";
                break;
            }
            case WEST: {
                string = "Towards negative X";
                break;
            }
            case EAST: {
                string = "Towards positive X";
            }
        }
        ArrayList<String> arrayList = Lists.newArrayList("Minecraft 1.8.8 (" + this.mc.getVersion() + "/" + "vanilla" + ")", this.mc.debug, this.mc.renderGlobal.getDebugInfoRenders(), this.mc.renderGlobal.getDebugInfoEntities(), "P: " + this.mc.effectRenderer.getStatistics() + ". T: " + this.mc.theWorld.getDebugLoadedEntities(), this.mc.theWorld.getProviderName(), "", String.format("XYZ: %.3f / %.2f / %.3f", this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY, this.mc.getRenderViewEntity().posZ), String.format("Block: %d %d %d", blockPos.getX(), blockPos.getY(), blockPos.getZ()), String.format("Chunk: %d %d %d in %d %d %d", blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF, blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4), String.format("Facing: %s (%s) (%.1f / %.1f)", horizontalFacing, string, Float.valueOf(MathHelper.wrapAngleTo180_float(renderViewEntity.rotationYaw)), Float.valueOf(MathHelper.wrapAngleTo180_float(renderViewEntity.rotationPitch))));
        if (this.mc.theWorld != null && this.mc.theWorld.isBlockLoaded(blockPos)) {
            EntityPlayerMP entityPlayerMP;
            object = this.mc.theWorld.getChunkFromBlockCoords(blockPos);
            arrayList.add("Biome: " + ((Chunk)object).getBiome((BlockPos)blockPos, (WorldChunkManager)this.mc.theWorld.getWorldChunkManager()).biomeName);
            arrayList.add("Light: " + ((Chunk)object).getLightSubtracted(blockPos, 0) + " (" + ((Chunk)object).getLightFor(EnumSkyBlock.SKY, blockPos) + " sky, " + ((Chunk)object).getLightFor(EnumSkyBlock.BLOCK, blockPos) + " block)");
            DifficultyInstance difficultyInstance = this.mc.theWorld.getDifficultyForLocation(blockPos);
            if (this.mc.isIntegratedServerRunning() && this.mc.getIntegratedServer() != null && (entityPlayerMP = this.mc.getIntegratedServer().getConfigurationManager().getPlayerByUUID(this.mc.thePlayer.getUUID())) != null) {
                difficultyInstance = entityPlayerMP.worldObj.getDifficultyForLocation(new BlockPos(entityPlayerMP));
            }
            arrayList.add(String.format("Local Difficulty: %.2f (Day %d)", Float.valueOf(difficultyInstance.getAdditionalDifficulty()), this.mc.theWorld.getWorldTime() / 24000L));
        }
        if (this.mc.entityRenderer != null && this.mc.entityRenderer.isShaderActive()) {
            arrayList.add("Shader: " + this.mc.entityRenderer.getShaderGroup().getShaderGroupName());
        }
        if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.mc.objectMouseOver.getBlockPos() != null) {
            object = this.mc.objectMouseOver.getBlockPos();
            arrayList.add(String.format("Looking at: %d %d %d", ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ()));
        }
        return arrayList;
    }

    public GuiOverlayDebug(Minecraft minecraft) {
        this.mc = minecraft;
        this.fontRenderer = minecraft.fontRendererObj;
    }

    private boolean isReducedDebug() {
        return this.mc.thePlayer.hasReducedDebug() || this.mc.gameSettings.reducedDebugInfo;
    }
}

