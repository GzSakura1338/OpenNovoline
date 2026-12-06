package wtf.novoline.platform;

import com.viaversion.viaversion.api.ViaAPI;
import com.viaversion.viaversion.api.command.ViaCommandSender;
import com.viaversion.viaversion.api.configuration.ConfigurationProvider;
import com.viaversion.viaversion.api.configuration.ViaVersionConfig;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.platform.PlatformTask;
import com.viaversion.viaversion.api.platform.UnsupportedSoftware;
import com.viaversion.viaversion.api.platform.ViaPlatform;
import com.viaversion.viaversion.libs.gson.JsonObject;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.File;
import java.nio.file.Path;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import org.apache.logging.log4j.LogManager;
import wtf.novoline.logging.ViaLoggerAdapter;
import wtf.novoline.viaversion.ViaAPIImpl;

public class ViaPlatformImpl implements ViaPlatform<UUID> {
   private final Logger logger = new ViaLoggerAdapter(LogManager.getLogger("ViaMCP"));
   private final ViaAPI<UUID> viaAPI;
   private final File file;
   private final ViaConfig viaConfig;

   @Override
   public boolean isOldClientsAllowed() {
      return true;
   }

   @Override
   public boolean isPluginEnabled() {
      return true;
   }

   @Override
   public String getPluginVersion() {
      return "4.4.3";
   }

   @Override
   public PlatformTask<?> runSync(Runnable runnable, long l) {
      return new ViaPlatformTask(
         ViaMCP.getViaMCP().getEventLoop().schedule(() -> this.runSync(runnable), l * 50L, TimeUnit.MILLISECONDS).addListener(this.errorLogger())
      );
   }

   @Override
   public Logger getLogger() {
      return this.logger;
   }

   @Override
   public String getPlatformName() {
      return "ViaMCP";
   }

   @Override
   public String getPlatformVersion() {
      return String.valueOf(47);
   }

   @Override
   public ViaAPI<UUID> getApi() {
      return this.viaAPI;
   }

   public ViaPlatformTask runAsync(Runnable runnable) {
      return new ViaPlatformTask(CompletableFuture.runAsync(runnable, ViaMCP.getViaMCP().getExecutorService()).exceptionally(throwable -> {
         if (!(throwable instanceof CancellationException)) {
            throwable.printStackTrace();
         }

         return null;
      }));
   }

   @Override
   public boolean kickPlayer(UUID uuid, String string) {
      return false;
   }

   @Override
   public void onReload() {
      this.logger.info("ViaVersion was reloaded? (How did that happen)");
   }

   @Override
   public void sendMessage(UUID uuid, String string) {
   }

   public ViaPlatformTask runSync(Runnable runnable) {
      return new ViaPlatformTask(ViaMCP.getViaMCP().getEventLoop().submit(runnable).addListener(this.errorLogger()));
   }

   @Override
   public JsonObject getDump() {
      return new JsonObject();
   }

   @Override
   public boolean disconnect(UserConnection userConnection, String string) {
      return ViaPlatform.super.disconnect(userConnection, string);
   }

   @Override
   public boolean isProxy() {
      return ViaPlatform.super.isProxy();
   }

   @Override
   public File getDataFolder() {
      return this.file;
   }

   private <T extends Future<?>> GenericFutureListener<T> errorLogger() {
      return t -> {
         if (!t.isCancelled() && t.cause() != null) {
            t.cause().printStackTrace();
         }
      };
   }

   @Override
   public Collection<UnsupportedSoftware> getUnsupportedSoftwareClasses() {
      return ViaPlatform.super.getUnsupportedSoftwareClasses();
   }

   @Override
   public ViaCommandSender[] getOnlinePlayers() {
      return new ViaCommandSender[0];
   }

   public ViaPlatformImpl(File file) {
      Path path = file.toPath().resolve("ViaVersion");
      this.viaConfig = new ViaConfig(path.resolve("viaversion.yml").toFile());
      this.file = path.toFile();
      this.viaAPI = new ViaAPIImpl();
   }

   @Override
   public ConfigurationProvider getConfigurationProvider() {
      return this.viaConfig;
   }

   @Override
   public ViaVersionConfig getConf() {
      return this.viaConfig;
   }

   @Override
   public PlatformTask<?> runRepeatingSync(Runnable runnable, long l) {
      return new ViaPlatformTask(
         ViaMCP.getViaMCP().getEventLoop().scheduleAtFixedRate(() -> this.runSync(runnable), 0L, l * 50L, TimeUnit.MILLISECONDS).addListener(this.errorLogger())
      );
   }
}
