package net.optifine;

import java.util.Properties;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.world.World;
import net.optifine.config.ConnectedParser;
import net.optifine.config.RangeListInt;
import net.optifine.render.Blender;
import net.optifine.util.TextureUtils;
import org.lwjgl.opengl.GL11;

public class CustomSkyLayer {
   public static final float[] DEFAULT_AXIS = new float[]{1.0F, 0.0F, 0.0F};
   private int blend;
   private int endFadeIn;
   public String source = null;
   private int endFadeOut;
   private int daysLoop;
   private float speed;
   private RangeListInt days;
   public int textureId;
   private int startFadeIn = -1;
   private int startFadeOut;
   private float[] axis;
   private boolean rotate;

   public CustomSkyLayer(Properties properties, String string) {
      this.endFadeIn = -1;
      this.startFadeOut = -1;
      this.endFadeOut = -1;
      this.blend = 1;
      this.rotate = false;
      this.speed = 1.0F;
      this.axis = DEFAULT_AXIS;
      this.days = null;
      this.daysLoop = 8;
      this.textureId = -1;
      ConnectedParser connectedParser = new ConnectedParser("CustomSky");
      this.source = properties.getProperty("source", string);
      this.startFadeIn = this.parseTime(properties.getProperty("startFadeIn"));
      this.endFadeIn = this.parseTime(properties.getProperty("endFadeIn"));
      this.startFadeOut = this.parseTime(properties.getProperty("startFadeOut"));
      this.endFadeOut = this.parseTime(properties.getProperty("endFadeOut"));
      this.blend = Blender.parseBlend(properties.getProperty("blend"));
      this.rotate = this.parseBoolean(properties.getProperty("rotate"), true);
      this.speed = this.parseFloat(properties.getProperty("speed"), 1.0F);
      this.axis = this.parseAxis(properties.getProperty("axis"), DEFAULT_AXIS);
      this.days = connectedParser.parseRangeListInt(properties.getProperty("days"));
      this.daysLoop = connectedParser.parseInt(properties.getProperty("daysLoop"), 8);
   }

   private boolean parseBoolean(String string, boolean flag) {
      if (string == null) {
         return flag;
      } else if (string.toLowerCase().equals("true")) {
         return true;
      } else if (string.toLowerCase().equals("false")) {
         return false;
      } else {
         Config.warn("Unknown boolean: " + string);
         return flag;
      }
   }

   public boolean isValid(String string) {
      if (this.source == null) {
         Config.warn("No source texture: " + string);
         return false;
      } else {
         this.source = TextureUtils.fixResourcePath(this.source, TextureUtils.getBasePath(string));
         if (this.startFadeIn >= 0 && this.endFadeIn >= 0 && this.endFadeOut >= 0) {
            int n = this.normalizeTime(this.endFadeIn - this.startFadeIn);
            if (this.startFadeOut < 0) {
               this.startFadeOut = this.normalizeTime(this.endFadeOut - n);
               if (this.timeBetween(this.startFadeOut, this.startFadeIn, this.endFadeIn)) {
                  this.startFadeOut = this.endFadeIn;
               }
            }

            int n2 = this.normalizeTime(this.startFadeOut - this.endFadeIn);
            int n3 = this.normalizeTime(this.endFadeOut - this.startFadeOut);
            int n4 = this.normalizeTime(this.startFadeIn - this.endFadeOut);
            int n5 = n + n2 + n3 + n4;
            if (n5 != 24000) {
               Config.warn("Invalid fadeIn/fadeOut times, sum is not 24h: " + n5);
               return false;
            } else if (this.speed < 0.0F) {
               Config.warn("Invalid speed: " + this.speed);
               return false;
            } else if (this.daysLoop <= 0) {
               Config.warn("Invalid daysLoop: " + this.daysLoop);
               return false;
            } else {
               return true;
            }
         } else {
            Config.warn("Invalid times, required are: startFadeIn, endFadeIn and endFadeOut.");
            return false;
         }
      }
   }

   private int parseTime(String string) {
      if (string == null) {
         return -1;
      } else {
         String[] stringArray = Config.tokenize(string, ":");
         if (stringArray.length != 2) {
            Config.warn("Invalid time: " + string);
            return -1;
         } else {
            String string2 = stringArray[0];
            String string3 = stringArray[1];
            int n = Config.parseInt(string2, -1);
            int n2 = Config.parseInt(string3, -1);
            if (n >= 0 && n <= 23 && n2 >= 0 && n2 <= 59) {
               n -= 6;
               if (n < 0) {
                  n += 24;
               }

               return n * 1000 + (int)(n2 / 60.0 * 1000.0);
            } else {
               Config.warn("Invalid time: " + string);
               return -1;
            }
         }
      }
   }

   private int normalizeTime(int n) {
      while (n >= 24000) {
         n -= 24000;
      }

      while (n < 0) {
         n += 24000;
      }

      return n;
   }

   private void renderSide(Tessellator tessellator, int n) {
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      double d = n % 3 / 3.0;
      double d2 = n / 3 / 2.0;
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(-100.0, -100.0, -100.0).tex(d, d2).endVertex();
      worldRenderer.pos(-100.0, -100.0, 100.0).tex(d, d2 + 0.5).endVertex();
      worldRenderer.pos(100.0, -100.0, 100.0).tex(d + 0.3333333333333333, d2 + 0.5).endVertex();
      worldRenderer.pos(100.0, -100.0, -100.0).tex(d + 0.3333333333333333, d2).endVertex();
      tessellator.draw();
   }

   private float[] parseAxis(String string, float[] fArray) {
      if (string == null) {
         return fArray;
      } else {
         String[] stringArray = Config.tokenize(string, " ");
         if (stringArray.length != 3) {
            Config.warn("Invalid axis: " + string);
            return fArray;
         } else {
            float[] fArray2 = new float[3];

            for (int i = 0; i < stringArray.length; i++) {
               fArray2[i] = Config.parseFloat(stringArray[i], Float.MIN_VALUE);
               if (fArray2[i] == Float.MIN_VALUE) {
                  Config.warn("Invalid axis: " + string);
                  return fArray;
               }

               if (fArray2[i] < -1.0F || fArray2[i] > 1.0F) {
                  Config.warn("Invalid axis values: " + string);
                  return fArray;
               }
            }

            float f = fArray2[0];
            float f2 = fArray2[1];
            float f3 = fArray2[2];
            if (f * f + f2 * f2 + f3 * f3 < 1.0E-5F) {
               Config.warn("Invalid axis values: " + string);
               return fArray;
            } else {
               return new float[]{f3, f2, -f};
            }
         }
      }
   }

   private boolean timeBetween(int n, int n2, int n3) {
      return n2 <= n3 ? n >= n2 && n <= n3 : n >= n2 || n <= n3;
   }

   private float parseFloat(String string, float f) {
      if (string == null) {
         return f;
      } else {
         float f2 = Config.parseFloat(string, Float.MIN_VALUE);
         if (f2 == Float.MIN_VALUE) {
            Config.warn("Invalid value: " + string);
            return f;
         } else {
            return f2;
         }
      }
   }

   public void handleNumber(int n, float f, float f2) {
      float f3 = f2 * this.getFadeBrightness(n);
      f3 = Config.limit(f3, 0.0F, 1.0F);
      if (f3 >= 1.0E-4F) {
         GlStateManager.bindTexture(this.textureId);
         Blender.setupBlend(this.blend, f3);
         GL11.glPushMatrix();
         if (this.rotate) {
            GL11.glRotatef(f * 360.0F * this.speed, this.axis[0], this.axis[1], this.axis[2]);
         }

         Tessellator tessellator = Tessellator.getInstance();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSide(tessellator, 4);
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         this.renderSide(tessellator, 1);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         this.renderSide(tessellator, 0);
         GL11.glPopMatrix();
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSide(tessellator, 5);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSide(tessellator, 2);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSide(tessellator, 3);
         GL11.glPopMatrix();
      }
   }

   public boolean isActive(World world, int n) {
      if (this.timeBetween(n, this.endFadeOut, this.startFadeIn)) {
         return false;
      } else {
         if (this.days != null) {
            long worldTime = world.getWorldTime();
            long l = worldTime - this.startFadeIn;

            while (l < 0L) {
               l += 24000 * this.daysLoop;
            }

            int n2 = (int)(l / 24000L);
            int n3 = n2 % this.daysLoop;
            if (!this.days.isInRange(n3)) {
               return false;
            }
         }

         return true;
      }
   }

   private float getFadeBrightness(int n) {
      if (this.timeBetween(n, this.startFadeIn, this.endFadeIn)) {
         int n2 = this.normalizeTime(this.endFadeIn - this.startFadeIn);
         int n3 = this.normalizeTime(n - this.startFadeIn);
         return (float)n3 / n2;
      } else if (this.timeBetween(n, this.endFadeIn, this.startFadeOut)) {
         return 1.0F;
      } else if (this.timeBetween(n, this.startFadeOut, this.endFadeOut)) {
         int n4 = this.normalizeTime(this.endFadeOut - this.startFadeOut);
         int n5 = this.normalizeTime(n - this.startFadeOut);
         return 1.0F - (float)n5 / n4;
      } else {
         return 0.0F;
      }
   }
}
