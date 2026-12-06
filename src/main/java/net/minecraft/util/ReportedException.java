package net.minecraft.util;

import net.minecraft.crash.CrashReport;

public class ReportedException extends RuntimeException {
   private final CrashReport theReportedExceptionCrashReport;

   public ReportedException(CrashReport theReportedExceptionCrashReport) {
      this.theReportedExceptionCrashReport = theReportedExceptionCrashReport;
   }

   public Throwable getCause() {
      return this.theReportedExceptionCrashReport.getCrashCause();
   }

   public CrashReport getCrashReport() {
      return this.theReportedExceptionCrashReport;
   }

   public String getMessage() {
      return this.theReportedExceptionCrashReport.getDescription();
   }
}
