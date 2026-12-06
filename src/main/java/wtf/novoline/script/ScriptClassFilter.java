package wtf.novoline.script;

import org.openjdk.nashorn.api.scripting.ClassFilter;

public class ScriptClassFilter implements ClassFilter {
   public boolean exposeToScripts(String string) {
      return string.compareTo("org.lwjgl.opengl.GL11") == 0;
   }
}
