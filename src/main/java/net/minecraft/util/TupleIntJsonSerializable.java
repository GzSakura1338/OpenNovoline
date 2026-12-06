package net.minecraft.util;

public class TupleIntJsonSerializable {
   private IJsonSerializable jsonSerializableValue;
   private int integerValue;

   public void setJsonSerializableValue(IJsonSerializable iJsonSerializable) {
      this.jsonSerializableValue = iJsonSerializable;
   }

   public void setIntegerValue(int n) {
      this.integerValue = n;
   }

   public <T extends IJsonSerializable> T getJsonSerializableValue() {
      return (T)this.jsonSerializableValue;
   }

   public int getIntegerValue() {
      return this.integerValue;
   }
}
