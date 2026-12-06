package wtf.novoline.module.player;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import net.minecraft.item.ItemGlassBottle;
import wtf.novoline.event.OpenContainerEvent;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.platform.ViaMCP;
import wtf.novoline.utils.notification.NotificationType;

public final class ChestStealer extends Module {
   private static final Map MAP = new HashMap(13);
   private String[] textArray;
   @ConfigKey("no-move")
   private final BooleanValue noMove;
   private List<Integer> slotsToSteal;
   private List<Packet> list2;
   @ConfigKey("silent")
   private BooleanValue silent;
   @ConfigKey("start-delay")
   private final IntegerValue startDelay;
   @ConfigKey("cs-aura")
   private final BooleanValue csAura;
   private Timer timer;
   @ConfigKey("close-delay")
   private final IntegerValue closeDelay;
   private int windowSlotCount;
   private boolean windowItemsReceived;
   @ConfigKey("rotate-camera")
   private final BooleanValue rotateCamera;
   private List<String> list3;
   private int windowId;
   private static String text;
   @ConfigKey("extra-packet")
   private final BooleanValue extraPacket;
   private Timer timer2;
   @ConfigKey("ignore")
   private final BooleanValue ignore;
   private Timer timer3;
   @ConfigKey("delay")
   private final IntegerValue delay;
   private Timer timer4;
   @ConfigKey("auto-disable")
   private final BooleanValue autoDisable;
   @ConfigKey("aura-range")
   private final DoubleValue auraRange;
   private boolean stealing;

   public String getArmorName(ArmorPiece armorPiece) {
      String string = createText();
      if (armorPiece.equals(ArmorPiece.LEGGINS)) {
         return "leggings";
      } else if (armorPiece.equals(ArmorPiece.CHESTPLATE)) {
         return "chestplate";
      } else if (armorPiece.equals(ArmorPiece.BOOTS)) {
         return "boots";
      } else {
         return armorPiece.equals(ArmorPiece.HELMET) ? "helmet" : "";
      }
   }

   private float getDamageScore(@NonNull ItemStack itemStack) {
      createText();
      float f = 0.0F;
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

   private float[] getRotationsTo(TileEntity tileEntity) {
      BlockPos pos = tileEntity.getPos();
      double d = pos.getX() + 0.5;
      double d2 = pos.getY() + 0.5;
      double d3 = pos.getZ() + 0.5;
      return RotationUtils.getRotationsToXZY(d, d3, d2);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      String string = createText();
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING)) {
         if (packetEvent.getPacket() instanceof S2DPacketOpenWindow) {
            S2DPacketOpenWindow s2DPacketOpenWindow = (S2DPacketOpenWindow)packetEvent.getPacket();
            this.stealing = s2DPacketOpenWindow.getGuiId().equals("minecraft:" + (ViaMCP.getViaMCP().getVersion() > 340 ? "container" : "chest"));
            if (ServerUtils.isPlaying(HypixelGame.LOBBY) || ServerUtils.isPlaying(HypixelGame.PRE)) {
               this.stealing = false;
            }

            for (String string2 : this.textArray) {
               if (s2DPacketOpenWindow.getWindowTitle().getUnformattedText().toLowerCase().contains(string2)) {
                  this.stealing = false;
                  break;
               }
            }

            if (this.stealing) {
               this.windowSlotCount = s2DPacketOpenWindow.getSlotCount();
               this.windowId = s2DPacketOpenWindow.getWindowId();
               this.slotsToSteal.clear();
               this.windowItemsReceived = false;
               this.timer.reset();
               this.timer2.reset();
            }
         }

         if (this.stealing && packetEvent.getPacket() instanceof S30PacketWindowItems) {
            S30PacketWindowItems s30PacketWindowItems = (S30PacketWindowItems)packetEvent.getPacket();
            if (s30PacketWindowItems.getWindowId() == this.windowId && !this.windowItemsReceived) {
               for (int i = 0; i < this.windowSlotCount; i++) {
                  ItemStack itemStack = s30PacketWindowItems.getItemStacks()[i];
                  if (itemStack != null
                     && (
                        !this.ignore.getValue()
                           || this.checkItemStack2(itemStack)
                              && this.shouldTakeArmor(itemStack, s30PacketWindowItems)
                              && this.isBestInWindow(itemStack, s30PacketWindowItems)
                              && this.shouldTakeSword(itemStack, s30PacketWindowItems)
                              && this.shouldTakeBow(itemStack, s30PacketWindowItems)
                     )) {
                     this.slotsToSteal.add(i);
                  }
               }

               this.windowItemsReceived = true;
            }
         }
      }
   }

   public ItemStack findBestOwnedArmor(ArmorPiece armorPiece) {
      String string = createText();
      if (this.containsArmor(this.getMainInventory(), armorPiece) && this.containsArmor(this.getArmorInventory(), armorPiece)) {
         return (ItemStack)((List)Stream.of(
                  (ItemStack)((List)Arrays.stream(this.getMainInventory()).filter(itemStack -> {
                        String string2 = createText();
                        return itemStack != null && itemStack.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
                     }).sorted((itemStack2, itemStack3) -> Float.compare(this.getArmorScore(itemStack3), this.getArmorScore(itemStack2))).collect(Collectors.toList()))
                     .stream()
                     .findFirst()
                     .get(),
                  (ItemStack)((List)Arrays.stream(this.getArmorInventory()).filter(itemStack4 -> {
                        String string3 = createText();
                        return itemStack4 != null && itemStack4.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
                     }).sorted((itemStack5, itemStack6) -> Float.compare(this.getArmorScore(itemStack6), this.getArmorScore(itemStack5))).collect(Collectors.toList()))
                     .stream()
                     .findFirst()
                     .get()
               )
               .filter(itemStack7 -> {
                  String string4 = createText();
                  return itemStack7 != null && itemStack7.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
               })
               .sorted((itemStack8, itemStack9) -> Integer.compare(itemStack9.getMaxDamage() - itemStack9.getItemDamage(), itemStack8.getMaxDamage() - itemStack8.getItemDamage()))
               .sorted((itemStack10, itemStack11) -> Float.compare(this.getArmorScore(itemStack11), this.getArmorScore(itemStack10)))
               .collect(Collectors.toList()))
            .stream()
            .findFirst()
            .get();
      } else if (this.containsArmor(this.getMainInventory(), armorPiece)) {
         return (ItemStack)((List)Arrays.stream(this.getMainInventory())
               .filter(itemStack12 -> {
                  String string5 = createText();
                  return itemStack12 != null && itemStack12.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
               })
               .sorted((itemStack13, itemStack14) -> Integer.compare(itemStack14.getMaxDamage() - itemStack14.getItemDamage(), itemStack13.getMaxDamage() - itemStack13.getItemDamage()))
               .sorted((itemStack15, itemStack16) -> Float.compare(this.getArmorScore(itemStack16), this.getArmorScore(itemStack15)))
               .collect(Collectors.toList()))
            .stream()
            .findFirst()
            .get();
      } else {
         return this.containsArmor(this.getArmorInventory(), armorPiece)
            ? (ItemStack)((List)Arrays.stream(this.getArmorInventory())
                  .filter(itemStack17 -> {
                     String string6 = createText();
                     return itemStack17 != null && itemStack17.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
                  })
                  .sorted((itemStack18, itemStack19) -> Integer.compare(itemStack19.getMaxDamage() - itemStack19.getItemDamage(), itemStack18.getMaxDamage() - itemStack18.getItemDamage()))
                  .sorted((itemStack20, itemStack21) -> Float.compare(this.getArmorScore(itemStack21), this.getArmorScore(itemStack20)))
                  .collect(Collectors.toList()))
               .stream()
               .findFirst()
               .get()
            : null;
      }
   }

   public ItemStack findBestTool(ItemStack[] itemStackArray, ToolType toolType) {
      String string = createText();
      if (this.containsTool(itemStackArray, toolType)) {
         if (toolType.equals(ToolType.PICKAXE)) {
            return (ItemStack)Stream.of(itemStackArray)
               .filter(itemStack -> {
                  String string2 = createText();
                  return itemStack != null && itemStack.getItem() instanceof ItemPickaxe;
               })
               .sorted((itemStack2, itemStack3) -> Integer.compare(itemStack3.getMaxDamage() - itemStack3.getItemDamage(), itemStack2.getMaxDamage() - itemStack2.getItemDamage()))
               .min((itemStack4, itemStack5) -> Float.compare(this.getToolScore(itemStack5), this.getToolScore(itemStack4)))
               .get();
         }

         if (toolType.equals(ToolType.SHOVEL)) {
            return (ItemStack)Stream.of(itemStackArray)
               .filter(itemStack6 -> {
                  String string3 = createText();
                  return itemStack6 != null && itemStack6.getItem() instanceof ItemSpade;
               })
               .sorted((itemStack7, itemStack8) -> Integer.compare(itemStack8.getMaxDamage() - itemStack8.getItemDamage(), itemStack7.getMaxDamage() - itemStack7.getItemDamage()))
               .min((itemStack9, itemStack10) -> Float.compare(this.getToolScore(itemStack10), this.getToolScore(itemStack9)))
               .get();
         }

         if (toolType.equals(ToolType.AXE)) {
            return (ItemStack)Stream.of(itemStackArray)
               .filter(itemStack11 -> {
                  String string4 = createText();
                  return itemStack11 != null && itemStack11.getItem() instanceof ItemAxe;
               })
               .sorted((itemStack12, itemStack13) -> Integer.compare(itemStack13.getMaxDamage() - itemStack13.getItemDamage(), itemStack12.getMaxDamage() - itemStack12.getItemDamage()))
               .min((itemStack14, itemStack15) -> Float.compare(this.getToolScore(itemStack15), this.getToolScore(itemStack14)))
               .get();
         }
      }

      return null;
   }

   private int indexOfBow(ItemStack[] itemStackArray) {
      createText();

      for (int i = 0; i < itemStackArray.length; i++) {
         if (itemStackArray[i] != null && itemStackArray[i].getItem() instanceof ItemBow) {
            return i;
         }
      }

      return -1;
   }

   public boolean isStealing() {
      return this.stealing;
   }

   public boolean containsSword(ItemStack[] itemStackArray) {
      createText();
      int n = this.indexOfSword(itemStackArray);
      return n >= 0;
   }

   public ItemStack findBestArmor(ItemStack[] itemStackArray, ArmorPiece armorPiece) {
      String string = createText();
      return this.containsArmor(itemStackArray, armorPiece)
         ? (ItemStack)((List)Arrays.stream(itemStackArray)
               .filter(itemStack -> {
                  String string2 = createText();
                  return itemStack != null && itemStack.getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece));
               })
               .sorted((itemStack2, itemStack3) -> Integer.compare(itemStack3.getMaxDamage() - itemStack3.getItemDamage(), itemStack2.getMaxDamage() - itemStack2.getItemDamage()))
               .sorted((itemStack4, itemStack5) -> Float.compare(this.getArmorScore(itemStack5), this.getArmorScore(itemStack4)))
               .sorted((itemStack6, itemStack7) -> Integer.compare(itemStack7.getItemDamage(), itemStack6.getItemDamage()))
               .collect(Collectors.toList()))
            .stream()
            .findFirst()
            .get()
         : null;
   }

   private boolean shouldTakeSword(ItemStack itemStack, S30PacketWindowItems s30PacketWindowItems) {
      String string = createText();
      return !(itemStack.getItem() instanceof ItemSword)
         ? true
         : itemStack.equals(this.findBestSword(s30PacketWindowItems.getItemStacks()))
            && (
               this.findBestSword(this.getMainInventory()) == null
                  || this.getDamageScore(this.findBestSword(s30PacketWindowItems.getItemStacks()))
                     > this.getDamageScore(this.findBestSword(this.getMainInventory()))
            );
   }

   public ChestStealer(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      createText();
      this.textArray = new String[]{
         "mode",
         "delivery",
         "menu",
         "selector",
         "game",
         "gui",
         "server",
         "inventory",
         "play",
         "teleporter",
         "shop",
         "melee",
         "armor",
         "block",
         "castle",
         "mini",
         "warp",
         "teleport",
         "user",
         "team",
         "tool",
         "sure",
         "trade",
         "cancel",
         "accept",
         "soul",
         "book",
         "recipe",
         "profile",
         "tele",
         "port",
         "map",
         "kit",
         "select",
         "lobby",
         "vault",
         "lock",
         "anticheat",
         "travel",
         "settings",
         "user",
         "preference",
         "compass",
         "cake",
         "wars",
         "buy",
         "upgrade",
         "ranged",
         "potions",
         "utility"
      };
      this.timer4 = new Timer();
      this.timer3 = new Timer();
      this.timer = new Timer();
      this.timer2 = new Timer();
      this.slotsToSteal = new ArrayList();
      this.list2 = new ArrayList();
      this.list3 = new ArrayList();
      this.autoDisable = BooleanValue.createBooleanValue(true);
      this.delay = IntegerValue.createIntegerValue(80).minimum(50).maximum(200);
      this.extraPacket = BooleanValue.createBooleanValue(false);
      this.ignore = BooleanValue.createBooleanValue(false);
      this.noMove = BooleanValue.createBooleanValue(false);
      this.rotateCamera = BooleanValue.createBooleanValue(false);
      this.csAura = BooleanValue.createBooleanValue(false);
      this.auraRange = DoubleValue.createDoubleValue(4.0).minimum(3.0).maximum(4.5);
      this.closeDelay = IntegerValue.createIntegerValue(50).minimum(0).maximum(200);
      this.startDelay = IntegerValue.createIntegerValue(50).minimum(0).maximum(200);
      this.silent = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("CS_NO_MOVE", "Stop Moving", SettingType.CHECKBOX, this, this.noMove));
      ModuleSettings.register(new ModuleSetting("CS_CAM_MOVE", "Camera Move", SettingType.CHECKBOX, this, this.rotateCamera));
      ModuleSettings.register(new ModuleSetting("CS_IGNORE", "Ignore", SettingType.CHECKBOX, this, this.ignore));
      ModuleSettings.register(new ModuleSetting("CS_SILENT", "Silent", SettingType.CHECKBOX, this, this.silent));
      ModuleSettings.register(new ModuleSetting("CS_EXTRA", "Extra Packet", SettingType.CHECKBOX, this, this.extraPacket));
      ModuleSettings.register(new ModuleSetting("CS_AURA", "Chest Aura", SettingType.CHECKBOX, this, this.csAura));
      ModuleSettings.register(new ModuleSetting("CS_AURA_RANGE", "Aura Range", SettingType.SLIDER, this, this.auraRange, 0.1, this.csAura::getValue));
      ModuleSettings.register(new ModuleSetting("CS_DELAY", "Delay", SettingType.SLIDER, this, this.delay, 5.0, "ms", () -> {
         String string3 = createText();
         return !this.extraPacket.getValue();
      }));
      ModuleSettings.register(new ModuleSetting("CS_START_DELAY", "Start Delay", SettingType.SLIDER, this, this.startDelay, 5.0, "ms", () -> {
         String string4 = createText();
         return !this.extraPacket.getValue();
      }));
      ModuleSettings.register(new ModuleSetting("CS_CLOSE_DELAY", "Close Delay", SettingType.SLIDER, this, this.closeDelay, 5.0, "ms", () -> {
         String string = createText();
         return !this.extraPacket.getValue();
      }));
      ModuleSettings.register(new ModuleSetting("CS_AUTO_DISABLE", "Auto Disable", SettingType.CHECKBOX, this, this.autoDisable));
   }

   public boolean containsArmor(ItemStack[] itemStackArray, ArmorPiece armorPiece) {
      createText();
      int n = this.indexOfArmor(itemStackArray, armorPiece);
      return n >= 0;
   }

   private int indexOfTool(ItemStack[] itemStackArray, ToolType toolType) {
      createText();

      for (int i = 0; i < itemStackArray.length; i++) {
         if (itemStackArray[i] != null && itemStackArray[i].getItem().getUnlocalizedName().contains(this.getToolName(toolType))) {
            return i;
         }
      }

      return -1;
   }

   private ItemStack[] getArmorInventory() {
      return this.minecraft.thePlayer.inventory.armorInventory;
   }

   public static void handleText(String string) {
      text = string;
   }

   private int indexOfSword(ItemStack[] itemStackArray) {
      createText();

      for (int i = 0; i < itemStackArray.length; i++) {
         if (itemStackArray[i] != null && itemStackArray[i].getItem() instanceof ItemSword) {
            return i;
         }
      }

      return -1;
   }

   static {
      handleText(null);
   }

   private ItemStack[] getMainInventory() {
      return this.minecraft.thePlayer.inventory.mainInventory;
   }

   @EventTarget
   public void onOpenContainer(OpenContainerEvent openContainerEvent) {
      String string = createText();
      if (openContainerEvent.getGuiId().equals("minecraft:" + (ViaMCP.getViaMCP().getVersion() > 340 ? "container" : "chest")) && this.shouldRotateCamera()) {
         this.minecraft.mouseHelper.grabMouseCursor();
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      String string = createText();
      if (this.csAura.getValue()) {
         for (TileEntity tileEntity : this.minecraft.theWorld.getTickableTileEntities()) {
            if (tileEntity instanceof TileEntityChest) {
               String string2 = tileEntity.toString().replace("net.minecraft.tileentity.TileEntityChest@", "");
               if (!this.list3.contains(string2)
                  && this.minecraft.thePlayer.distanceTo(tileEntity) <= this.auraRange.getValue()
                  && this.minecraft.currentScreen == null
                  && this.timer3.hasElapsed(500L)) {
                  if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
                     float[] fArray = this.getRotationsTo(tileEntity);
                     motionUpdateEvent.setYaw(fArray[0]);
                     motionUpdateEvent.setPitch(fArray[1]);
                  } else {
                     this.minecraft
                        .playerController
                        .onPlayerRightClick(
                           this.minecraft.thePlayer,
                           this.minecraft.theWorld,
                           this.minecraft.thePlayer.getHeldItem(),
                           tileEntity.getPos(),
                           Block.createEnumFacing(tileEntity.getPos()),
                           MathHelper.createVec3d(tileEntity.getPos(), Block.createEnumFacing(tileEntity.getPos()))
                        );
                     this.list3.add(string2);
                     this.timer3.reset();
                  }
               }
            }
         }
      }
   }

   private float getBowScore(ItemStack itemStack) {
      return 1
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, itemStack)
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, itemStack)
         + EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, itemStack);
   }

   public String getToolName(ToolType toolType) {
      String string = createText();
      if (toolType.equals(ToolType.AXE)) {
         return "hatchet";
      } else if (toolType.equals(ToolType.PICKAXE)) {
         return "pickaxe";
      } else {
         return toolType.equals(ToolType.SHOVEL) ? "shovel" : "";
      }
   }

   public List<String> getList() {
      return this.list3;
   }

   private float getArmorScore(@NonNull ItemStack itemStack) {
      createText();
      float f = 0.0F;
      if (itemStack.getItem() instanceof ItemArmor) {
         ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
         f = (float)(
            f
               + (
                  itemArmor.damageReduceAmount
                     + (100 - itemArmor.damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack) * 0.0075
               )
         );
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 50.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 100.0);
      }

      return f;
   }

   private int indexOfArmor(ItemStack[] itemStackArray, ArmorPiece armorPiece) {
      createText();

      for (int i = 0; i < itemStackArray.length; i++) {
         if (itemStackArray[i] != null && itemStackArray[i].getItem().getUnlocalizedName().contains(this.getArmorName(armorPiece))) {
            return i;
         }
      }

      return -1;
   }

   public boolean shouldStopMoving() {
      String string = createText();
      return this.isEnabled() && this.noMove.getValue() && this.minecraft.currentScreen instanceof GuiChest;
   }

   private float getToolScore(@NonNull ItemStack itemStack) {
      createText();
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
               f -= 6.0F;
            }
         } else if (item instanceof ItemSpade) {
            f = itemTool.getStrVsBlock(itemStack, Blocks.dirt);
            if (unlocalizedName.toLowerCase().contains("gold")) {
               f -= 6.0F;
            }
         } else {
            if (!(item instanceof ItemAxe)) {
               return 1.0F;
            }

            f = itemTool.getStrVsBlock(itemStack, Blocks.log);
            if (unlocalizedName.toLowerCase().contains("gold")) {
               f -= 6.0F;
            }
         }

         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack) * 0.0075);
         return (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 100.0);
      }
   }

   public static String createText() {
      return text;
   }

   public ItemStack findBestBow(ItemStack[] itemStackArray) {
      String string = createText();
      return this.containsBow(itemStackArray)
         ? (ItemStack)((List)Stream.of(itemStackArray).filter(itemStack -> {
               String string2 = createText();
               return itemStack != null && itemStack.getItem() instanceof ItemBow;
            }).sorted((itemStack2, itemStack3) -> Float.compare(this.getBowScore(itemStack3), this.getBowScore(itemStack2))).collect(Collectors.toList()))
            .stream()
            .findFirst()
            .get()
         : null;
   }

   public ItemStack findBestSword(ItemStack[] itemStackArray) {
      String string = createText();
      return this.containsSword(itemStackArray)
         ? (ItemStack)((List)Stream.of(itemStackArray)
               .filter(itemStack -> {
                  String string2 = createText();
                  return itemStack != null && itemStack.getItem() instanceof ItemSword;
               })
               .sorted((itemStack2, itemStack3) -> Integer.compare(itemStack3.getMaxDamage() - itemStack3.getItemDamage(), itemStack2.getMaxDamage() - itemStack2.getItemDamage()))
               .sorted((itemStack4, itemStack5) -> Float.compare(this.getDamageScore(itemStack5), this.getDamageScore(itemStack4)))
               .collect(Collectors.toList()))
            .stream()
            .findFirst()
            .get()
         : null;
   }

   public boolean isStealingSilently() {
      String string = createText();
      return this.isEnabled() && this.stealing && this.silent.getValue();
   }

   @Override
   public void onDisable() {
      this.windowItemsReceived = false;
      this.stealing = false;
      this.slotsToSteal.clear();
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      String string = createText();
      this.setSuffix(this.extraPacket.getValue() ? "Extra" : this.delay.toString());
   }

   private boolean shouldTakeArmor(ItemStack itemStack, S30PacketWindowItems s30PacketWindowItems) {
      String string = createText();
      if (itemStack.getItem().getUnlocalizedName().contains("helmet")) {
         return itemStack.equals(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.HELMET))
            && (
               this.findBestOwnedArmor(ArmorPiece.HELMET) == null
                  || this.getArmorScore(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.HELMET))
                     > this.getArmorScore(this.findBestOwnedArmor(ArmorPiece.HELMET))
            );
      } else if (itemStack.getItem().getUnlocalizedName().contains("chestplate")) {
         return itemStack.equals(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.CHESTPLATE))
            && (
               this.findBestOwnedArmor(ArmorPiece.CHESTPLATE) == null
                  || this.getArmorScore(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.CHESTPLATE))
                     > this.getArmorScore(this.findBestOwnedArmor(ArmorPiece.CHESTPLATE))
            );
      } else if (itemStack.getItem().getUnlocalizedName().contains("boots")) {
         return itemStack.equals(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.BOOTS))
            && (
               this.findBestOwnedArmor(ArmorPiece.BOOTS) == null
                  || this.getArmorScore(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.BOOTS))
                     > this.getArmorScore(this.findBestOwnedArmor(ArmorPiece.BOOTS))
            );
      } else {
         return !itemStack.getItem().getUnlocalizedName().contains("leggings")
            ? true
            : itemStack.equals(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.LEGGINS))
               && (
                  this.findBestOwnedArmor(ArmorPiece.LEGGINS) == null
                     || this.getArmorScore(this.findBestArmor(s30PacketWindowItems.getItemStacks(), ArmorPiece.LEGGINS))
                        > this.getArmorScore(this.findBestOwnedArmor(ArmorPiece.LEGGINS))
               );
      }
   }

   private boolean shouldTakeBow(ItemStack itemStack, S30PacketWindowItems s30PacketWindowItems) {
      String string = createText();
      return !(itemStack.getItem() instanceof ItemBow)
         ? true
         : itemStack.equals(this.findBestBow(s30PacketWindowItems.getItemStacks()))
            && (
               this.findBestBow(this.getMainInventory()) == null
                  || this.getBowScore(this.findBestBow(s30PacketWindowItems.getItemStacks()))
                     > this.getBowScore(this.findBestBow(this.getMainInventory()))
            );
   }

   private boolean isBestInWindow(ItemStack itemStack, S30PacketWindowItems s30PacketWindowItems) {
      String string = createText();
      if (itemStack.getItem() instanceof ItemPickaxe) {
         return itemStack.equals(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.PICKAXE))
            && (
               this.findBestTool(this.getMainInventory(), ToolType.PICKAXE) == null
                  || this.getToolScore(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.PICKAXE))
                     > this.getToolScore(this.findBestTool(this.getMainInventory(), ToolType.PICKAXE))
            );
      } else if (itemStack.getItem() instanceof ItemAxe) {
         return itemStack.equals(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.AXE))
            && (
               this.findBestTool(this.getMainInventory(), ToolType.AXE) == null
                  || this.getToolScore(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.AXE))
                     > this.getToolScore(this.findBestTool(this.getMainInventory(), ToolType.AXE))
            );
      } else {
         return !(itemStack.getItem() instanceof ItemSpade)
            ? true
            : itemStack.equals(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.SHOVEL))
               && (
                  this.findBestTool(this.getMainInventory(), ToolType.SHOVEL) == null
                     || this.getToolScore(this.findBestTool(s30PacketWindowItems.getItemStacks(), ToolType.SHOVEL))
                        > this.getToolScore(this.findBestTool(this.getMainInventory(), ToolType.SHOVEL))
               );
      }
   }

   private boolean checkItemStack2(ItemStack itemStack) {
      createText();
      ItemStack itemStack2 = null;
      float f = -1.0F;

      for (int i = 9; i < 45; i++) {
         if (this.minecraft.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (stack.getItem() instanceof ItemSword && itemStack.getItem() instanceof ItemSword && f < this.getDamageScore(stack)) {
               f = this.getDamageScore(stack);
               itemStack2 = stack;
            }
         }
      }

      if (itemStack2 != null && itemStack2.getItem() instanceof ItemSword && itemStack.getItem() instanceof ItemSword) {
         float f2 = this.getDamageScore(itemStack2);
         float f3 = this.getDamageScore(itemStack);
         if (f3 > f2) {
            return true;
         }
      }

      return itemStack == null
         || !itemStack.getItem().getUnlocalizedName().contains("stick")
            && (!itemStack.getItem().getUnlocalizedName().contains("egg") || itemStack.getItem().getUnlocalizedName().contains("leg"))
            && !itemStack.getItem().getUnlocalizedName().contains("string")
            && !itemStack.getItem().getUnlocalizedName().contains("compass")
            && !itemStack.getItem().getUnlocalizedName().contains("feather")
            && !itemStack.getItem().getUnlocalizedName().contains("bucket")
            && !itemStack.getItem().getUnlocalizedName().contains("snow")
            && !itemStack.getItem().getUnlocalizedName().contains("fish")
            && !itemStack.getItem().getUnlocalizedName().contains("enchant")
            && !itemStack.getItem().getUnlocalizedName().contains("exp")
            && !itemStack.getItem().getUnlocalizedName().contains("shears")
            && !itemStack.getItem().getUnlocalizedName().contains("anvil")
            && !itemStack.getItem().getUnlocalizedName().contains("torch")
            && !itemStack.getItem().getUnlocalizedName().contains("seeds")
            && !itemStack.getItem().getUnlocalizedName().contains("leather")
            && !(itemStack.getItem() instanceof ItemGlassBottle)
            && !itemStack.getItem().getUnlocalizedName().contains("piston")
            && (!itemStack.getItem().getUnlocalizedName().contains("potion") || !this.isBadSplashPotion(itemStack));
   }

   public boolean containsTool(ItemStack[] itemStackArray, ToolType toolType) {
      createText();
      int n = this.indexOfTool(itemStackArray, toolType);
      return n >= 0;
   }

   public boolean containsBow(ItemStack[] itemStackArray) {
      createText();
      int n = this.indexOfBow(itemStackArray);
      return n >= 0;
   }

   private boolean isBadSplashPotion(ItemStack itemStack) {
      createText();
      if (itemStack != null && itemStack.getItem() instanceof ItemPotion) {
         ItemPotion itemPotion = (ItemPotion)itemStack.getItem();
         if (ItemPotion.isSplash(itemStack.getItemDamage())) {
            InventoryManager module = Modules.INVMANAGER.getModule();
            return module.hasBadEffect(itemStack, itemPotion);
         }
      }

      return false;
   }

   public boolean shouldRotateCamera() {
      String string = createText();
      return this.minecraft.currentScreen instanceof GuiChest && this.stealing && this.isEnabled() && this.rotateCamera.getValue();
   }

   @Override
   public void onEnable() {
      String string = createText();
      this.setSuffix(this.extraPacket.getValue() ? "Extra" : this.delay.toString());
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      String string = createText();
      if (this.autoDisable.getValue()) {
         this.notify(this.getDisplayName(), "Module was disabled due to world change", 3000, NotificationType.WARNING);
         this.toggle();
      }
   }

   @EventTarget
   public void onMotionUpdate2(MotionUpdateEvent motionUpdateEvent) {
      createText();
      if (motionUpdateEvent.getEventState().equals(EventState.PRE) && this.stealing) {
         if (this.extraPacket.getValue()) {
            if (!this.slotsToSteal.isEmpty()) {
               this.slotsToSteal.forEach(integer -> this.minecraft.thePlayer.shiftClick(this.windowId, integer, false));
               this.slotsToSteal.clear();
            }

            this.minecraft.thePlayer.closeScreen();
            this.stealing = false;
         } else if (!this.slotsToSteal.isEmpty()) {
            if (this.timer2.hasElapsed(this.startDelay.getValue().intValue()) && this.timer4.hasElapsed(this.delay.getValue().intValue())) {
               int n = ThreadLocalRandom.current().nextInt(this.slotsToSteal.size());
               short s = this.minecraft.thePlayer.openContainer.getNumber();
               ItemStack itemStack = this.minecraft.thePlayer.openContainer.slotClick((Integer)this.slotsToSteal.get(n), 0, 1, this.minecraft.thePlayer);
               C0EPacketClickWindow c0EPacketClickWindow = new C0EPacketClickWindow(this.windowId, (Integer)this.slotsToSteal.get(n), 0, 1, itemStack, s);
               if (ServerUtils.isOnHypixel() && !this.noMove.getValue()) {
                  this.list2.add(c0EPacketClickWindow);
               } else {
                  this.sendPacket(c0EPacketClickWindow);
               }

               this.slotsToSteal.remove(this.slotsToSteal.get(n));
               this.timer4.reset();
            }
         } else if (this.timer.hasElapsed(this.closeDelay.getValue().intValue())) {
            if (!this.list2.isEmpty()) {
               this.list2.forEach(this::sendPacket);
               this.list2.clear();
            }

            this.minecraft.thePlayer.closeScreen();
            this.stealing = false;
         }
      }
   }
}
