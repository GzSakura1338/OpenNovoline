package net.minecraft.client.util;

import com.google.gson.JsonObject;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.JsonUtils;
import org.lwjgl.opengl.GL14;

public class JsonBlendingMode {
   private static JsonBlendingMode lastAppliedMode = null;
   private final boolean separateBlendFactors;
   private final int dstAlphaFactor;
   private final int srcAlphaFactor;
   private final int dstRgbFactor;
   private final int blendEquation;
   private final boolean blendDisabled;
   private final int srcRgbFactor;

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof JsonBlendingMode)) {
         return false;
      } else {
         JsonBlendingMode jsonBlendingMode = (JsonBlendingMode)object;
         return this.blendEquation == jsonBlendingMode.blendEquation
            && this.dstAlphaFactor == jsonBlendingMode.dstAlphaFactor
            && this.dstRgbFactor == jsonBlendingMode.dstRgbFactor
            && this.blendDisabled == jsonBlendingMode.blendDisabled
            && this.separateBlendFactors == jsonBlendingMode.separateBlendFactors
            && this.srcAlphaFactor == jsonBlendingMode.srcAlphaFactor
            && this.srcRgbFactor == jsonBlendingMode.srcRgbFactor;
      }
   }

   public static JsonBlendingMode fromJson(JsonObject jsonObject) {
      if (jsonObject == null) {
         return new JsonBlendingMode();
      } else {
         int n = 32774;
         int n2 = 1;
         int n3 = 0;
         int n4 = 1;
         int n5 = 0;
         boolean flag = true;
         boolean flag2 = false;
         if (JsonUtils.isString(jsonObject, "func")) {
            n = parseBlendEquation(jsonObject.get("func").getAsString());
            if (n != 32774) {
               flag = false;
            }
         }

         if (JsonUtils.isString(jsonObject, "srcrgb")) {
            n2 = parseBlendFactor(jsonObject.get("srcrgb").getAsString());
            if (n2 != 1) {
               flag = false;
            }
         }

         if (JsonUtils.isString(jsonObject, "dstrgb")) {
            n3 = parseBlendFactor(jsonObject.get("dstrgb").getAsString());
            if (n3 != 0) {
               flag = false;
            }
         }

         if (JsonUtils.isString(jsonObject, "srcalpha")) {
            n4 = parseBlendFactor(jsonObject.get("srcalpha").getAsString());
            if (n4 != 1) {
               flag = false;
            }

            flag2 = true;
         }

         if (JsonUtils.isString(jsonObject, "dstalpha")) {
            n5 = parseBlendFactor(jsonObject.get("dstalpha").getAsString());
            if (n5 != 0) {
               flag = false;
            }

            flag2 = true;
         }

         return flag ? new JsonBlendingMode() : (flag2 ? new JsonBlendingMode(n2, n3, n4, n5, n) : new JsonBlendingMode(n2, n3, n));
      }
   }

   private JsonBlendingMode(boolean separateBlendFactors, boolean blendDisabled, int srcRgbFactor, int dstRgbFactor, int srcAlphaFactor, int dstAlphaFactor, int blendEquation) {
      this.separateBlendFactors = separateBlendFactors;
      this.srcRgbFactor = srcRgbFactor;
      this.dstRgbFactor = dstRgbFactor;
      this.srcAlphaFactor = srcAlphaFactor;
      this.dstAlphaFactor = dstAlphaFactor;
      this.blendDisabled = blendDisabled;
      this.blendEquation = blendEquation;
   }

   private static int parseBlendFactor(String string) {
      String string2 = string.trim().toLowerCase();
      string2 = string2.replaceAll("_", "");
      string2 = string2.replaceAll("one", "1");
      string2 = string2.replaceAll("zero", "0");
      string2 = string2.replaceAll("minus", "-");
      return string2.equals("0")
         ? 0
         : (
            string2.equals("1")
               ? 1
               : (
                  string2.equals("srccolor")
                     ? 768
                     : (
                        string2.equals("1-srccolor")
                           ? 769
                           : (
                              string2.equals("dstcolor")
                                 ? 774
                                 : (
                                    string2.equals("1-dstcolor")
                                       ? 775
                                       : (
                                          string2.equals("srcalpha")
                                             ? 770
                                             : (string2.equals("1-srcalpha") ? 771 : (string2.equals("dstalpha") ? 772 : (string2.equals("1-dstalpha") ? 773 : -1)))
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public JsonBlendingMode() {
      this(false, true, 1, 0, 1, 0, 32774);
   }

   public int hashCode() {
      int n = this.srcRgbFactor;
      n = 31 * n + this.srcAlphaFactor;
      n = 31 * n + this.dstRgbFactor;
      n = 31 * n + this.dstAlphaFactor;
      n = 31 * n + this.blendEquation;
      n = 31 * n + (this.separateBlendFactors ? 1 : 0);
      return 31 * n + (this.blendDisabled ? 1 : 0);
   }

   public JsonBlendingMode(int srcRgbFactor, int dstRgbFactor, int srcAlphaFactor, int dstAlphaFactor, int blendEquation) {
      this(true, false, srcRgbFactor, dstRgbFactor, srcAlphaFactor, dstAlphaFactor, blendEquation);
   }

   public void apply() {
      if (!this.equals(lastAppliedMode)) {
         if (lastAppliedMode == null || this.blendDisabled != lastAppliedMode.isBlendDisabled()) {
            lastAppliedMode = this;
            if (this.blendDisabled) {
               GlStateManager.disableBlend();
               return;
            }

            GlStateManager.enableBlend();
         }

         GL14.glBlendEquation(this.blendEquation);
         if (this.separateBlendFactors) {
            GlStateManager.tryBlendFuncSeparate(this.srcRgbFactor, this.dstRgbFactor, this.srcAlphaFactor, this.dstAlphaFactor);
         } else {
            GlStateManager.blendFunc(this.srcRgbFactor, this.dstRgbFactor);
         }
      }
   }

   public boolean isBlendDisabled() {
      return this.blendDisabled;
   }

   private static int parseBlendEquation(String string) {
      String string2 = string.trim().toLowerCase();
      return string2.equals("add")
         ? 32774
         : (
            string2.equals("subtract")
               ? 32778
               : (
                  string2.equals("reversesubtract")
                     ? 32779
                     : (string2.equals("reverse_subtract") ? 32779 : (string2.equals("min") ? 32775 : (string2.equals("max") ? 32776 : 32774)))
               )
         );
   }

   public JsonBlendingMode(int srcAlphaFactor, int dstAlphaFactor, int blendEquation) {
      this(false, false, srcAlphaFactor, dstAlphaFactor, srcAlphaFactor, dstAlphaFactor, blendEquation);
   }
}
