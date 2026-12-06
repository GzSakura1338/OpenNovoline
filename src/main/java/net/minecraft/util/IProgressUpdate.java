package net.minecraft.util;

public interface IProgressUpdate {
   void displaySavingString(String string);

   void setDoneWorking();

   void displayLoadingString(String string);

   void setLoadingProgress(int n);

   void resetProgressAndMessage(String string);
}
