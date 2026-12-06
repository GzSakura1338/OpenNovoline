package net.minecraft.client.renderer.chunk;

import wtf.novoline.module.Modules;
import com.google.common.collect.Sets;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RegionRenderCache;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.World;
import net.optifine.BlockPosM;
import net.optifine.reflect.Reflector;
import net.optifine.reflect.ReflectorForge;
import net.optifine.shaders.SVertexBuilder;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.player.Freecam;

public class RenderChunk {
   private static EnumWorldBlockLayer[] ENUM_WORLD_BLOCK_LAYERS = EnumWorldBlockLayer.values();
   private final ReentrantLock lockCompileTask;
   private boolean needsUpdate;
   public static int renderChunksUpdated;
   private BlockPos[] positionOffsets16;
   private BlockPos position;
   private final RenderGlobal renderGlobal;
   private final ReentrantLock lockCompiledChunk;
   public AxisAlignedBB boundingBox;
   private final int index;
   private World world;
   private final VertexBuffer[] vertexBuffers;
   private final Set setTileEntities;
   private EnumWorldBlockLayer[] blockLayersSingle;
   private boolean isMipmaps;
   private final FloatBuffer modelviewMatrix;
   public CompiledChunk compiledChunk = CompiledChunk.DUMMY;
   private int frameIndex;
   private EnumMap mapEnumFacing;
   private boolean renderChunksOffset16Updated;
   private ChunkCompileTaskGenerator compileTask;
   private boolean playerUpdate;

   public BlockPos getPositionOffset16(EnumFacing enumFacing) {
      int index = enumFacing.getIndex();
      BlockPos blockPos = this.positionOffsets16[index];
      if (blockPos == null) {
         blockPos = this.getPosition().offset(enumFacing, 16);
         this.positionOffsets16[index] = blockPos;
      }

      return blockPos;
   }

   public void setPosition(BlockPos blockPos) {
      this.stopCompileTask();
      this.position = blockPos;
      this.boundingBox = new AxisAlignedBB(blockPos, blockPos.add(16, 16, 16));
      this.initModelviewMatrix();

      for (int i = 0; i < this.positionOffsets16.length; i++) {
         this.positionOffsets16[i] = null;
      }
   }

   public boolean isNeedsUpdate() {
      return this.needsUpdate;
   }

   private void preRenderBlocks(WorldRenderer worldRenderer, BlockPos blockPos) {
      worldRenderer.begin(7, DefaultVertexFormats.BLOCK);
      worldRenderer.setTranslation(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
   }

   public RegionRenderCache createRegionRenderCache(World world, BlockPos blockPos, BlockPos blockPos2, int n) {
      return new RegionRenderCache(world, blockPos, blockPos2, n);
   }

   public void finishCompileTask() {
      this.lockCompileTask.lock();

      try {
         if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator.Status.DONE) {
            this.compileTask.finish();
            this.compileTask = null;
         }
      } finally {
         this.lockCompileTask.unlock();
      }
   }

   public RenderChunk(World world, RenderGlobal renderGlobal, BlockPos blockPos, int index) {
      this.lockCompileTask = new ReentrantLock();
      this.lockCompiledChunk = new ReentrantLock();
      this.compileTask = null;
      this.setTileEntities = Sets.newHashSet();
      this.modelviewMatrix = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
      this.vertexBuffers = new VertexBuffer[EnumWorldBlockLayer.values().length];
      this.frameIndex = -1;
      this.needsUpdate = true;
      this.positionOffsets16 = new BlockPos[EnumFacing.VALUES.length];
      this.blockLayersSingle = new EnumWorldBlockLayer[1];
      this.isMipmaps = Config.isMipmaps();
      this.playerUpdate = !Reflector.reflectorMethod27.isActive();
      this.renderChunksOffset16Updated = false;
      this.world = world;
      this.renderGlobal = renderGlobal;
      this.index = index;
      if (!blockPos.equals(this.getPosition())) {
         this.setPosition(blockPos);
      }

      if (OpenGlHelper.useVbo()) {
         for (int i = 0; i < EnumWorldBlockLayer.values().length; i++) {
            this.vertexBuffers[i] = new VertexBuffer(DefaultVertexFormats.BLOCK);
         }
      }
   }

   public void setNeedsUpdate(boolean flag) {
      this.needsUpdate = flag;
      if (this.needsUpdate) {
         if (this.isWorldPlayerUpdate()) {
            this.renderChunksOffset16Updated = true;
         }
      } else {
         this.renderChunksOffset16Updated = false;
      }
   }

   public void resortTransparency(float f, float f2, float f3, ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
      CompiledChunk compiledChunk = chunkCompileTaskGenerator.getCompiledChunk();
      if (compiledChunk.getState() != null && !compiledChunk.isLayerEmpty(EnumWorldBlockLayer.TRANSLUCENT)) {
         WorldRenderer worldRenderer = chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT);
         this.preRenderBlocks(worldRenderer, this.position);
         worldRenderer.setVertexState(compiledChunk.getState());
         this.postRenderBlocks(EnumWorldBlockLayer.TRANSLUCENT, f, f2, f3, worldRenderer, compiledChunk);
      }
   }

   public boolean setFrameIndex(int n) {
      if (this.frameIndex == n) {
         return false;
      } else {
         this.frameIndex = n;
         return true;
      }
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public void multModelviewMatrix() {
      GL11.glMultMatrix(this.modelviewMatrix);
   }

   public BlockPos getBlockPosOffset16(EnumFacing enumFacing) {
      return this.getPositionOffset16(enumFacing);
   }

   private void initModelviewMatrix() {
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      float f = 1.000001F;
      GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
      GL11.glScalef(f, f, f);
      GL11.glTranslatef(8.0F, 8.0F, 8.0F);
      GL11.glGetFloat(2982, this.modelviewMatrix);
      GL11.glPopMatrix();
   }

   public ChunkCompileTaskGenerator makeCompileTaskChunk() {
      this.lockCompileTask.lock();

      ChunkCompileTaskGenerator chunkCompileTaskGenerator;
      try {
         this.finishCompileTask();
         this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator.Type.REBUILD_CHUNK);
         chunkCompileTaskGenerator = this.compileTask;
      } finally {
         this.lockCompileTask.unlock();
      }

      return chunkCompileTaskGenerator;
   }

   public void deleteGlResources() {
      this.stopCompileTask();
      this.world = null;

      for (int i = 0; i < EnumWorldBlockLayer.values().length; i++) {
         if (this.vertexBuffers[i] != null) {
            this.vertexBuffers[i].deleteGlBuffers();
         }
      }
   }

   public ReentrantLock getLockCompileTask() {
      return this.lockCompileTask;
   }

   private void postRenderBlocks(EnumWorldBlockLayer enumWorldBlockLayer, float f, float f2, float f3, WorldRenderer worldRenderer, CompiledChunk compiledChunk) {
      if (enumWorldBlockLayer == EnumWorldBlockLayer.TRANSLUCENT && !compiledChunk.isLayerEmpty(enumWorldBlockLayer)) {
         worldRenderer.sortVertexData(f, f2, f3);
         compiledChunk.setState(worldRenderer.getVertexState());
      }

      worldRenderer.finishDrawing();
   }

   public boolean isPlayerUpdate() {
      return this.renderChunksOffset16Updated;
   }

   public ChunkCompileTaskGenerator makeCompileTaskTransparency() {
      this.lockCompileTask.lock();

      Object object;
      try {
         if (this.compileTask == null || this.compileTask.getStatus() != ChunkCompileTaskGenerator.Status.PENDING) {
            if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator.Status.DONE) {
               this.compileTask.finish();
               this.compileTask = null;
            }

            this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY);
            this.compileTask.setCompiledChunk(this.compiledChunk);
            return this.compileTask;
         }

         Object object2 = null;
         object = object2;
      } finally {
         this.lockCompileTask.unlock();
      }

      return (ChunkCompileTaskGenerator)object;
   }

   private boolean isWorldPlayerUpdate() {
      if (this.world instanceof WorldClient) {
         WorldClient worldClient = (WorldClient)this.world;
         return worldClient.isPlayerUpdate();
      } else {
         return false;
      }
   }

   public void stopCompileTask() {
      this.finishCompileTask();
      this.compiledChunk = CompiledChunk.DUMMY;
   }

   public CompiledChunk getCompiledChunk() {
      return this.compiledChunk;
   }

   public void setCompiledChunk(CompiledChunk compiledChunk) {
      this.lockCompiledChunk.lock();

      try {
         this.compiledChunk = compiledChunk;
      } finally {
         this.lockCompiledChunk.unlock();
      }
   }

   private EnumWorldBlockLayer computeEnumWorldBlockLayer(Block block, EnumWorldBlockLayer enumWorldBlockLayer) {
      if (this.isMipmaps) {
         if (enumWorldBlockLayer == EnumWorldBlockLayer.CUTOUT) {
            if (block instanceof BlockRedstoneWire) {
               return enumWorldBlockLayer;
            }

            if (block instanceof BlockCactus) {
               return enumWorldBlockLayer;
            }

            return EnumWorldBlockLayer.CUTOUT_MIPPED;
         }
      } else if (enumWorldBlockLayer == EnumWorldBlockLayer.CUTOUT_MIPPED) {
         return EnumWorldBlockLayer.CUTOUT;
      }

      return enumWorldBlockLayer;
   }

   public void rebuildChunk(float f, float f2, float f3, ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
      CompiledChunk compiledChunk = new CompiledChunk();
      BlockPos blockPos = this.position;
      BlockPos blockPos2 = blockPos.add(15, 15, 15);
      chunkCompileTaskGenerator.getLock().lock();

      RegionRenderCache regionRenderCache;
      try {
         if (chunkCompileTaskGenerator.getStatus() != ChunkCompileTaskGenerator.Status.COMPILING) {
            return;
         }

         if (this.world == null) {
            return;
         }

         regionRenderCache = this.createRegionRenderCache(this.world, blockPos.add(-1, -1, -1), blockPos2.add(1, 1, 1), 1);
         if (Reflector.reflectorClass39.isActive()) {
            Reflector.createObject2(Reflector.reflectorClass39, this.world, this.position, regionRenderCache);
         }

         chunkCompileTaskGenerator.setCompiledChunk(compiledChunk);
      } finally {
         chunkCompileTaskGenerator.getLock().unlock();
      }

      VisGraph visGraph = new VisGraph();
      HashSet hashSet = Sets.newHashSet();
      if (!regionRenderCache.extendedLevelsInChunkCache()) {
         renderChunksUpdated++;
         boolean[] flagArray = new boolean[ENUM_WORLD_BLOCK_LAYERS.length];
         BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
         Iterator iterator = BlockPosM.getAllInBoxMutable2(blockPos, blockPos2).iterator();
         Reflector.reflectorMethod28.isActive();
         boolean active = Reflector.reflectorMethod21.isActive();
         boolean flag = Reflector.reflectorMethod72.isActive();

         while (iterator.hasNext()) {
            BlockPosM blockPosM = (BlockPosM)iterator.next();
            IBlockState iBlockState = regionRenderCache.getBlockState(blockPosM);
            Block block = iBlockState.getBlock();
            if (block.isOpaqueCube() && !Modules.XRAY.<Module>getModule().isEnabled() && !Freecam.flag) {
               visGraph.setOpaqueCube(blockPosM);
            }

            if (ReflectorForge.checkIBlockState(iBlockState)) {
               TileEntity tileEntity = regionRenderCache.getTileEntity(new BlockPos(blockPosM));
               TileEntitySpecialRenderer tileEntitySpecialRenderer = TileEntityRendererDispatcher.instance.getSpecialRenderer(tileEntity);
               if (tileEntity != null && tileEntitySpecialRenderer != null) {
                  compiledChunk.addTileEntity(tileEntity);
                  if (tileEntitySpecialRenderer.forceTileEntityRender()) {
                     hashSet.add(tileEntity);
                  }
               }
            }

            EnumWorldBlockLayer[] enumWorldBlockLayerArray;
            if (active) {
               enumWorldBlockLayerArray = ENUM_WORLD_BLOCK_LAYERS;
            } else {
               enumWorldBlockLayerArray = this.blockLayersSingle;
               enumWorldBlockLayerArray[0] = block.getBlockLayer();
            }

            for (EnumWorldBlockLayer enumWorldBlockLayer : enumWorldBlockLayerArray) {
               EnumWorldBlockLayer enumWorldBlockLayer2 = enumWorldBlockLayer;
               if (active) {
                  boolean flag3 = Reflector.checkObject(block, Reflector.reflectorMethod21, enumWorldBlockLayer);
                  if (!flag3) {
                     continue;
                  }
               }

               if (flag) {
                  Reflector.handleReflectorMethod(Reflector.reflectorMethod72, enumWorldBlockLayer);
               }

               if (this.playerUpdate) {
                  enumWorldBlockLayer2 = this.computeEnumWorldBlockLayer(block, enumWorldBlockLayer);
               }

               int n = enumWorldBlockLayer2.ordinal();
               if (block.getRenderType() != -1) {
                  WorldRenderer worldRenderer = chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayerId(n);
                  worldRenderer.setBlockLayer(enumWorldBlockLayer2);
                  if (!compiledChunk.isLayerStarted(enumWorldBlockLayer2)) {
                     compiledChunk.setLayerStarted(enumWorldBlockLayer2);
                     this.preRenderBlocks(worldRenderer, blockPos);
                  }

                  flagArray[n] |= blockRendererDispatcher.renderBlock(iBlockState, blockPosM, regionRenderCache, worldRenderer);
               }
            }
         }

         for (EnumWorldBlockLayer enumWorldBlockLayer3 : ENUM_WORLD_BLOCK_LAYERS) {
            if (flagArray[enumWorldBlockLayer3.ordinal()]) {
               compiledChunk.setLayerUsed(enumWorldBlockLayer3);
            }

            if (compiledChunk.isLayerStarted(enumWorldBlockLayer3)) {
               if (Shaders.shaderPackLoaded) {
                  SVertexBuilder.calcNormalChunkLayer(chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(enumWorldBlockLayer3));
               }

               this.postRenderBlocks(enumWorldBlockLayer3, f, f2, f3, chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(enumWorldBlockLayer3), compiledChunk);
            }
         }
      }

      compiledChunk.setVisibility(visGraph.computeVisibility());
      this.lockCompileTask.lock();

      try {
         HashSet hashSet2 = Sets.newHashSet(hashSet);
         HashSet hashSet3 = Sets.newHashSet(this.setTileEntities);
         hashSet2.removeAll(this.setTileEntities);
         hashSet3.removeAll(hashSet);
         this.setTileEntities.clear();
         this.setTileEntities.addAll(hashSet);
         this.renderGlobal.updateTileEntities(hashSet3, hashSet2);
      } finally {
         this.lockCompileTask.unlock();
      }
   }

   public VertexBuffer getVertexBufferByLayer(int n) {
      return this.vertexBuffers[n];
   }
}
