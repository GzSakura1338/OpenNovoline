package net.optifine.util;

import java.lang.ref.WeakReference;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class Workers {
   private static final @NonNull WeakReference<?> WEAK_REFERENCE = new WeakReference(null);

   private Workers() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static <T> WeakReference<T> createWeakReference() {
      return (WeakReference<T>)WEAK_REFERENCE;
   }
}
