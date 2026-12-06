package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;

public class ChunkCompileTaskGenerator {
   private ChunkCompileTaskGenerator.Status status;
   private final RenderChunk renderChunk;
   private CompiledChunk compiledChunk;
   private RegionRenderCacheBuilder regionRenderCacheBuilder;
   private final ReentrantLock lock = new ReentrantLock();
   private boolean finished;
   private final ChunkCompileTaskGenerator.Type type;
   private final List<Runnable> listFinishRunnables = Lists.<Runnable>newArrayList();

   public boolean isFinished() {
      return this.finished;
   }

   public ChunkCompileTaskGenerator(RenderChunk renderChunk, ChunkCompileTaskGenerator.Type type) {
      this.status = ChunkCompileTaskGenerator.Status.PENDING;
      this.renderChunk = renderChunk;
      this.type = type;
   }

   public CompiledChunk getCompiledChunk() {
      return this.compiledChunk;
   }

   public ReentrantLock getLock() {
      return this.lock;
   }

   public void addFinishRunnable(Runnable runnable) {
      this.lock.lock();

      try {
         this.listFinishRunnables.add(runnable);
         if (this.finished) {
            runnable.run();
         }
      } finally {
         this.lock.unlock();
      }
   }

   public RegionRenderCacheBuilder getRegionRenderCacheBuilder() {
      return this.regionRenderCacheBuilder;
   }

   public void setStatus(ChunkCompileTaskGenerator.Status status) {
      this.lock.lock();

      try {
         this.status = status;
      } finally {
         this.lock.unlock();
      }
   }

   public RenderChunk getRenderChunk() {
      return this.renderChunk;
   }

   public void setCompiledChunk(CompiledChunk compiledChunk) {
      this.compiledChunk = compiledChunk;
   }

   public void finish() {
      this.lock.lock();

      try {
         if (this.type == ChunkCompileTaskGenerator.Type.REBUILD_CHUNK && this.status != ChunkCompileTaskGenerator.Status.DONE) {
            this.renderChunk.setNeedsUpdate(true);
         }

         this.finished = true;
         this.status = ChunkCompileTaskGenerator.Status.DONE;

         for (Runnable runnable : this.listFinishRunnables) {
            runnable.run();
         }
      } finally {
         this.lock.unlock();
      }
   }

   public ChunkCompileTaskGenerator.Type getType() {
      return this.type;
   }

   public void setRegionRenderCacheBuilder(RegionRenderCacheBuilder regionRenderCacheBuilder) {
      this.regionRenderCacheBuilder = regionRenderCacheBuilder;
   }

   public ChunkCompileTaskGenerator.Status getStatus() {
      return this.status;
   }

   public static enum Status {
      PENDING,
      COMPILING,
      UPLOADING,
      DONE;
   }

   public static enum Type {
      REBUILD_CHUNK,
      RESORT_TRANSPARENCY;
   }
}
