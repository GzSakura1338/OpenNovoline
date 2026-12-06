package net.minecraft.client.renderer.tileentity;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import org.lwjgl.opengl.GL11;

public class TileEntityItemStackRenderer {
   public static TileEntityItemStackRenderer instance = new TileEntityItemStackRenderer();
   private TileEntityEnderChest enderChest;
   private TileEntitySkull skull;
   private TileEntityBanner banner;
   private TileEntityChest normalChest = new TileEntityChest(0);
   private TileEntityChest trappedChest = new TileEntityChest(1);

   public void renderByItem(ItemStack itemStack) {
      if (itemStack.getItem() == Items.banner) {
         this.banner.setItemValues(itemStack);
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.banner, 0.0, 0.0, 0.0, 0.0F);
      } else if (itemStack.getItem() == Items.skull) {
         GameProfile gameProfile = null;
         if (itemStack.hasTagCompound()) {
            NBTTagCompound tagCompound = itemStack.getTagCompound();
            if (tagCompound.hasKey("SkullOwner", 10)) {
               gameProfile = NBTUtil.readGameProfileFromNBT(tagCompound.getCompoundTag("SkullOwner"));
            } else if (tagCompound.hasKey("SkullOwner", 8) && !tagCompound.getString("SkullOwner").isEmpty()) {
               GameProfile gameProfile2 = new GameProfile((UUID)null, tagCompound.getString("SkullOwner"));
               gameProfile = TileEntitySkull.updateGameprofile(gameProfile2);
               tagCompound.removeTag("SkullOwner");
               tagCompound.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), gameProfile));
            }
         }

         if (TileEntitySkullRenderer.instance != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.5F, 0.0F, -0.5F);
            GL11.glScalef(2.0F, 2.0F, 2.0F);
            GlStateManager.disableCull();
            TileEntitySkullRenderer.instance.renderSkull(0.0F, 0.0F, 0.0F, EnumFacing.UP, 0.0F, itemStack.getMetadata(), gameProfile, -1);
            GlStateManager.enableCull();
            GL11.glPopMatrix();
         }
      } else {
         Block block = Block.getBlockFromItem(itemStack.getItem());
         if (block == Blocks.ender_chest) {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.enderChest, 0.0, 0.0, 0.0, 0.0F);
         } else if (block == Blocks.trapped_chest) {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.trappedChest, 0.0, 0.0, 0.0, 0.0F);
         } else {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.normalChest, 0.0, 0.0, 0.0, 0.0F);
         }
      }
   }

   public TileEntityItemStackRenderer() {
      this.enderChest = new TileEntityEnderChest();
      this.banner = new TileEntityBanner();
      this.skull = new TileEntitySkull();
   }
}
