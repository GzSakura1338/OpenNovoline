package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumWorldBlockLayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkRenderWorker implements Runnable {
   private static final Logger LOGGER = LogManager.getLogger();
   private final RegionRenderCacheBuilder regionRenderCacheBuilder;
   private final ChunkRenderDispatcher chunkRenderDispatcher;

   public void processTask(final ChunkCompileTaskGenerator chunkCompileTaskGenerator) throws InterruptedException {
      chunkCompileTaskGenerator.getLock().lock();

      try {
         if (chunkCompileTaskGenerator.getStatus() != ChunkCompileTaskGenerator.Status.PENDING) {
            if (!chunkCompileTaskGenerator.isFinished()) {
               LOGGER.warn("Chunk render task was " + chunkCompileTaskGenerator.getStatus() + " when I expected it to be pending; ignoring task");
            }

            return;
         }

         chunkCompileTaskGenerator.setStatus(ChunkCompileTaskGenerator.Status.COMPILING);
      } finally {
         chunkCompileTaskGenerator.getLock().unlock();
      }

      Entity renderViewEntity = Minecraft.getMinecraft().getRenderViewEntity();
      if (renderViewEntity == null) {
         chunkCompileTaskGenerator.finish();
      } else {
         chunkCompileTaskGenerator.setRegionRenderCacheBuilder(this.getRegionRenderCacheBuilder());
         float f = (float)renderViewEntity.posX;
         float f2 = (float)renderViewEntity.posY + renderViewEntity.getEyeHeight();
         float f3 = (float)renderViewEntity.posZ;
         ChunkCompileTaskGenerator.Type type = chunkCompileTaskGenerator.getType();
         if (type == ChunkCompileTaskGenerator.Type.REBUILD_CHUNK) {
            chunkCompileTaskGenerator.getRenderChunk().rebuildChunk(f, f2, f3, chunkCompileTaskGenerator);
         } else if (type == ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY) {
            chunkCompileTaskGenerator.getRenderChunk().resortTransparency(f, f2, f3, chunkCompileTaskGenerator);
         }

         chunkCompileTaskGenerator.getLock().lock();

         try {
            if (chunkCompileTaskGenerator.getStatus() != ChunkCompileTaskGenerator.Status.COMPILING) {
               if (!chunkCompileTaskGenerator.isFinished()) {
                  LOGGER.warn("Chunk render task was " + chunkCompileTaskGenerator.getStatus() + " when I expected it to be compiling; aborting task");
               }

               this.freeRenderBuilder(chunkCompileTaskGenerator);
               return;
            }

            chunkCompileTaskGenerator.setStatus(ChunkCompileTaskGenerator.Status.UPLOADING);
         } finally {
            chunkCompileTaskGenerator.getLock().unlock();
         }

         final CompiledChunk compiledChunk = chunkCompileTaskGenerator.getCompiledChunk();
         ArrayList arrayList = Lists.newArrayList();
         if (type == ChunkCompileTaskGenerator.Type.REBUILD_CHUNK) {
            for (EnumWorldBlockLayer enumWorldBlockLayer : EnumWorldBlockLayer.values()) {
               if (compiledChunk.isLayerStarted(enumWorldBlockLayer)) {
                  arrayList.add(
                     this.chunkRenderDispatcher
                        .uploadChunk(enumWorldBlockLayer, chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(enumWorldBlockLayer), chunkCompileTaskGenerator.getRenderChunk(), compiledChunk)
                  );
               }
            }
         } else if (type == ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY) {
            arrayList.add(
               this.chunkRenderDispatcher
                  .uploadChunk(
                     EnumWorldBlockLayer.TRANSLUCENT,
                     chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT),
                     chunkCompileTaskGenerator.getRenderChunk(),
                     compiledChunk
                  )
            );
         }

         ListenableFuture listenableFuture = Futures.allAsList(arrayList);
         chunkCompileTaskGenerator.addFinishRunnable(() -> listenableFuture.cancel(false));
         Futures.addCallback(
            listenableFuture,
            new FutureCallback<List<Object>>() {
               @Override
               public void onFailure(Throwable throwable) {
                  ChunkRenderWorker.handleChunkRenderWorker(ChunkRenderWorker.this, chunkCompileTaskGenerator);
                  if (!(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                     Minecraft.getMinecraft().crashed(CrashReport.makeCrashReport(throwable, "Rendering chunk"));
                  }
               }

               public void onSuccess(List<Object> list) {
                  ChunkRenderWorker.handleChunkRenderWorker(ChunkRenderWorker.this, chunkCompileTaskGenerator);
                  chunkCompileTaskGenerator.getLock().lock();

                  try {
                     if (chunkCompileTaskGenerator.getStatus() != ChunkCompileTaskGenerator.Status.UPLOADING) {
                        if (!chunkCompileTaskGenerator.isFinished()) {
                           ChunkRenderWorker.createLogger()
                              .warn("Chunk render task was " + chunkCompileTaskGenerator.getStatus() + " when I expected it to be uploading; aborting task");
                        }

                        return;
                     }

                     chunkCompileTaskGenerator.setStatus(ChunkCompileTaskGenerator.Status.DONE);
                  } finally {
                     chunkCompileTaskGenerator.getLock().unlock();
                  }

                  chunkCompileTaskGenerator.getRenderChunk().setCompiledChunk(compiledChunk);
               }
            }
         );
      }
   }

   public void run() {
      while (true) {
         try {
            this.processTask(this.chunkRenderDispatcher.getNextChunkUpdate());
         } catch (InterruptedException interruptedException) {
            LOGGER.debug("Stopping due to interrupt");
            return;
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Batching chunks");
            Minecraft.getMinecraft().crashed(Minecraft.getMinecraft().addGraphicsAndWorldToCrashReport(crashReport));
            return;
         }
      }
   }

   private RegionRenderCacheBuilder getRegionRenderCacheBuilder() throws InterruptedException {
      return this.regionRenderCacheBuilder != null ? this.regionRenderCacheBuilder : this.chunkRenderDispatcher.allocateRenderBuilder();
   }

   public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher, RegionRenderCacheBuilder regionRenderCacheBuilder) {
      this.chunkRenderDispatcher = chunkRenderDispatcher;
      this.regionRenderCacheBuilder = regionRenderCacheBuilder;
   }

   public static void handleChunkRenderWorker(ChunkRenderWorker chunkRenderWorker, ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
      chunkRenderWorker.freeRenderBuilder(chunkCompileTaskGenerator);
   }

   public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher) {
      this(chunkRenderDispatcher, null);
   }

   public static Logger createLogger() {
      return LOGGER;
   }

   private void freeRenderBuilder(ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
      if (this.regionRenderCacheBuilder == null) {
         this.chunkRenderDispatcher.freeRenderBuilder(chunkCompileTaskGenerator.getRegionRenderCacheBuilder());
      }
   }
}
