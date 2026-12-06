package wtf.novoline.gui.alt.preview;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PreviewPlayer extends EntityOtherPlayerMP {
   private static final List<ItemStack> LIST = Arrays.asList(
      new ItemStack(Items.bow),
      new ItemStack(Items.iron_sword),
      new ItemStack(Items.wooden_sword),
      new ItemStack(Items.stone_pickaxe),
      new ItemStack(Items.diamond_pickaxe),
      new ItemStack(Items.iron_ingot),
      new ItemStack(Blocks.cobblestone),
      new ItemStack(Blocks.red_flower)
   );
   private String text;
   private final ResourceLocation resourceLocation;
   private final JsonParser jsonParser = new JsonParser();

   @Override
   public String getSkinType() {
      return this.text;
   }

   @Nullable
   @Override
   public ResourceLocation getLocationSkin() {
      return this.resourceLocation;
   }

   public PreviewPlayer(@NotNull GameProfile gameProfile, @Nullable ResourceLocation resourceLocation) {
      super(new FakeWorld(), gameProfile);
      boolean flag = false;

      label29: {
         try {
            ((Collection<com.mojang.authlib.properties.Property>)this.gameProfile.getProperties().asMap().get("textures"))
               .stream()
               .findFirst()
               .map(
                  property -> this.jsonParser
                     .parse(new String(Base64.getDecoder().decode(property.getValue())))
                     .getAsJsonObject()
                     .getAsJsonObject("textures")
                     .getAsJsonObject("SKIN")
               )
               .ifPresent(jsonObject -> this.text = jsonObject.has("metadata") ? jsonObject.getAsJsonObject("metadata").get("model").getAsString() : "default");
         } catch (Throwable throwable) {
            if (this.text == null) {
               this.text = "slim";
            }
            break label29;
         }

         if (this.text == null) {
            this.text = "slim";
         }
      }

      if (resourceLocation != null) {
         this.resourceLocation = resourceLocation;
      } else {
         this.resourceLocation = this.text.equals("default") ? DefaultPlayerSkin.TEXTURE_STEVE : DefaultPlayerSkin.TEXTURE_ALEX;
      }

      this.setCurrentItemOrArmor(0, (ItemStack)LIST.get(ThreadLocalRandom.current().nextInt(LIST.size())));
   }
}
