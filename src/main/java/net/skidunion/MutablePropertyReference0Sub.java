package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.MutablePropertyReference0;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KDeclarationContainer;
import org.jetbrains.annotations.Nullable;

// $VF: synthetic class
@Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 3)
public final class MutablePropertyReference0Sub extends MutablePropertyReference0 {
   @Override
   public KDeclarationContainer getOwner() {
      return Reflection.getOrCreateKotlinClass(PendingRequest.class);
   }

   @Nullable
   @Override
   public Object get() {
      return ((PendingRequest)this.receiver).getThrowable();
   }

   @Override
   public void set(@Nullable Object object) {
      ((PendingRequest)this.receiver).setThrowable((Throwable)object);
   }

   @Override
   public String getSignature() {
      return "getError$client()Ljava/lang/Throwable;";
   }

   @Override
   public String getName() {
      return "error";
   }

   public MutablePropertyReference0Sub(PendingRequest arg0) {
      super(arg0);
   }
}
