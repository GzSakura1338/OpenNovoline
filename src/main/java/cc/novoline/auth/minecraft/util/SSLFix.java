package cc.novoline.auth.minecraft.util;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class SSLFix {
   public static void execute() {
      TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
         public X509Certificate[] getAcceptedIssuers() {
            return null;
         }

         public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
         }

         public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
         }
      }};
      SSLContext sc = null;

      try {
         sc = SSLContext.getInstance("SSL");
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         noSuchAlgorithmException.printStackTrace();
      }

      try {
         sc.init(null, trustAllCerts, new SecureRandom());
      } catch (KeyManagementException keyManagementException) {
         keyManagementException.printStackTrace();
      }

      HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
      HostnameVerifier validHosts = new HostnameVerifier() {
         public boolean verify(String arg0, SSLSession arg1) {
            return true;
         }
      };
      HttpsURLConnection.setDefaultHostnameVerifier(validHosts);
   }
}
