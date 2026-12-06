package wtf.novoline.script.api;

import wtf.novoline.event.ScriptApi;
import wtf.novoline.utils.Timer;

public class ScriptTimer {
   private Timer timer;

   public ScriptTimer(Timer timer) {
      this.timer = timer;
   }

   @ScriptApi
   public boolean delay(long l) {
      return this.timer.hasElapsed(l);
   }

   @ScriptApi
   public void reset() {
      this.timer.reset();
   }
}
