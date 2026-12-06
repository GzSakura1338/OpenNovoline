package wtf.novoline.event;

public interface Cancellable {
   void setCancelled(boolean flag);

   boolean isCancelled();
}
