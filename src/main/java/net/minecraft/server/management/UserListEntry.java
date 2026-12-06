package net.minecraft.server.management;

import com.google.gson.JsonObject;

public class UserListEntry<T> {
   private final T value;

   public UserListEntry(T t) {
      this.value = (T)t;
   }

   public void onSerialization(JsonObject jsonObject) {
   }

   public boolean hasBanExpired() {
      return false;
   }

   public T getValue() {
      return this.value;
   }

   public UserListEntry(T t, JsonObject jsonObject) {
      this.value = (T)t;
   }
}
