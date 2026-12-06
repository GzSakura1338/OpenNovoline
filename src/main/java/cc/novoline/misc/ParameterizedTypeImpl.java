package cc.novoline.misc;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public final class ParameterizedTypeImpl implements ParameterizedType {
   public Type getOwnerType() {
      return null;
   }

   public Type getRawType() {
      return List.class;
   }

   public Type[] getActualTypeArguments() {
      return new Type[]{String.class};
   }
}
