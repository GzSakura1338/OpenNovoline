package net.minecraft.client.renderer.entity.layers;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;

public class LayerCustomHead implements LayerRenderer<EntityLivingBase> {
   private final ModelRenderer headModel;

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }

   @Override
   public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      ItemStack itemStack = entityLivingBase.getCurrentArmor(3);
      if (itemStack != null && itemStack.getItem() != null) {
         Item item = itemStack.getItem();
         Minecraft minecraft = Minecraft.getMinecraft();
         GL11.glPushMatrix();
         if (entityLivingBase.isSneaking()) {
            GL11.glTranslatef(0.0F, 0.2F, 0.0F);
         }

         boolean flag = entityLivingBase instanceof EntityVillager || entityLivingBase instanceof EntityZombie && ((EntityZombie)entityLivingBase).isVillager();
         if (!flag && entityLivingBase.isChild()) {
            float f8 = 2.0F;
            float f9 = 1.4F;
            GL11.glScalef(f9 / f8, f9 / f8, f9 / f8);
            GL11.glTranslatef(0.0F, 16.0F * f7, 0.0F);
         }

         this.headModel.postRender(0.0625F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (item instanceof ItemBlock) {
            float f10 = 0.625F;
            GL11.glTranslatef(0.0F, -0.25F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(f10, -f10, -f10);
            if (flag) {
               GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
            }

            minecraft.getItemRenderer().renderItem(entityLivingBase, itemStack, ItemCameraTransforms.TransformType.HEAD);
         } else if (item == Items.skull) {
            float f11 = 1.1875F;
            GL11.glScalef(f11, -f11, -f11);
            if (flag) {
               GL11.glTranslatef(0.0F, 0.0625F, 0.0F);
            }

            GameProfile gameProfile = null;
            if (itemStack.hasTagCompound()) {
               NBTTagCompound tagCompound = itemStack.getTagCompound();
               if (tagCompound.hasKey("SkullOwner", 10)) {
                  gameProfile = NBTUtil.readGameProfileFromNBT(tagCompound.getCompoundTag("SkullOwner"));
               } else if (tagCompound.hasKey("SkullOwner", 8)) {
                  String string = tagCompound.getString("SkullOwner");
                  if (!StringUtils.isEmpty(string)) {
                     gameProfile = TileEntitySkull.updateGameprofile(new GameProfile((UUID)null, string));
                     tagCompound.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), gameProfile));
                  }
               }
            }

            TileEntitySkullRenderer.instance.renderSkull(-0.5F, 0.0F, -0.5F, EnumFacing.UP, 180.0F, itemStack.getMetadata(), gameProfile, -1);
         }

         GL11.glPopMatrix();
      }
   }

   public LayerCustomHead(ModelRenderer headModel) {
      this.headModel = headModel;
   }
}
