package net.minecraft.client.resources;

import com.google.gson.JsonParseException;
import java.io.IOException;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePackListEntryDefault extends ResourcePackListEntry {
   private static final Logger logger = LogManager.getLogger();
   private final IResourcePack defaultResourcePack = this.mc.getResourcePackRepository().rprDefaultResourcePack;
   private final ResourceLocation resourcePackIcon;

   @Override
   public boolean canRemoveFromSelected() {
      return false;
   }

   @Override
   public void bindTexture() {
      this.mc.getTextureManager().bindTexture(this.resourcePackIcon);
   }

   @Override
   public int getCompatibility() {
      return 1;
   }

   @Override
   public boolean canBeSelected() {
      return false;
   }

   @Override
   public boolean canMoveUp() {
      return false;
   }

   @Override
   public boolean canAddToSelected() {
      return false;
   }

   public ResourcePackListEntryDefault(GuiScreenResourcePacks resourcePacksGUI) {
      super(resourcePacksGUI);

      DynamicTexture dynamicTexture;
      try {
         dynamicTexture = new DynamicTexture(this.defaultResourcePack.getPackImage());
      } catch (IOException ioException) {
         dynamicTexture = TextureUtil.missingTexture;
      }

      this.resourcePackIcon = this.mc.getTextureManager().getDynamicTextureLocation("texturepackicon", dynamicTexture);
   }

   @Override
   public String getDescription() {
      try {
         PackMetadataSection packMetadataSection = this.defaultResourcePack.getPackMetadata(this.mc.getResourcePackRepository().rprMetadataSerializer, "pack");
         if (packMetadataSection != null) {
            return packMetadataSection.getPackDescription().getFormattedText();
         }
      } catch (IOException | JsonParseException object) {
         logger.error("Couldn't load metadata info", object);
      }

      return EnumChatFormatting.RED + "Missing pack.mcmeta :(";
   }

   @Override
   public boolean canMoveDown() {
      return false;
   }

   @Override
   public String getName() {
      return "Default";
   }
}
