package net.minecraft.client.audio;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import io.netty.util.internal.ThreadLocalRandom;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.Source;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

public class SoundManager {
   private static final Logger logger = LogManager.getLogger();
   private static final Marker LOG_MARKER = MarkerManager.getMarker("SOUNDS");
   private Map<ISound, SoundPoolEntry> playingSoundPoolEntries;
   private final Map<ISound, String> invPlayingSounds;
   private final Map<String, ISound> playingSounds;
   private final Map<ISound, Integer> delayedSounds;
   private final Map<String, Integer> playingSoundsStopTime;
   private final List<ITickableSound> tickableSounds;
   private final GameSettings options;
   private SoundManager.SoundSystemStarterThread sndSystem;
   private final SoundHandler sndHandler;
   private boolean loaded;
   private int playTime = 0;
   private final Multimap<SoundCategory, String> categorySounds;

   public boolean isSoundPlaying(ISound iSound) {
      if (!this.loaded) {
         return false;
      } else {
         String string = (String)this.invPlayingSounds.get(iSound);
         return string != null
            && (this.sndSystem.playing(string) || this.playingSoundsStopTime.containsKey(string) && (Integer)this.playingSoundsStopTime.get(string) <= this.playTime);
      }
   }

   public void playDelayedSound(ISound iSound, int n) {
      this.delayedSounds.put(iSound, this.playTime + n);
   }

   public SoundManager(SoundHandler sndHandler, GameSettings options) {
      this.playingSounds = HashBiMap.create();
      this.invPlayingSounds = ((BiMap)this.playingSounds).inverse();
      this.playingSoundPoolEntries = Maps.<ISound, SoundPoolEntry>newHashMap();
      this.categorySounds = HashMultimap.create();
      this.tickableSounds = Lists.<ITickableSound>newArrayList();
      this.delayedSounds = Maps.<ISound, Integer>newHashMap();
      this.playingSoundsStopTime = Maps.<String, Integer>newHashMap();
      this.sndHandler = sndHandler;
      this.options = options;

      try {
         SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
         SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
      } catch (SoundSystemException soundSystemException) {
         logger.error(LOG_MARKER, "Error linking with the LibraryJavaSound plug-in", soundSystemException);
      }
   }

   public void stopSound(ISound iSound) {
      if (this.loaded) {
         String string = (String)this.invPlayingSounds.get(iSound);
         if (string != null) {
            this.sndSystem.stop(string);
         }
      }
   }

   public void resumeAllSounds() {
      for (String string : this.playingSounds.keySet()) {
         logger.debug(LOG_MARKER, "Resuming channel {}", string);
         this.sndSystem.play(string);
      }
   }

   public static Logger createLogger() {
      return logger;
   }

   private float getSoundCategoryVolume(SoundCategory soundCategory) {
      return soundCategory != null && soundCategory != SoundCategory.MASTER ? this.options.getSoundLevel(soundCategory) : 1.0F;
   }

   private synchronized void loadSoundSystem() {
      if (!this.loaded) {
         try {
            new Thread(() -> {
               SoundSystemConfig.setLogger(new SoundManagerLogger(this));
               this.sndSystem = new SoundManager.SoundSystemStarterThread(null);
               this.loaded = true;
               this.sndSystem.setMasterVolume(this.options.getSoundLevel(SoundCategory.MASTER));
               logger.info(LOG_MARKER, "Sound engine started");
            }, "Sound Library Loader").start();
         } catch (RuntimeException runtimeException) {
            logger.error(LOG_MARKER, "Error starting SoundSystem. Turning off sounds & music", runtimeException);
            this.options.setSoundLevel(SoundCategory.MASTER, 0.0F);
            this.options.saveOptions();
         }
      }
   }

   private static URL getURLForSoundResource(ResourceLocation resourceLocation) {
      String string = String.format("%s:%s:%s", "mcsounddomain", resourceLocation.getResourceDomain(), resourceLocation.getResourcePath());
      SoundManager.Anon2 anon2 = new SoundManager.Anon2(resourceLocation);

      try {
         return new URL(null, string, anon2);
      } catch (MalformedURLException malformedURLException) {
         throw new Error("TODO: Sanely handle url exception! :D");
      }
   }

   private float getNormalizedPitch(ISound iSound, SoundPoolEntry soundPoolEntry) {
      return (float)MathHelper.clamp_double(iSound.getPitch() * soundPoolEntry.getPitch(), 0.5, 2.0);
   }

   public void updateAllSounds() {
      this.playTime++;

      for (ITickableSound iTickableSound : this.tickableSounds) {
         iTickableSound.update();
         if (iTickableSound.isDonePlaying()) {
            this.stopSound(iTickableSound);
         } else {
            String string = (String)this.invPlayingSounds.get(iTickableSound);
            this.sndSystem
               .setVolume(
                  string,
                  this.getNormalizedVolume(
                     iTickableSound, (SoundPoolEntry)this.playingSoundPoolEntries.get(iTickableSound), this.sndHandler.getSound(iTickableSound.getSoundLocation()).getSoundCategory()
                  )
               );
            this.sndSystem.setPitch(string, this.getNormalizedPitch(iTickableSound, (SoundPoolEntry)this.playingSoundPoolEntries.get(iTickableSound)));
            this.sndSystem.setPosition(string, iTickableSound.getXPosF(), iTickableSound.getYPosF(), iTickableSound.getZPosF());
         }
      }

      Iterator iterator = this.playingSounds.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry entry = (Entry)iterator.next();
         String string2 = (String)entry.getKey();
         ISound iSound = (ISound)entry.getValue();
         if (!this.sndSystem.playing(string2)) {
            int n = (Integer)this.playingSoundsStopTime.get(string2);
            if (n <= this.playTime) {
               int repeatDelay = iSound.getRepeatDelay();
               if (iSound.canRepeat() && repeatDelay > 0) {
                  this.delayedSounds.put(iSound, this.playTime + repeatDelay);
               }

               iterator.remove();
               logger.debug(LOG_MARKER, "Removed channel {} because it's not playing anymore", string2);
               this.sndSystem.removeSource(string2);
               this.playingSoundsStopTime.remove(string2);
               this.playingSoundPoolEntries.remove(iSound);

               try {
                  this.categorySounds.remove(this.sndHandler.getSound(iSound.getSoundLocation()).getSoundCategory(), string2);
               } catch (RuntimeException runtimeException) {
               }

               if (iSound instanceof ITickableSound) {
                  this.tickableSounds.remove(iSound);
               }
            }
         }
      }

      Iterator iterator2 = this.delayedSounds.entrySet().iterator();

      while (iterator2.hasNext()) {
         Entry entry2 = (Entry)iterator2.next();
         if (this.playTime >= (Integer)entry2.getValue()) {
            ISound iSound2 = (ISound)entry2.getKey();
            if (iSound2 instanceof ITickableSound) {
               ((ITickableSound)iSound2).update();
            }

            this.playSound(iSound2);
            iterator2.remove();
         }
      }
   }

   public void setSoundCategoryVolume(SoundCategory soundCategory, float f) {
      if (this.loaded) {
         if (soundCategory == SoundCategory.MASTER) {
            this.sndSystem.setMasterVolume(f);
         } else {
            for (String string : this.categorySounds.get(soundCategory)) {
               ISound iSound = (ISound)this.playingSounds.get(string);
               float f2 = this.getNormalizedVolume(iSound, (SoundPoolEntry)this.playingSoundPoolEntries.get(iSound), soundCategory);
               if (f2 <= 0.0F) {
                  this.stopSound(iSound);
               } else {
                  this.sndSystem.setVolume(string, f2);
               }
            }
         }
      }
   }

   public void setListener(EntityPlayer entityPlayer, float f) {
      if (this.loaded && entityPlayer != null) {
         float f2 = entityPlayer.prevRotationPitch + (entityPlayer.rotationPitch - entityPlayer.prevRotationPitch) * f;
         float f3 = entityPlayer.prevRotationYaw + (entityPlayer.rotationYaw - entityPlayer.prevRotationYaw) * f;
         double d = entityPlayer.prevPosX + (entityPlayer.posX - entityPlayer.prevPosX) * f;
         double d2 = entityPlayer.prevPosY + (entityPlayer.posY - entityPlayer.prevPosY) * f + entityPlayer.getEyeHeight();
         double d3 = entityPlayer.prevPosZ + (entityPlayer.posZ - entityPlayer.prevPosZ) * f;
         float f4 = MathHelper.cos((f3 + 90.0F) * (float) (Math.PI / 180.0));
         float f5 = MathHelper.sin((f3 + 90.0F) * (float) (Math.PI / 180.0));
         float f6 = MathHelper.cos(-f2 * (float) (Math.PI / 180.0));
         float f7 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0));
         float f8 = MathHelper.cos((-f2 + 90.0F) * (float) (Math.PI / 180.0));
         float f9 = MathHelper.sin((-f2 + 90.0F) * (float) (Math.PI / 180.0));
         float f10 = f4 * f6;
         float f11 = f5 * f6;
         float f12 = f4 * f8;
         float f13 = f5 * f8;
         this.sndSystem.setListenerPosition((float)d, (float)d2, (float)d3);
         this.sndSystem.setListenerOrientation(f10, f7, f11, f12, f9, f13);
      }
   }

   public void stopAllSounds() {
      if (this.loaded) {
         for (String string : this.playingSounds.keySet()) {
            this.sndSystem.stop(string);
         }

         this.playingSounds.clear();
         this.delayedSounds.clear();
         this.tickableSounds.clear();
         this.categorySounds.clear();
         this.playingSoundPoolEntries.clear();
         this.playingSoundsStopTime.clear();
      }
   }

   public void playSound(ISound iSound) {
      if (this.loaded) {
         if (this.sndSystem.getMasterVolume() <= 0.0F) {
            logger.debug(LOG_MARKER, "Skipped playing soundEvent: {}, master volume was zero", iSound.getSoundLocation());
         } else {
            SoundEventAccessorComposite soundEventAccessorComposite = this.sndHandler.getSound(iSound.getSoundLocation());
            if (soundEventAccessorComposite == null) {
               logger.warn(LOG_MARKER, "Unable to play unknown soundEvent: {}", iSound.getSoundLocation());
            } else {
               SoundPoolEntry soundPoolEntry = soundEventAccessorComposite.cloneEntry();
               if (soundPoolEntry == SoundHandler.missing_sound) {
                  logger.warn(LOG_MARKER, "Unable to play empty soundEvent: {}", soundEventAccessorComposite.getSoundEventLocation());
               } else {
                  float volume = iSound.getVolume();
                  float f2 = 16.0F;
                  if (volume > 1.0F) {
                     f2 *= volume;
                  }

                  SoundCategory soundCategory = soundEventAccessorComposite.getSoundCategory();
                  float f = this.getNormalizedVolume(iSound, soundPoolEntry, soundCategory);
                  double d = this.getNormalizedPitch(iSound, soundPoolEntry);
                  ResourceLocation soundPoolEntryLocation = soundPoolEntry.getSoundPoolEntryLocation();
                  if (f == 0.0F) {
                     logger.debug(LOG_MARKER, "Skipped playing sound {}, volume was zero.", soundPoolEntryLocation);
                  } else {
                     boolean flag = iSound.canRepeat() && iSound.getRepeatDelay() == 0;
                     String string = MathHelper.getRandomUuid(ThreadLocalRandom.current()).toString();
                     if (soundPoolEntry.isStreamingSound()) {
                        this.sndSystem
                           .newStreamingSource(
                              false,
                              string,
                              getURLForSoundResource(soundPoolEntryLocation),
                              soundPoolEntryLocation.toString(),
                              flag,
                              iSound.getXPosF(),
                              iSound.getYPosF(),
                              iSound.getZPosF(),
                              iSound.getAttenuationType().getTypeInt(),
                              f2
                           );
                     } else {
                        this.sndSystem
                           .newSource(
                              false,
                              string,
                              getURLForSoundResource(soundPoolEntryLocation),
                              soundPoolEntryLocation.toString(),
                              flag,
                              iSound.getXPosF(),
                              iSound.getYPosF(),
                              iSound.getZPosF(),
                              iSound.getAttenuationType().getTypeInt(),
                              f2
                           );
                     }

                     logger.debug(
                        LOG_MARKER, "Playing sound {} for event {} as channel {}", soundPoolEntry.getSoundPoolEntryLocation(), soundEventAccessorComposite.getSoundEventLocation(), string
                     );
                     this.sndSystem.setPitch(string, (float)d);
                     this.sndSystem.setVolume(string, f);
                     this.sndSystem.play(string);
                     this.playingSoundsStopTime.put(string, this.playTime + 20);
                     this.playingSounds.put(string, iSound);
                     this.playingSoundPoolEntries.put(iSound, soundPoolEntry);
                     if (soundCategory != SoundCategory.MASTER) {
                        this.categorySounds.put(soundCategory, string);
                     }

                     if (iSound instanceof ITickableSound) {
                        this.tickableSounds.add((ITickableSound)iSound);
                     }
                  }
               }
            }
         }
      }
   }

   public void pauseAllSounds() {
      for (String string : this.playingSounds.keySet()) {
         logger.debug(LOG_MARKER, "Pausing channel {}", string);
         this.sndSystem.pause(string);
      }
   }

   private float getNormalizedVolume(ISound iSound, SoundPoolEntry soundPoolEntry, SoundCategory soundCategory) {
      return (float)MathHelper.clamp_double(iSound.getVolume() * soundPoolEntry.getVolume(), 0.0, 1.0) * this.getSoundCategoryVolume(soundCategory);
   }

   public void reloadSoundSystem() {
      this.unloadSoundSystem();
      this.loadSoundSystem();
   }

   public void unloadSoundSystem() {
      if (this.loaded) {
         this.stopAllSounds();
         this.sndSystem.cleanup();
         this.loaded = false;
      }
   }

   public static final class Anon2 extends URLStreamHandler {
      private final ResourceLocation val$resourceLocation;

      public Anon2(ResourceLocation val$resourceLocation) {
         this.val$resourceLocation = val$resourceLocation;
      }

      public URLConnection openConnection(URL url) {
         return new URLConnection(url) {
            public InputStream getInputStream() throws IOException {
               return Minecraft.getMinecraft().getResourceManager().getResource(Anon2.this.val$resourceLocation).getInputStream();
            }

            public void connect() throws IOException {
            }
         };
      }
   }

   public class SoundSystemStarterThread extends SoundSystem {
      public SoundSystemStarterThread(SoundManagerLogger soundManagerLogger) {
         this();
      }

      private SoundSystemStarterThread() {
      }

      @Override
      public boolean playing(String string) {
         synchronized (SoundSystemConfig.THREAD_SYNC) {
            if (this.soundLibrary == null) {
               return false;
            } else {
               Source source = (Source)this.soundLibrary.getSources().get(string);
               return source != null && (source.playing() || source.paused() || source.preLoad);
            }
         }
      }
   }
}
