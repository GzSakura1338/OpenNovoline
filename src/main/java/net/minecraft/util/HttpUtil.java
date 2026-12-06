package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class HttpUtil {
   private static final Logger logger = LogManager.getLogger();
   public static final ListeningExecutorService DOWNLOAD_EXECUTOR = MoreExecutors.listeningDecorator(
      Executors.newCachedThreadPool(new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Downloader %d").build())
   );
   private static final AtomicInteger downloadThreadsStarted = new AtomicInteger(0);

   public static String get(URL url) throws IOException {
      HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
      httpURLConnection.setRequestMethod("GET");
      BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
      StringBuilder stringBuilder = new StringBuilder();

      String string;
      while ((string = bufferedReader.readLine()) != null) {
         stringBuilder.append(string);
         stringBuilder.append('\r');
      }

      bufferedReader.close();
      return stringBuilder.toString();
   }

   public static String createText(URL url, Map map) {
      return createText(url, buildPostString(map));
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static int getSuitableLanPort() throws IOException {
      ServerSocket serverSocket = null;
      boolean flag = false /* VF: Semaphore variable */;

      int n;
      try {
         flag = true;
         serverSocket = new ServerSocket(0);
         n = serverSocket.getLocalPort();
         flag = false;
      } finally {
         if (flag) {
            try {
               if (serverSocket != null) {
                  serverSocket.close();
               }
            } catch (IOException ioException) {
            }
         }
      }

      try {
         serverSocket.close();
      } catch (IOException ioException2) {
      }

      return n;
   }

   public static String buildPostString(Map<String, Object> map) {
      StringBuilder stringBuilder = new StringBuilder();

      for (Entry entry : map.entrySet()) {
         if (stringBuilder.length() > 0) {
            stringBuilder.append('&');
         }

         try {
            stringBuilder.append(URLEncoder.encode((String)entry.getKey(), "UTF-8"));
         } catch (UnsupportedEncodingException unsupportedEncodingException) {
            unsupportedEncodingException.printStackTrace();
         }

         if (entry.getValue() != null) {
            stringBuilder.append('=');

            try {
               stringBuilder.append(URLEncoder.encode(entry.getValue().toString(), "UTF-8"));
            } catch (UnsupportedEncodingException unsupportedEncodingException2) {
               unsupportedEncodingException2.printStackTrace();
            }
         }
      }

      return stringBuilder.toString();
   }

   public static ListenableFuture<Object> downloadResourcePack(File file, String string, Map<String, String> map, int n, IProgressUpdate iProgressUpdate, Proxy proxy) {
      return (ListenableFuture<Object>)DOWNLOAD_EXECUTOR.submit((Runnable)(() -> {
         HttpURLConnection httpURLConnection = null;
         InputStream inputStream = null;
         DataOutputStream dataOutputStream = null;
         if (iProgressUpdate != null) {
            iProgressUpdate.resetProgressAndMessage("Downloading Resource Pack");
            iProgressUpdate.displayLoadingString("Making Request...");
         }

         try {
            byte[] bArray = new byte[4096];
            URL url = new URL(string);
            httpURLConnection = (HttpURLConnection)url.openConnection(proxy);
            float f = 0.0F;
            float f2 = map.entrySet().size();

            for (Entry entry : map.entrySet()) {
               httpURLConnection.setRequestProperty((String)entry.getKey(), (String)entry.getValue());
               if (iProgressUpdate != null) {
                  iProgressUpdate.setLoadingProgress((int)(++f / f2 * 100.0F));
               }
            }

            inputStream = httpURLConnection.getInputStream();
            f2 = httpURLConnection.getContentLength();
            int contentLength = httpURLConnection.getContentLength();
            if (iProgressUpdate != null) {
               iProgressUpdate.displayLoadingString(String.format("Downloading file (%.2f MB)...", f2 / 1000.0F / 1000.0F));
            }

            if (file.exists()) {
               long l = file.length();
               if (l == contentLength) {
                  if (iProgressUpdate != null) {
                     iProgressUpdate.setDoneWorking();
                  }

                  return;
               }

               logger.warn("Deleting " + file + " as it does not match what we currently have (" + contentLength + " vs our " + l + ").");
               FileUtils.deleteQuietly(file);
            } else if (file.getParentFile() != null) {
               file.getParentFile().mkdirs();
            }

            dataOutputStream = new DataOutputStream(new FileOutputStream(file));
            if (n > 0 && f2 > n) {
               if (iProgressUpdate != null) {
                  iProgressUpdate.setDoneWorking();
               }

               throw new IOException("Filesize is bigger than maximum allowed (file is " + f + ", limit is " + n + ")");
            }

            while (true) {
               int n3;
               if ((n3 = inputStream.read(bArray)) < 0) {
                  if (iProgressUpdate == null) {
                     return;
                  }

                  iProgressUpdate.setDoneWorking();
                  return;
               }

               f += n3;
               if (iProgressUpdate != null) {
                  iProgressUpdate.setLoadingProgress((int)(f / f2 * 100.0F));
               }

               if (n > 0 && f > n) {
                  if (iProgressUpdate != null) {
                     iProgressUpdate.setDoneWorking();
                  }

                  throw new IOException("Filesize was bigger than maximum allowed (got >= " + f + ", limit was " + n + ")");
               }

               if (Thread.interrupted()) {
                  logger.error("INTERRUPTED");
                  if (iProgressUpdate != null) {
                     iProgressUpdate.setDoneWorking();
                  }
                  break;
               }

               dataOutputStream.write(bArray, 0, n3);
            }
         } catch (Throwable throwable) {
            throwable.printStackTrace();
            if (httpURLConnection != null) {
               InputStream errorStream = httpURLConnection.getErrorStream();

               try {
                  logger.error(IOUtils.toString(errorStream));
               } catch (IOException ioException) {
                  ioException.printStackTrace();
               }
            }

            if (iProgressUpdate != null) {
               iProgressUpdate.setDoneWorking();
               return;
            }

            return;
         } finally {
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(dataOutputStream);
         }
      }));
   }

   private static String createText(URL url, String string) {
      try {
         Proxy proxy = MinecraftServer.getServer() == null ? null : MinecraftServer.getServer().getServerProxy();
         if (proxy == null) {
            proxy = Proxy.NO_PROXY;
         }

         HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection(proxy);
         httpURLConnection.setRequestMethod("POST");
         httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         httpURLConnection.setRequestProperty("Content-Length", "" + string.getBytes().length);
         httpURLConnection.setRequestProperty("Content-Language", "en-US");
         httpURLConnection.setUseCaches(false);
         httpURLConnection.setDoInput(true);
         httpURLConnection.setDoOutput(true);
         DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
         dataOutputStream.writeBytes(string);
         dataOutputStream.flush();
         dataOutputStream.close();
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
         StringBuilder stringBuilder = new StringBuilder();

         String string2;
         while ((string2 = bufferedReader.readLine()) != null) {
            stringBuilder.append(string2);
            stringBuilder.append('\r');
         }

         bufferedReader.close();
         return stringBuilder.toString();
      } catch (Exception exception) {
         return "";
      }
   }
}
