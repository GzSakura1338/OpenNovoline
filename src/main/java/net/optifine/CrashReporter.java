package net.optifine;

import java.util.HashMap;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.optifine.http.FileUploadThread;
import net.optifine.http.IFileUploadListener;
import net.optifine.shaders.Shaders;

public class CrashReporter {
   public static void extendCrashReport(CrashReportCategory crashReportCategory) {
      crashReportCategory.addCrashSection("OptiFine Version", "OptiFine_1.8.8_HD_U_H8");
      if (Config.getGameSettings() != null) {
         crashReportCategory.addCrashSection("Render Distance Chunks", "" + Config.getChunkViewDistance());
         crashReportCategory.addCrashSection("Mipmaps", "" + Config.getMipmapLevels());
         crashReportCategory.addCrashSection("Anisotropic Filtering", "" + Config.getAnisotropicFilterLevel());
         crashReportCategory.addCrashSection("Antialiasing", "" + Config.getAntialiasingLevel());
         crashReportCategory.addCrashSection("Multitexture", "" + Config.isMultiTexture());
      }

      crashReportCategory.addCrashSection("Shaders", "" + Shaders.getShaderPackName());
      crashReportCategory.addCrashSection("OpenGlVersion", "" + Config.openGlVersion);
      crashReportCategory.addCrashSection("OpenGlRenderer", "" + Config.openGlRenderer);
      crashReportCategory.addCrashSection("OpenGlVendor", "" + Config.openGlVendor);
      crashReportCategory.addCrashSection("CpuCount", "" + Config.getAvailableProcessors());
   }

   public static void onCrashReport(CrashReport crashReport, CrashReportCategory crashReportCategory) {
      try {
         GameSettings gameSettings = Config.getGameSettings();
         if (gameSettings == null) {
            return;
         }

         if (!gameSettings.snooperEnabled) {
            return;
         }

         Throwable crashCause = crashReport.getCrashCause();
         if (crashCause == null) {
            return;
         }

         if (crashCause.getClass() == Throwable.class) {
            return;
         }

         if (crashCause.getClass().getName().contains(".fml.client.SplashProgress")) {
            return;
         }

         extendCrashReport(crashReportCategory);
         String string = "http://optifine.net/crashReport";
         String string2 = makeReport(crashReport);
         byte[] bArray = string2.getBytes("ASCII");
         IFileUploadListener iFileUploadListener = new IFileUploadListener() {
            @Override
            public void fileUploadFinished(String string3, byte[] bArray2, Throwable throwable) {
            }
         };
         HashMap hashMap = new HashMap();
         hashMap.put("OF-Version", "OptiFine_1.8.8_HD_U_H8");
         hashMap.put("OF-Summary", makeSummary(crashReport));
         FileUploadThread fileUploadThread = new FileUploadThread(string, hashMap, bArray, iFileUploadListener);
         fileUploadThread.setPriority(10);
         fileUploadThread.start();
         Thread.sleep(1000L);
      } catch (Exception exception) {
         Config.handleText(exception.getClass().getName() + ": " + exception.getMessage());
      }
   }

   private static String makeSummary(CrashReport crashReport) {
      Throwable crashCause = crashReport.getCrashCause();
      if (crashCause == null) {
         return "Unknown";
      } else {
         StackTraceElement[] stackTrace = crashCause.getStackTrace();
         String string = "unknown";
         if (stackTrace.length > 0) {
            string = stackTrace[0].toString().trim();
         }

         return crashCause.getClass().getName() + ": " + crashCause.getMessage() + " (" + crashReport.getDescription() + ") [" + string + "]";
      }
   }

   private static String makeReport(CrashReport crashReport) {
      StringBuffer stringBuffer = new StringBuffer();
      stringBuffer.append("OptiFineVersion: " + "OptiFine_1.8.8_HD_U_H8" + "\n");
      stringBuffer.append("Summary: " + makeSummary(crashReport) + "\n");
      stringBuffer.append("\n");
      stringBuffer.append(crashReport.getCompleteReport());
      stringBuffer.append("\n");
      return stringBuffer.toString();
   }
}
