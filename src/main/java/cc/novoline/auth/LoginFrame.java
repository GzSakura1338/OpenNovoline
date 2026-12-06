package cc.novoline.auth;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.CookieHandler;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javax.swing.JFrame;

public class LoginFrame extends JFrame {
   private CompletableFuture<String> future;

   public LoginFrame() {
      this.setTitle("Novoline Authorization");
      this.setSize(750, 750);
      this.setLocationRelativeTo(null);
      this.setContentPane(new JFXPanel());
   }

   public CompletableFuture<String> start(String cookie, String url) {
      if (this.future != null) {
         return this.future;
      } else {
         this.future = new CompletableFuture();
         this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
            }
         });
         Platform.runLater(() -> {
            try {
               this.init(cookie, url);
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }
         });
         return this.future;
      }
   }

   protected void init(String cookie, String url) throws IOException {
      WebView webView = new WebView();
      JFXPanel content = (JFXPanel)this.getContentPane();
      content.setScene(new Scene(webView, this.getWidth(), this.getHeight()));
      webView.getEngine().locationProperty().addListener((observable, oldValue, newValue) -> {
         if (newValue.contains("access_token")) {
            this.setVisible(false);
            this.future.complete(newValue);
         }
      });
      webView.getEngine().setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/60.0.3112.113 Safari/537.36");
      if (cookie.contains("live.com")) {
         Map<String, List<String>> headers = new LinkedHashMap();
         headers.put("Set-Cookie", parseCookie(cookie));
         CookieHandler.getDefault().put(URI.create(url), headers);
      }

      webView.getEngine().load(url);
      this.setVisible(true);
   }

   public static List<String> parseCookie(String cookie) {
      List<String> cookies = new ArrayList();

      for (String s : cookie.split("\n")) {
         String[] strings = s.split("/\tFALSE\t")[1].split("\t");
         String _cookie = strings[1];
         String value = strings[2];
         cookies.add(_cookie + "=" + value);
      }

      return cookies;
   }
}
