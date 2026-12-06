package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec4b;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class MapData extends WorldSavedData {
   public byte[] colors = new byte[16384];
   public byte dimension;
   private final Map<EntityPlayer, MapData.MapInfo> playersHashMap;
   public byte scale;
   public List<MapData.MapInfo> playersArrayList = Lists.<MapData.MapInfo>newArrayList();
   public Map<String, Vec4b> mapDecorations;
   public int zCenter;
   public int xCenter;

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setByte("dimension", this.dimension);
      nbtTagCompound.setInteger("xCenter", this.xCenter);
      nbtTagCompound.setInteger("zCenter", this.zCenter);
      nbtTagCompound.setByte("scale", this.scale);
      nbtTagCompound.setShort("width", (short)128);
      nbtTagCompound.setShort("height", (short)128);
      nbtTagCompound.setByteArray("colors", this.colors);
   }

   private void updateDecorations(int n, World world, String string, double d, double d2, double d3) {
      int n2 = 1 << this.scale;
      float f = (float)(d - this.xCenter) / n2;
      float f2 = (float)(d2 - this.zCenter) / n2;
      byte b = (byte)(f * 2.0F + 0.5);
      byte b2 = (byte)(f2 * 2.0F + 0.5);
      int n3 = 63;
      byte b3;
      if (f >= -n3 && f2 >= -n3 && f <= n3 && f2 <= n3) {
         d3 += d3 < 0.0 ? -8.0 : 8.0;
         b3 = (byte)(d3 * 16.0 / 360.0);
         if (this.dimension < 0) {
            int n4 = (int)(world.getWorldInfo().getWorldTime() / 10L);
            b3 = (byte)(n4 * n4 * 34187121 + n4 * 121 >> 15 & 15);
         }
      } else {
         if (Math.abs(f) >= 320.0F || Math.abs(f2) >= 320.0F) {
            this.mapDecorations.remove(string);
            return;
         }

         n = 6;
         b3 = 0;
         if (f <= -n3) {
            b = (byte)(n3 * 2 + 2.5);
         }

         if (f2 <= -n3) {
            b2 = (byte)(n3 * 2 + 2.5);
         }

         if (f >= n3) {
            b = (byte)(n3 * 2 + 1);
         }

         if (f2 >= n3) {
            b2 = (byte)(n3 * 2 + 1);
         }
      }

      this.mapDecorations.put(string, new Vec4b((byte)n, b, b2, b3));
   }

   public MapData.MapInfo getMapInfo(EntityPlayer entityPlayer) {
      MapData.MapInfo mapInfo = (MapData.MapInfo)this.playersHashMap.get(entityPlayer);
      if (mapInfo == null) {
         mapInfo = new MapData.MapInfo(entityPlayer);
         this.playersHashMap.put(entityPlayer, mapInfo);
         this.playersArrayList.add(mapInfo);
      }

      return mapInfo;
   }

   public MapData(String mapName) {
      super(mapName);
      this.playersHashMap = Maps.<EntityPlayer, MapData.MapInfo>newHashMap();
      this.mapDecorations = Maps.<String, Vec4b>newLinkedHashMap();
   }

   public void updateVisiblePlayers(EntityPlayer entityPlayer, ItemStack itemStack) {
      if (!this.playersHashMap.containsKey(entityPlayer)) {
         MapData.MapInfo mapInfo = new MapData.MapInfo(entityPlayer);
         this.playersHashMap.put(entityPlayer, mapInfo);
         this.playersArrayList.add(mapInfo);
      }

      if (!entityPlayer.inventory.hasItemStack(itemStack)) {
         this.mapDecorations.remove(entityPlayer.getName());
      }

      for (int i = 0; i < this.playersArrayList.size(); i++) {
         MapData.MapInfo mapInfo2 = (MapData.MapInfo)this.playersArrayList.get(i);
         if (!mapInfo2.entityplayerObj.isDead && (mapInfo2.entityplayerObj.inventory.hasItemStack(itemStack) || itemStack.isOnItemFrame())) {
            if (!itemStack.isOnItemFrame() && mapInfo2.entityplayerObj.dimension == this.dimension) {
               this.updateDecorations(
                  0,
                  mapInfo2.entityplayerObj.worldObj,
                  mapInfo2.entityplayerObj.getName(),
                  mapInfo2.entityplayerObj.posX,
                  mapInfo2.entityplayerObj.posZ,
                  mapInfo2.entityplayerObj.rotationYaw
               );
            }
         } else {
            this.playersHashMap.remove(mapInfo2.entityplayerObj);
            this.playersArrayList.remove(mapInfo2);
         }
      }

      if (itemStack.isOnItemFrame()) {
         EntityItemFrame itemFrame = itemStack.getItemFrame();
         BlockPos hangingPosition = itemFrame.getHangingPosition();
         this.updateDecorations(1, entityPlayer.worldObj, "frame-" + itemFrame.getEntityId(), hangingPosition.getX(), hangingPosition.getZ(), itemFrame.facingDirection.getHorizontalIndex() * 90);
      }

      if (itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("Decorations", 9)) {
         NBTTagList nbtTagList = itemStack.getTagCompound().getTagList("Decorations", 10);

         for (int j = 0; j < nbtTagList.tagCount(); j++) {
            NBTTagCompound nbtTagCompound = nbtTagList.getCompoundTagAt(j);
            if (!this.mapDecorations.containsKey(nbtTagCompound.getString("id"))) {
               this.updateDecorations(
                  nbtTagCompound.getByte("type"), entityPlayer.worldObj, nbtTagCompound.getString("id"), nbtTagCompound.getDouble("x"), nbtTagCompound.getDouble("z"), nbtTagCompound.getDouble("rot")
               );
            }
         }
      }
   }

   public void updateMapData(int n, int n2) {
      super.markDirty();

      for (MapData.MapInfo mapInfo : this.playersArrayList) {
         mapInfo.update(n, n2);
      }
   }

   public Packet getMapPacket(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      MapData.MapInfo mapInfo = (MapData.MapInfo)this.playersHashMap.get(entityPlayer);
      return mapInfo == null ? null : mapInfo.getPacket(itemStack);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.dimension = nbtTagCompound.getByte("dimension");
      this.xCenter = nbtTagCompound.getInteger("xCenter");
      this.zCenter = nbtTagCompound.getInteger("zCenter");
      this.scale = nbtTagCompound.getByte("scale");
      this.scale = (byte)MathHelper.clamp_int(this.scale, 0, 4);
      short s = nbtTagCompound.getShort("width");
      short s2 = nbtTagCompound.getShort("height");
      if (s == 128 && s2 == 128) {
         this.colors = nbtTagCompound.getByteArray("colors");
      } else {
         byte[] bArray = nbtTagCompound.getByteArray("colors");
         this.colors = new byte[16384];
         int n = (128 - s) / 2;
         int n2 = (128 - s2) / 2;

         for (int i = 0; i < s2; i++) {
            int n3 = i + n2;
            if (n3 >= 0 || n3 < 128) {
               for (int j = 0; j < s; j++) {
                  int n4 = j + n;
                  if (n4 >= 0 || n4 < 128) {
                     this.colors[n4 + n3 * 128] = bArray[j + i * s];
                  }
               }
            }
         }
      }
   }

   public void calculateMapCenter(double d, double d2, int n) {
      int n2 = 128 * (1 << n);
      int n3 = MathHelper.floor_double((d + 64.0) / n2);
      int n4 = MathHelper.floor_double((d2 + 64.0) / n2);
      this.xCenter = n3 * n2 + n2 / 2 - 64;
      this.zCenter = n4 * n2 + n2 / 2 - 64;
   }

   public class MapInfo {
      public int mapUpdateTick;
      private int minY;
      private int emptyPacketTick;
      private int maxX;
      private int minX;
      private int maxY;
      private boolean dirty = true;
      public final EntityPlayer entityplayerObj;

      public Packet getPacket(ItemStack itemStack) {
         if (this.dirty) {
            this.dirty = false;
            return new S34PacketMaps(
               itemStack.getMetadata(),
               MapData.this.scale,
               MapData.this.mapDecorations.values(),
               MapData.this.colors,
               this.minX,
               this.minY,
               this.maxX + 1 - this.minX,
               this.maxY + 1 - this.minY
            );
         } else {
            return this.emptyPacketTick++ % 5 == 0
               ? new S34PacketMaps(itemStack.getMetadata(), MapData.this.scale, MapData.this.mapDecorations.values(), MapData.this.colors, 0, 0, 0, 0)
               : null;
         }
      }

      public MapInfo(EntityPlayer entityplayerObj) {
         this.minX = 0;
         this.minY = 0;
         this.maxX = 127;
         this.maxY = 127;
         this.entityplayerObj = entityplayerObj;
      }

      public void update(int n, int n2) {
         if (this.dirty) {
            this.minX = Math.min(this.minX, n);
            this.minY = Math.min(this.minY, n2);
            this.maxX = Math.max(this.maxX, n);
            this.maxY = Math.max(this.maxY, n2);
         } else {
            this.dirty = true;
            this.minX = n;
            this.minY = n2;
            this.maxX = n;
            this.maxY = n2;
         }
      }
   }
}
