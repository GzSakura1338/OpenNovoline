package net.skidunion;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0004\n\u0000\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\f\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\n\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0012H\u0016J\b\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u000eH\u0016J\b\u0010\u0018\u001a\u00020\u0003H\u0016J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u001d",
   d2 = {
         "Lnet/skidunion/aL;",
         "",
         "a",
         "",
         "(J)V",
         "a",
         "()J",
         "f",
         "a",
         "equals",
         "",
         "other",
         "",
         "hashCode",
         "",
         "e",
         "",
         "b",
         "",
         "h",
         "",
         "c",
         "",
         "g",
         "d",
         "i",
         "",
         "toString",
         "",
         "client"
   }
)
public final class MongoDBLong extends Number {
   @Expose
   @SerializedName("$numberLong")
   private final long value;

   public long getValue() {
      return this.value;
   }

   @NotNull
   public final MongoDBLong computeMongoDBLong(long l) {
      return new MongoDBLong(l);
   }

   public boolean equals(@Nullable Object object) {
      if (this != object) {
         if (object instanceof MongoDBLong) {
            MongoDBLong mongoDBLong = (MongoDBLong)object;
            if (this.value == mongoDBLong.value) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public double getAmount2() {
      return this.value;
   }

   @NotNull
   public String toString() {
      return "MongoDBLong(value=" + this.value + ")";
   }

   public float getAmount() {
      return (float)this.value;
   }

   @Override
   public int intValue() {
      return this.getNumber5();
   }

   @Override
   public long longValue() {
      return this.value;
   }

   @Override
   public float floatValue() {
      return this.getAmount();
   }

   @Override
   public double doubleValue() {
      return this.getAmount2();
   }

   public MongoDBLong(long value) {
      this.value = value;
   }

   public int hashCode() {
      return Long.hashCode(this.value);
   }

   public short getNumber6() {
      return (short)this.value;
   }

   public byte getNumber3() {
      return (byte)this.value;
   }

   public final long getValue2() {
      return this.value;
   }

   public int getNumber5() {
      return (int)this.value;
   }

   public char getChar() {
      return (char)this.value;
   }

   public final long getValue3() {
      return this.value;
   }
}
