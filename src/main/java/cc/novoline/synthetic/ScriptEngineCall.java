package cc.novoline.synthetic;

import javax.script.ScriptEngine;
import org.openjdk.nashorn.api.scripting.ClassFilter;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

public class ScriptEngineCall {
   public static ScriptEngine getScriptEngine(NashornScriptEngineFactory nashornScriptEngineFactory, ClassFilter classFilter) {
      return nashornScriptEngineFactory.getScriptEngine(classFilter);
   }
}
