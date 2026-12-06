package wtf.novoline.platform;

import com.viaversion.viaversion.api.platform.PlatformTask;
import java.util.concurrent.Future;

public class ViaPlatformTask implements PlatformTask<Future<?>> {
   private final Future<?> future;

   public ViaPlatformTask(Future<?> future) {
      this.future = future;
   }

   @Override
   public void cancel() {
      this.future.cancel(false);
   }

   public Future<?> getObject() {
      return this.future;
   }
}
