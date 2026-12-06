package cc.novoline.auth.minecraft.user;

import java.util.UUID;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public abstract class User {
   public abstract String getUsername();

   public abstract String getDisplayName();

   public abstract UUID getUUID();

   public abstract String getType();

   protected abstract boolean equals(User user);

   public abstract int hashCode();

   public abstract LoginCredentials getLoginCredentials();

   public boolean equals(Object obj) {
      if (!(obj instanceof User)) {
         return false;
      } else {
         User user = (User)obj;
         return this.getType().equals(user.getType()) && this.equals(user);
      }
   }

   protected ToStringBuilder toStringBuilder() {
      return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
         .append("username", this.getUsername())
         .append("displayName", this.getDisplayName())
         .append("uuid", this.getUUID())
         .append("type", this.getType());
   }

   public final String toString() {
      return this.toStringBuilder().build();
   }
}
