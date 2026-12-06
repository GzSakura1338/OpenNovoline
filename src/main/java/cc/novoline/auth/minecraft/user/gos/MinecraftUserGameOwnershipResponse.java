package cc.novoline.auth.minecraft.user.gos;

import cc.novoline.auth.minecraft.user.preq.Validatable;
import java.util.List;
import java.util.Objects;

public class MinecraftUserGameOwnershipResponse implements Validatable {
   private List<MinecraftUserGameOwnershipResponse.Item> items;

   public MinecraftUserGameOwnershipResponse(List<MinecraftUserGameOwnershipResponse.Item> items) {
      this.items = items;
   }

   public MinecraftUserGameOwnershipResponse() {
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         MinecraftUserGameOwnershipResponse that = (MinecraftUserGameOwnershipResponse)o;
         return Objects.equals(this.items, that.items);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.items != null ? this.items.hashCode() : 0;
   }

   public List<MinecraftUserGameOwnershipResponse.Item> getItems() {
      return this.items;
   }

   @Override
   public void validate() {
      Validatable.notNull(this.items, "items");

      for (MinecraftUserGameOwnershipResponse.Item item : this.items) {
         item.validate();
      }
   }

   public String toString() {
      return "MinecraftUserGameOwnershipResponse{items=" + this.items + '}';
   }

   public static class Item implements Validatable {
      private String name;
      private String signature;

      public String getName() {
         return this.name;
      }

      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            MinecraftUserGameOwnershipResponse.Item item = (MinecraftUserGameOwnershipResponse.Item)o;
            return this.name.equals(item.name) && this.signature.equals(item.signature);
         } else {
            return false;
         }
      }

      public int hashCode() {
         int result = this.name.hashCode();
         return 31 * result + this.signature.hashCode();
      }

      public String toString() {
         return "Item{name='" + this.name + '\'' + ", signature='" + this.signature + '\'' + '}';
      }

      @Override
      public void validate() {
         Validatable.notEmpty(this.name, "name");
         Validatable.notEmpty(this.signature, "signature");
      }
   }
}
