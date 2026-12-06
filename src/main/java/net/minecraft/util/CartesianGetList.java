package net.minecraft.util;

import com.google.common.base.Function;
import java.util.Arrays;
import java.util.List;
import cc.novoline.synthetic.CartesianAccess;

public class CartesianGetList<T> implements Function<Object[], List<T>> {
   public List<T> apply(Object[] objectArray) {
      return (List<T>)(List)Arrays.asList(objectArray);
   }

   public CartesianGetList(CartesianAccess cartesianAccess) {
      this();
   }

   private CartesianGetList() {
   }
}
