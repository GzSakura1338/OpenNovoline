package wtf.novoline.module.visuals;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.visuals.Nametags;
import wtf.novoline.Novoline;
import wtf.novoline.font.SfBold18;
import wtf.novoline.font.SfBold20;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TeamUtils;
import wtf.novoline.utils.render.RenderUtils;

public class NametagRenderer {
   private final EntityLivingBase entityLivingBase;
   public final Nametags nametags;
   private double[] doubleValueArray;

   private int getNumber2() {
      float health = this.entityLivingBase.getHealth();
      float maxHealth = this.entityLivingBase.getMaxHealth();
      float f = Math.max(0.0F, Math.min(health, maxHealth) / maxHealth);
      return Color.HSBtoRGB(f / 3.0F, 1.0F, 1.0F) | 0xFF000000;
   }

   private void handleText(String string, float f, float f2, int n) {
      if (Nametags.tagFontOf(this.nametags).getValue().equalsIgnoreCase("Client")) {
         SfBoldFont.FAMILY.ofSize(Nametags.fontSizeOf(this.nametags).getValue()).drawString(string, f, f2, n);
      } else {
         Nametags.minecraftOf2(this.nametags).fontRendererObj.drawString(string, f, f2, n);
      }
   }

   private float calculateAmount(String string) {
      return Nametags.tagFontOf(this.nametags).getValue().equalsIgnoreCase("Client")
         ? SfBoldFont.FAMILY.ofSize(Nametags.fontSizeOf(this.nametags).getValue()).getStringWidth(string)
         : Nametags.minecraftOf4(this.nametags).fontRendererObj.calculateNumber(string);
   }

   public NametagRenderer(Nametags nametags, EntityLivingBase entityLivingBase) {
      this.nametags = nametags;
      this.doubleValueArray = new double[]{0.0, 0.0, 0.0};
      this.entityLivingBase = entityLivingBase;
   }

   public static double[] createAmountArray(NametagRenderer nametagRenderer, double[] dArray) {
      return nametagRenderer.doubleValueArray = dArray;
   }

   private int getNumber() {
      int n = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posX - this.entityLivingBase.posX);
      int n2 = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posY - this.entityLivingBase.posY);
      int n3 = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posZ - this.entityLivingBase.posZ);
      return (int)Math.sqrt(n * n + n2 * n2 + n3 * n3);
   }

   private void handleItemStack(ItemStack itemStack, int n, float f) {
      GL11.glPushMatrix();
      GlStateManager.depthMask(true);
      GlStateManager.clear(256);
      RenderHelper.enableStandardItemLighting();
      Minecraft.getMinecraft().getRenderItem().zLevel = -150.0F;
      GlStateManager.disableDepth();
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GL11.glScaled(0.7, 0.7, 0.7);
      Minecraft.getMinecraft().getRenderItem().handleItemStack(itemStack, n, f);
      Minecraft.getMinecraft().getRenderItem().handleCustomFontRenderer(SfBold18.FONT, itemStack, n, (int)f);
      Minecraft.getMinecraft().getRenderItem().zLevel = 0.0F;
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableCull();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }

   private float getAmount() {
      float f = Minecraft.getMinecraft().thePlayer.getDistanceToEntity(this.entityLivingBase);
      Nametags module = Modules.NAMETAGS.getModule();
      boolean flag = false;
      return module.getHealthType().checkText3("Bar")
         ? (float)Math.max(this.getNumber() * (f >= 110.0F ? 0.058 : 0.032 + 4.0F / f), 1.0)
         : (float)Math.max(this.getNumber() * (f >= 110.0F ? 0.046 : 0.02 + 4.0F / f), 1.0);
   }

   private void setEntityPlayer(EntityPlayer entityPlayer) {
      ItemStack[] itemStackArray = entityPlayer.inventory.armorInventory;
      int n = 0;

      for (ItemStack itemStack : itemStackArray) {
         if (itemStack != null) {
            n -= 8;
         }
      }

      if (entityPlayer.getCurrentEquippedItem() != null) {
         n -= 8;
         ItemStack itemStack2 = entityPlayer.getCurrentEquippedItem().copy();
         if (itemStack2.hasEffect() && (itemStack2.getItem() instanceof ItemTool || itemStack2.getItem() instanceof ItemArmor)) {
            itemStack2.stackSize = 1;
         }

         this.handleItemStack(itemStack2, n, -25.0F - this.getAmount() * 1.5F);
         n += 16;
      }

      itemStackArray = entityPlayer.inventory.armorInventory;

      for (int i = 3; i >= 0; i--) {
         ItemStack itemStack3 = itemStackArray[i];
         if (itemStack3 != null) {
            this.handleItemStack(itemStack3, n, -25.0F - this.getAmount() * 1.5F);
            n += 16;
         }
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void run() {
      GL11.glPushMatrix();
      ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
      RelationType relationType = Novoline.getInstance().getRelationManager().getRelation(this.entityLivingBase.getName());
      float f = (float)(this.doubleValueArray[0] / scaledResolution.getScaleFactor());
      float f2 = (float)(this.doubleValueArray[1] / scaledResolution.getScaleFactor());
      float f3 = (float)(this.doubleValueArray[2] / scaledResolution.getScaleFactor());
      Nametags module = Modules.NAMETAGS.getModule();
      List list = module.getContent().getValue();
      List list2 = module.getAdditions().getValue();
      String string = list2.contains("Health")
         ? (module.getHealthType().checkText3("Value") ? " " + (int)(this.entityLivingBase.getHealth() + this.entityLivingBase.getAbsorptionAmount()) : "")
         : "";
      String string2 = list.contains("Distance")
         ? " " + (int)Nametags.minecraftOf3(this.nametags).thePlayer.getDistanceToEntity(this.entityLivingBase) + "m"
         : "";
      String formattedText = this.entityLivingBase.getDisplayName().getFormattedText();
      GL11.glTranslatef(f, f2, f3);
      switch (Minecraft.getMinecraft().gameSettings.guiScale) {
         case 0:
         case 1:
         case 2:
         case 3:
         default:
            if (!(this.doubleValueArray[2] < 0.0) && !(this.doubleValueArray[2] >= 1.0)) {
               ScaledResolution scaledResolution2 = new ScaledResolution(Nametags.minecraftOf(this.nametags));
               double d = scaledResolution2.getScaleFactor() / Math.pow(scaledResolution2.getScaleFactor(), 2.0);
               GL11.glScaled(d, d, d);
               GlStateManager.disableDepth();
               KillAura killAura = Modules.KILLAURA.getModule();
               String string4 = (
                     relationType == RelationType.FRIEND
                        ? EnumChatFormatting.AQUA + "[FRIEND] "
                        : (
                           killAura.isEnabled() && killAura.getFilters().contains("Teams") && TeamUtils.isTeammate(this.entityLivingBase)
                              ? "§a[TEAM]§c "
                              : (relationType == RelationType.TARGET ? "§c[TARGET]§r " : "")
                        )
                  )
                  + EnumChatFormatting.RESET
                  + formattedText
                  + EnumChatFormatting.GRAY
                  + string2;
               float f4 = Math.abs(-(this.calculateAmount(string4) / 2.0F) - 3.0F - (this.calculateAmount(string4) / 2.0F + 4.0F));
               float f5 = (int)(this.entityLivingBase.getMaxHealth() + this.entityLivingBase.getAbsorptionAmount());
               float f6 = 100.0F / f5;
               float f7 = (int)((this.entityLivingBase.getHealth() + this.entityLivingBase.getAbsorptionAmount()) * f6);
               float f8 = f4 / 100.0F;
               int n = list2.contains("Health") && module.getHealthType().checkText3("Value") ? 5 : 0;
               float f9 = this.calculateAmount(string4) / 2.0F;
               ScaledResolution scaledResolution3 = new ScaledResolution(Minecraft.getMinecraft());
               scaledResolution3.getScaledWidth();
               scaledResolution3.getScaledHeight();
               SfBold20.FONT.getStringWidth(string4);
               if (list2.contains("Background")) {
                  RenderUtils.drawRect(
                     (double)(-f9 - 2.0F - n),
                     (double)(-8.0F - this.getAmount()),
                     (double)(
                        this.calculateAmount(string4 + string) / 2.0F
                           + (module.getHealthType().checkText3("Bar") ? 2.0F : this.calculateAmount(string) - 3.0F - n)
                     ),
                     (list2.contains("Health") ? (module.getHealthType().checkText3("Bar") ? 6 : 5) : 5) - this.getAmount()
                        + 0.6 * Math.max(0, Nametags.fontSizeOf(this.nametags).getValue() - 20),
                     new Color(
                           relationType == RelationType.TARGET ? 100 : 0,
                           relationType != RelationType.FRIEND
                                 && (!killAura.isEnabled() || !killAura.getFilters().contains("Teams") || !TeamUtils.isTeammate(this.entityLivingBase))
                              ? 0
                              : 90,
                           relationType == RelationType.FRIEND ? 120 : (TeamUtils.isTeammate(this.entityLivingBase) ? 15 : 0),
                           module.getBackgroundAlpha().getValue()
                        )
                        .getRGB()
                  );
               }

               if (list.contains("Armor")) {
                  this.setEntityPlayer((EntityPlayer)this.entityLivingBase);
               }

               this.handleText(string4, -f9 - n, -this.getAmount() - 5.0F, 16777215);
               this.handleText(string, f9 - n, -this.getAmount() - 5.0F, this.getNumber2());
               if (list2.contains("Health") && module.getHealthType().checkText3("Bar")) {
                  double d2 = 0.6 * Math.max(0, Nametags.fontSizeOf(this.nametags).getValue() - 20);
                  RenderUtils.drawRect(
                     (double)(-f9 - 2.0F),
                     5.0F - this.getAmount() + d2,
                     (double)(-f9 - 5.0F + f7 * f8),
                     6.0F - this.getAmount() + d2,
                     this.getNumber2()
                  );
               }

               GlStateManager.enableDepth();
               GL11.glPopMatrix();
            } else {
               GL11.glPopMatrix();
            }
      }
   }

   public static EntityLivingBase createEntityLivingBase(NametagRenderer nametagRenderer) {
      return nametagRenderer.entityLivingBase;
   }

   private double[] computeAmountArray(double d, double d2, double d3) {
      FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(3);
      IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
      FloatBuffer floatBuffer2 = BufferUtils.createFloatBuffer(16);
      FloatBuffer floatBuffer3 = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2982, floatBuffer2);
      GL11.glGetFloat(2983, floatBuffer3);
      boolean flag = false;
      GL11.glGetInteger(2978, intBuffer);
      boolean flag2 = GLU.gluProject((float)d, (float)d2, (float)d3, floatBuffer2, floatBuffer3, intBuffer, floatBuffer);
      return flag2 ? new double[]{floatBuffer.get(0), Display.getHeight() - floatBuffer.get(1), floatBuffer.get(2)} : null;
   }

   public static double[] createAmountArray(NametagRenderer nametagRenderer, double d, double d2, double d3) {
      return nametagRenderer.computeAmountArray(d, d2, d3);
   }
}
