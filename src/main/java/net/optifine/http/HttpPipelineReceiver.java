package net.optifine.http;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.LinkedHashMap;
import java.util.Objects;
import net.minecraft.src.Config;

public class HttpPipelineReceiver extends Thread {
   private static final Charset ASCII = Charset.forName("ASCII");
   private HttpPipelineConnection httpPipelineConnection = null;
   private static final char LF = '\n';
   private static final char CR = '\r';

   private HttpResponse readResponse(InputStream inputStream) throws IOException {
      String string = this.readLine(inputStream);
      String[] stringArray = Config.tokenize(string, " ");
      if (stringArray.length < 3) {
         throw new IOException("Invalid status line: " + string);
      } else {
         String string2 = stringArray[0];
         int n = Config.parseInt(stringArray[1], 0);
         string2 = stringArray[2];
         LinkedHashMap linkedHashMap = new LinkedHashMap();

         while (true) {
            String string3 = this.readLine(inputStream);
            if (string3.length() <= 0) {
               byte[] bArray = null;
               String string4 = (String)linkedHashMap.get("Content-Length");
               if (string4 != null) {
                  int n2 = Config.parseInt(string4, -1);
                  if (n2 > 0) {
                     bArray = new byte[n2];
                     this.readFull(bArray, inputStream);
                  }
               } else {
                  String string5 = (String)linkedHashMap.get("Transfer-Encoding");
                  if (Objects.equals(string5, "chunked")) {
                     bArray = this.readContentChunked(inputStream);
                  }
               }

               return new HttpResponse(n, string, linkedHashMap, bArray);
            }

            int n3 = string3.indexOf(":");
            if (n3 > 0) {
               String string6 = string3.substring(0, n3).trim();
               String string7 = string3.substring(n3 + 1).trim();
               linkedHashMap.put(string6, string7);
            }
         }
      }
   }

   private String readLine(InputStream inputStream) throws IOException {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      int n = -1;
      boolean flag = false;

      while (true) {
         int n2 = inputStream.read();
         if (n2 < 0) {
            break;
         }

         byteArrayOutputStream.write(n2);
         if (n == 13 && n2 == 10) {
            flag = true;
            break;
         }

         n = n2;
      }

      byte[] bArray = byteArrayOutputStream.toByteArray();
      String string = new String(bArray, ASCII);
      if (flag) {
         string = string.substring(0, string.length() - 2);
      }

      return string;
   }

   private byte[] readContentChunked(InputStream inputStream) throws IOException {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

      int n;
      do {
         String string = this.readLine(inputStream);
         String[] stringArray = Config.tokenize(string, "; ");
         n = Integer.parseInt(stringArray[0], 16);
         byte[] bArray = new byte[n];
         this.readFull(bArray, inputStream);
         byteArrayOutputStream.write(bArray);
         this.readLine(inputStream);
      } while (n != 0);

      return byteArrayOutputStream.toByteArray();
   }

   public void run() {
      while (!Thread.interrupted()) {
         HttpPipelineRequest httpPipelineRequest = null;

         try {
            httpPipelineRequest = this.httpPipelineConnection.getNextRequestReceive();
            InputStream inputStream = this.httpPipelineConnection.getInputStream();
            HttpResponse httpResponse = this.readResponse(inputStream);
            this.httpPipelineConnection.onResponseReceived(httpPipelineRequest, httpResponse);
         } catch (InterruptedException interruptedException) {
            return;
         } catch (Exception exception) {
            this.httpPipelineConnection.onExceptionReceive(httpPipelineRequest, exception);
         }
      }
   }

   private void readFull(byte[] bArray, InputStream inputStream) throws IOException {
      int n = 0;

      while (n < bArray.length) {
         int n2 = inputStream.read(bArray, n, bArray.length - n);
         if (n2 < 0) {
            throw new EOFException();
         }

         n += n2;
      }
   }

   public HttpPipelineReceiver(HttpPipelineConnection httpPipelineConnection) {
      super("HttpPipelineReceiver");
      this.httpPipelineConnection = httpPipelineConnection;
   }
}
