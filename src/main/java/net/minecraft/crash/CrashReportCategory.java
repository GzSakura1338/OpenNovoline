package net.minecraft.crash;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;

public class CrashReportCategory {
   private final List<CrashReportCategory.Entry> children = Lists.<CrashReportCategory.Entry>newArrayList();
   private StackTraceElement[] stackTrace = new StackTraceElement[0];
   private final CrashReport crashReport;
   private final String name;

   public boolean firstTwoElementsOfStackTraceMatch(StackTraceElement stackTraceElement, StackTraceElement stackTraceElement2) {
      if (this.stackTrace.length != 0 && stackTraceElement != null) {
         StackTraceElement stackTraceElement3 = this.stackTrace[0];
         if (stackTraceElement3.isNativeMethod() == stackTraceElement.isNativeMethod()
            && stackTraceElement3.getClassName().equals(stackTraceElement.getClassName())
            && stackTraceElement3.getFileName().equals(stackTraceElement.getFileName())
            && stackTraceElement3.getMethodName().equals(stackTraceElement.getMethodName())) {
            if (stackTraceElement2 == null == this.stackTrace.length > 1) {
               return false;
            } else if (stackTraceElement2 != null && !this.stackTrace[1].equals(stackTraceElement2)) {
               return false;
            } else {
               this.stackTrace[0] = stackTraceElement;
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void addBlockInfo(CrashReportCategory crashReportCategory, BlockPos blockPos, Block block, int n) {
      int n2 = Block.getIdFromBlock(block);
      crashReportCategory.addCrashSectionCallable("Block type", () -> {
         try {
            return String.format("ID #%d (%s // %s)", n2, block.getUnlocalizedName(), block.getClass().getCanonicalName());
         } catch (Throwable throwable) {
            return "ID #" + n2;
         }
      });
      crashReportCategory.addCrashSectionCallable("Block data value", () -> {
         if (n < 0) {
            return "Unknown? (Got " + n + ")";
         } else {
            String string = String.format("%4s", Integer.toBinaryString(n)).replace(" ", "0");
            return String.format("%1$d / 0x%1$X / 0b%2$s", n, string);
         }
      });
      crashReportCategory.addCrashSectionCallable("Block location", () -> getCoordinateInfo(blockPos));
   }

   public void addCrashSectionCallable(String string, Callable<String> callable) {
      try {
         this.addCrashSection(string, callable.call());
      } catch (Throwable throwable) {
         this.addCrashSectionThrowable(string, throwable);
      }
   }

   public CrashReportCategory(CrashReport crashReport, String name) {
      this.crashReport = crashReport;
      this.name = name;
   }

   public void addCrashSection(String string, Object object) {
      this.children.add(new CrashReportCategory.Entry(string, object));
   }

   public static String getCoordinateInfo(double d, double d2, double d3) {
      return String.format("%.2f,%.2f,%.2f - %s", d, d2, d3, getCoordinateInfo(new BlockPos(d, d2, d3)));
   }

   public void addCrashSectionThrowable(String string, Throwable throwable) {
      this.addCrashSection(string, throwable);
   }

   public static void addBlockInfo(CrashReportCategory crashReportCategory, BlockPos blockPos, IBlockState iBlockState) {
      crashReportCategory.addCrashSectionCallable("Block", iBlockState::toString);
      crashReportCategory.addCrashSectionCallable("Block location", () -> getCoordinateInfo(blockPos));
   }

   public void appendToStringBuilder(StringBuilder stringBuilder) {
      stringBuilder.append("-- ").append(this.name).append(" --\n");
      stringBuilder.append("Details:");

      for (CrashReportCategory.Entry entry : this.children) {
         stringBuilder.append("\n\t");
         stringBuilder.append(entry.getKey());
         stringBuilder.append(": ");
         stringBuilder.append(entry.getValue());
      }

      if (this.stackTrace != null && this.stackTrace.length > 0) {
         stringBuilder.append("\nStacktrace:");

         for (StackTraceElement stackTraceElement : this.stackTrace) {
            stringBuilder.append("\n\tat ");
            stringBuilder.append(stackTraceElement.toString());
         }
      }
   }

   public StackTraceElement[] getStackTrace() {
      return this.stackTrace;
   }

   public int getPrunedStackTrace(int n) {
      StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
      if (stackTrace.length <= 0) {
         return 0;
      } else {
         this.stackTrace = new StackTraceElement[stackTrace.length - 3 - n];
         System.arraycopy(stackTrace, 3 + n, this.stackTrace, 0, this.stackTrace.length);
         return this.stackTrace.length;
      }
   }

   public static String getCoordinateInfo(BlockPos blockPos) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      StringBuilder stringBuilder = new StringBuilder();

      try {
         stringBuilder.append(String.format("World: (%d,%d,%d)", n, n2, n3));
      } catch (Throwable throwable) {
         stringBuilder.append("(Error finding world loc)");
      }

      stringBuilder.append(", ");

      try {
         int n4 = n >> 4;
         int n5 = n3 >> 4;
         int n6 = n & 15;
         int n7 = n2 >> 4;
         int n8 = n3 & 15;
         int n9 = n4 << 4;
         int n10 = n5 << 4;
         int n11 = (n4 + 1 << 4) - 1;
         int n12 = (n5 + 1 << 4) - 1;
         stringBuilder.append(
            String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", n6, n7, n8, n4, n5, n9, n10, n11, n12)
         );
      } catch (Throwable throwable2) {
         stringBuilder.append("(Error finding chunk loc)");
      }

      stringBuilder.append(", ");

      try {
         int n13 = n >> 9;
         int n14 = n3 >> 9;
         int n15 = n13 << 5;
         int n16 = n14 << 5;
         int n17 = (n13 + 1 << 5) - 1;
         int n18 = (n14 + 1 << 5) - 1;
         int n19 = n13 << 9;
         int n20 = n14 << 9;
         int n21 = (n13 + 1 << 9) - 1;
         int n22 = (n14 + 1 << 9) - 1;
         stringBuilder.append(
            String.format(
               "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)",
               n13,
               n14,
               n15,
               n16,
               n17,
               n18,
               n19,
               n20,
               n21,
               n22
            )
         );
      } catch (Throwable throwable3) {
         stringBuilder.append("(Error finding world loc)");
      }

      return stringBuilder.toString();
   }

   public void trimStackTraceEntriesFromBottom(int n) {
      StackTraceElement[] stackTraceElementArray = new StackTraceElement[this.stackTrace.length - n];
      System.arraycopy(this.stackTrace, 0, stackTraceElementArray, 0, stackTraceElementArray.length);
      this.stackTrace = stackTraceElementArray;
   }

   public static class Entry {
      private final String key;
      private final String value;

      public Entry(String key, Object object) {
         this.key = key;
         if (object == null) {
            this.value = "~~NULL~~";
         } else if (object instanceof Throwable) {
            Throwable throwable = (Throwable)object;
            this.value = "~~ERROR~~ " + throwable.getClass().getCanonicalName() + ": " + throwable.getMessage();
         } else {
            this.value = object.toString();
         }
      }

      public String getValue() {
         return this.value;
      }

      public String getKey() {
         return this.key;
      }
   }
}
