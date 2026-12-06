/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.Locale;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.util.StringTranslate;
import net.skidunion.UserInfo;
import net.skidunion.RuntimeExceptionSub2;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LanguageManager
implements IResourceManagerReloadListener {
    private static final Logger logger = LogManager.getLogger();
    public static final Locale currentLocale = new Locale();
    private String currentLanguage;
    private final IMetadataSerializer theMetadataSerializer;
    private final Map<String, Language> languageMap = Maps.newHashMap();

    public LanguageManager(IMetadataSerializer theMetadataSerializer, String currentLanguage) {
        this.theMetadataSerializer = theMetadataSerializer;
        this.currentLanguage = currentLanguage;
        I18n.setLocale(currentLocale);
    }



    public void parseLanguageMetadata(List<IResourcePack> list) {
        this.languageMap.clear();
        for (IResourcePack iResourcePack : list) {
            try {
                LanguageMetadataSection languageMetadataSection = (LanguageMetadataSection)iResourcePack.getPackMetadata(this.theMetadataSerializer, "language");
                if (languageMetadataSection == null) continue;
                for (Language language : languageMetadataSection.getLanguages()) {
                    if (this.languageMap.containsKey(language.getLanguageCode())) continue;
                    this.languageMap.put(language.getLanguageCode(), language);
                }
            }
            catch (IOException | RuntimeException exception) {
                logger.warn("Unable to parse metadata section of resourcepack: " + iResourcePack.getPackName(), (Throwable)exception);
            }
        }
    }

    public boolean isCurrentLanguageBidirectional() {
        return this.getCurrentLanguage() != null && this.getCurrentLanguage().isBidirectional();
    }

    public Language getCurrentLanguage() {
        return this.languageMap.containsKey(this.currentLanguage) ? this.languageMap.get(this.currentLanguage) : this.languageMap.get("en_US");
    }

    public SortedSet<Language> getLanguages() {
        return Sets.newTreeSet(this.languageMap.values());
    }

    public void setCurrentLanguage(Language language) {
        this.currentLanguage = language.getLanguageCode();
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        ArrayList<String> arrayList = Lists.newArrayList("en_US");
        if (!this.currentLanguage.equals("en_US")) {
            arrayList.add(this.currentLanguage);
        }
        currentLocale.loadLocaleDataFiles(iResourceManager, arrayList);
        StringTranslate.replaceWith(LanguageManager.currentLocale.properties);
    }

    public boolean isCurrentLocaleUnicode() {
        return currentLocale.isUnicode();
    }
}

