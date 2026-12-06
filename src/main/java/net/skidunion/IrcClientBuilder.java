package net.skidunion;

import java.io.InputStream;
import java.net.URI;
import java.security.KeyStore;
import javax.net.SocketFactory;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\t\u001a\u00020\u00002\u0006\u0010\n\u001a\u00020\u000bJ\u001f\u0010\f\u001a\u00020\u00002\u0012\u0010\n\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\r\"\u00020\u000b¢\u0006\u0002\u0010\u000eJ\u0006\u0010\u000f\u001a\u00020\u0006J\u001e\u0010\u0010\u001a\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00122\u0006\u0010\u0014\u001a\u00020\u0012J\u0010\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0012H\u0002J \u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00122\u0006\u0010\u0014\u001a\u00020\u0012H\u0002J\u000e\u0010\u001a\u001a\u00020\u00002\u0006\u0010\u001b\u001a\u00020\u001cJ\u000e\u0010\u001d\u001a\u00020\u00002\u0006\u0010\u001e\u001a\u00020\u0012J\u000e\u0010\u001f\u001a\u00020\u00002\u0006\u0010 \u001a\u00020\u0012R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\b¨\u0006\u0005",
   d2 = {
         "Lnet/skidunion/T;",
         "",
         "serverURI",
         "Ljava/net/URI;",
         "(Ljava/net/URI;)V",
         "a",
         "Lnet/skidunion/S;",
         "b",
         "()Lnet/skidunion/S;",
         "a",
         "listener",
         "Lnet/skidunion/aj;",
         "a",
         "",
         "([Lnet/skidunion/aj;)Lnet/skidunion/T;",
         "a",
         "b",
         "keyStoreResourcePath",
         "",
         "storePassword",
         "keyPassword",
         "b",
         "Ljava/io/InputStream;",
         "resourcePath",
         "a",
         "Ljavax/net/SocketFactory;",
         "a",
         "hashFunction",
         "Lnet/skidunion/aA;",
         "a",
         "secret",
         "c",
         "token"
   }
)
public final class IrcClientBuilder {
   @NotNull
   private final IrcClient ircClient;

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder(@NotNull IrcEventListener... listener) {
      Intrinsics.checkParameterIsNotNull(listener, "listener");

      for (IrcEventListener hasValue2 : listener) {
         this.ircClient.getIrcEventBus().setIrcEventListener(hasValue2);
      }

      return this;
   }

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder2(@NotNull String token) {
      Intrinsics.checkParameterIsNotNull(token, "token");
      this.ircClient.setText(token);
      return this;
   }

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder(@NotNull HashFunction hashFunction) {
      Intrinsics.checkParameterIsNotNull(hashFunction, "hashFunction");
      this.ircClient.setHashFunction(hashFunction);
      return this;
   }

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder(@NotNull String secret) {
      Intrinsics.checkParameterIsNotNull(secret, "secret");
      this.ircClient.setText2(secret);
      return this;
   }

   private final SocketFactory computeSocketFactory(String string, String string2, String string3) {
      try {
         return this.loadSocketFactory(string, string2, string3);
      } catch (java.io.IOException | java.security.GeneralSecurityException object) {
         throw wtf.novoline.utils.Exceptions.rethrow(object);
      }
   }

   private final SocketFactory loadSocketFactory(String string, String string2, String string3) throws java.io.IOException, java.security.GeneralSecurityException {
      KeyStore keyStore = KeyStore.getInstance("JKS");
      InputStream inputStream = this.computeInputStream(string);
      if (string2 == null) {
         throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
      } else {
         char[] cArray = string2.toCharArray();
         Intrinsics.checkExpressionValueIsNotNull(cArray, "(this as java.lang.String).toCharArray()");
         char[] cArray2 = cArray;
         keyStore.load(inputStream, cArray2);
         KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509");
         if (string3 == null) {
            throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
         } else {
            cArray = string3.toCharArray();
            Intrinsics.checkExpressionValueIsNotNull(cArray, "(this as java.lang.String).toCharArray()");
            char[] cArray3 = cArray;
            keyManagerFactory.init(keyStore, cArray3);
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance("SunX509");
            trustManagerFactory.init(keyStore);
            SSLContext sslContext = SSLContext.getInstance("TLS");
            Intrinsics.checkExpressionValueIsNotNull(keyManagerFactory, "kmf");
            KeyManager[] keyManagers = keyManagerFactory.getKeyManagers();
            Intrinsics.checkExpressionValueIsNotNull(trustManagerFactory, "tmf");
            sslContext.init(keyManagers, trustManagerFactory.getTrustManagers(), null);
            Intrinsics.checkExpressionValueIsNotNull(sslContext, "SSLContext.getInstance(\"…mf.trustManagers, null) }");
            SSLSocketFactory socketFactory = sslContext.getSocketFactory();
            Intrinsics.checkExpressionValueIsNotNull(socketFactory, "SSLContext.getInstance(\"…rs, null) }.socketFactory");
            return (SocketFactory)socketFactory;
         }
      }
   }

   @NotNull
   public final IrcClient getIrcClient() {
      IrcClient ircClient = this.ircClient;
      ircClient.connectBlocking();
      return ircClient;
   }

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder(@NotNull IrcEventListener listener) {
      Intrinsics.checkParameterIsNotNull(listener, "listener");
      this.ircClient.getIrcEventBus().setIrcEventListener(listener);
      return this;
   }

   public IrcClientBuilder(@NotNull URI serverURI) {
      super();
      Intrinsics.checkParameterIsNotNull(serverURI, "serverURI");
      this.ircClient = new IrcClient(serverURI);
   }

   @NotNull
   public final IrcClientBuilder computeIrcClientBuilder(@NotNull String keyStoreResourcePath, @NotNull String storePassword, @NotNull String keyPassword) {
      Intrinsics.checkParameterIsNotNull(keyStoreResourcePath, "keyStoreResourcePath");
      Intrinsics.checkParameterIsNotNull(storePassword, "storePassword");
      Intrinsics.checkParameterIsNotNull(keyPassword, "keyPassword");
      this.ircClient.setSocketFactory(this.computeSocketFactory(keyStoreResourcePath, storePassword, keyPassword));
      return this;
   }

   private final InputStream computeInputStream(String string) {
      InputStream inputStream = LambdaSub.LAMBDA_SUB.getClass().getResourceAsStream(string);
      Intrinsics.checkExpressionValueIsNotNull(inputStream, "{}::class.java.getResourceAsStream(resourcePath)");
      return inputStream;
   }

   @NotNull
   public final IrcClient getIrcClient2() {
      return this.ircClient;
   }
}
