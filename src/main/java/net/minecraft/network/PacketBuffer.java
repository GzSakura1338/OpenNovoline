package net.minecraft.network;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.ByteBufProcessor;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.util.UUID;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import org.jetbrains.annotations.Nullable;

public class PacketBuffer extends ByteBuf {
   private final ByteBuf buf;

   @Override
   public int setBytes(int n, ScatteringByteChannel scatteringByteChannel, int n2) throws IOException {
      return this.buf.setBytes(n, scatteringByteChannel, n2);
   }

   @Override
   public ByteBuf setZero(int n, int n2) {
      return this.buf.setZero(n, n2);
   }

   @Override
   public ByteBuf getBytes(int n, ByteBuf byteBuf, int n2, int n3) {
      return this.buf.getBytes(n, byteBuf, n2, n3);
   }

   @Override
   public ByteBuf readBytes(byte[] bArray, int n, int n2) {
      return this.buf.readBytes(bArray, n, n2);
   }

   @Override
   public ByteBuf writerIndex(int n) {
      return this.buf.writerIndex(n);
   }

   public ItemStack readItemStackFromBuffer() throws IOException {
      ItemStack itemStack = null;
      short s = this.readShort();
      if (s >= 0) {
         byte b = this.readByte();
         short s2 = this.readShort();
         itemStack = new ItemStack(Item.getItemById(s), b, s2);
         itemStack.setTagCompound(this.readNBTTagCompoundFromBuffer());
      }

      return itemStack;
   }

   @Override
   public int readUnsignedShort() {
      return this.buf.readUnsignedShort();
   }

   @Override
   public long memoryAddress() {
      return this.buf.memoryAddress();
   }

   @Override
   public ByteBuf clear() {
      return this.buf.clear();
   }

   public PacketBuffer computePacketBuffer(int n) {
      while ((n & -128) != 0) {
         this.writeByte(n & 127 | 128);
         n >>>= 7;
      }

      this.writeByte(n);
      return this;
   }

   @Override
   public ByteBuf capacity(int n) {
      return this.buf.capacity(n);
   }

   @Override
   public ByteBuf readBytes(ByteBuf byteBuf) {
      return this.buf.readBytes(byteBuf);
   }

   @Override
   public int hashCode() {
      return this.buf.hashCode();
   }

   @Override
   public boolean hasArray() {
      return this.buf.hasArray();
   }

   @Override
   public ByteBuf writeBytes(ByteBuf byteBuf, int n, int n2) {
      return this.buf.writeBytes(byteBuf, n, n2);
   }

   public PacketBuffer computePacketBuffer(IChatComponent iChatComponent) throws IOException {
      this.writeString(IChatComponent.Serializer.componentToJson(iChatComponent));
      return this;
   }

   @Override
   public boolean release() {
      return this.buf.release();
   }

   @Override
   public boolean hasMemoryAddress() {
      return this.buf.hasMemoryAddress();
   }

   @Override
   public ByteBuf readBytes(ByteBuffer byteBuffer) {
      return this.buf.readBytes(byteBuffer);
   }

   @Override
   public boolean isWritable() {
      return this.buf.isWritable();
   }

   @Override
   public boolean release(int n) {
      return this.buf.release(n);
   }

   public PacketBuffer computePacketBuffer(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound == null) {
         this.writeByte(0);
      } else {
         try {
            CompressedStreamTools.write(nbtTagCompound, new ByteBufOutputStream(this));
         } catch (IOException ioException) {
            throw new EncoderException(ioException);
         }
      }

      return this;
   }

   @Override
   public ByteBuf writeBytes(ByteBuf byteBuf, int n) {
      return this.buf.writeBytes(byteBuf, n);
   }

   @Override
   public float getFloat(int n) {
      return this.buf.getFloat(n);
   }

   @Override
   public ByteBuf writeZero(int n) {
      return this.buf.writeZero(n);
   }

   @Override
   public int setBytes(int n, InputStream inputStream, int n2) throws IOException {
      return this.buf.setBytes(n, inputStream, n2);
   }

   @Override
   public ByteBuf setByte(int n, int n2) {
      return this.buf.setByte(n, n2);
   }

   @Override
   public ByteBuf retain(int n) {
      return this.buf.retain(n);
   }

   @Override
   public ByteBuf readSlice(int n) {
      return this.buf.readSlice(n);
   }

   @Override
   public int ensureWritable(int n, boolean flag) {
      return this.buf.ensureWritable(n, flag);
   }

   @Override
   public short getUnsignedByte(int n) {
      return this.buf.getUnsignedByte(n);
   }

   @Override
   public ByteBuf setBytes(int n, ByteBuf byteBuf, int n2, int n3) {
      return this.buf.setBytes(n, byteBuf, n2, n3);
   }

   @Override
   public ByteBuf setBytes(int n, byte[] bArray) {
      return this.buf.setBytes(n, bArray);
   }

   @Override
   public boolean isDirect() {
      return this.buf.isDirect();
   }

   @Override
   public ByteBuf ensureWritable(int n) {
      return this.buf.ensureWritable(n);
   }

   public PacketBuffer computePacketBuffer(Enum<?> enumValue) {
      this.computePacketBuffer(enumValue.ordinal());
      return this;
   }

   @Override
   public String toString(Charset charset) {
      return this.buf.toString(charset);
   }

   public PacketBuffer(ByteBuf buf) {
      this.buf = buf;
   }

   @Override
   public ByteBuf getBytes(int n, OutputStream outputStream, int n2) throws IOException {
      return this.buf.getBytes(n, outputStream, n2);
   }

   @Override
   public ByteBuf writeLong(long l) {
      return this.buf.writeLong(l);
   }

   @Override
   public ByteBuf getBytes(int n, ByteBuffer byteBuffer) {
      return this.buf.getBytes(n, byteBuffer);
   }

   @Override
   public int forEachByte(ByteBufProcessor byteBufProcessor) {
      return this.buf.forEachByte(byteBufProcessor);
   }

   @Override
   public int getBytes(int n, GatheringByteChannel gatheringByteChannel, int n2) throws IOException {
      return this.buf.getBytes(n, gatheringByteChannel, n2);
   }

   @Override
   public ByteBuf setChar(int n, int n2) {
      return this.buf.setChar(n, n2);
   }

   @Override
   public ByteBuf setShort(int n, int n2) {
      return this.buf.setShort(n, n2);
   }

   @Override
   public ByteBuf discardSomeReadBytes() {
      return this.buf.discardSomeReadBytes();
   }

   public IChatComponent readChatComponent() throws IOException {
      return IChatComponent.Serializer.jsonToComponent(this.readStringFromBuffer(32767));
   }

   @Override
   public int indexOf(int n, int n2, byte b) {
      return this.buf.indexOf(n, n2, b);
   }

   @Override
   public ByteBuf setMedium(int n, int n2) {
      return this.buf.setMedium(n, n2);
   }

   @Override
   public boolean isReadable(int n) {
      return this.buf.isReadable(n);
   }

   @Override
   public long readLong() {
      return this.buf.readLong();
   }

   @Override
   public ByteBuf duplicate() {
      return this.buf.duplicate();
   }

   @Override
   public int readableBytes() {
      return this.buf.readableBytes();
   }

   @Override
   public ByteBuf writeInt(int n) {
      return this.buf.writeInt(n);
   }

   public String readStringFromBuffer(int n) {
      int n2 = this.readVarIntFromBuffer();
      if (n2 > n * 4) {
         throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + n2 + " > " + n * 4 + ")");
      } else if (n2 < 0) {
         throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
      } else {
         String string = new String(this.readBytes(n2).array(), Charsets.UTF_8);
         if (string.length() > n) {
            throw new DecoderException("The received string length is longer than maximum allowed (" + n2 + " > " + n + ")");
         } else {
            return string;
         }
      }
   }

   @Override
   public ByteBuf getBytes(int n, ByteBuf byteBuf, int n2) {
      return this.buf.getBytes(n, byteBuf, n2);
   }

   @Override
   public boolean isReadable() {
      return this.buf.isReadable();
   }

   @Override
   public ByteBuf writeChar(int n) {
      return this.buf.writeChar(n);
   }

   @Override
   public ByteBuf copy(int n, int n2) {
      return this.buf.copy(n, n2);
   }

   @Override
   public ByteBuffer nioBuffer() {
      return this.buf.nioBuffer();
   }

   @Override
   public ByteBuffer[] nioBuffers() {
      return this.buf.nioBuffers();
   }

   @Override
   public long getUnsignedInt(int n) {
      return this.buf.getUnsignedInt(n);
   }

   @Override
   public ByteBuf setBytes(int n, ByteBuffer byteBuffer) {
      return this.buf.setBytes(n, byteBuffer);
   }

   @Override
   public ByteBuffer internalNioBuffer(int n, int n2) {
      return this.buf.internalNioBuffer(n, n2);
   }

   @Override
   public ByteBuf writeDouble(double d) {
      return this.buf.writeDouble(d);
   }

   @Override
   public int bytesBefore(int n, int n2, byte b) {
      return this.buf.bytesBefore(n, n2, b);
   }

   @Override
   public ByteBuf retain() {
      return this.buf.retain();
   }

   @Override
   public short readShort() {
      return this.buf.readShort();
   }

   @Override
   public int getInt(int n) {
      return this.buf.getInt(n);
   }

   @Override
   public String toString(int n, int n2, Charset charset) {
      return this.buf.toString(n, n2, charset);
   }

   @Override
   public ByteOrder order() {
      return this.buf.order();
   }

   @Override
   public int readMedium() {
      return this.buf.readMedium();
   }

   @Override
   public int compareTo(ByteBuf byteBuf) {
      return this.buf.compareTo(byteBuf);
   }

   public int readVarIntFromBuffer() {
      int n = 0;
      int n2 = 0;

      byte b;
      do {
         b = this.readByte();
         n |= (b & 127) << n2++ * 7;
         if (n2 > 5) {
            throw new RuntimeException("VarInt too big");
         }
      } while ((b & 128) == 128);

      return n;
   }

   @Override
   public ByteBuf writeBytes(ByteBuf byteBuf) {
      return this.buf.writeBytes(byteBuf);
   }

   @Override
   public ByteBuf resetReaderIndex() {
      return this.buf.resetReaderIndex();
   }

   @Override
   public ByteBuf skipBytes(int n) {
      return this.buf.skipBytes(n);
   }

   public UUID readUuid() {
      return new UUID(this.readLong(), this.readLong());
   }

   @Override
   public byte getByte(int n) {
      return this.buf.getByte(n);
   }

   @Override
   public ByteBuf writeByte(int n) {
      return this.buf.writeByte(n);
   }

   @Override
   public ByteBuf unwrap() {
      return this.buf.unwrap();
   }

   @Override
   public ByteBuf slice(int n, int n2) {
      return this.buf.slice(n, n2);
   }

   @Override
   public int capacity() {
      return this.buf.capacity();
   }

   @Override
   public ByteBuf copy() {
      return this.buf.copy();
   }

   @Override
   public int writeBytes(InputStream inputStream, int n) throws IOException {
      return this.buf.writeBytes(inputStream, n);
   }

   @Override
   public int forEachByteDesc(int n, int n2, ByteBufProcessor byteBufProcessor) {
      return this.buf.forEachByteDesc(n, n2, byteBufProcessor);
   }

   @Override
   public int bytesBefore(int n, byte b) {
      return this.buf.bytesBefore(n, b);
   }

   @Nullable
   public NBTTagCompound readNBTTagCompoundFromBuffer() throws IOException {
      int n = this.readerIndex();
      byte b = this.readByte();
      if (b == 0) {
         return null;
      } else {
         this.readerIndex(n);

         try {
            return CompressedStreamTools.read(new ByteBufInputStream(this), new NBTSizeTracker(2097152L));
         } catch (IOException ioException) {
            throw new EncoderException(ioException);
         }
      }
   }

   @Override
   public ByteBuf writeFloat(float f) {
      return this.buf.writeFloat(f);
   }

   @Override
   public ByteBuf readBytes(OutputStream outputStream, int n) throws IOException {
      return this.buf.readBytes(outputStream, n);
   }

   @Override
   public ByteBuf writeShort(int n) {
      return this.buf.writeShort(n);
   }

   @Override
   public ByteBuf writeBoolean(boolean flag) {
      return this.buf.writeBoolean(flag);
   }

   @Override
   public int readUnsignedMedium() {
      return this.buf.readUnsignedMedium();
   }

   @Override
   public ByteBuf setLong(int n, long l) {
      return this.buf.setLong(n, l);
   }

   @Override
   public ByteBuf setBytes(int n, byte[] bArray, int n2, int n3) {
      return this.buf.setBytes(n, bArray, n2, n3);
   }

   @Override
   public int writableBytes() {
      return this.buf.writableBytes();
   }

   @Override
   public ByteBuf discardReadBytes() {
      return this.buf.discardReadBytes();
   }

   @Override
   public double readDouble() {
      return this.buf.readDouble();
   }

   @Override
   public short readUnsignedByte() {
      return this.buf.readUnsignedByte();
   }

   @Override
   public int getUnsignedShort(int n) {
      return this.buf.getUnsignedShort(n);
   }

   @Override
   public char readChar() {
      return this.buf.readChar();
   }

   @Override
   public int getUnsignedMedium(int n) {
      return this.buf.getUnsignedMedium(n);
   }

   @Override
   public int getMedium(int n) {
      return this.buf.getMedium(n);
   }

   @Override
   public ByteBufAllocator alloc() {
      return this.buf.alloc();
   }

   @Override
   public boolean equals(Object object) {
      return this.buf.equals(object);
   }

   @Override
   public ByteBuf readBytes(int n) {
      return this.buf.readBytes(n);
   }

   @Override
   public int bytesBefore(byte b) {
      return this.buf.bytesBefore(b);
   }

   @Override
   public int refCnt() {
      return this.buf.refCnt();
   }

   @Override
   public ByteBuf setFloat(int n, float f) {
      return this.buf.setFloat(n, f);
   }

   @Override
   public ByteBuffer nioBuffer(int n, int n2) {
      return this.buf.nioBuffer(n, n2);
   }

   @Override
   public ByteBuf setBytes(int n, ByteBuf byteBuf) {
      return this.buf.setBytes(n, byteBuf);
   }

   public static int getVarIntSize(int n) {
      for (int i = 1; i < 5; i++) {
         if ((n & -1 << i * 7) == 0) {
            return i;
         }
      }

      return 5;
   }

   @Override
   public boolean getBoolean(int n) {
      return this.buf.getBoolean(n);
   }

   @Override
   public ByteBuf setIndex(int n, int n2) {
      return this.buf.setIndex(n, n2);
   }

   @Override
   public ByteBuf order(ByteOrder byteOrder) {
      return this.buf.order(byteOrder);
   }

   @Override
   public int forEachByteDesc(ByteBufProcessor byteBufProcessor) {
      return this.buf.forEachByteDesc(byteBufProcessor);
   }

   @Override
   public int readerIndex() {
      return this.buf.readerIndex();
   }

   public BlockPos readBlockPos() {
      return BlockPos.fromLong(this.readLong());
   }

   @Override
   public ByteBuf setDouble(int n, double d) {
      return this.buf.setDouble(n, d);
   }

   @Override
   public int maxWritableBytes() {
      return this.buf.maxWritableBytes();
   }

   @Override
   public ByteBuf writeMedium(int n) {
      return this.buf.writeMedium(n);
   }

   @Override
   public ByteBuf getBytes(int n, ByteBuf byteBuf) {
      return this.buf.getBytes(n, byteBuf);
   }

   public PacketBuffer computePacketBuffer(ItemStack itemStack) {
      if (itemStack == null) {
         this.writeShort(-1);
      } else {
         this.writeShort(Item.getIdFromItem(itemStack.getItem()));
         this.writeByte(itemStack.stackSize);
         this.writeShort(itemStack.getMetadata());
         NBTTagCompound nbtTagCompound = null;
         if (itemStack.getItem().isDamageable() || itemStack.getItem().getShareTag()) {
            nbtTagCompound = itemStack.getTagCompound();
         }

         this.computePacketBuffer(nbtTagCompound);
      }

      return this;
   }

   @Override
   public ByteBuf slice() {
      return this.buf.slice();
   }

   public PacketBuffer computePacketBuffer(long l) {
      while ((l & -128L) != 0L) {
         this.writeByte((int)(l & 127L) | 128);
         l >>>= 7;
      }

      this.writeByte((int)l);
      return this;
   }

   @Override
   public int arrayOffset() {
      return this.buf.arrayOffset();
   }

   @Override
   public long readUnsignedInt() {
      return this.buf.readUnsignedInt();
   }

   @Override
   public String toString() {
      return this.buf.toString();
   }

   @Override
   public int forEachByte(int n, int n2, ByteBufProcessor byteBufProcessor) {
      return this.buf.forEachByte(n, n2, byteBufProcessor);
   }

   public PacketBuffer writeString(String string) {
      byte[] bArray = string.getBytes(Charsets.UTF_8);
      if (bArray.length > 32767) {
         throw new EncoderException("String too big (was " + bArray.length + " bytes encoded, max " + 32767 + ")");
      } else {
         this.computePacketBuffer(bArray.length);
         this.writeBytes(bArray);
         return this;
      }
   }

   @Override
   public ByteBuffer[] nioBuffers(int n, int n2) {
      return this.buf.nioBuffers(n, n2);
   }

   @Override
   public ByteBuf writeBytes(byte[] bArray) {
      return this.buf.writeBytes(bArray);
   }

   @Override
   public double getDouble(int n) {
      return this.buf.getDouble(n);
   }

   @Override
   public ByteBuf resetWriterIndex() {
      return this.buf.resetWriterIndex();
   }

   @Override
   public int nioBufferCount() {
      return this.buf.nioBufferCount();
   }

   @Override
   public ByteBuf setBoolean(int n, boolean flag) {
      return this.buf.setBoolean(n, flag);
   }

   public PacketBuffer computePacketBuffer(BlockPos blockPos) {
      this.writeLong(blockPos.toLong());
      return this;
   }

   @Override
   public int readBytes(GatheringByteChannel gatheringByteChannel, int n) throws IOException {
      return this.buf.readBytes(gatheringByteChannel, n);
   }

   @Override
   public int readInt() {
      return this.buf.readInt();
   }

   public <T extends Enum<T>> T readEnumValue(Class<T> clazz) {
      return (T)clazz.getEnumConstants()[this.readVarIntFromBuffer()];
   }

   @Override
   public ByteBuf writeBytes(ByteBuffer byteBuffer) {
      return this.buf.writeBytes(byteBuffer);
   }

   @Override
   public ByteBuf markReaderIndex() {
      return this.buf.markReaderIndex();
   }

   @Override
   public ByteBuf getBytes(int n, byte[] bArray) {
      return this.buf.getBytes(n, bArray);
   }

   @Override
   public byte readByte() {
      return this.buf.readByte();
   }

   @Override
   public ByteBuf writeBytes(byte[] bArray, int n, int n2) {
      return this.buf.writeBytes(bArray, n, n2);
   }

   @Override
   public byte[] array() {
      return this.buf.array();
   }

   @Override
   public ByteBuf readBytes(ByteBuf byteBuf, int n) {
      return this.buf.readBytes(byteBuf, n);
   }

   @Override
   public ByteBuf getBytes(int n, byte[] bArray, int n2, int n3) {
      return this.buf.getBytes(n, bArray, n2, n3);
   }

   public long readVarLong() {
      long l = 0L;
      int n = 0;

      byte b;
      do {
         b = this.readByte();
         l |= (long)(b & 127) << n++ * 7;
         if (n > 10) {
            throw new RuntimeException("VarLong too big");
         }
      } while ((b & 128) == 128);

      return l;
   }

   @Override
   public short getShort(int n) {
      return this.buf.getShort(n);
   }

   @Override
   public int writeBytes(ScatteringByteChannel scatteringByteChannel, int n) throws IOException {
      return this.buf.writeBytes(scatteringByteChannel, n);
   }

   public void writeByteArray(byte[] bArray) {
      this.computePacketBuffer(bArray.length);
      this.writeBytes(bArray);
   }

   @Override
   public char getChar(int n) {
      return this.buf.getChar(n);
   }

   @Override
   public float readFloat() {
      return this.buf.readFloat();
   }

   @Override
   public ByteBuf setInt(int n, int n2) {
      return this.buf.setInt(n, n2);
   }

   @Override
   public int writerIndex() {
      return this.buf.writerIndex();
   }

   public PacketBuffer computePacketBuffer(UUID uuid) {
      this.writeLong(uuid.getMostSignificantBits());
      this.writeLong(uuid.getLeastSignificantBits());
      return this;
   }

   @Override
   public long getLong(int n) {
      return this.buf.getLong(n);
   }

   @Override
   public ByteBuf readerIndex(int n) {
      return this.buf.readerIndex(n);
   }

   @Override
   public boolean readBoolean() {
      return this.buf.readBoolean();
   }

   @Override
   public ByteBuf setBytes(int n, ByteBuf byteBuf, int n2) {
      return this.buf.setBytes(n, byteBuf, n2);
   }

   @Override
   public boolean isWritable(int n) {
      return this.buf.isWritable(n);
   }

   public byte[] readByteArray() {
      byte[] bArray = new byte[this.readVarIntFromBuffer()];
      this.readBytes(bArray);
      return bArray;
   }

   @Override
   public ByteBuf markWriterIndex() {
      return this.buf.markWriterIndex();
   }

   @Override
   public int maxCapacity() {
      return this.buf.maxCapacity();
   }

   @Override
   public ByteBuf readBytes(byte[] bArray) {
      return this.buf.readBytes(bArray);
   }

   @Override
   public ByteBuf readBytes(ByteBuf byteBuf, int n, int n2) {
      return this.buf.readBytes(byteBuf, n, n2);
   }
}
