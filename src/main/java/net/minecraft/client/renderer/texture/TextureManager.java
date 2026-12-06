/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.ITickable;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.renderer.texture.LayeredColorMaskTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.optifine.RandomEntities;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureManager
implements ITickable,
IResourceManagerReloadListener {
    private static final Logger logger = LogManager.getLogger();
    private final IResourceManager theResourceManager;
    private final Map<String, Integer> mapTextureCounters;
    private final List<ITickable> listTickables;
    private final Map<ResourceLocation, ITextureObject> mapTextureObjects = Maps.newHashMap();

    @Override
    public void tick() {
        for (ITickable iTickable : this.listTickables) {
            iTickable.tick();
        }
    }

    public ResourceLocation getDynamicTextureLocation(String string, DynamicTexture dynamicTexture) {
        Integer n;
        if (string.equals("logo")) {
            dynamicTexture = Config.getMojangLogoTexture(dynamicTexture);
        }
        n = (n = this.mapTextureCounters.get(string)) == null ? Integer.valueOf(1) : Integer.valueOf(n + 1);
        this.mapTextureCounters.put(string, n);
        ResourceLocation resourceLocation = new ResourceLocation(String.format("dynamic/%s_%d", string, n));
        this.loadTexture(resourceLocation, dynamicTexture);
        return resourceLocation;
    }

    public void bindTexture(ResourceLocation resourceLocation) {
        ITextureObject iTextureObject;
        if (Config.isRandomEntities()) {
            resourceLocation = RandomEntities.getTextureLocation(resourceLocation);
        }
        if ((iTextureObject = this.mapTextureObjects.get(resourceLocation)) == null) {
            iTextureObject = new SimpleTexture(resourceLocation);
            this.loadTexture(resourceLocation, iTextureObject);
        }
        if (Shaders.shaderPackLoaded) {
            ShadersTex.bindTexture(iTextureObject);
        } else {
            GlStateManager.bindTexture(iTextureObject.getGlTextureId());
        }
    }

    public boolean loadTexture(ResourceLocation resourceLocation, ITextureObject iTextureObject) {
        boolean bl = true;
        ITextureObject iTextureObject2 = iTextureObject;
        try {
            iTextureObject.loadTexture(this.theResourceManager);
        }
        catch (IOException iOException) {
            logger.warn("Failed to load texture: " + resourceLocation, (Throwable)iOException);
            iTextureObject2 = TextureUtil.missingTexture;
            this.mapTextureObjects.put(resourceLocation, iTextureObject2);
            bl = false;
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Registering texture");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Resource location being registered");
            crashReportCategory.addCrashSection("Resource location", resourceLocation);
            crashReportCategory.addCrashSectionCallable("Texture object class", () -> iTextureObject.getClass().getName());
            throw new ReportedException(crashReport);
        }
        this.mapTextureObjects.put(resourceLocation, iTextureObject2);
        return bl;
    }

    public TextureManager(IResourceManager theResourceManager) {
        this.listTickables = Lists.newArrayList();
        this.mapTextureCounters = Maps.newHashMap();
        this.theResourceManager = theResourceManager;
    }

    public ITextureObject getTexture(ResourceLocation resourceLocation) {
        return this.mapTextureObjects.get(resourceLocation);
    }

    public ITextureObject computeITextureObject(ResourceLocation resourceLocation) {
        ITextureObject iTextureObject;
        if (Config.isRandomEntities()) {
            resourceLocation = RandomEntities.getTextureLocation(resourceLocation);
        }
        if ((iTextureObject = this.mapTextureObjects.get(resourceLocation)) == null) {
            iTextureObject = new SimpleTexture(resourceLocation);
            this.loadTexture(resourceLocation, iTextureObject);
        }
        if (Shaders.shaderPackLoaded) {
            ShadersTex.bindTexture(iTextureObject);
        } else {
            GlStateManager.bindTexture(iTextureObject.getGlTextureId());
        }
        return iTextureObject;
    }

    public boolean loadTickableTexture(ResourceLocation resourceLocation, ITickableTextureObject iTickableTextureObject) {
        if (this.loadTexture(resourceLocation, iTickableTextureObject)) {
            this.listTickables.add(iTickableTextureObject);
            return true;
        }
        return false;
    }

    public void deleteTexture(ResourceLocation resourceLocation) {
        ITextureObject iTextureObject = this.getTexture(resourceLocation);
        if (iTextureObject != null) {
            this.mapTextureObjects.remove(resourceLocation);
            GlStateManager.deleteTexture(iTextureObject.getGlTextureId());
        }
    }

    public void reloadBannerTextures() {
        for (Map.Entry<ResourceLocation, ITextureObject> entry : this.mapTextureObjects.entrySet()) {
            ITextureObject iTextureObject = entry.getValue();
            if (!(iTextureObject instanceof LayeredColorMaskTexture)) continue;
            this.loadTexture(entry.getKey(), iTextureObject);
        }
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        Config.handleText("*** Reloading textures ***");
        Config.handleText("Resource packs: " + Config.getResourcePackNames());
        Iterator<ResourceLocation> iterator = this.mapTextureObjects.keySet().iterator();
        while (iterator.hasNext()) {
            ResourceLocation resourceLocation = iterator.next();
            String resourcePath = resourceLocation.getResourcePath();
            if (!resourcePath.startsWith("mcpatcher/") && !resourcePath.startsWith("optifine/")) continue;
            ITextureObject iTextureObject = this.mapTextureObjects.get(resourceLocation);
            if (iTextureObject instanceof AbstractTexture) {
                AbstractTexture abstractTexture = (AbstractTexture)iTextureObject;
                abstractTexture.deleteGlTexture();
            }
            iterator.remove();
        }
        for (Map.Entry entry : this.mapTextureObjects.entrySet()) {
            this.loadTexture((ResourceLocation)entry.getKey(), (ITextureObject)entry.getValue());
        }
    }
}

