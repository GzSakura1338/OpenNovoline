package wtf.novoline.gui;

import java.awt.FileDialog;
import java.awt.Frame;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;

public class FileChooser {
   private CompletableFuture<String> completableFuture;

   private CompletableFuture<String> getCompletableFuture() {
      return CompletableFuture.supplyAsync(() -> {
         FileDialog fileDialog = new FileDialog((Frame)null, "Select File to Open");
         fileDialog.setMode(0);
         fileDialog.setVisible(true);
         return fileDialog.getFile();
      }, ForkJoinPool.commonPool());
   }

   public void run() {
      this.getCompletableFuture().whenCompleteAsync((string, throwable) -> {});
   }
}
