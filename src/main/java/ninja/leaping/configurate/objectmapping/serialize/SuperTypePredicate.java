package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Method;
import java.util.function.Predicate;

public final class SuperTypePredicate implements Predicate<TypeToken<?>> {
   private static final Method METHOD;
   private final TypeToken<?> type;

   public boolean test(TypeToken<?> typeToken) {
      try {
         return (Boolean)METHOD.invoke(this.type, typeToken);
      } catch (Exception exception) {
         exception.printStackTrace();
         return false;
      }
   }

   static {
      Method method;
      try {
         Class[] clazzArray = new Class[]{TypeToken.class};
         method = TypeToken.class.getMethod("isSupertypeOf", clazzArray);
      } catch (NoSuchMethodException noSuchMethodException) {
         try {
            Class[] clazzArray2 = new Class[]{TypeToken.class};
            method = TypeToken.class.getMethod("isAssignableFrom", clazzArray2);
         } catch (NoSuchMethodException noSuchMethodException2) {
            throw new RuntimeException("Unable to get TypeToken#isSupertypeOf or TypeToken#isAssignableFrom method");
         }
      }

      METHOD = method;
   }

   public SuperTypePredicate(TypeToken<?> type) {
      this.type = type;
   }
}
