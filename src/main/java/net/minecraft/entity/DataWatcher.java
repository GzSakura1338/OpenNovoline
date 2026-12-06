package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Rotations;
import org.apache.commons.lang3.ObjectUtils;

public class DataWatcher {
   private static final Map<Class<?>, Integer> dataTypes = Maps.<Class<?>, Integer>newHashMap();
   private boolean isBlank = true;
   private boolean objectChanged;
   private ReadWriteLock lock;
   private final Entity owner;
   private final Map<Integer, DataWatcher.WatchableObject> watchedObjects = Maps.<Integer, DataWatcher.WatchableObject>newHashMap();

   public <T> void addObject(int n, T t) {
      Integer integer = (Integer)dataTypes.get(t.getClass());
      if (integer == null) {
         throw new IllegalArgumentException("Unknown data type: " + t.getClass());
      } else if (n > 31) {
         throw new IllegalArgumentException("Data value id is too big with " + n + "! (Max is " + 31 + ")");
      } else if (this.watchedObjects.containsKey(n)) {
         throw new IllegalArgumentException("Duplicate id value for " + n + "!");
      } else {
         DataWatcher.WatchableObject watchableObject = new DataWatcher.WatchableObject(integer, n, t);
         this.lock.writeLock().lock();
         this.watchedObjects.put(n, watchableObject);
         this.lock.writeLock().unlock();
         this.isBlank = false;
      }
   }

   public void resetObjectChangedFlag() {
      this.objectChanged = false;
   }

   public void addObjectByDataType(int n, int n2) {
      DataWatcher.WatchableObject watchableObject = new DataWatcher.WatchableObject(n2, n, null);
      this.lock.writeLock().lock();
      this.watchedObjects.put(n, watchableObject);
      this.lock.writeLock().unlock();
      this.isBlank = false;
   }

   public <T> void updateObject(int n, T t) {
      DataWatcher.WatchableObject watchableObject = this.getWatchedObject(n);
      if (ObjectUtils.notEqual(t, watchableObject.getObject())) {
         watchableObject.setObject(t);
         this.owner.onDataWatcherUpdate(n);
         watchableObject.setWatched(true);
         this.objectChanged = true;
      }
   }

   public int getWatchableObjectInt(int n) {
      return (Integer)this.getWatchedObject(n).getObject();
   }

   public boolean getIsBlank() {
      return this.isBlank;
   }

   public void updateWatchedObjectsFromList(List<DataWatcher.WatchableObject> list) {
      this.lock.writeLock().lock();

      for (DataWatcher.WatchableObject watchableObject : list) {
         DataWatcher.WatchableObject watchableObject2 = (DataWatcher.WatchableObject)this.watchedObjects.get(watchableObject.getDataValueId());
         if (watchableObject2 != null) {
            watchableObject2.setObject(watchableObject.getObject());
            this.owner.onDataWatcherUpdate(watchableObject.getDataValueId());
         }
      }

      this.lock.writeLock().unlock();
      this.objectChanged = true;
   }

   public List<DataWatcher.WatchableObject> getChanged() {
      ArrayList arrayList = null;
      if (this.objectChanged) {
         this.lock.readLock().lock();

         for (DataWatcher.WatchableObject watchableObject : this.watchedObjects.values()) {
            if (watchableObject.isWatched()) {
               watchableObject.setWatched(false);
               if (arrayList == null) {
                  arrayList = Lists.newArrayList();
               }

               arrayList.add(watchableObject);
            }
         }

         this.lock.readLock().unlock();
      }

      this.objectChanged = false;
      return arrayList;
   }

   public Rotations getWatchableObjectRotations(int n) {
      return (Rotations)this.getWatchedObject(n).getObject();
   }

   public byte getWatchableObjectByte(int n) {
      return (Byte)this.getWatchedObject(n).getObject();
   }

   private DataWatcher.WatchableObject getWatchedObject(int n) {
      this.lock.readLock().lock();

      DataWatcher.WatchableObject watchableObject;
      try {
         watchableObject = (DataWatcher.WatchableObject)this.watchedObjects.get(n);
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting synched entity data");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Synched entity data");
         crashReportCategory.addCrashSection("Data ID", n);
         throw new ReportedException(crashReport);
      }

      this.lock.readLock().unlock();
      return watchableObject;
   }

   public static List<DataWatcher.WatchableObject> readWatchedListFromPacketBuffer(PacketBuffer packetBuffer) throws IOException {
      ArrayList arrayList = null;

      for (int i = packetBuffer.readByte(); i != 127; i = packetBuffer.readByte()) {
         if (arrayList == null) {
            arrayList = Lists.newArrayList();
         }

         int n = (i & 224) >> 5;
         int n2 = i & 31;
         DataWatcher.WatchableObject watchableObject = null;
         switch (n) {
            case 0:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readByte());
               break;
            case 1:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readShort());
               break;
            case 2:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readInt());
               break;
            case 3:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readFloat());
               break;
            case 4:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readStringFromBuffer(32767));
               break;
            case 5:
               watchableObject = new DataWatcher.WatchableObject(n, n2, packetBuffer.readItemStackFromBuffer());
               break;
            case 6:
               int n3 = packetBuffer.readInt();
               int n4 = packetBuffer.readInt();
               int n5 = packetBuffer.readInt();
               watchableObject = new DataWatcher.WatchableObject(n, n2, new BlockPos(n3, n4, n5));
               break;
            case 7:
               float f = packetBuffer.readFloat();
               float f2 = packetBuffer.readFloat();
               float f3 = packetBuffer.readFloat();
               watchableObject = new DataWatcher.WatchableObject(n, n2, new Rotations(f, f2, f3));
         }

         arrayList.add(watchableObject);
      }

      return arrayList;
   }

   public void writeTo(PacketBuffer packetBuffer) throws IOException {
      this.lock.readLock().lock();

      for (DataWatcher.WatchableObject watchableObject : this.watchedObjects.values()) {
         writeWatchableObjectToPacketBuffer(packetBuffer, watchableObject);
      }

      this.lock.readLock().unlock();
      packetBuffer.writeByte(127);
   }

   private static void writeWatchableObjectToPacketBuffer(PacketBuffer packetBuffer, DataWatcher.WatchableObject watchableObject) throws IOException {
      int n = (watchableObject.getObjectType() << 5 | watchableObject.getDataValueId() & 31) & 0xFF;
      packetBuffer.writeByte(n);
      switch (watchableObject.getObjectType()) {
         case 0:
            packetBuffer.writeByte((Byte)watchableObject.getObject());
            break;
         case 1:
            packetBuffer.writeShort((Short)watchableObject.getObject());
            break;
         case 2:
            packetBuffer.writeInt((Integer)watchableObject.getObject());
            break;
         case 3:
            packetBuffer.writeFloat((Float)watchableObject.getObject());
            break;
         case 4:
            packetBuffer.writeString((String)watchableObject.getObject());
            break;
         case 5:
            ItemStack itemStack = (ItemStack)watchableObject.getObject();
            packetBuffer.computePacketBuffer(itemStack);
            break;
         case 6:
            BlockPos blockPos = (BlockPos)watchableObject.getObject();
            packetBuffer.writeInt(blockPos.getX());
            packetBuffer.writeInt(blockPos.getY());
            packetBuffer.writeInt(blockPos.getZ());
            break;
         case 7:
            Rotations rotations = (Rotations)watchableObject.getObject();
            packetBuffer.writeFloat(rotations.getX());
            packetBuffer.writeFloat(rotations.getY());
            packetBuffer.writeFloat(rotations.getZ());
      }
   }

   public ItemStack getWatchableObjectItemStack(int n) {
      return (ItemStack)this.getWatchedObject(n).getObject();
   }

   static {
      dataTypes.put(Byte.class, 0);
      dataTypes.put(Short.class, 1);
      dataTypes.put(Integer.class, 2);
      dataTypes.put(Float.class, 3);
      dataTypes.put(String.class, 4);
      dataTypes.put(ItemStack.class, 5);
      dataTypes.put(BlockPos.class, 6);
      dataTypes.put(Rotations.class, 7);
   }

   public static void writeWatchedListToPacketBuffer(List<DataWatcher.WatchableObject> list, PacketBuffer packetBuffer) throws IOException {
      if (list != null) {
         for (DataWatcher.WatchableObject watchableObject : list) {
            writeWatchableObjectToPacketBuffer(packetBuffer, watchableObject);
         }
      }

      packetBuffer.writeByte(127);
   }

   public float getWatchableObjectFloat(int n) {
      return (Float)this.getWatchedObject(n).getObject();
   }

   public void setObjectWatched(int n) {
      this.getWatchedObject(n).watched = true;
      this.objectChanged = true;
   }

   public DataWatcher(Entity owner) {
      this.lock = new ReentrantReadWriteLock();
      this.owner = owner;
   }

   public String getWatchableObjectString(int n) {
      return (String)this.getWatchedObject(n).getObject();
   }

   public List<DataWatcher.WatchableObject> getAllWatched() {
      ArrayList arrayList = null;
      this.lock.readLock().lock();

      for (DataWatcher.WatchableObject watchableObject : this.watchedObjects.values()) {
         if (arrayList == null) {
            arrayList = Lists.newArrayList();
         }

         arrayList.add(watchableObject);
      }

      this.lock.readLock().unlock();
      return arrayList;
   }

   public boolean hasObjectChanged() {
      return this.objectChanged;
   }

   public short getWatchableObjectShort(int n) {
      return (Short)this.getWatchedObject(n).getObject();
   }

   public static class WatchableObject {
      private final int dataValueId;
      private boolean watched;
      private Object watchedObject;
      private final int objectType;

      public int getDataValueId() {
         return this.dataValueId;
      }

      public boolean isWatched() {
         return this.watched;
      }

      public int getObjectType() {
         return this.objectType;
      }

      public WatchableObject(int objectType, int dataValueId, Object watchedObject) {
         this.dataValueId = dataValueId;
         this.watchedObject = watchedObject;
         this.objectType = objectType;
         this.watched = true;
      }

      public Object getObject() {
         return this.watchedObject;
      }

      public void setObject(Object object) {
         this.watchedObject = object;
      }

      public void setWatched(boolean flag) {
         this.watched = flag;
      }
   }
}
