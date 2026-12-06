package wtf.novoline.module.misc;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import wtf.novoline.module.misc.UHCCrafts;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.gui.UhcRecipe;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class UhcRecipes {
   private UHCCrafts uHCCrafts;
   public final UHCCrafts uHCCrafts2;
   private final float floatValue;
   private final float floatValue2;
   private int intValue;
   private float floatValue3;
   private float floatValue4;
   private UhcRecipe uhcRecipe;

   public void handleText(String string, Item item, int n) {
      if (string.equals("Flaming Artifact")) {
         Item item2 = Item.getItemFromBlock(Blocks.stained_glass);
         if (item == item2) {
            this.intValue = UHCCrafts.minecraftOf11(this.uHCCrafts2).thePlayer.findSlot(item, 1);
         }
      } else if (string.equals("Eve's Temptation")) {
         if (item == Items.dye) {
            this.intValue = UHCCrafts.minecraftOf6(this.uHCCrafts2).thePlayer.findSlot(item, 15);
         }
      } else if (string.equals("Healing Fruit")) {
         if (item == Items.dye) {
            this.intValue = UHCCrafts.minecraftOf16(this.uHCCrafts2).thePlayer.findSlot(item, 15);
         }
      } else if (string.equals("Potion of Velocity")) {
         if (item == Items.dye) {
            this.intValue = UHCCrafts.minecraftOf3(this.uHCCrafts2).thePlayer.findSlot(item, 3);
         }
      } else if (string.equals("Sugar Rush")) {
         Item item3 = Item.getItemFromBlock(Blocks.sapling);
         if (item == item3) {
            this.intValue = UHCCrafts.minecraftOf5(this.uHCCrafts2).thePlayer.findSlot(item, 0);
         }
      } else if (string.equals("Treasure of El Dorado")) {
         Item item4 = Item.getItemFromBlock(Blocks.wool);
         if (item == item4) {
            this.intValue = UHCCrafts.minecraftOf18(this.uHCCrafts2).thePlayer.findSlot(item, n == 1 ? 14 : 0);
         }
      } else if (string.equals("Flask of Ichor")) {
         if (item == Items.skull) {
            this.intValue = UHCCrafts.minecraftOf(this.uHCCrafts2).thePlayer.findSlot(Items.skull, 3);
         } else if (item == Items.dye) {
            this.intValue = UHCCrafts.minecraftOf12(this.uHCCrafts2).thePlayer.findSlot(Items.dye, 0);
         }
      }
   }

   public static UhcRecipe uhcRecipeOf(UhcRecipes uhcRecipes) {
      return uhcRecipes.uhcRecipe;
   }

   public float getAmount() {
      return this.floatValue4;
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.floatValue3 && n < this.floatValue3 + 132.0F && n2 > this.floatValue4 && n2 < this.floatValue4 + 22.0F;
   }

   public UhcRecipes(UHCCrafts uHCCrafts2, UHCCrafts uHCCrafts, UhcRecipe uhcRecipe) {
      this.uHCCrafts2 = uHCCrafts2;
      this.floatValue = 132.0F;
      this.floatValue2 = 22.0F;
      this.uhcRecipe = uhcRecipe;
      this.uHCCrafts = uHCCrafts;
   }

   public List<ItemStack> getList() {
      return (List<ItemStack>)Arrays.stream(this.uhcRecipe.getIngredients()).map(item -> new ItemStack(item, 1)).collect(Collectors.toList());
   }

   public void handleNumber(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         if (this.uhcRecipe.isEnabled4()) {
            for (int i = 0; i < this.uhcRecipe.getIngredients().length; i++) {
               Item item = this.uhcRecipe.getIngredients()[i];
               if (item != null) {
                  this.intValue = UHCCrafts.minecraftOf17(this.uHCCrafts2).thePlayer.findSlot(item);
                  this.handleText(this.uhcRecipe.getName(), item, i);
                  if (this.intValue == -1) {
                     UHCCrafts.handleUHCCrafts4(this.uHCCrafts2, this.uHCCrafts2.getDisplayName(), "Not enough items to craft", 2500, NotificationType.ERROR);
                     return;
                  }
               }
            }

            if (this.uhcRecipe.getName().equals("Lucky Shears")) {
               if (UHCCrafts.minecraftOf9(this.uHCCrafts2).thePlayer.getHealth() >= 10.0F) {
                  UHCCrafts.handleUHCCrafts(
                     this.uHCCrafts2, this.uHCCrafts2.getDisplayName(), "Your health must be below 5 hearts to craft this item!", 2500, NotificationType.ERROR
                  );
                  return;
               }
            } else if (this.uhcRecipe.getName().equals("Swan Song")
               && UHCCrafts.minecraftOf4(this.uHCCrafts2).thePlayer.getHealth() >= 10.0F
               && !this.uHCCrafts2.isEnabled2()) {
               UHCCrafts.handleUHCCrafts3(
                  this.uHCCrafts2, this.uHCCrafts2.getDisplayName(), "Your health is above 5 hearts OR you have alive teammates", 2500, NotificationType.ERROR
               );
               return;
            }

            int n4 = UHCCrafts.minecraftOf19(this.uHCCrafts2).thePlayer.openContainer.windowId;

            for (int j = 0; j < this.uhcRecipe.getIngredients().length; j++) {
               Item item2 = this.uhcRecipe.getIngredients()[j];
               if (item2 != null) {
                  this.intValue = UHCCrafts.minecraftOf7(this.uHCCrafts2).thePlayer.findSlot(item2);
                  this.handleText(this.uhcRecipe.getName(), item2, j);
                  UHCCrafts.minecraftOf10(this.uHCCrafts2)
                     .playerController
                     .handleNumber(n4, this.intValue, 0, 0, UHCCrafts.minecraftOf2(this.uHCCrafts2).thePlayer);
                  UHCCrafts.minecraftOf15(this.uHCCrafts2)
                     .playerController
                     .handleNumber(n4, j + 1, 1, 0, UHCCrafts.minecraftOf14(this.uHCCrafts2).thePlayer);
                  UHCCrafts.minecraftOf8(this.uHCCrafts2)
                     .playerController
                     .handleNumber(n4, this.intValue, 0, 0, UHCCrafts.minecraftOf13(this.uHCCrafts2).thePlayer);
               }
            }
         } else {
            UHCCrafts.handleUHCCrafts2(this.uHCCrafts2, this.uHCCrafts2.getDisplayName(), "Not enough items to craft", 2500, NotificationType.ERROR);
         }
      }
   }

   public void setAmountArray(double[] dArray) {
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(this.floatValue3, this.floatValue4, 132.0, 22.0, 6.0, 2.0, new Color(31, 31, 31), dArray, true);
   }

   public void handleAmount(float f, float f2) {
      this.floatValue3 = f;
      this.floatValue4 = f2;
   }

   public ItemStack computeItemStack(Item item) {
      return new ItemStack(item, 1);
   }

   public ItemStack computeItemStack(Item item, int n) {
      return new ItemStack(item, 1, n);
   }

   public void handleNumber(int n, int n2) {
      PosteramaFont.FAMILY
         .ofSize(17)
         .drawString(
            this.uhcRecipe.getName(),
            this.floatValue3 + 23.0F,
            this.floatValue4 + 3.0F,
            this.checkNumber(n, n2) ? -1 : new Color(200, 200, 200).getRGB(),
            true
         );
      PosteramaFont.FAMILY
         .ofSize(15)
         .drawString(
            this.uhcRecipe.getNumber2() + "/" + this.uhcRecipe.getNumber() + " crafted",
            this.floatValue3 + 23.0F,
            this.floatValue4 + 12.5F,
            this.checkNumber(n, n2) ? -1 : new Color(200, 200, 200).getRGB(),
            true
         );
      RenderUtils.renderItem(this.getItemStack(), this.floatValue3 + 3.0F, this.floatValue4 + 3.0F);
   }

   public ItemStack getItemStack() {
      return new ItemStack(this.uhcRecipe.getResult(), 1);
   }

   public ItemStack computeItemStack(int n) {
      return new ItemStack(this.uhcRecipe.getResult(), 1, n);
   }
}
