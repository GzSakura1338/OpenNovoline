package cc.novoline.auth.minecraft.user.preq;

import java.util.Objects;
import java.util.UUID;

public class MinecraftOAuthProfile implements Validatable {
   private UUID id;
   private String name;

   public MinecraftOAuthProfile(UUID id, String name) {
      this.id = id;
      this.name = name;
   }

   public MinecraftOAuthProfile() {
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         MinecraftOAuthProfile that = (MinecraftOAuthProfile)o;
         return Objects.equals(this.id, that.id) && Objects.equals(this.name, that.name);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.id != null ? this.id.hashCode() : 0;
      return 31 * result + (this.name != null ? this.name.hashCode() : 0);
   }

   public UUID getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public String toString() {
      return "MinecraftOAuthProfile{id='" + this.id + '\'' + ", name='" + this.name + '\'' + '}';
   }

   @Override
   public void validate() {
      Validatable.notNull(this.id, "id");
      Validatable.notEmpty(this.name, "name");
   }
}
