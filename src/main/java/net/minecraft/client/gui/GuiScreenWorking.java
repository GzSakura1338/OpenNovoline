package net.minecraft.client.gui;

import net.minecraft.util.IProgressUpdate;

public class GuiScreenWorking extends GuiScreen implements IProgressUpdate {
   private String status;
   private String title = "";
   private int progress;
   private boolean doneWorking;

   @Override
   public void resetProgressAndMessage(String string) {
      this.title = string;
      this.displayLoadingString("Working...");
   }

   @Override
   public void setLoadingProgress(int n) {
      this.progress = n;
   }

   public GuiScreenWorking() {
      this.status = "";
   }

   @Override
   public void setDoneWorking() {
      this.doneWorking = true;
   }

   @Override
   public void displaySavingString(String string) {
      this.resetProgressAndMessage(string);
   }

   @Override
   public void displayLoadingString(String string) {
      this.status = string;
      this.setLoadingProgress(0);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      if (this.doneWorking) {
         if (!this.mc.isEnabled()) {
            this.mc.displayGuiScreen((GuiScreen)null);
         }
      } else {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 70, 16777215);
         this.drawCenteredString(this.fontRendererObj, this.status + " " + this.progress + "%", this.width / 2, 90, 16777215);
         super.drawScreen(n, n2, f);
      }
   }
}
