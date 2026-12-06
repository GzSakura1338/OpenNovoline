package com.thealtening.auth;

import java.security.cert.X509Certificate;
import javax.net.ssl.X509TrustManager;

public final class AllTrustingTrustManager implements X509TrustManager {
   public X509Certificate[] getAcceptedIssuers() {
      return null;
   }

   public void checkClientTrusted(X509Certificate[] x509CertificateArray, String string) {
   }

   public void checkServerTrusted(X509Certificate[] x509CertificateArray, String string) {
   }
}
