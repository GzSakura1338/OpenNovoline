package wtf.novoline.module.player;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.gui.SlotSelectorScreen;
import wtf.novoline.gui.ItemWhitelistScreen;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import net.minecraft.item.ItemGlassBottle;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemSlab;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.utils.notification.NotificationType;

public final class InventoryManager extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("blocks")
   private final IntegerValue blocks;
   @ConfigKey("pickaxe-slot")
   private final IntegerValue pickaxeSlot;
   @ConfigKey("keep-items")
   private final MultiSelectValue<String> keepItems;
   private final Timer timer = new Timer();
   @ConfigKey("head-slot")
   private final IntegerValue headSlot;
   @ConfigKey("gapple-slot")
   private final IntegerValue gappleSlot;
   @ConfigKey("custom-sort-ids")
   private MultiSelectValue<Integer> customSortIds;
   @ConfigKey("shovel-slot")
   private final IntegerValue shovelSlot;
   @ConfigKey("axe-slot")
   private final IntegerValue axeSlot;
   @ConfigKey("auto-disable")
   private final BooleanValue autoDisable;
   @ConfigKey("open-inventory")
   private final BooleanValue openInventory;
   @ConfigKey("arrows")
   private final IntegerValue arrows;
   @ConfigKey("bow-slot")
   private final IntegerValue bowSlot;
   @ConfigKey("weapon-slot")
   private final IntegerValue weaponSlot;
   @ConfigKey("delay")
   private final IntegerValue delay;
   @ConfigKey("no-move")
   private final BooleanValue noMove;
   @ConfigKey("sort-mode")
   private final StringValue sortMode;
   @ConfigKey("inventory-cleaner")
   private final BooleanValue inventoryCleaner = BooleanValue.createBooleanValue(true);

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      ChestStealer.createText();
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         if (ServerUtils.isPlaying(HypixelGame.PRE) || ServerUtils.isPlaying(HypixelGame.LOBBY) || this.noMove.getValue() && this.minecraft.thePlayer.isMoving()) {
            return;
         }

         if (this.openInventory.getValue()
            ? this.minecraft.currentScreen instanceof GuiInventory
            : this.minecraft.currentScreen == null || this.minecraft.currentScreen instanceof GuiInventory || this.minecraft.currentScreen instanceof GuiChat) {
            int n = this.weaponSlot.getValue() - 1;
            int n2 = this.pickaxeSlot.getValue() - 1;
            int n3 = this.bowSlot.getValue() - 1;
            int n4 = this.shovelSlot.getValue() - 1;
            int n5 = this.axeSlot.getValue() - 1;
            int n6 = this.headSlot.getValue() - 1;
            int n7 = this.gappleSlot.getValue() - 1;
            boolean flag = this.keepItems.contains("Pickaxe");
            boolean flag2 = this.keepItems.contains("Shovel");
            boolean flag3 = this.keepItems.contains("Axe");
            boolean flag4 = this.keepItems.contains("Sword");
            boolean flag5 = this.keepItems.contains("Bow");
            boolean flag6 = this.keepItems.contains("Head");
            boolean flag7 = this.keepItems.contains("Golden Apple");
            AutoArmor module = Modules.AUTOARMOR.getModule();
            int n8 = this.delay.getValue() * 50;
            int n9 = module.getNumber() * 50;

            for (int i = 9; i < 45; i++) {
               ItemStack itemStack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (itemStack != null && !itemStack.getDisplayName().contains("§7(Right Click)") && this.timer.hasWallTimeElapsed(n8)) {
                  if (this.isBestSword(itemStack) && flag4 && this.getHotbarSlotFreeFlags(n)[0]) {
                     this.minecraft.thePlayer.swap(i, n);
                     this.timer.reset();
                  } else if (this.isBestPickaxe(itemStack) && flag && this.getHotbarSlotFreeFlags(n2)[2]) {
                     this.minecraft.thePlayer.swap(i, n2);
                     this.timer.reset();
                  } else if (this.isBestAxe(itemStack) && flag3 && this.getHotbarSlotFreeFlags(n5)[1]) {
                     this.minecraft.thePlayer.swap(i, n5);
                     this.timer.reset();
                  } else if (this.isBestBow(itemStack) && flag5 && this.getHotbarSlotFreeFlags(n3)[5]) {
                     this.minecraft.thePlayer.swap(i, n3);
                     this.timer.reset();
                  } else if (this.isPlayerHead(itemStack) && flag6 && this.getHotbarSlotFreeFlags(n6)[4]) {
                     this.minecraft.thePlayer.swap(i, n6);
                     this.timer.reset();
                  } else if (this.isBestShovel(itemStack) && flag2 && this.getHotbarSlotFreeFlags(n4)[3]) {
                     this.minecraft.thePlayer.swap(i, n4);
                     this.timer.reset();
                  } else if (this.isGoldenApple(itemStack) && flag7 && this.getHotbarSlotFreeFlags(n7)[6]) {
                     this.minecraft.thePlayer.swap(i, n7);
                     this.timer.reset();
                  }
               }
            }

            for (int j = 9; j < 45; j++) {
               if (this.minecraft.thePlayer.getSlotFromPlayerContainer(j).getHasStack()) {
                  ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(j).getStack();
                  if (this.inventoryCleaner.getValue()
                     && stack != null
                     && this.checkItemStack2(stack)
                     && this.timer.hasElapsed(n8)
                     && module.getTimer().hasElapsed(n9)) {
                     this.minecraft.thePlayer.dropSlotInOwnContainer(j);
                     this.timer.reset();
                  }
               }
            }
         }
      }
   }

   private int countBestPickaxes() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemPickaxe && this.isBestPickaxe(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   private boolean isGoldenApple(@NonNull ItemStack itemStack) {
      return itemStack.getItem() instanceof ItemAppleGold;
   }

   private boolean[] getHotbarSlotFreeFlags(int n) {
      ChestStealer.createText();
      return new boolean[]{
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isBestSword(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isBestAxe(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isBestPickaxe(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isBestShovel(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isPlayerHead(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isBestBow(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack()),
         !this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getHasStack() || !this.isGoldenApple(this.minecraft.thePlayer.getSlotFromPlayerContainer(n + 36).getStack())
      };
   }

   public IntegerValue getBlocks() {
      return this.blocks;
   }

   public IntegerValue getAxeSlot() {
      return this.axeSlot;
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      String string = ChestStealer.createText();
      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("IM_NO_MOVE") || settingChangeEvent.getSettingKey().equals("DISABLER_CLICK_BYPASS_ENABLED")) {
         this.run();
      }
   }

   private int countArrows() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() == Items.arrow) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   private int countBestAxes() {
      int n = 0;
      ChestStealer.createText();

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemAxe && this.isBestAxe(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   private boolean isBestBow(@NonNull ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemBow)) {
         return false;
      } else {
         float f = this.getBowScore(itemStack);
         ItemStack itemStack2 = null;

         for (int i = 9; i < 45; i++) {
            if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
               itemStack2 = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (this.getBowScore(itemStack2) > f && itemStack2.getItem() instanceof ItemBow) {
                  return false;
               }
            }
         }

         return this.getBowScore(itemStack) > this.getBowScore(itemStack2) ? true : itemStack.getItemDamage() <= itemStack2.getItemDamage();
      }
   }

   public MultiSelectValue<Integer> getCustomSortIds() {
      return this.customSortIds;
   }

   private float getBowScore(ItemStack itemStack) {
      return 1
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, itemStack)
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, itemStack)
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, itemStack);
   }

   public IntegerValue getGappleSlot() {
      return this.gappleSlot;
   }

   private int countCoal() {
      int n = 0;
      ChestStealer.createText();

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() == Items.coal) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   public IntegerValue getPickaxeSlot() {
      return this.pickaxeSlot;
   }

   private boolean isBestSword(ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemSword)) {
         return false;
      } else {
         float f = this.getDamageScore(itemStack);
         ItemStack itemStack2 = null;

         for (int i = 9; i < 45; i++) {
            if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
               itemStack2 = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (this.getDamageScore(itemStack2) > f && itemStack2.getItem() instanceof ItemSword) {
                  return false;
               }
            }
         }

         return this.getDamageScore(itemStack) > this.getDamageScore(itemStack2) ? true : itemStack.getItemDamage() <= itemStack2.getItemDamage();
      }
   }

   private int countBestSwords() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemSword && this.isBestSword(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   public BooleanValue getInventoryCleaner() {
      return this.inventoryCleaner;
   }

   private boolean isPlayerHead(@NonNull ItemStack itemStack) {
      String string = ChestStealer.createText();
      return itemStack.getItem() instanceof ItemSkull
         && itemStack.getDisplayName().contains("Head")
         && !itemStack.getDisplayName().equalsIgnoreCase("Wither Skeleton Skull")
         && !itemStack.getDisplayName().equalsIgnoreCase("Zombie Head")
         && !itemStack.getDisplayName().equalsIgnoreCase("Creeper Head")
         && !itemStack.getDisplayName().equalsIgnoreCase("Skeleton Skull");
   }

   public IntegerValue getWeaponSlot() {
      return this.weaponSlot;
   }

   private boolean isBadPotion(ItemStack itemStack) {
      String string = ChestStealer.createText();
      if (itemStack != null && itemStack.getItem() instanceof ItemPotion) {
         ItemPotion itemPotion = (ItemPotion)itemStack.getItem();
         return itemPotion.getEffects(itemStack) == null || this.hasBadEffect(itemStack, itemPotion);
      } else {
         return false;
      }
   }

   public BooleanValue getOpenInventory() {
      return this.openInventory;
   }

   public MultiSelectValue<String> getKeepItems() {
      return this.keepItems;
   }

   public IntegerValue getHeadSlot() {
      return this.headSlot;
   }

   private boolean isBestPickaxe(ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemPickaxe)) {
         return false;
      } else {
         float f = this.getToolScore(itemStack);
         ItemStack itemStack2 = null;

         for (int i = 9; i < 45; i++) {
            if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
               itemStack2 = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (this.getToolScore(itemStack2) > f && itemStack2.getItem() instanceof ItemPickaxe) {
                  return false;
               }
            }
         }

         return this.getToolScore(itemStack) > this.getToolScore(itemStack2) ? true : itemStack.getItemDamage() <= itemStack2.getItemDamage();
      }
   }

   @Override
   public void onDisable() {
      this.timer.reset();
   }

   @Override
   public void onEnable() {
   }

   private int countBestShovels() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemSpade && this.isBestShovel(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   public boolean hasBadEffect(ItemStack itemStack, ItemPotion itemPotion) {
      ChestStealer.createText();

      for (PotionEffect potionEffect : itemPotion.getEffects(itemStack)) {
         int potionID = potionEffect.getPotionID();
         Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
         if (potion.isBadEffect()) {
            return true;
         }
      }

      return false;
   }

   private float getDamageScore(@NonNull ItemStack itemStack) {
      float f = 0.0F;
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (item instanceof ItemTool) {
         f += ((ItemTool)item).getDamageVsEntity2();
      } else if (item instanceof ItemSword) {
         f += ((ItemSword)item).getAttackDamage();
      }

      return f
         + (
            EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, itemStack) * 1.25F
               + EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, itemStack) * 0.3F
         );
   }

   private boolean checkItemStack2(ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      String displayName = itemStack.getDisplayName();
      int n = Item.getIdFromItem(item);
      if (n != 58
         && !displayName.toLowerCase().contains(EnumChatFormatting.OBFUSCATED + "||")
         && !displayName.contains(new Color(0, 255, 0, 255) + "Game Menu " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.AQUA + "" + EnumChatFormatting.BOLD + "Spectator Settings " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.AQUA + "" + EnumChatFormatting.BOLD + "Play Again " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "" + EnumChatFormatting.BOLD + "Teleporter " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "SkyWars Challenges " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Collectibles " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Kit Selector " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Kill Effect Selector " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.WHITE + "Players: " + EnumChatFormatting.RED + "Hidden " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Shop " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.WHITE + "Players: " + EnumChatFormatting.RED + "Visible " + EnumChatFormatting.GRAY + "(Right Click)")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GOLD + "Excalibur")
         && !displayName.equalsIgnoreCase("aDragon Sword")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Cornucopia")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.RED + "Bloodlust")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.RED + "Artemis' Bow")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GREEN + "Miner's Blessing")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GOLD + "Axe of Perun")
         && !displayName.equalsIgnoreCase(EnumChatFormatting.GOLD + "Cornucopia")
         && n != 116
         && n != 145
         && !displayName.equalsIgnoreCase("§aAndúril")
         && n != 259
         && n != 46
         && n != 165) {
         boolean flag = this.keepItems.contains("Pickaxe");
         boolean flag2 = this.keepItems.contains("Shovel");
         boolean flag3 = this.keepItems.contains("Axe");
         boolean flag4 = this.keepItems.contains("Sword");
         boolean flag5 = this.keepItems.contains("Bow");
         boolean flag6 = this.keepItems.contains("Head");
         int n2 = this.weaponSlot.getValue() - 1;
         int n3 = this.pickaxeSlot.getValue() - 1;
         int n4 = this.bowSlot.getValue() - 1;
         int n5 = this.shovelSlot.getValue() - 1;
         int n6 = this.axeSlot.getValue() - 1;
         int n7 = this.headSlot.getValue() - 1;
         if ((
               (!this.isBestShovel(itemStack) || this.countBestShovels() >= 2)
                     && (!(itemStack.getItem() instanceof ItemSpade) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n5))
                  || !flag2
            )
            && (
               (!this.isBestBow(itemStack) || this.getNumber4() >= 2)
                     && (!(itemStack.getItem() instanceof ItemBow) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n4))
                  || !flag5
            )
            && (
               (!this.isPlayerHead(itemStack) || this.countSkulls() >= 2)
                     && (!(itemStack.getItem() instanceof ItemSkull) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n7))
                  || !flag6
            )
            && (
               (!this.isBestAxe(itemStack) || this.countBestAxes() >= 2)
                     && (!(itemStack.getItem() instanceof ItemAxe) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n6))
                  || !flag3
            )
            && (
               (!this.isBestPickaxe(itemStack) || this.countBestPickaxes() >= 2)
                     && (!(itemStack.getItem() instanceof ItemPickaxe) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n3))
                  || !flag
            )
            && (
               (!this.isBestSword(itemStack) || this.countBestSwords() >= 2)
                     && (!(itemStack.getItem() instanceof ItemSword) || itemStack != this.minecraft.thePlayer.inventory.getStackInSlot(n2))
                  || !flag4
            )) {
            if (item instanceof ItemArmor) {
               AutoArmor module = Modules.AUTOARMOR.getModule();

               for (int i = 1; i < 5; i++) {
                  if (this.minecraft.thePlayer.getSlotFromPlayerContainer(4 + i).getHasStack()) {
                     ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(4 + i).getStack();
                     if (module.checkItemStack(stack, i)) {
                        continue;
                     }
                  }

                  if (module.checkItemStack(itemStack, i)) {
                     return false;
                  }
               }
            }

            Scaffold scaffold = Modules.SCAFFOLD.getModule();
            boolean flag7 = this.sortMode.checkText2("Default") && scaffold.getBlacklistedBlocks().contains(Block.getBlockFromItem(item));
            if ((!(item instanceof ItemBlock) || this.getNumber2() <= this.blocks.getValue() && !flag7)
               && (!(item instanceof ItemPotion) || !this.isBadPotion(itemStack))
               && (
                  !(item instanceof ItemFood)
                     || item instanceof ItemAppleGold
                     || item == Items.bread
                     || item == Items.pumpkin_pie
                     || item == Items.baked_potato
                     || item == Items.cooked_chicken
                     || item == Items.carrot
                     || item == Items.apple
                     || item == Items.beef
                     || item == Items.cooked_beef
                     || item == Items.porkchop
                     || item == Items.cooked_porkchop
                     || item == Items.mushroom_stew
                     || item == Items.cooked_fish
                     || item == Items.melon
               )
               && !(item instanceof ItemHoe)
               && !(item instanceof ItemTool)
               && !(item instanceof ItemSword)
               && !(item instanceof ItemArmor)) {
               if (!this.sortMode.checkText2("Default")) {
                  return !this.customSortIds.contains(n);
               } else {
                  String unlocalizedName = item.getUnlocalizedName();
                  return unlocalizedName.contains("stick")
                     || unlocalizedName.contains("egg")
                     || this.getNumber11() > 64 && item == Items.iron_ingot
                     || this.countCoal() > 64 && item == Items.coal
                     || unlocalizedName.contains("string")
                     || unlocalizedName.contains("flint")
                     || unlocalizedName.contains("compass")
                     || unlocalizedName.contains("dyePowder")
                     || unlocalizedName.contains("feather")
                     || unlocalizedName.contains("chest") && !displayName.toLowerCase().contains("collect")
                     || unlocalizedName.contains("snow")
                     || unlocalizedName.contains("torch")
                     || unlocalizedName.contains("seeds")
                     || unlocalizedName.contains("leather")
                     || unlocalizedName.contains("reeds")
                     || unlocalizedName.contains("record")
                     || unlocalizedName.contains("snowball")
                     || item instanceof ItemGlassBottle
                     || item instanceof ItemSlab
                     || n == 113
                     || n == 106
                     || n == 325 && (!this.keepItems.contains("Buckets") || this.minecraft.thePlayer.countItemById(325) > 1)
                     || n == 326 && (!this.keepItems.contains("Buckets") || this.minecraft.thePlayer.countItemById(326) > 1)
                     || n == 327 && (!this.keepItems.contains("Buckets") || this.minecraft.thePlayer.countItemById(327) > 1)
                     || n == 335 && (!this.keepItems.contains("Buckets") || this.minecraft.thePlayer.countItemById(335) > 1)
                     || n == 111
                     || n == 85
                     || n == 188
                     || n == 189
                     || n == 190
                     || n == 191
                     || n == 401
                     || n == 192
                     || n == 81
                     || n == 32
                     || unlocalizedName.contains("gravel")
                     || unlocalizedName.contains("flower")
                     || unlocalizedName.contains("tallgrass")
                     || item instanceof ItemBow
                     || item == Items.arrow && this.countArrows() > (this.keepItems.contains("Bow") ? this.arrows.getValue() : 0)
                     || n == 175
                     || n == 340
                     || n == 339
                     || n == 160
                     || n == 101
                     || n == 102
                     || n == 321
                     || n == 323
                     || n == 389
                     || n == 416
                     || n == 171
                     || n == 139
                     || n == 23
                     || n == 25
                     || n == 69
                     || n == 70
                     || n == 72
                     || n == 77
                     || n == 96
                     || n == 107
                     || n == 123
                     || n == 131
                     || n == 143
                     || n == 147
                     || n == 148
                     || n == 151
                     || n == 154
                     || n == 158
                     || n == 167
                     || n == 403
                     || n == 183
                     || n == 184
                     || n == 185
                     || n == 186
                     || n == 187
                     || n == 331
                     || n == 356
                     || n == 404
                     || n == 27
                     || n == 28
                     || n == 66
                     || n == 76
                     || n == 157
                     || n == 328
                     || n == 342
                     || n == 343
                     || n == 398
                     || n == 407
                     || n == 408
                     || n == 138
                     || n == 352
                     || n == 385
                     || n == 386
                     || n == 395
                     || n == 402
                     || n == 418
                     || n == 419
                     || n == 281
                     || n == 289
                     || n == 337
                     || n == 336
                     || n == 348
                     || n == 353
                     || n == 369
                     || n == 372
                     || n == 405
                     || n == 406
                     || n == 409
                     || n == 410
                     || n == 415
                     || n == 370
                     || n == 376
                     || n == 377
                     || n == 378
                     || n == 379
                     || n == 380
                     || n == 382
                     || n == 414
                     || n == 346
                     || n == 347
                     || n == 420
                     || n == 397
                     || n == 421
                     || n == 341
                     || unlocalizedName.contains("sapling")
                     || unlocalizedName.contains("stairs")
                     || unlocalizedName.contains("door")
                     || unlocalizedName.contains("monster_egg")
                     || unlocalizedName.contains("sand") && n != 24
                     || unlocalizedName.contains("piston");
               }
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public BooleanValue getNoMove() {
      return this.noMove;
   }

   private int countSkulls() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemSkull && this.isBestShovel(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   public IntegerValue getShovelSlot() {
      return this.shovelSlot;
   }

   private void run() {
      ChestStealer.createText();
      Disabler module = Modules.DISABLER.getModule();
      if ((!module.isEnabled() || !module.isEnabled3()) && !this.noMove.getValue()) {
         if (!module.isEnabled()) {
            this.notify(
               this.getDisplayName(),
               "No Moving keept enabled for your safety, enable Disabler module to bypass inventory moving click",
               5000,
               NotificationType.WARNING
            );
         } else {
            this.notify(
               this.getDisplayName(),
               "No Moving keept enabled for your safety, enable Inventory Click Bypass feature in Disabler to bypass inventory move click",
               5000,
               NotificationType.WARNING
            );
         }

         this.noMove.setValue(true);
      }
   }

   public InventoryManager(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.openInventory = BooleanValue.createBooleanValue(false);
      this.noMove = BooleanValue.createBooleanValue(false);
      this.delay = IntegerValue.createIntegerValue(1).minimum(1).maximum(10);
      this.arrows = IntegerValue.createIntegerValue(128).minimum(64).maximum(512);
      this.blocks = IntegerValue.createIntegerValue(128).minimum(0).maximum(512);
      this.pickaxeSlot = IntegerValue.createIntegerValue(7).minimum(1).maximum(9);
      this.axeSlot = IntegerValue.createIntegerValue(8).minimum(1).maximum(9);
      this.shovelSlot = IntegerValue.createIntegerValue(9).minimum(1).maximum(9);
      this.weaponSlot = IntegerValue.createIntegerValue(1).minimum(1).maximum(9);
      this.bowSlot = IntegerValue.createIntegerValue(2).minimum(1).maximum(9);
      this.headSlot = IntegerValue.createIntegerValue(3).minimum(1).maximum(9);
      this.gappleSlot = IntegerValue.createIntegerValue(4).minimum(1).maximum(9);
      this.autoDisable = BooleanValue.createBooleanValue(true);
      ChestStealer.createText();
      this.keepItems = MultiSelectValue.of("Sword", "Bow")
         .withAcceptableValues("Sword", "Bow", "Pickaxe", "Axe", "Shovel", "Golden Apple", "Head", "Buckets");
      this.sortMode = StringValue.createStringValue("Default").computeStringValue("Custom", "Default");
      this.customSortIds = MultiSelectValue.of();
      ModuleSettings.register(new ModuleSetting("IM_SORT_MODE", "Sort Mode", SettingType.COMBOBOX, this, this.sortMode));
      ModuleSettings.register(new ModuleSetting("IM_CLEANER", "Cleaner", SettingType.CHECKBOX, this, this.inventoryCleaner));
      ModuleSettings.register(new ModuleSetting("IM_OPEN_INV", "Open Inventory", SettingType.CHECKBOX, this, this.openInventory));
      ModuleSettings.register(new ModuleSetting("IM_NO_MOVE", "No Moving", SettingType.CHECKBOX, this, this.noMove));
      ModuleSettings.register(new ModuleSetting("IM_DELAY", "Delay", SettingType.SLIDER, this, this.delay, 1.0));
      ModuleSettings.register(new ModuleSetting("IM_BLOCKS", "Blocks", SettingType.SLIDER, this, this.blocks, 64.0, this.inventoryCleaner::getValue));
      ModuleSettings.register(new ModuleSetting("IM_ARROWS", "Arrows", SettingType.SLIDER, this, this.arrows, 64.0, (Supplier<Boolean>)(() -> {
         String string3 = ChestStealer.createText();
         return this.keepItems.contains("Bow") && this.inventoryCleaner.getValue();
      })));
      ModuleSettings.register(new ModuleSetting("IM_KEEP_ITEMS", "Keep Items", SettingType.SELECTBOX, this, this.keepItems));
      ModuleSettings.register(
         new ModuleSetting(
            "IM_SLOT_CHANGE", "Preferred slots", SettingType.BUTTON, this, (Consumer<String>)(string -> this.minecraft.displayGuiScreen(new SlotSelectorScreen()))
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "IM_WHITELIST",
            "Item management",
            SettingType.BUTTON,
            this,
            (Consumer<String>)(string5 -> this.minecraft.displayGuiScreen(new ItemWhitelistScreen())),
            (Supplier<Boolean>)(() -> this.sortMode.checkText2("Custom"))
         )
      );
      ModuleSettings.register(new ModuleSetting("IM_AUTO_DISABLE", "Auto Disable", SettingType.CHECKBOX, this, this.autoDisable));
   }

   private int getNumber2() {
      int n = 0;
      ChestStealer.createText();

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            Item item = stack.getItem();
            Scaffold module = Modules.SCAFFOLD.getModule();
            if (stack.getItem() instanceof ItemBlock && !module.getBlacklistedBlocks().contains(((ItemBlock)item).getBlock())) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   private float getToolScore(@NonNull ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemTool)) {
         return 0.0F;
      } else {
         String unlocalizedName = item.getUnlocalizedName();
         ItemTool itemTool = (ItemTool)item;
         float f;
         if (item instanceof ItemPickaxe) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.stone);
            if (unlocalizedName.toLowerCase().contains("gold")) {
               f -= 5.0F;
            }
         } else if (item instanceof ItemSpade) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.dirt);
            if (unlocalizedName.toLowerCase().contains("gold")) {
               f -= 5.0F;
            }
         } else {
            if (!(item instanceof ItemAxe)) {
               return 1.0F;
            }

            f = itemTool.getStrVsBlock(itemStack, Blocks.log);
            if (unlocalizedName.toLowerCase().contains("gold")) {
               f -= 5.0F;
            }
         }

         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack) * 0.0075);
         return (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) * 0.01);
      }
   }

   private boolean isBestShovel(@NonNull ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemSpade)) {
         return false;
      } else {
         float f = this.getToolScore(itemStack);
         ItemStack itemStack2 = null;

         for (int i = 9; i < 45; i++) {
            if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
               itemStack2 = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (this.getToolScore(itemStack2) > f && itemStack2.getItem() instanceof ItemSpade) {
                  return false;
               }
            }
         }

         return this.getToolScore(itemStack) > this.getToolScore(itemStack2) ? true : itemStack.getItemDamage() <= itemStack2.getItemDamage();
      }
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      String string = ChestStealer.createText();
      if (this.autoDisable.getValue()) {
         this.notify(this.getDisplayName(), "Module was disabled due to world change", 3000, NotificationType.WARNING);
         this.toggle();
      }
   }

   public IntegerValue getDelay() {
      return this.delay;
   }

   private boolean isBestAxe(@NonNull ItemStack itemStack) {
      ChestStealer.createText();
      Item item = itemStack.getItem();
      if (!(item instanceof ItemAxe)) {
         return false;
      } else {
         float f = this.getToolScore(itemStack);
         ItemStack itemStack2 = null;

         for (int i = 9; i < 45; i++) {
            if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
               itemStack2 = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
               if (this.getToolScore(itemStack2) > f && itemStack2.getItem() instanceof ItemAxe) {
                  return false;
               }
            }
         }

         return this.getToolScore(itemStack) > this.getToolScore(itemStack2) ? true : itemStack.getItemDamage() <= itemStack2.getItemDamage();
      }
   }

   private int getNumber11() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() == Items.iron_ingot) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   public IntegerValue getBowSlot() {
      return this.bowSlot;
   }

   private int getNumber4() {
      ChestStealer.createText();
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.getSlotFromPlayerContainer(i).getStack();
            if (stack.getItem() instanceof ItemBow && this.isBestBow(stack)) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }
}
