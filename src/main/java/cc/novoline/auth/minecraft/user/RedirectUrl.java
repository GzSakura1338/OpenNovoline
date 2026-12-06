package cc.novoline.auth.minecraft.user;

import java.net.MalformedURLException;
import java.net.URL;

public class RedirectUrl {
   private final URL url;

   public RedirectUrl(URL url) {
      this.url = url;
   }

   public RedirectUrl(String url) throws MalformedURLException {
      this(new URL(url));
   }

   public static RedirectUrl of(String url) {
      try {
         return new RedirectUrl(url);
      } catch (MalformedURLException malformedURLException) {
         throw new Error("invalid url: " + url, malformedURLException);
      }
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         RedirectUrl that = (RedirectUrl)o;
         return this.url.equals(that.url);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.url.hashCode();
   }

   public URL getUrl() {
      return this.url;
   }

   public String toString() {
      return "RedirectUrl{uri=" + this.url + '}';
   }
}
