package net.minecraft.crash;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.util.ReportedException;
import net.minecraft.world.gen.layer.IntCache;
import net.optifine.CrashReporter;
import net.optifine.reflect.Reflector;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
   private static final Logger logger = LogManager.getLogger();
   private final Throwable cause;
   private StackTraceElement[] stacktrace;
   private final List crashReportSections;
   private final String description;
   private File crashReportFile;
   private boolean flag;
   private final CrashReportCategory theReportCategory = new CrashReportCategory(this, "System Details");
   private boolean firstCategoryInCrashReport;

   public CrashReportCategory makeCategory(String string) {
      return this.makeCategoryDepth(string, 1);
   }

   private void populateEnvironment() {
      this.theReportCategory.addCrashSectionCallable("Minecraft Version", new Callable<String>() {
         public String call() {
            return "1.8.8";
         }
      });
      this.theReportCategory.addCrashSectionCallable("Operating System", new Callable<String>() {
         public String call() {
            return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
         }
      });
      this.theReportCategory.addCrashSectionCallable("CPU", new CrashReportCpu());
      this.theReportCategory.addCrashSectionCallable("Java Version", new Callable<String>() {
         public String call() {
            return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
         }
      });
      this.theReportCategory.addCrashSectionCallable("Java VM Version", new Callable<String>() {
         public String call() {
            return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
         }
      });
      this.theReportCategory.addCrashSectionCallable("Memory", new Callable<String>() {
         public String call() {
            Runtime runtime = Runtime.getRuntime();
            long l = runtime.maxMemory();
            long l2 = runtime.totalMemory();
            long l3 = runtime.freeMemory();
            long l4 = l / 1024L / 1024L;
            long l5 = l2 / 1024L / 1024L;
            long l6 = l3 / 1024L / 1024L;
            return l3 + " bytes (" + l6 + " MB) / " + l2 + " bytes (" + l5 + " MB) up to " + l + " bytes (" + l4 + " MB)";
         }
      });
      this.theReportCategory.addCrashSectionCallable("JVM Flags", new Callable<String>() {
         public String call() {
            RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
            List inputArguments = runtimeMXBean.getInputArguments();
            int n = 0;
            StringBuilder stringBuilder = new StringBuilder();

            for (Object object : inputArguments) {
               if (((String)object).startsWith("-X")) {
                  if (n++ > 0) {
                     stringBuilder.append(" ");
                  }

                  stringBuilder.append(object);
               }
            }

            return String.format("%d total; %s", n, stringBuilder.toString());
         }
      });
      this.theReportCategory.addCrashSectionCallable("IntCache", new Callable<String>() {
         public String call() throws Exception {
            return IntCache.getCacheSizes();
         }
      });
      if (Reflector.reflectorMethod13.isActive()) {
         Object object2 = Reflector.createObject2(Reflector.reflectorMethod17);
         Reflector.createString2(object2, Reflector.reflectorMethod13, this, this.theReportCategory);
      }
   }

   public CrashReport(String description, Throwable cause) {
      this.crashReportSections = Lists.newArrayList();
      this.firstCategoryInCrashReport = true;
      this.stacktrace = new StackTraceElement[0];
      this.flag = false;
      this.description = description;
      this.cause = cause;
      this.populateEnvironment();
   }

   private static String getWittyComment() {
      String[] stringArray = new String[]{
         "Who set us up the TNT?",
         "Everything's going to plan. No, really, that was supposed to happen.",
         "Uh... Did I do that?",
         "Oops.",
         "Why did you do that?",
         "I feel sad now :(",
         "My bad.",
         "I'm sorry, Dave.",
         "I let you down. Sorry :(",
         "On the bright side, I bought you a teddy bear!",
         "Daisy, daisy...",
         "Oh - I know what I did wrong!",
         "Hey, that tickles! Hehehe!",
         "I blame Dinnerbone.",
         "You should try our sister game, Minceraft!",
         "Don't be sad. I'll do better next time, I promise!",
         "Don't be sad, have a hug! <3",
         "I just don't know what went wrong :(",
         "Shall we play a game?",
         "Quite honestly, I wouldn't worry myself about that.",
         "I bet Cylons wouldn't have this problem.",
         "Sorry :(",
         "Surprise! Haha. Well, this is awkward.",
         "Would you like a cupcake?",
         "Hi. I'm Minecraft, and I'm a crashaholic.",
         "Ooh. Shiny.",
         "This doesn't make any sense!",
         "Why is it breaking :(",
         "Don't do that.",
         "Ouch. That hurt :(",
         "You're mean.",
         "This is a token for 1 free hug. Redeem at your nearest Mojangsta: [~~HUG~~]",
         "There are four lights!",
         "But it works on my machine."
      };

      try {
         return stringArray[(int)(System.nanoTime() % stringArray.length)];
      } catch (Throwable throwable) {
         return "Witty comment unavailable :(";
      }
   }

   public Throwable getCrashCause() {
      return this.cause;
   }

   public boolean saveToFile(File file) {
      if (this.crashReportFile != null) {
         return false;
      } else {
         if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
         }

         try {
            FileWriter fileWriter = new FileWriter(file);
            fileWriter.write(this.getCompleteReport());
            fileWriter.close();
            this.crashReportFile = file;
            return true;
         } catch (Throwable throwable) {
            logger.error("Could not save crash report to " + file, throwable);
            return false;
         }
      }
   }

   public File getFile() {
      return this.crashReportFile;
   }

   public void getSectionsInStringBuilder(StringBuilder stringBuilder) {
      if ((this.stacktrace == null || this.stacktrace.length <= 0) && !this.crashReportSections.isEmpty()) {
         this.stacktrace = ArrayUtils.subarray(((CrashReportCategory)this.crashReportSections.get(0)).getStackTrace(), 0, 1);
      }

      if (this.stacktrace != null && this.stacktrace.length > 0) {
         stringBuilder.append("-- Head --\n");
         stringBuilder.append("Stacktrace:\n");

         for (StackTraceElement stackTraceElement : this.stacktrace) {
            stringBuilder.append("\t").append("at ").append(stackTraceElement.toString());
            stringBuilder.append("\n");
         }

         stringBuilder.append("\n");
      }

      for (Object object : this.crashReportSections) {
         ((CrashReportCategory)object).appendToStringBuilder(stringBuilder);
         stringBuilder.append("\n\n");
      }

      this.theReportCategory.appendToStringBuilder(stringBuilder);
   }

   public CrashReportCategory getCategory() {
      return this.theReportCategory;
   }

   public String getCompleteReport() {
      if (!this.flag) {
         this.flag = true;
         CrashReporter.onCrashReport(this, this.theReportCategory);
      }

      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append("---- Minecraft Crash Report ----\n");
      Reflector.createObject2(Reflector.reflectorConstructor, stringBuilder);
      Reflector.createObject2(Reflector.reflectorMethod32, stringBuilder);
      stringBuilder.append("// ");
      stringBuilder.append(getWittyComment());
      stringBuilder.append("\n\n");
      stringBuilder.append("Time: ");
      stringBuilder.append(new SimpleDateFormat().format(new Date()));
      stringBuilder.append("\n");
      stringBuilder.append("Description: ");
      stringBuilder.append(this.description);
      stringBuilder.append("\n\n");
      stringBuilder.append(this.getCauseStackTraceOrString());
      stringBuilder.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

      for (int i = 0; i < 87; i++) {
         stringBuilder.append("-");
      }

      stringBuilder.append("\n\n");
      this.getSectionsInStringBuilder(stringBuilder);
      return stringBuilder.toString();
   }

   public static CrashReport makeCrashReport(Throwable throwable, String string) {
      CrashReport crashReport;
      if (throwable instanceof ReportedException) {
         crashReport = ((ReportedException)throwable).getCrashReport();
      } else {
         crashReport = new CrashReport(string, throwable);
      }

      return crashReport;
   }

   public CrashReportCategory makeCategoryDepth(String string, int n) {
      CrashReportCategory crashReportCategory = new CrashReportCategory(this, string);
      if (this.firstCategoryInCrashReport) {
         int n2 = crashReportCategory.getPrunedStackTrace(n);
         StackTraceElement[] stackTrace = this.cause.getStackTrace();
         StackTraceElement stackTraceElement = null;
         StackTraceElement stackTraceElement2 = null;
         int n3 = stackTrace.length - n2;
         if (n3 < 0) {
            System.out.println("Negative index in crash report handler (" + stackTrace.length + "/" + n2 + ")");
         }

         if (stackTrace != null && 0 <= n3 && n3 < stackTrace.length) {
            stackTraceElement = stackTrace[n3];
            if (stackTrace.length + 1 - n2 < stackTrace.length) {
               stackTraceElement2 = stackTrace[stackTrace.length + 1 - n2];
            }
         }

         this.firstCategoryInCrashReport = crashReportCategory.firstTwoElementsOfStackTraceMatch(stackTraceElement, stackTraceElement2);
         if (n2 > 0 && !this.crashReportSections.isEmpty()) {
            CrashReportCategory crashReportCategory2 = (CrashReportCategory)this.crashReportSections.get(this.crashReportSections.size() - 1);
            crashReportCategory2.trimStackTraceEntriesFromBottom(n2);
         } else if (stackTrace != null && stackTrace.length >= n2 && 0 <= n3 && n3 < stackTrace.length) {
            this.stacktrace = new StackTraceElement[n3];
            System.arraycopy(stackTrace, 0, this.stacktrace, 0, this.stacktrace.length);
         } else {
            this.firstCategoryInCrashReport = false;
         }
      }

      this.crashReportSections.add(crashReportCategory);
      return crashReportCategory;
   }

   public String getDescription() {
      return this.description;
   }

   public String getCauseStackTraceOrString() {
      StringWriter stringWriter = null;
      PrintWriter printWriter = null;
      Object object = this.cause;
      if (((Throwable)object).getMessage() == null) {
         if (object instanceof NullPointerException) {
            object = new NullPointerException(this.description);
         } else if (object instanceof StackOverflowError) {
            object = new StackOverflowError(this.description);
         } else if (object instanceof OutOfMemoryError) {
            object = new OutOfMemoryError(this.description);
         }

         ((Throwable)object).setStackTrace(this.cause.getStackTrace());
      }

      String string = object.toString();

      try {
         stringWriter = new StringWriter();
         printWriter = new PrintWriter(stringWriter);
         ((Throwable)object).printStackTrace(printWriter);
         string = stringWriter.toString();
      } finally {
         IOUtils.closeQuietly(stringWriter);
         IOUtils.closeQuietly(printWriter);
      }

      return string;
   }
}
