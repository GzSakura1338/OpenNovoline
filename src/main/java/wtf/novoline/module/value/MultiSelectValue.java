package wtf.novoline.module.value;

import com.google.common.collect.Collections2;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

public final class MultiSelectValue<TypeT> extends Value<List<TypeT>> {
   public List<TypeT> acceptableValues;

   public MultiSelectValue(@Nullable TypeT object, @Nullable TypeT object2, @Nullable TypeT object3) {
      this(new ObjectArrayList<>(Arrays.asList(object, object2, object3)));
      boolean flag = false;
   }

   public MultiSelectValue<TypeT> withAcceptableValues(@NotNull Collection<TypeT> collection) {
      this.acceptableValues = new ObjectArrayList<>(collection);
      return this;
   }

   public boolean add(@Nullable TypeT object) {
      if (this.acceptableValues != null && !this.acceptableValues.contains(object)) {
         return false;
      } else {
         if (this.value == null) {
            this.setValue(new ObjectArrayList<>());
         }

         return this.value.add(object);
      }
   }

   public boolean contains(TypeT typeT) {
      return this.value != null && this.value.contains(typeT);
   }

   public MultiSelectValue() {
      this(new ObjectArrayList<>());
   }

   @SafeVarargs
   public MultiSelectValue(@NotNull TypeT... objectArray) {
      this(new ObjectArrayList<>((TypeT[])objectArray));
   }

   public TypeT get(@Range(from = 0L, to = 2147483647L) int n) {
      return (TypeT)(this.value != null ? this.value.get(n) : null);
   }

   public int size() {
      return this.value != null ? this.value.size() : 0;
   }

   public MultiSelectValue(@Nullable TypeT object, @Nullable TypeT object2) {
      this(new ObjectArrayList<>(Arrays.asList(object, object2)));
      boolean flag = false;
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@Nullable TypeT object, @Nullable TypeT object2) {
      return new MultiSelectValue<>((TypeT)object, (TypeT)object2);
   }

   public MultiSelectValue(@NotNull List<TypeT> object) {
      super(object);
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@NotNull Collection<TypeT> collection) {
      return new MultiSelectValue<>(new ObjectArrayList<>(collection));
   }

   public MultiSelectValue(@NotNull Collection<TypeT> collection) {
      this(new ObjectArrayList<>(collection));
   }

   @SafeVarargs
   public final MultiSelectValue<TypeT> withAcceptableValues(@NotNull TypeT... objectArray) {
      this.acceptableValues = new ObjectArrayList<>((TypeT[])objectArray);
      return this;
   }

   @SafeVarargs
   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@NotNull TypeT... objectArray) {
      return new MultiSelectValue<>((TypeT[])objectArray);
   }

   private boolean areAllAcceptable(@NotNull List<TypeT> list) {
      if (this.acceptableValues != null && !list.isEmpty() && !this.acceptableValues.isEmpty()) {
         for (Object object : list) {
            if (!this.acceptableValues.contains(object)) {
               return false;
            }
         }

         return true;
      } else {
         return true;
      }
   }

   public boolean isEmpty() {
      return this.value == null || this.value.isEmpty();
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@NotNull List<TypeT> list) {
      return new MultiSelectValue<>(list);
   }

   public void setValue(@Nullable List<TypeT> list) {
      if (list != null && !this.areAllAcceptable(list)) {
         System.out.println("VALUES: " + this.getAcceptableValues());
         throw new InvalidPropertyException(
            "Unable to set " + list + " as it contains unacceptable value(s): " + Collections2.<TypeT>filter(list, typeT -> !this.acceptableValues.contains(typeT)), this
         );
      } else {
         super.setValue(list);
      }
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of() {
      return new MultiSelectValue<>();
   }

   public MultiSelectValue(@Nullable TypeT object) {
      this(new ObjectArrayList<>(Collections.singletonList(object)));
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@Nullable TypeT object) {
      return new MultiSelectValue<>((TypeT)object);
   }

   public List<TypeT> getAcceptableValues() {
      return this.acceptableValues;
   }

   @NotNull
   public static <TypeT> MultiSelectValue<TypeT> of(@Nullable TypeT object, @Nullable TypeT object2, @Nullable TypeT object3) {
      return new MultiSelectValue<>((TypeT)object, (TypeT)object2, (TypeT)object3);
   }

   public boolean remove(@Nullable TypeT object) {
      return this.value != null && this.value.remove(object);
   }
}
