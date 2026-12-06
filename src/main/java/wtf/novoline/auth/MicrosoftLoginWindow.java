package wtf.novoline.auth;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javax.swing.JFrame;

public class MicrosoftLoginWindow extends JFrame {
   private CompletableFuture<String> result;
   private String cookies;

   public List<String> parseCookies() {
      ArrayList arrayList = new ArrayList();
      boolean flag = false;
      if (this.cookies != null && this.cookies.contains("live.com")) {
         for (String string : this.cookies.split("\n")) {
            String[] stringArray = string.split("\t");
            arrayList.add(stringArray[5] + "=" + stringArray[6]);
         }

         return arrayList;
      } else {
         return arrayList;
      }
   }

   public void load(String string) throws IOException {
      WebView webView = new WebView();
      JFXPanel jfxPanel = (JFXPanel)this.getContentPane();
      jfxPanel.setScene(new Scene(webView, this.getWidth(), this.getHeight()));
      CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_ALL));
      webView.getEngine().locationProperty().addListener((observableValue, string2, string3) -> {
         if (string3.contains("access_token")) {
            this.setVisible(false);
            this.result.complete(string3);
         }
      });
      webView.getEngine().setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/60.0.3112.113 Safari/537.36");
      URI uri = URI.create(string);
      LinkedHashMap linkedHashMap = new LinkedHashMap();

      try {
         this.parseCookies();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      linkedHashMap.put("Set-Cookie", this.parseCookies());
      CookieHandler.getDefault().put(uri, linkedHashMap);
      webView.getEngine().load(string);
      this.setVisible(true);
   }

   public MicrosoftLoginWindow(String cookies) {
      this.cookies = cookies;
      this.setTitle("Novoline Authorization");
      this.setSize(750, 750);
      this.setLocationRelativeTo(null);
      this.setContentPane(new JFXPanel());
   }

   public CompletableFuture<String> open(String string) {
      if (this.result != null) {
         return this.result;
      } else {
         this.result = new CompletableFuture();
         this.addWindowListener(new MicrosoftLoginWindowListener(this));
         Platform.runLater(() -> {
            try {
               this.load(string);
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }
         });
         return this.result;
      }
   }
}
