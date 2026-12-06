package com.thealtening.auth;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class SSLController {
   public static final Logger LOGGER = LogManager.getLogger();
   private static final TrustManager[] ALL_TRUSTING_TRUST_MANAGERS = new TrustManager[]{new AllTrustingTrustManager()};
   private static final HostnameVerifier ALTENING_HOSTNAME_VERIFIER = (string, sslSession) -> {
      String[] stringArray = createTextArray();
      return string.equals("authserver.thealtening.com") || string.equals("sessionserver.thealtening.com");
   };
   private final @NonNull SSLSocketFactory allTrustingFactory;
   private final @NonNull HostnameVerifier originalHostnameVerifier;
   private final @NonNull SSLSocketFactory originalFactory;
   private static String[] textArray;

   public void enableCertificateValidation() {
      createTextArray();
      this.updateCertificateValidation(this.originalFactory, this.originalHostnameVerifier);
   }

   public static void handleTextArray(String[] stringArray) {
      textArray = stringArray;
   }

   private void updateCertificateValidation(@NonNull SSLSocketFactory sslSocketFactory, @NonNull HostnameVerifier hostnameVerifier) {
      HttpsURLConnection.setDefaultSSLSocketFactory(sslSocketFactory);
      HttpsURLConnection.setDefaultHostnameVerifier(hostnameVerifier);
   }

   static {
      String[] stringArray = new String[1];
      handleTextArray(stringArray);
   }

   public SSLController() throws KeyManagementException, NoSuchAlgorithmException {
      SSLContext sslContext = SSLContext.getInstance("SSL");
      sslContext.init(null, ALL_TRUSTING_TRUST_MANAGERS, new SecureRandom());
      createTextArray();
      this.allTrustingFactory = sslContext.getSocketFactory();
      this.originalFactory = HttpsURLConnection.getDefaultSSLSocketFactory();
      this.originalHostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
   }

   public void disableCertificateValidation() {
      this.updateCertificateValidation(this.allTrustingFactory, ALTENING_HOSTNAME_VERIFIER);
   }

   public static String[] createTextArray() {
      return textArray;
   }
}
