package wtf.novoline.event;

public abstract class CancellableEvent implements Event, Cancellable {
   private boolean cancelled;

   @ScriptApi
   @Override
   public void setCancelled(boolean flag) {
      this.cancelled = flag;
   }

   @ScriptApi
   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }
}
