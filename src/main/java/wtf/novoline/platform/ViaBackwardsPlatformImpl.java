package wtf.novoline.platform;

import com.viaversion.viabackwards.api.ViaBackwardsPlatform;
import java.io.File;
import java.util.logging.Logger;

public class ViaBackwardsPlatformImpl implements ViaBackwardsPlatform {
   private final File file;

   @Override
   public boolean isOutdated() {
      return false;
   }

   @Override
   public File getDataFolder() {
      return new File(this.file, "config.yml");
   }

   @Override
   public Logger getLogger() {
      return ViaMCP.getViaMCP().getLogger();
   }

   public ViaBackwardsPlatformImpl(File file) {
      this.init(this.file = new File(file, "ViaBackwards"));
   }

   @Override
   public void disable() {
   }
}
