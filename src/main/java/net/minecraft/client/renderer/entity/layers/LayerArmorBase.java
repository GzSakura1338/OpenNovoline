package net.minecraft.client.renderer.entity.layers;

import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomItems;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersRender;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.GlintColorize;

public abstract class LayerArmorBase<T extends ModelBase> implements LayerRenderer<EntityLivingBase> {
   public static final ResourceLocation ENCHANTED_ITEM_GLINT_RES = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   private static final Map ARMOR_TEXTURE_RES_MAP = Maps.newHashMap();
   public ModelBase modelArmor;
   private final RendererLivingEntity renderer;
   private float colorR;
   public ModelBase modelLeggings;
   private float alpha = 1.0F;
   private float colorB;
   private float colorG;
   private boolean skipRenderGlint;

   public LayerArmorBase(RendererLivingEntity renderer) {
      this.colorR = 1.0F;
      this.colorG = 1.0F;
      this.colorB = 1.0F;
      this.renderer = renderer;
      this.initArmor();
   }

   public abstract void initArmor();

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void renderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n) {
      ItemStack itemStack = this.getCurrentArmor(entityLivingBase, n);
      if (itemStack != null && itemStack.getItem() instanceof ItemArmor) {
         ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
         ModelBase modelBase = this.getArmorModel(n);
         modelBase.setModelAttributes(this.renderer.getMainModel());
         modelBase.setLivingAnimations(entityLivingBase, f, f2, f3);
         if (Reflector.reflectorClass212.isActive()) {
            modelBase = this.getArmorModelHook(entityLivingBase, itemStack, n, (T)modelBase);
         }

         this.setModelPartVisible((T)modelBase, n);
         boolean flag = this.isSlotForLeggings(n);
         if (!Config.isCustomItems() || !CustomItems.bindCustomArmorTexture(itemStack, flag ? 2 : 1, (String)null)) {
            if (Reflector.reflectorMethod58.isActive()) {
               this.renderer.bindTexture(this.getArmorResource(entityLivingBase, itemStack, flag ? 2 : 1, (String)null));
            } else {
               this.renderer.bindTexture(this.getArmorResource(itemArmor, flag));
            }
         }

         if (Reflector.reflectorMethod58.isActive()) {
            int n2 = itemArmor.getColor(itemStack);
            if (n2 != -1) {
               float f8 = (n2 >> 16 & 0xFF) / 255.0F;
               float f9 = (n2 >> 8 & 0xFF) / 255.0F;
               float f10 = (n2 & 0xFF) / 255.0F;
               GlStateManager.color(this.colorR * f8, this.colorG * f9, this.colorB * f10, this.alpha);
               modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
               if (!Config.isCustomItems() || !CustomItems.bindCustomArmorTexture(itemStack, flag ? 2 : 1, "overlay")) {
                  this.renderer.bindTexture(this.getArmorResource(entityLivingBase, itemStack, flag ? 2 : 1, "overlay"));
               }
            }

            GlStateManager.color(this.colorR, this.colorG, this.colorB, this.alpha);
            modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
            if (!this.skipRenderGlint
               && itemStack.isItemEnchanted()
               && (!Config.isCustomItems() || !CustomItems.renderCustomArmorEffect(entityLivingBase, itemStack, modelBase, f, f2, f3, f4, f5, f6, f7))) {
               this.renderGlint(entityLivingBase, modelBase, f, f2, f3, f4, f5, f6, f7);
            }

            return;
         }

         switch (itemArmor.getArmorMaterial()) {
            case LEATHER:
               int n3 = itemArmor.getColor(itemStack);
               float f11 = (n3 >> 16 & 0xFF) / 255.0F;
               float f12 = (n3 >> 8 & 0xFF) / 255.0F;
               float f13 = (n3 & 0xFF) / 255.0F;
               GlStateManager.color(this.colorR * f11, this.colorG * f12, this.colorB * f13, this.alpha);
               modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
               if (!Config.isCustomItems() || !CustomItems.bindCustomArmorTexture(itemStack, flag ? 2 : 1, "overlay")) {
                  this.renderer.bindTexture(this.getArmorResource(itemArmor, flag, "overlay"));
               }
            case CHAIN:
            case IRON:
            case GOLD:
            case DIAMOND:
               GlStateManager.color(this.colorR, this.colorG, this.colorB, this.alpha);
               modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
         }

         if (!this.skipRenderGlint
            && itemStack.isItemEnchanted()
            && (!Config.isCustomItems() || !CustomItems.renderCustomArmorEffect(entityLivingBase, itemStack, modelBase, f, f2, f3, f4, f5, f6, f7))) {
            this.renderGlint(entityLivingBase, modelBase, f, f2, f3, f4, f5, f6, f7);
         }
      }
   }

   private ResourceLocation getArmorResource(ItemArmor itemArmor, boolean flag) {
      return this.getArmorResource(itemArmor, flag, (String)null);
   }

   private ResourceLocation getArmorResource(ItemArmor itemArmor, boolean flag, String string) {
      String string2 = String.format(
         "textures/models/armor/%s_layer_%d%s.png", itemArmor.getArmorMaterial().getName(), flag ? 2 : 1, string == null ? "" : String.format("_%s", string)
      );
      ResourceLocation resourceLocation = (ResourceLocation)ARMOR_TEXTURE_RES_MAP.get(string2);
      if (resourceLocation == null) {
         resourceLocation = new ResourceLocation(string2);
         ARMOR_TEXTURE_RES_MAP.put(string2, resourceLocation);
      }

      return resourceLocation;
   }

   private void handleAmount(float f, float f2, float f3) {
      GlintColorize module = Modules.GLINTCOLORIZE.getModule();
      if (module.isEnabled()) {
         RenderUtils.glColor(module.getNumber());
      } else {
         GlStateManager.color(f, f2, f3, 1.0F);
      }
   }

   public ItemStack getCurrentArmor(EntityLivingBase entityLivingBase, int n) {
      return entityLivingBase.getCurrentArmor(n - 1);
   }

   private void renderGlint(EntityLivingBase entityLivingBase, ModelBase modelBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if ((!Config.isCustomItems() || CustomItems.isUseGlint()) && (!Shaders.shaderPackLoaded || !Shaders.isShadowPass)) {
         float f8 = entityLivingBase.ticksExisted + f3;
         this.renderer.bindTexture(ENCHANTED_ITEM_GLINT_RES);
         if (Shaders.shaderPackLoaded) {
            Shaders.handleNumber(17);
         }

         GlStateManager.enableBlend();
         GlStateManager.depthFunc(514);
         GlStateManager.depthMask(false);
         float f9 = 0.5F;
         GlStateManager.color(f9, f9, f9, 1.0F);

         for (int i = 0; i < 2; i++) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(768, 1);
            float f10 = 0.76F;
            float f11 = 0.5F * f10;
            float f12 = 0.25F * f10;
            float f13 = 0.8F * f10;
            this.handleAmount(f11, f12, f13);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            float f14 = 0.33333334F;
            GL11.glScalef(f14, f14, f14);
            GL11.glRotatef(30.0F - i * 60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.0F, f8 * (0.001F + i * 0.003F) * 20.0F, 0.0F);
            GL11.glMatrixMode(5888);
            modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
         }

         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         GlStateManager.enableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.depthFunc(515);
         GlStateManager.disableBlend();
         if (Shaders.shaderPackLoaded) {
            ShadersRender.renderEnchantedGlintEnd();
         }
      }
   }

   public ResourceLocation getArmorResource(Entity entity, ItemStack itemStack, int n, String string) {
      ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
      String name = itemArmor.getArmorMaterial().getName();
      String string3 = "minecraft";
      int n2 = name.indexOf(58);
      if (n2 != -1) {
         string3 = name.substring(0, n2);
         name = name.substring(n2 + 1);
      }

      String string4 = String.format("%s:textures/models/armor/%s_layer_%d%s.png", string3, name, n == 2 ? 2 : 1, string == null ? "" : String.format("_%s", string));
      string4 = Reflector.createString(Reflector.reflectorMethod58, entity, itemStack, string4, n, string);
      ResourceLocation resourceLocation = (ResourceLocation)ARMOR_TEXTURE_RES_MAP.get(string4);
      if (resourceLocation == null) {
         resourceLocation = new ResourceLocation(string4);
         ARMOR_TEXTURE_RES_MAP.put(string4, resourceLocation);
      }

      return resourceLocation;
   }

   public abstract void setModelPartVisible(T t, int n);

   public T getArmorModelHook(EntityLivingBase entityLivingBase, ItemStack itemStack, int n, T t) {
      return (T)t;
   }

   public ModelBase getArmorModel(int n) {
      return this.isSlotForLeggings(n) ? this.modelLeggings : this.modelArmor;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   @Override
   public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 4);
      this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 3);
      this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 2);
      this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 1);
   }

   private boolean isSlotForLeggings(int n) {
      return n == 2;
   }
}
