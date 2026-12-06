package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;

public class CompiledChunk {
   public static final CompiledChunk DUMMY = new CompiledChunk() {
      @Override
      public void setLayerStarted(EnumWorldBlockLayer enumWorldBlockLayer) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean isVisible(EnumFacing enumFacing, EnumFacing enumFacing2) {
         return false;
      }

      @Override
      public void setLayerUsed(EnumWorldBlockLayer enumWorldBlockLayer2) {
         throw new UnsupportedOperationException();
      }
   };
   private final List<TileEntity> tileEntities;
   private WorldRenderer.State state;
   private SetVisibility setVisibility;
   private final boolean[] layersUsed = new boolean[EnumWorldBlockLayer.values().length];
   private final boolean[] layersStarted = new boolean[EnumWorldBlockLayer.values().length];
   private boolean empty = true;

   public CompiledChunk() {
      this.tileEntities = Lists.<TileEntity>newArrayList();
      this.setVisibility = new SetVisibility();
   }

   public WorldRenderer.State getState() {
      return this.state;
   }

   public void addTileEntity(TileEntity tileEntity) {
      this.tileEntities.add(tileEntity);
   }

   public void setLayerUsed(EnumWorldBlockLayer enumWorldBlockLayer) {
      this.empty = false;
      this.layersUsed[enumWorldBlockLayer.ordinal()] = true;
   }

   public void setLayerStarted(EnumWorldBlockLayer enumWorldBlockLayer) {
      this.layersStarted[enumWorldBlockLayer.ordinal()] = true;
   }

   public boolean isLayerEmpty(EnumWorldBlockLayer enumWorldBlockLayer) {
      return !this.layersUsed[enumWorldBlockLayer.ordinal()];
   }

   public List<TileEntity> getTileEntities() {
      return this.tileEntities;
   }

   public void setState(WorldRenderer.State state) {
      this.state = state;
   }

   public boolean isLayerStarted(EnumWorldBlockLayer enumWorldBlockLayer) {
      return this.layersStarted[enumWorldBlockLayer.ordinal()];
   }

   public boolean isEmpty() {
      return this.empty;
   }

   public void setVisibility(SetVisibility setVisibility) {
      this.setVisibility = setVisibility;
   }

   public boolean isVisible(EnumFacing enumFacing, EnumFacing enumFacing2) {
      return this.setVisibility.isVisible(enumFacing, enumFacing2);
   }
}
