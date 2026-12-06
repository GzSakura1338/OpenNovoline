package net.minecraft.profiler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.src.Config;
import net.optifine.Lagometer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler {
   private static final Logger logger = LogManager.getLogger();
   private static final int HASH_SCHEDULED_EXECUTABLES = "scheduledExecutables".hashCode();
   private static final int HASH_TICK = "tick".hashCode();
   private static final int HASH_PRE_RENDER_ERRORS = "preRenderErrors".hashCode();
   private static final int HASH_RENDER = "render".hashCode();
   private static final int HASH_DISPLAY = "display".hashCode();
   private final List<Long> timestampList;
   private boolean profilerLocalEnabled;
   public boolean profilerGlobalEnabled;
   private final List<String> sectionList = Lists.<String>newArrayList();
   public boolean profilingEnabled;
   private String profilingSection;
   private final Map<String, Long> profilingMap;

   public void startSection(String string) {
      if (Lagometer.active) {
         int n = string.hashCode();
         if (n == HASH_SCHEDULED_EXECUTABLES && string.equals("scheduledExecutables")) {
            Lagometer.timerScheduledExecutables.start();
         } else if (n == HASH_TICK && string.equals("tick") && Config.isMinecraftThread()) {
            Lagometer.timerScheduledExecutables.end();
            Lagometer.timerTick.start();
         } else if (n == HASH_PRE_RENDER_ERRORS && string.equals("preRenderErrors")) {
            Lagometer.timerTick.end();
         }
      }

      if (this.profilerLocalEnabled && this.profilingEnabled) {
         if (!this.profilingSection.isEmpty()) {
            this.profilingSection = this.profilingSection + ".";
         }

         this.profilingSection = this.profilingSection + string;
         this.sectionList.add(this.profilingSection);
         this.timestampList.add(System.nanoTime());
      }
   }

   public List getProfilingData(String string) {
      this.profilerLocalEnabled = this.profilerGlobalEnabled;
      if (!this.profilerLocalEnabled) {
         return new ArrayList(Collections.singletonList(new Profiler.Result("root", 0.0, 0.0)));
      } else if (!this.profilingEnabled) {
         return null;
      } else {
         long l = (Long)this.profilingMap.getOrDefault("root", 0L);
         long l2 = (Long)this.profilingMap.getOrDefault(string, -1L);
         ArrayList arrayList = Lists.newArrayList();
         if (!string.isEmpty()) {
            string = string + ".";
         }

         long l3 = 0L;

         for (Object object : this.profilingMap.keySet()) {
            if (((String)object).length() > string.length() && ((String)object).startsWith(string) && ((String)object).indexOf(".", string.length() + 1) < 0) {
               l3 += this.profilingMap.get(object);
            }
         }

         float f = (float)l3;
         if (l3 < l2) {
            l3 = l2;
         }

         if (l < l3) {
            l = l3;
         }

         for (Object object2 : this.profilingMap.keySet()) {
            String string2 = (String)object2;
            if (string2.length() > string.length() && string2.startsWith(string) && string2.indexOf(".", string.length() + 1) < 0) {
               long l4 = (Long)this.profilingMap.get(string2);
               double d = l4 * 100.0 / l3;
               double d2 = l4 * 100.0 / l;
               String string3 = string2.substring(string.length());
               arrayList.add(new Profiler.Result(string3, d, d2));
            }
         }

         this.profilingMap.replaceAll((string4, longValue) -> (Long)this.profilingMap.get(string4) * 950L / 1000L);
         if ((float)l3 > f) {
            arrayList.add(new Profiler.Result("unspecified", ((float)l3 - f) * 100.0 / l3, ((float)l3 - f) * 100.0 / l));
         }

         Collections.sort(arrayList);
         arrayList.add(0, new Profiler.Result(string, 100.0, l3 * 100.0 / l));
         return arrayList;
      }
   }

   public void endSection() {
      if (this.profilerLocalEnabled && this.profilingEnabled) {
         long l = System.nanoTime();
         long l2 = (Long)this.timestampList.remove(this.timestampList.size() - 1);
         this.sectionList.remove(this.sectionList.size() - 1);
         long l3 = l - l2;
         if (this.profilingMap.containsKey(this.profilingSection)) {
            this.profilingMap.put(this.profilingSection, (Long)this.profilingMap.get(this.profilingSection) + l3);
         } else {
            this.profilingMap.put(this.profilingSection, l3);
         }

         if (l3 > 100000000L) {
            logger.warn("Something's taking too long! '" + this.profilingSection + "' took aprox " + l3 / 1000000.0 + " ms");
         }

         this.profilingSection = !this.sectionList.isEmpty() ? (String)this.sectionList.get(this.sectionList.size() - 1) : "";
      }
   }

   public String getNameOfLastSection() {
      return this.sectionList.isEmpty() ? "[UNKNOWN]" : (String)this.sectionList.get(this.sectionList.size() - 1);
   }

   public Profiler() {
      this.timestampList = Lists.<Long>newArrayList();
      this.profilingSection = "";
      this.profilingMap = Maps.<String, Long>newHashMap();
      this.profilerGlobalEnabled = true;
      this.profilerLocalEnabled = this.profilerGlobalEnabled;
   }

   public void endStartSection(String string) {
      if (this.profilerLocalEnabled) {
         this.endSection();
         this.startSection(string);
      }
   }

   public void clearProfiling() {
      this.profilingMap.clear();
      this.profilingSection = "";
      this.sectionList.clear();
      this.profilerLocalEnabled = this.profilerGlobalEnabled;
   }

   public static final class Result implements Comparable<Profiler.Result> {
      public double totalUsePercentage;
      public double usePercentage;
      public String sectionName;

      public Result(String sectionName, double usePercentage, double totalUsePercentage) {
         this.sectionName = sectionName;
         this.usePercentage = usePercentage;
         this.totalUsePercentage = totalUsePercentage;
      }

      public int compareTo(Profiler.Result result) {
         return result.usePercentage < this.usePercentage ? -1 : (result.usePercentage > this.usePercentage ? 1 : result.sectionName.compareTo(this.sectionName));
      }

      public int getColor() {
         return (this.sectionName.hashCode() & 11184810) + 4473924;
      }
   }
}
