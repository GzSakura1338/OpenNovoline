package cc.novoline.synthetic;

import org.openjdk.nashorn.api.scripting.JSObject;

public class JsFunctionCall {
   public static Object call(JSObject jsObject, Object object, Object[] objectArray) {
      return jsObject.call(object, objectArray);
   }
}
