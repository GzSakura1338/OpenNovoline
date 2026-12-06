package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SoundHandler implements IResourceManagerReloadListener, ITickable {
   private static final Logger logger = LogManager.getLogger();
   private static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundList.class, new SoundListSerializer()).create();
   private static final ParameterizedType TYPE = new ParameterizedType() {
      public Type getRawType() {
         return Map.class;
      }

      public Type getOwnerType() {
         return null;
      }

      public Type[] getActualTypeArguments() {
         return new Type[]{String.class, SoundList.class};
      }
   };
   public static final SoundPoolEntry missing_sound = new SoundPoolEntry(new ResourceLocation("meta:missing_sound"), 0.0, 0.0, false);
   private final IResourceManager mcResourceManager;
   private final SoundRegistry sndRegistry = new SoundRegistry();
   private final SoundManager sndManager;

   public void stopSound(ISound iSound) {
      this.sndManager.stopSound(iSound);
   }

   public void run2() {
      SoundList soundList = new SoundList();
      soundList.setSoundCategory(SoundCategory.MASTER);
      SoundList.SoundEntry soundEntry = new SoundList.SoundEntry();
      soundEntry.setSoundEntryName("daun/xfiles");
      soundEntry.setSoundEntryType(SoundList.SoundEntry.Type.FILE);
      soundEntry.setSoundEntryPitch(1.0F);
      soundEntry.setSoundEntryVolume(1.0F);
      soundEntry.setSoundEntryWeight(1);
      soundList.getSoundList().add(soundEntry);
      this.loadSoundResource(new ResourceLocation("minecraft", "daun.xfiles"), soundList);
   }

   public void setSoundLevel(SoundCategory soundCategory, float f) {
      if (soundCategory == SoundCategory.MASTER && f <= 0.0F) {
         this.stopSounds();
      }

      this.sndManager.setSoundCategoryVolume(soundCategory, f);
   }

   public SoundEventAccessorComposite getRandomSoundFromCategories(SoundCategory... soundCategoryArray) {
      ArrayList arrayList = Lists.newArrayList();

      for (ResourceLocation resourceLocation : this.sndRegistry.getKeys()) {
         SoundEventAccessorComposite soundEventAccessorComposite = this.sndRegistry.getObject(resourceLocation);
         if (ArrayUtils.contains(soundCategoryArray, soundEventAccessorComposite.getSoundCategory())) {
            arrayList.add(soundEventAccessorComposite);
         }
      }

      return arrayList.isEmpty() ? null : (SoundEventAccessorComposite)arrayList.get(new Random().nextInt(arrayList.size()));
   }

   private void loadSoundResource(ResourceLocation resourceLocation, SoundList soundList) {
      boolean flag = !this.sndRegistry.containsKey(resourceLocation);
      SoundEventAccessorComposite soundEventAccessorComposite;
      if (!flag && !soundList.canReplaceExisting()) {
         soundEventAccessorComposite = this.sndRegistry.getObject(resourceLocation);
      } else {
         if (!flag) {
            logger.debug("Replaced sound event location {}", resourceLocation);
         }

         soundEventAccessorComposite = new SoundEventAccessorComposite(resourceLocation, 1.0, 1.0, soundList.getSoundCategory());
         this.sndRegistry.registerSound(soundEventAccessorComposite);
      }

      for (final SoundList.SoundEntry soundEntry : soundList.getSoundList()) {
         String soundEntryName = soundEntry.getSoundEntryName();
         ResourceLocation resourceLocation2 = new ResourceLocation(soundEntryName);
         final String string = soundEntryName.contains(":") ? resourceLocation2.getResourceDomain() : resourceLocation.getResourceDomain();
         Object object;
         switch (soundEntry.getSoundEntryType()) {
            case FILE:
               ResourceLocation resourceLocation3 = new ResourceLocation(string, "sounds/" + resourceLocation2.getResourcePath() + ".ogg");
               InputStream inputStream = null;

               try {
                  inputStream = this.mcResourceManager.getResource(resourceLocation3).getInputStream();
               } catch (FileNotFoundException fileNotFoundException) {
                  logger.warn("File {} does not exist, cannot add it to event {}", resourceLocation3, resourceLocation);
                  continue;
               } catch (IOException ioException) {
                  logger.warn("Could not load sound file " + resourceLocation3 + ", cannot add it to event " + resourceLocation, ioException);
                  continue;
               } finally {
                  IOUtils.closeQuietly(inputStream);
               }

               object = new SoundEventAccessor(
                  new SoundPoolEntry(resourceLocation3, soundEntry.getSoundEntryPitch(), soundEntry.getSoundEntryVolume(), soundEntry.isStreaming()), soundEntry.getSoundEntryWeight()
               );
               break;
            case SOUND_EVENT:
               object = new ISoundEventAccessor<SoundPoolEntry>() {
                  public final ResourceLocation soundEventLocation = new ResourceLocation(string, soundEntry.getSoundEntryName());

                  @Override
                  public int getWeight() {
                     SoundEventAccessorComposite soundEventAccessorComposite2 = SoundHandler.sndRegistryOf(SoundHandler.this).getObject(this.soundEventLocation);
                     return soundEventAccessorComposite2 == null ? 0 : soundEventAccessorComposite2.getWeight();
                  }

                  public SoundPoolEntry cloneEntry() {
                     SoundEventAccessorComposite soundEventAccessorComposite3 = SoundHandler.sndRegistryOf(SoundHandler.this).getObject(this.soundEventLocation);
                     return soundEventAccessorComposite3 == null ? SoundHandler.missing_sound : soundEventAccessorComposite3.cloneEntry();
                  }
               };
               break;
            default:
               throw new IllegalStateException("IN YOU FACE");
         }

         soundEventAccessorComposite.addSoundToEventPool((ISoundEventAccessor<SoundPoolEntry>)object);
      }
   }

   public void stopSounds() {
      this.sndManager.stopAllSounds();
   }

   @Override
   public void update() {
      this.sndManager.updateAllSounds();
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      this.sndManager.reloadSoundSystem();
      this.sndRegistry.clearMap();
      this.run2();

      for (String string : iResourceManager.getResourceDomains()) {
         try {
            for (IResource iResource : iResourceManager.getAllResources(new ResourceLocation(string, "sounds.json"))) {
               try {
                  Map map = this.getSoundMap(iResource.getInputStream());

                  for (Entry entry : (Iterable<Entry>) (map.entrySet())) {
                     this.loadSoundResource(new ResourceLocation(string, (String)entry.getKey()), (SoundList)entry.getValue());
                  }
               } catch (RuntimeException runtimeException) {
                  logger.warn("Invalid sounds.json", runtimeException);
               }
            }
         } catch (IOException ioException) {
         }
      }
   }

   public SoundHandler(IResourceManager mcResourceManager, GameSettings gameSettings) {
      this.mcResourceManager = mcResourceManager;
      this.sndManager = new SoundManager(this, gameSettings);
   }

   public SoundEventAccessorComposite getSound(ResourceLocation resourceLocation) {
      return this.sndRegistry.getObject(resourceLocation);
   }

   public void run() {
      SoundList soundList = new SoundList();
      soundList.setSoundCategory(SoundCategory.MASTER);
      SoundList.SoundEntry soundEntry = new SoundList.SoundEntry();
      soundEntry.setSoundEntryName("daun/chris");
      soundEntry.setSoundEntryType(SoundList.SoundEntry.Type.FILE);
      soundEntry.setSoundEntryPitch(1.0F);
      soundEntry.setSoundEntryVolume(1.0F);
      soundEntry.setSoundEntryWeight(1);
      soundList.getSoundList().add(soundEntry);
      this.loadSoundResource(new ResourceLocation("minecraft", "daun.chris"), soundList);
   }

   public void setListener(EntityPlayer entityPlayer, float f) {
      this.sndManager.setListener(entityPlayer, f);
   }

   public void playSound(ISound iSound) {
      this.sndManager.playSound(iSound);
   }

   public void pauseSounds() {
      this.sndManager.pauseAllSounds();
   }

   public static SoundRegistry sndRegistryOf(SoundHandler soundHandler) {
      return soundHandler.sndRegistry;
   }

   public boolean isSoundPlaying(ISound iSound) {
      return this.sndManager.isSoundPlaying(iSound);
   }

   public void playDelayedSound(ISound iSound, int n) {
      this.sndManager.playDelayedSound(iSound, n);
   }

   public void unloadSounds() {
      this.sndManager.unloadSoundSystem();
   }

   public SoundRegistry getSndRegistry() {
      return this.sndRegistry;
   }

   public void resumeSounds() {
      this.sndManager.resumeAllSounds();
   }

   public Map<String, SoundList> getSoundMap(InputStream inputStream) {
      Map map;
      try {
         map = GSON.fromJson(new InputStreamReader(inputStream), TYPE);
      } finally {
         IOUtils.closeQuietly(inputStream);
      }

      return map;
   }
}
