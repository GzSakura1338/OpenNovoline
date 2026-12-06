package wtf.novoline.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class UhcRecipe {
   private final int intValue;
   private int intValue2;
   private boolean flag;
   private final String name;
   private final Item result;
   private final Item[] ingredients;
   public final UhcRecipeBook uhcRecipeBook;
   private boolean flag2;

   public Item[] getIngredients() {
      return this.ingredients;
   }

   public String getName() {
      return this.name;
   }

   public int calculateNumber(Item item) {
      int n = 0;
      int n2 = 80;
      InventoryPlayer inventoryPlayer = Minecraft.getMinecraft().thePlayer.inventory;

      for (int i = 9; i < 45; i++) {
         ItemStack itemStack = inventoryPlayer.getStackInSlot(i);
         if ((itemStack == null || itemStack.getItem() == null) && itemStack.getItem() == item) {
            n += itemStack.stackSize;
         }
      }

      return n;
   }

   public Item getResult() {
      return this.result;
   }

   public boolean isEnabled4() {
      Item[] ingredients = this.getIngredients();
      int n = 80;

      for (Item item : ingredients) {
         if (UhcRecipeBook.createMinecraft(this.uhcRecipeBook).thePlayer.countItem(item)
            < UhcRecipeBook.createMinecraft(this.uhcRecipeBook).thePlayer.countOccurrences(this.getIngredients(), item)) {
            return false;
         }
      }

      return true;
   }

   public boolean isEnabled2() {
      return this.flag2;
   }

   public int getNumber2() {
      return this.intValue2;
   }

   public void setState2(boolean flag) {
      this.flag = flag;
   }

   public void run() {
      this.setNumber(this.intValue2 + 1);
   }

   public boolean isEnabled() {
      return this.flag2 && this.intValue2 < (this.flag ? this.intValue + 1 : this.intValue);
   }

   public UhcRecipe(UhcRecipeBook uhcRecipeBook, String name, Item result, int intValue, Item[] ingredients) {
      this.uhcRecipeBook = uhcRecipeBook;
      this.name = name;
      this.result = result;
      this.intValue = intValue;
      this.ingredients = ingredients;
   }

   public void setState(boolean flag) {
      this.flag2 = flag;
   }

   public boolean isEnabled3() {
      return this.flag;
   }

   public int getNumber() {
      return this.intValue;
   }

   public void setNumber(int n) {
      this.intValue2 = n;
   }
}
