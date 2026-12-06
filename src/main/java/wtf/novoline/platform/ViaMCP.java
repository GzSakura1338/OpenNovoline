package wtf.novoline.platform;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.viaversion.viaversion.ViaManagerImpl;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.data.MappingDataLoader;
import io.netty.channel.EventLoop;
import io.netty.channel.local.LocalEventLoopGroup;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.logging.Logger;
import org.apache.logging.log4j.LogManager;
import wtf.novoline.logging.ViaLoggerAdapter;

public class ViaMCP {
   private static final ViaMCP viaMCP = new ViaMCP();
   public AsyncVersionSlider asyncVersionSlider;
   private static int intValue;
   private String lastServer;
   private final CompletableFuture<Void> completableFuture;
   public static final int NATIVE_VERSION = 47;
   private int version;
   private final Logger logger = new ViaLoggerAdapter(LogManager.getLogger("ViaMCP"));
   private EventLoop eventLoop;
   private File file;
   private ExecutorService executorService;

   public Logger getLogger() {
      return this.logger;
   }

   static {
      handleNumber(0);
   }

   public String getLastServer() {
      return this.lastServer;
   }

   public void setLastServer(String string) {
      this.lastServer = string;
   }

   public void run() {
      this.handleNumber(5, 5, 110, 20);
   }

   public static void handleNumber(int n) {
      intValue = n;
   }

   public void handleNumber(int n, int n2, int n3, int n4) {
      this.asyncVersionSlider = new AsyncVersionSlider(-1, n, n2, Math.max(n3, 110), n4);
   }

   public EventLoop getEventLoop() {
      return this.eventLoop;
   }

   public ExecutorService getExecutorService() {
      return this.executorService;
   }

   public int getVersion() {
      return this.version;
   }

   public void setVersion(int n) {
      this.version = n;
   }

   public File getFile() {
      return this.file;
   }

   public void setFile(File file) {
      this.file = file;
   }

   public CompletableFuture<Void> getCompletableFuture() {
      return this.completableFuture;
   }

   public ViaMCP() {
      this.completableFuture = new CompletableFuture();
   }

   public static ViaMCP getViaMCP() {
      return viaMCP;
   }

   public void start() {
      ThreadFactory threadFactory = new ThreadFactoryBuilder().setDaemon(true).setNameFormat("ViaMCP-%d").build();
      this.executorService = Executors.newFixedThreadPool(8, threadFactory);
      this.eventLoop = new LocalEventLoopGroup(1, threadFactory).next();
      this.eventLoop.submit(this.completableFuture::join);
      this.setVersion(47);
      this.file = new File("ViaMCP");
      boolean flag = false;
      if (this.file.mkdir()) {
         this.getLogger().info("Creating ViaMCP Folder");
      }

      Via.init(ViaManagerImpl.builder().injector(new ViaInjectorImpl()).loader(new ViaPlatformLoaderImpl()).platform(new ViaPlatformImpl(this.file)).build());
      MappingDataLoader.enableMappingsCache();
      ((ViaManagerImpl)Via.getManager()).init();
      new ViaBackwardsPlatformImpl(this.file);
      new ViaRewindPlatformImpl(this.file);
      this.completableFuture.complete(null);
   }
}
