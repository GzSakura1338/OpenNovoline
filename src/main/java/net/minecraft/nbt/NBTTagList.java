package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NBTTagList extends NBTBase {
   private static final Logger LOGGER = LogManager.getLogger();
   private byte tagType;
   private List<NBTBase> tagList = Lists.<NBTBase>newArrayList();

   public String getStringTagAt(int n) {
      if (n >= 0 && n < this.tagList.size()) {
         NBTBase nbtBase = (NBTBase)this.tagList.get(n);
         return nbtBase.getId() == 8 ? nbtBase.getString() : nbtBase.toString();
      } else {
         return "";
      }
   }

   public void set(int n, NBTBase nbtBase) {
      if (nbtBase.getId() == 0) {
         LOGGER.warn("Invalid TagEnd added to ListTag");
      } else if (n >= 0 && n < this.tagList.size()) {
         if (this.tagType == 0) {
            this.tagType = nbtBase.getId();
         } else if (this.tagType != nbtBase.getId()) {
            LOGGER.warn("Adding mismatching tag types to tag list");
            return;
         }

         this.tagList.set(n, nbtBase);
      } else {
         LOGGER.warn("index out of bounds to set tag in tag list");
      }
   }

   public float getFloatAt(int n) {
      if (n >= 0 && n < this.tagList.size()) {
         NBTBase nbtBase = (NBTBase)this.tagList.get(n);
         return nbtBase.getId() == 5 ? ((NBTTagFloat)nbtBase).getFloat() : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public void appendTag(NBTBase nbtBase) {
      if (nbtBase.getId() == 0) {
         LOGGER.warn("Invalid TagEnd added to ListTag");
      } else {
         if (this.tagType == 0) {
            this.tagType = nbtBase.getId();
         } else if (this.tagType != nbtBase.getId()) {
            LOGGER.warn("Adding mismatching tag types to tag list");
            return;
         }

         this.tagList.add(nbtBase);
      }
   }

   public NBTBase removeTag(int n) {
      return (NBTBase)this.tagList.remove(n);
   }

   @Override
   public NBTBase copy() {
      NBTTagList nbtTagList = new NBTTagList();
      nbtTagList.tagType = this.tagType;

      for (NBTBase nbtBase : this.tagList) {
         NBTBase nbtBase2 = nbtBase.copy();
         nbtTagList.tagList.add(nbtBase2);
      }

      return nbtTagList;
   }

   public NBTTagCompound getCompoundTagAt(int n) {
      if (n >= 0 && n < this.tagList.size()) {
         NBTBase nbtBase = (NBTBase)this.tagList.get(n);
         return nbtBase.getId() == 10 ? (NBTTagCompound)nbtBase : new NBTTagCompound();
      } else {
         return new NBTTagCompound();
      }
   }

   @Override
   public boolean equals(Object object) {
      if (super.equals(object)) {
         NBTTagList nbtTagList = (NBTTagList)object;
         if (this.tagType == nbtTagList.tagType) {
            return this.tagList.equals(nbtTagList.tagList);
         }
      }

      return false;
   }

   public int[] getIntArrayAt(int n) {
      if (n >= 0 && n < this.tagList.size()) {
         NBTBase nbtBase = (NBTBase)this.tagList.get(n);
         return nbtBase.getId() == 11 ? ((NBTTagIntArray)nbtBase).getIntArray() : new int[0];
      } else {
         return new int[0];
      }
   }

   @Override
   public String toString() {
      StringBuilder stringBuilder = new StringBuilder("[");

      for (int i = 0; i < this.tagList.size(); i++) {
         if (i != 0) {
            stringBuilder.append(',');
         }

         stringBuilder.append(i).append(':').append(this.tagList.get(i));
      }

      return stringBuilder.append(']').toString();
   }

   @Override
   public byte getId() {
      return 9;
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.tagList.hashCode();
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(296L);
      if (n > 512) {
         throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
      } else {
         this.tagType = dataInput.readByte();
         int n2 = dataInput.readInt();
         if (this.tagType == 0 && n2 > 0) {
            throw new RuntimeException("Missing type on ListTag");
         } else {
            nbtSizeTracker.read(32L * n2);
            this.tagList = Lists.<NBTBase>newArrayListWithCapacity(n2);

            for (int i = 0; i < n2; i++) {
               NBTBase nbtBase = NBTBase.createNewByType(this.tagType);
               nbtBase.read(dataInput, n + 1, nbtSizeTracker);
               this.tagList.add(nbtBase);
            }
         }
      }
   }

   @Override
   public boolean hasNoTags() {
      return this.tagList.isEmpty();
   }

   public double getDoubleAt(int n) {
      if (n >= 0 && n < this.tagList.size()) {
         NBTBase nbtBase = (NBTBase)this.tagList.get(n);
         return nbtBase.getId() == 6 ? ((NBTTagDouble)nbtBase).getDouble() : 0.0;
      } else {
         return 0.0;
      }
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      if (!this.tagList.isEmpty()) {
         this.tagType = ((NBTBase)this.tagList.get(0)).getId();
      } else {
         this.tagType = 0;
      }

      dataOutput.writeByte(this.tagType);
      dataOutput.writeInt(this.tagList.size());

      for (NBTBase nbtBase : this.tagList) {
         nbtBase.write(dataOutput);
      }
   }

   public int tagCount() {
      return this.tagList.size();
   }

   public NBTBase get(int n) {
      return (NBTBase)(n >= 0 && n < this.tagList.size() ? (NBTBase)this.tagList.get(n) : new NBTTagEnd());
   }

   public NBTTagList() {
      this.tagType = 0;
   }

   public int getTagType() {
      return this.tagType;
   }
}
