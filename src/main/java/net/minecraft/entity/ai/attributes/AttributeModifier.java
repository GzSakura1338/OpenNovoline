package net.minecraft.entity.ai.attributes;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.UUID;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.Validate;

public class AttributeModifier {
   private boolean isSaved = true;
   private final double amount;
   private final int operation;
   private final String name;
   private final UUID id;

   public UUID getID() {
      return this.id;
   }

   public AttributeModifier(String string, double amount, int n) {
      this(MathHelper.getRandomUuid(ThreadLocalRandom.current()), string, amount, n);
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         AttributeModifier attributeModifier = (AttributeModifier)object;
         return this.id != null ? this.id.equals(attributeModifier.id) : attributeModifier.id == null;
      } else {
         return false;
      }
   }

   public AttributeModifier(UUID id, String string, double amount, int n) {
      this.id = id;
      this.name = string;
      this.amount = amount;
      this.operation = n;
      Validate.notEmpty(string, "Modifier name cannot be empty");
      Validate.inclusiveBetween(0L, 2L, (long)n, "Invalid operation");
   }

   public String getName() {
      return this.name;
   }

   public boolean isSaved() {
      return this.isSaved;
   }

   public double getAmount() {
      return this.amount;
   }

   public int hashCode() {
      return this.id != null ? this.id.hashCode() : 0;
   }

   public AttributeModifier setSaved(boolean flag) {
      this.isSaved = flag;
      return this;
   }

   public int getOperation() {
      return this.operation;
   }

   public String toString() {
      return "AttributeModifier{amount="
         + this.amount
         + ", operation="
         + this.operation
         + ", name='"
         + this.name
         + '\''
         + ", id="
         + this.id
         + ", serialize="
         + this.isSaved
         + '}';
   }
}
