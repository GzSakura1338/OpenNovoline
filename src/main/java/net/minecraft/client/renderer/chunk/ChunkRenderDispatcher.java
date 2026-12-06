package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.client.renderer.VertexBufferUploader;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.util.EnumWorldBlockLayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class ChunkRenderDispatcher {
   private static final Logger logger = LogManager.getLogger();
   private static final ThreadFactory threadFactory = new ThreadFactoryBuilder().setNameFormat("Chunk Batcher %d").setDaemon(true).build();
   private final WorldVertexBufferUploader worldVertexUploader;
   private final VertexBufferUploader vertexUploader;
   private final List<ChunkRenderWorker> list = Lists.<ChunkRenderWorker>newArrayList();
   private final BlockingQueue<ChunkCompileTaskGenerator> queueChunkUpdates = Queues.<ChunkCompileTaskGenerator>newArrayBlockingQueue(100);
   private final BlockingQueue<RegionRenderCacheBuilder> queueFreeRenderBuilders = Queues.<RegionRenderCacheBuilder>newArrayBlockingQueue(5);
   private final ChunkRenderWorker renderWorker;
   private final Queue<ListenableFutureTask<?>> queueChunkUploads;

   public ChunkRenderDispatcher() {
      this.worldVertexUploader = new WorldVertexBufferUploader();
      this.vertexUploader = new VertexBufferUploader();
      this.queueChunkUploads = Queues.<ListenableFutureTask<?>>newArrayDeque();

      for (int i = 0; i < 2; i++) {
         ChunkRenderWorker chunkRenderWorker = new ChunkRenderWorker(this);
         Thread thread = threadFactory.newThread(chunkRenderWorker);
         thread.start();
         this.list.add(chunkRenderWorker);
      }

      for (int j = 0; j < 5; j++) {
         this.queueFreeRenderBuilders.add(new RegionRenderCacheBuilder());
      }

      this.renderWorker = new ChunkRenderWorker(this, new RegionRenderCacheBuilder());
   }

   public String getDebugInfo() {
      return String.format("pC: %03d, pU: %1d, aB: %1d", this.queueChunkUpdates.size(), this.queueChunkUploads.size(), this.queueFreeRenderBuilders.size());
   }

   public void freeRenderBuilder(RegionRenderCacheBuilder regionRenderCacheBuilder) {
      this.queueFreeRenderBuilders.add(regionRenderCacheBuilder);
   }

   private void uploadDisplayList(WorldRenderer worldRenderer, int n, RenderChunk renderChunk) {
      GL11.glNewList(n, 4864);
      GL11.glPushMatrix();
      renderChunk.multModelviewMatrix();
      this.worldVertexUploader.draw(worldRenderer);
      GL11.glPopMatrix();
      GL11.glEndList();
   }

   private void uploadVertexBuffer(WorldRenderer worldRenderer, VertexBuffer vertexBuffer) {
      this.vertexUploader.setVertexBuffer(vertexBuffer);
      this.vertexUploader.draw(worldRenderer);
   }

   public void stopChunkUpdates() {
      this.clearChunkUpdates();

      while (this.runChunkUploads(0L)) {
      }

      ArrayList arrayList = Lists.newArrayList();

      while (arrayList.size() != 5) {
         try {
            arrayList.add(this.allocateRenderBuilder());
         } catch (InterruptedException interruptedException) {
         }
      }

      this.queueFreeRenderBuilders.addAll(arrayList);
   }

   public ChunkCompileTaskGenerator getNextChunkUpdate() throws InterruptedException {
      return (ChunkCompileTaskGenerator)this.queueChunkUpdates.take();
   }

   public boolean updateTransparencyLater(RenderChunk renderChunk) {
      renderChunk.getLockCompileTask().lock();

      boolean flag;
      try {
         ChunkCompileTaskGenerator chunkCompileTaskGenerator = renderChunk.makeCompileTaskTransparency();
         if (chunkCompileTaskGenerator != null) {
            chunkCompileTaskGenerator.addFinishRunnable(() -> this.queueChunkUpdates.remove(chunkCompileTaskGenerator));
            return this.queueChunkUpdates.offer(chunkCompileTaskGenerator);
         }

         boolean flag2 = true;
         flag = flag2;
      } finally {
         renderChunk.getLockCompileTask().unlock();
      }

      return flag;
   }

   public ListenableFuture<Object> uploadChunk(EnumWorldBlockLayer enumWorldBlockLayer, WorldRenderer worldRenderer, RenderChunk renderChunk, CompiledChunk compiledChunk) {
      if (Minecraft.getMinecraft().isCallingFromMinecraftThread()) {
         if (OpenGlHelper.useVbo()) {
            this.uploadVertexBuffer(worldRenderer, renderChunk.getVertexBufferByLayer(enumWorldBlockLayer.ordinal()));
         } else {
            this.uploadDisplayList(worldRenderer, ((ListedRenderChunk)renderChunk).getDisplayList(enumWorldBlockLayer, compiledChunk), renderChunk);
         }

         worldRenderer.setTranslation(0.0, 0.0, 0.0);
         return Futures.immediateFuture(null);
      } else {
         ListenableFutureTask listenableFutureTask = ListenableFutureTask.create(() -> this.uploadChunk(enumWorldBlockLayer, worldRenderer, renderChunk, compiledChunk), null);
         synchronized (this.queueChunkUploads) {
            this.queueChunkUploads.add(listenableFutureTask);
            return listenableFutureTask;
         }
      }
   }

   public RegionRenderCacheBuilder allocateRenderBuilder() throws InterruptedException {
      return (RegionRenderCacheBuilder)this.queueFreeRenderBuilders.take();
   }

   public void clearChunkUpdates() {
      while (!this.queueChunkUpdates.isEmpty()) {
         ChunkCompileTaskGenerator chunkCompileTaskGenerator = (ChunkCompileTaskGenerator)this.queueChunkUpdates.poll();
         if (chunkCompileTaskGenerator != null) {
            chunkCompileTaskGenerator.finish();
         }
      }
   }

   public boolean runChunkUploads(long l) {
      boolean flag = false;

      long l2;
      do {
         boolean flag2 = false;
         synchronized (this.queueChunkUploads) {
            if (!this.queueChunkUploads.isEmpty()) {
               ((ListenableFutureTask)this.queueChunkUploads.poll()).run();
               flag2 = true;
               flag = true;
            }
         }

         if (l == 0L || !flag2) {
            break;
         }

         l2 = l - System.nanoTime();
      } while (l2 >= 0L);

      return flag;
   }

   public boolean updateChunkLater(RenderChunk renderChunk) {
      renderChunk.getLockCompileTask().lock();

      boolean flag;
      try {
         ChunkCompileTaskGenerator chunkCompileTaskGenerator = renderChunk.makeCompileTaskChunk();
         chunkCompileTaskGenerator.addFinishRunnable(() -> this.queueChunkUpdates.remove(chunkCompileTaskGenerator));
         boolean flag2 = this.queueChunkUpdates.offer(chunkCompileTaskGenerator);
         if (!flag2) {
            chunkCompileTaskGenerator.finish();
         }

         flag = flag2;
      } finally {
         renderChunk.getLockCompileTask().unlock();
      }

      return flag;
   }

   public boolean updateChunkNow(RenderChunk renderChunk) {
      renderChunk.getLockCompileTask().lock();

      boolean flag;
      try {
         ChunkCompileTaskGenerator chunkCompileTaskGenerator = renderChunk.makeCompileTaskChunk();

         try {
            this.renderWorker.processTask(chunkCompileTaskGenerator);
         } catch (InterruptedException interruptedException) {
         }

         flag = true;
      } finally {
         renderChunk.getLockCompileTask().unlock();
      }

      return flag;
   }
}
