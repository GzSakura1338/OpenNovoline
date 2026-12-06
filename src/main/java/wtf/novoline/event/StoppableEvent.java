package wtf.novoline.event;

public abstract class StoppableEvent implements Event {
   private boolean stopped;

   public boolean isStopped() {
      return this.stopped;
   }

   public void stop() {
      this.stopped = true;
   }
}
