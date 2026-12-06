package wtf.novoline.script.api;

import wtf.novoline.event.ScriptApi;
import wtf.novoline.utils.Timer;

public class TimerUtil {
   @ScriptApi
   public ScriptTimer getTimer() {
      return new ScriptTimer(new Timer());
   }
}
