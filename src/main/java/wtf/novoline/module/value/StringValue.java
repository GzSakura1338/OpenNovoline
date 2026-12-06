package wtf.novoline.module.value;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StringValue extends Value<String> {
   private List<String> list;

   public boolean checkText3(@Nullable String string) {
      return string == null ? this.value == null : string.equalsIgnoreCase(this.value);
   }

   @NotNull
   public static StringValue createStringValue(@Nullable String string) {
      return new StringValue(string);
   }

   public boolean checkTextArray(@Nullable String... stringArray) {
      return stringArray == null ? this.value == null : Arrays.stream(stringArray).anyMatch(string -> string.equals(this.value));
   }

   @NotNull
   public static StringValue createStringValue() {
      return new StringValue();
   }

   public void setValue(@Nullable String string) {
      if (string != null && !this.checkText(string)) {
         throw new InvalidPropertyException("Unable to set " + string + " as it's unacceptable value: " + string, this);
      } else {
         super.setValue(string);
      }
   }

   public boolean checkText2(@Nullable String string) {
      return string == null ? this.value == null : string.equals(this.value);
   }

   private boolean checkText(@NotNull String string) {
      return this.list != null && !this.list.isEmpty() ? this.list.contains(string) : true;
   }

   public StringValue computeStringValue(@NotNull Collection<String> collection) {
      this.list = new ObjectArrayList<>(collection);
      return this;
   }

   public StringValue computeStringValue(@Nullable Object object) {
      this.setValue(this.getValue() + object);
      return this;
   }

   public StringValue() {
      this("");
   }

   public final StringValue computeStringValue(@NotNull String... stringArray) {
      this.list = new ObjectArrayList<>(stringArray);
      return this;
   }

   public StringValue(@Nullable String object) {
      super(object);
   }

   public List<String> getList() {
      return this.list;
   }
}
