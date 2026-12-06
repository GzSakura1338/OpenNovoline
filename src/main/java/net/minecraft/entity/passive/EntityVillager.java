package net.minecraft.entity.passive;

import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIFollowGolem;
import net.minecraft.entity.ai.EntityAIHarvestFarmland;
import net.minecraft.entity.ai.EntityAILookAtTradePlayer;
import net.minecraft.entity.ai.EntityAIMoveIndoors;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIPlay;
import net.minecraft.entity.ai.EntityAIRestrictOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITradePlayer;
import net.minecraft.entity.ai.EntityAIVillagerInteract;
import net.minecraft.entity.ai.EntityAIVillagerMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Tuple;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.village.Village;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityVillager extends EntityAgeable implements IMerchant, INpc {
   private static final EntityVillager.ITradeList[][][][] DEFAULT_TRADE_LIST_MAP = new EntityVillager.ITradeList[][][][]{
      {
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.wheat, new EntityVillager.PriceInfo(18, 22)),
                        new EntityVillager.EmeraldForItems(Items.potato, new EntityVillager.PriceInfo(15, 19)),
                        new EntityVillager.EmeraldForItems(Items.carrot, new EntityVillager.PriceInfo(15, 19)),
                        new EntityVillager.ListItemForEmeralds(Items.bread, new EntityVillager.PriceInfo(-4, -2))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Item.getItemFromBlock(Blocks.pumpkin), new EntityVillager.PriceInfo(8, 13)),
                        new EntityVillager.ListItemForEmeralds(Items.pumpkin_pie, new EntityVillager.PriceInfo(-3, -2))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Item.getItemFromBlock(Blocks.melon_block), new EntityVillager.PriceInfo(7, 12)),
                        new EntityVillager.ListItemForEmeralds(Items.apple, new EntityVillager.PriceInfo(-5, -7))
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(Items.cookie, new EntityVillager.PriceInfo(-6, -10)),
                        new EntityVillager.ListItemForEmeralds(Items.cake, new EntityVillager.PriceInfo(1, 1))
                  }
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.string, new EntityVillager.PriceInfo(15, 20)),
                        new EntityVillager.EmeraldForItems(Items.coal, new EntityVillager.PriceInfo(16, 24)),
                        new EntityVillager.ItemAndEmeraldToItem(
                           Items.fish, new EntityVillager.PriceInfo(6, 6), Items.cooked_fish, new EntityVillager.PriceInfo(6, 6)
                        )
                  },
                  {new EntityVillager.ListEnchantedItemForEmeralds(Items.fishing_rod, new EntityVillager.PriceInfo(7, 8))}
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Item.getItemFromBlock(Blocks.wool), new EntityVillager.PriceInfo(16, 22)),
                        new EntityVillager.ListItemForEmeralds(Items.shears, new EntityVillager.PriceInfo(3, 4))
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 0), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 1), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 2), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 3), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 4), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 5), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 6), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 7), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 8), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 9), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 10), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 11), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 12), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 13), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 14), new EntityVillager.PriceInfo(1, 2)),
                        new EntityVillager.ListItemForEmeralds(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 15), new EntityVillager.PriceInfo(1, 2))
                  }
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.string, new EntityVillager.PriceInfo(15, 20)),
                        new EntityVillager.ListItemForEmeralds(Items.arrow, new EntityVillager.PriceInfo(-12, -8))
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(Items.bow, new EntityVillager.PriceInfo(2, 3)),
                        new EntityVillager.ItemAndEmeraldToItem(
                           Item.getItemFromBlock(Blocks.gravel), new EntityVillager.PriceInfo(10, 10), Items.flint, new EntityVillager.PriceInfo(6, 10)
                        )
                  }
            }
      },
      {
            {
                  {new EntityVillager.EmeraldForItems(Items.paper, new EntityVillager.PriceInfo(24, 36)), new EntityVillager.ListEnchantedBookForEmeralds()},
                  {
                        new EntityVillager.EmeraldForItems(Items.book, new EntityVillager.PriceInfo(8, 10)),
                        new EntityVillager.ListItemForEmeralds(Items.compass, new EntityVillager.PriceInfo(10, 12)),
                        new EntityVillager.ListItemForEmeralds(Item.getItemFromBlock(Blocks.bookshelf), new EntityVillager.PriceInfo(3, 4))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.written_book, new EntityVillager.PriceInfo(2, 2)),
                        new EntityVillager.ListItemForEmeralds(Items.clock, new EntityVillager.PriceInfo(10, 12)),
                        new EntityVillager.ListItemForEmeralds(Item.getItemFromBlock(Blocks.glass), new EntityVillager.PriceInfo(-5, -3))
                  },
                  {new EntityVillager.ListEnchantedBookForEmeralds()},
                  {new EntityVillager.ListEnchantedBookForEmeralds()},
                  {new EntityVillager.ListItemForEmeralds(Items.name_tag, new EntityVillager.PriceInfo(20, 22))}
            }
      },
      {
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.rotten_flesh, new EntityVillager.PriceInfo(36, 40)),
                        new EntityVillager.EmeraldForItems(Items.gold_ingot, new EntityVillager.PriceInfo(8, 10))
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(Items.redstone, new EntityVillager.PriceInfo(-4, -1)),
                        new EntityVillager.ListItemForEmeralds(
                           new ItemStack(Items.dye, 1, EnumDyeColor.BLUE.getDyeDamage()), new EntityVillager.PriceInfo(-2, -1)
                        )
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(Items.ender_eye, new EntityVillager.PriceInfo(7, 11)),
                        new EntityVillager.ListItemForEmeralds(Item.getItemFromBlock(Blocks.glowstone), new EntityVillager.PriceInfo(-3, -1))
                  },
                  {new EntityVillager.ListItemForEmeralds(Items.experience_bottle, new EntityVillager.PriceInfo(3, 11))}
            }
      },
      {
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.coal, new EntityVillager.PriceInfo(16, 24)),
                        new EntityVillager.ListItemForEmeralds(Items.iron_helmet, new EntityVillager.PriceInfo(4, 6))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.iron_ingot, new EntityVillager.PriceInfo(7, 9)),
                        new EntityVillager.ListItemForEmeralds(Items.iron_chestplate, new EntityVillager.PriceInfo(10, 14))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.diamond, new EntityVillager.PriceInfo(3, 4)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.diamond_chestplate, new EntityVillager.PriceInfo(16, 19))
                  },
                  {
                        new EntityVillager.ListItemForEmeralds(Items.chainmail_boots, new EntityVillager.PriceInfo(5, 7)),
                        new EntityVillager.ListItemForEmeralds(Items.chainmail_leggings, new EntityVillager.PriceInfo(9, 11)),
                        new EntityVillager.ListItemForEmeralds(Items.chainmail_helmet, new EntityVillager.PriceInfo(5, 7)),
                        new EntityVillager.ListItemForEmeralds(Items.chainmail_chestplate, new EntityVillager.PriceInfo(11, 15))
                  }
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.coal, new EntityVillager.PriceInfo(16, 24)),
                        new EntityVillager.ListItemForEmeralds(Items.iron_axe, new EntityVillager.PriceInfo(6, 8))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.iron_ingot, new EntityVillager.PriceInfo(7, 9)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.iron_sword, new EntityVillager.PriceInfo(9, 10))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.diamond, new EntityVillager.PriceInfo(3, 4)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.diamond_sword, new EntityVillager.PriceInfo(12, 15)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.diamond_axe, new EntityVillager.PriceInfo(9, 12))
                  }
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.coal, new EntityVillager.PriceInfo(16, 24)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.iron_shovel, new EntityVillager.PriceInfo(5, 7))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.iron_ingot, new EntityVillager.PriceInfo(7, 9)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.iron_pickaxe, new EntityVillager.PriceInfo(9, 11))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.diamond, new EntityVillager.PriceInfo(3, 4)),
                        new EntityVillager.ListEnchantedItemForEmeralds(Items.diamond_pickaxe, new EntityVillager.PriceInfo(12, 15))
                  }
            }
      },
      {
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.porkchop, new EntityVillager.PriceInfo(14, 18)),
                        new EntityVillager.EmeraldForItems(Items.chicken, new EntityVillager.PriceInfo(14, 18))
                  },
                  {
                        new EntityVillager.EmeraldForItems(Items.coal, new EntityVillager.PriceInfo(16, 24)),
                        new EntityVillager.ListItemForEmeralds(Items.cooked_porkchop, new EntityVillager.PriceInfo(-7, -5)),
                        new EntityVillager.ListItemForEmeralds(Items.cooked_chicken, new EntityVillager.PriceInfo(-8, -6))
                  }
            },
            {
                  {
                        new EntityVillager.EmeraldForItems(Items.leather, new EntityVillager.PriceInfo(9, 12)),
                        new EntityVillager.ListItemForEmeralds(Items.leather_leggings, new EntityVillager.PriceInfo(2, 4))
                  },
                  {new EntityVillager.ListEnchantedItemForEmeralds(Items.leather_chestplate, new EntityVillager.PriceInfo(7, 12))},
                  {new EntityVillager.ListItemForEmeralds(Items.saddle, new EntityVillager.PriceInfo(8, 10))}
            }
      }
   };
   private boolean isMating;
   private int careerLevel;
   private boolean areAdditionalTasksSet;
   private int careerId;
   private boolean isLookingForHome;
   private MerchantRecipeList buyingList;
   private String lastBuyingPlayer;
   private boolean isWillingToMate;
   private EntityPlayer buyingPlayer;
   private boolean needsInitilization;
   private InventoryBasic villagerInventory = new InventoryBasic("Items", false, 8);
   private int wealth;
   private int randomTickDivider;
   private int timeUntilReset;
   public Village villageObj;
   private boolean isPlaying;

   @Override
   public void setCustomer(EntityPlayer entityPlayer) {
      this.buyingPlayer = entityPlayer;
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      if (this.villageObj != null) {
         Entity entity = damageSource.getEntity();
         if (entity != null) {
            if (entity instanceof EntityPlayer) {
               this.villageObj.setReputationForPlayer(entity.getName(), -2);
            } else if (entity instanceof IMob) {
               this.villageObj.endMatingSeason();
            }
         } else {
            EntityPlayer entityPlayer = this.worldObj.getClosestPlayerToEntity(this, 16.0);
            if (entityPlayer != null) {
               this.villageObj.endMatingSeason();
            }
         }
      }

      super.onDeath(damageSource);
   }

   @Override
   public float getEyeHeight() {
      float f = 1.62F;
      if (this.isChild()) {
         f = (float)(f - 0.81);
      }

      return f;
   }

   @Override
   public EntityPlayer getCustomer() {
      return this.buyingPlayer;
   }

   private void setAdditionalAItasks() {
      if (!this.areAdditionalTasksSet) {
         this.areAdditionalTasksSet = true;
         if (this.isChild()) {
            this.tasks.addTask(8, new EntityAIPlay(this, 0.32));
         } else if (this.getProfession() == 0) {
            this.tasks.addTask(6, new EntityAIHarvestFarmland(this, 0.6));
         }
      }
   }

   public EntityVillager(World world) {
      this(world, 0);
   }

   private boolean hasEnoughFoodItems(int n) {
      boolean flag = this.getProfession() == 0;

      for (int i = 0; i < this.villagerInventory.getSizeInventory(); i++) {
         ItemStack itemStack = this.villagerInventory.getStackInSlot(i);
         if (itemStack != null) {
            if (itemStack.getItem() == Items.bread && itemStack.stackSize >= 3 * n
               || itemStack.getItem() == Items.potato && itemStack.stackSize >= 12 * n
               || itemStack.getItem() == Items.carrot && itemStack.stackSize >= 12 * n) {
               return true;
            }

            if (flag && itemStack.getItem() == Items.wheat && itemStack.stackSize >= 9 * n) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public MerchantRecipeList getRecipes(EntityPlayer entityPlayer) {
      if (this.buyingList == null) {
         this.populateBuyingList();
      }

      return this.buyingList;
   }

   public void setIsWillingToMate(boolean flag) {
      this.isWillingToMate = flag;
   }

   private void populateBuyingList() {
      EntityVillager.ITradeList[][][] iTradeListArrayArrayArray = DEFAULT_TRADE_LIST_MAP[this.getProfession()];
      if (this.careerId != 0 && this.careerLevel != 0) {
         this.careerLevel++;
      } else {
         this.careerId = this.rand.nextInt(iTradeListArrayArrayArray.length) + 1;
         this.careerLevel = 1;
      }

      if (this.buyingList == null) {
         this.buyingList = new MerchantRecipeList();
      }

      int n = this.careerId - 1;
      int n2 = this.careerLevel - 1;
      EntityVillager.ITradeList[][] iTradeListArrayArray = iTradeListArrayArrayArray[n];
      if (n2 >= 0 && n2 < iTradeListArrayArray.length) {
         EntityVillager.ITradeList[] iTradeListArray = iTradeListArrayArray[n2];

         for (EntityVillager.ITradeList iTradeList : iTradeListArray) {
            iTradeList.modifyMerchantRecipeList(this.buyingList, this.rand);
         }
      }
   }

   public boolean canAbandonItems() {
      return this.hasEnoughFoodItems(2);
   }

   public boolean isPlaying() {
      return this.isPlaying;
   }

   public boolean isMating() {
      return this.isMating;
   }

   public void setPlaying(boolean flag) {
      this.isPlaying = flag;
   }

   public boolean needsFood() {
      boolean flag = this.getProfession() == 0;
      return flag ? !this.hasEnoughFoodItems(5) : !this.hasEnoughFoodItems(1);
   }

   @Override
   public void updateAITasks() {
      if (--this.randomTickDivider <= 0) {
         BlockPos blockPos = new BlockPos(this);
         this.worldObj.getVillageCollection().addToVillagerPositionList(blockPos);
         this.randomTickDivider = 70 + this.rand.nextInt(50);
         this.villageObj = this.worldObj.getVillageCollection().getNearestVillage(blockPos, 32);
         if (this.villageObj == null) {
            this.detachHome();
         } else {
            BlockPos center = this.villageObj.getCenter();
            this.setHomePosAndDistance(center, (int)(this.villageObj.getVillageRadius() * 1.0F));
            if (this.isLookingForHome) {
               this.isLookingForHome = false;
               this.villageObj.setDefaultPlayerReputation(5);
            }
         }
      }

      if (!this.isTrading() && this.timeUntilReset > 0) {
         this.timeUntilReset--;
         if (this.timeUntilReset <= 0) {
            if (this.needsInitilization) {
               for (MerchantRecipe merchantRecipe : this.buyingList) {
                  if (merchantRecipe.isRecipeDisabled()) {
                     merchantRecipe.increaseMaxTradeUses(this.rand.nextInt(6) + this.rand.nextInt(6) + 2);
                  }
               }

               this.populateBuyingList();
               this.needsInitilization = false;
               if (this.villageObj != null && this.lastBuyingPlayer != null) {
                  this.worldObj.setEntityState(this, (byte)14);
                  this.villageObj.setReputationForPlayer(this.lastBuyingPlayer, 1);
               }
            }

            this.addPotionEffect(new PotionEffect(Potion.regeneration.getId(), 200, 0));
         }
      }

      super.updateAITasks();
   }

   public InventoryBasic getVillagerInventory() {
      return this.villagerInventory;
   }

   public boolean hasEnoughItemsToBreed() {
      return this.hasEnoughFoodItems(1);
   }

   public EntityVillager(World world, int n) {
      super(world);
      this.setProfession(n);
      this.setSize(0.6F, 1.8F);
      ((PathNavigateGround)this.getNavigator()).setBreakDoors(true);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIAvoidEntity(this, EntityZombie.class, 8.0F, 0.6, 0.6));
      this.tasks.addTask(1, new EntityAITradePlayer(this));
      this.tasks.addTask(1, new EntityAILookAtTradePlayer(this));
      this.tasks.addTask(2, new EntityAIMoveIndoors(this));
      this.tasks.addTask(3, new EntityAIRestrictOpenDoor(this));
      this.tasks.addTask(4, new EntityAIOpenDoor(this, true));
      this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 0.6));
      this.tasks.addTask(6, new EntityAIVillagerMate(this));
      this.tasks.addTask(7, new EntityAIFollowGolem(this));
      this.tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, 3.0F, 1.0F));
      this.tasks.addTask(9, new EntityAIVillagerInteract(this));
      this.tasks.addTask(9, new EntityAIWander(this, 0.6));
      this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
      this.setCanPickUpLoot(true);
   }

   private void spawnParticles(EnumParticleTypes enumParticleTypes) {
      for (int i = 0; i < 5; i++) {
         double d = this.rand.nextGaussian() * 0.02;
         double d2 = this.rand.nextGaussian() * 0.02;
         double d3 = this.rand.nextGaussian() * 0.02;
         this.worldObj
            .spawnParticle(
               enumParticleTypes,
               this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
               this.posY + 1.0 + this.rand.nextFloat() * this.height,
               this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
               d,
               d2,
               d3
            );
      }
   }

   @Override
   public boolean interact(EntityPlayer entityPlayer) {
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      boolean flag = currentItem != null && currentItem.getItem() == Items.spawn_egg;
      if (!flag && this.isEntityAlive() && !this.isTrading() && !this.isChild()) {
         if (!this.worldObj.isRemote && (this.buyingList == null || !this.buyingList.isEmpty())) {
            this.setCustomer(entityPlayer);
            entityPlayer.displayVillagerTradeGui(this);
         }

         entityPlayer.triggerAchievement(StatList.timesTalkedToVillagerStat);
         return true;
      } else {
         return super.interact(entityPlayer);
      }
   }

   @Override
   public void updateEquipmentIfNeeded(EntityItem entityItem) {
      ItemStack itemStack = entityItem.getEntityItem();
      Item item = itemStack.getItem();
      if (this.canVillagerPickupItem(item)) {
         ItemStack itemStack2 = this.villagerInventory.addItem(itemStack);
         if (itemStack2 == null) {
            entityItem.setDead();
         } else {
            itemStack.stackSize = itemStack2.stackSize;
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("Profession", this.getProfession());
      nbtTagCompound.setInteger("Riches", this.wealth);
      nbtTagCompound.setInteger("Career", this.careerId);
      nbtTagCompound.setInteger("CareerLevel", this.careerLevel);
      nbtTagCompound.setBoolean("Willing", this.isWillingToMate);
      if (this.buyingList != null) {
         nbtTagCompound.setTag("Offers", this.buyingList.getRecipiesAsTags());
      }

      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.villagerInventory.getSizeInventory(); i++) {
         ItemStack itemStack = this.villagerInventory.getStackInSlot(i);
         if (itemStack != null) {
            nbtTagList.appendTag(itemStack.writeToNBT(new NBTTagCompound()));
         }
      }

      nbtTagCompound.setTag("Inventory", nbtTagList);
   }

   public int getProfession() {
      return Math.max(this.dataWatcher.getWatchableObjectInt(16) % 5, 0);
   }

   public EntityVillager createChild(EntityAgeable entityAgeable) {
      EntityVillager entityVillager = new EntityVillager(this.worldObj);
      entityVillager.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(entityVillager)), (IEntityLivingData)null);
      return entityVillager;
   }

   public boolean getIsWillingToMate(boolean flag3) {
      if (!this.isWillingToMate && flag3 && this.hasEnoughItemsToBreed()) {
         boolean flag = false;

         for (int i = 0; i < this.villagerInventory.getSizeInventory(); i++) {
            ItemStack itemStack = this.villagerInventory.getStackInSlot(i);
            if (itemStack != null) {
               if (itemStack.getItem() == Items.bread && itemStack.stackSize >= 3) {
                  flag = true;
                  this.villagerInventory.decrStackSize(i, 3);
               } else if ((itemStack.getItem() == Items.potato || itemStack.getItem() == Items.carrot) && itemStack.stackSize >= 12) {
                  flag = true;
                  this.villagerInventory.decrStackSize(i, 12);
               }
            }

            if (flag) {
               this.worldObj.setEntityState(this, (byte)18);
               this.isWillingToMate = true;
               break;
            }
         }
      }

      return this.isWillingToMate;
   }

   @Override
   public void setRevengeTarget(EntityLivingBase entityLivingBase) {
      super.setRevengeTarget(entityLivingBase);
      if (this.villageObj != null && entityLivingBase != null) {
         this.villageObj.addOrRenewAgressor(entityLivingBase);
         if (entityLivingBase instanceof EntityPlayer) {
            int n = -1;
            if (this.isChild()) {
               n = -3;
            }

            this.villageObj.setReputationForPlayer(entityLivingBase.getName(), n);
            if (this.isEntityAlive()) {
               this.worldObj.setEntityState(this, (byte)13);
            }
         }
      }
   }

   @Override
   public void onGrowingAdult() {
      if (this.getProfession() == 0) {
         this.tasks.addTask(8, new EntityAIHarvestFarmland(this, 0.6));
      }

      super.onGrowingAdult();
   }

   public boolean isTrading() {
      return this.buyingPlayer != null;
   }

   @Override
   public boolean allowLeashing() {
      return false;
   }

   public void setLookingForHome() {
      this.isLookingForHome = true;
   }

   @Override
   public void onStruckByLightning(EntityLightningBolt entityLightningBolt) {
      if (!this.worldObj.isRemote && !this.isDead) {
         EntityWitch entityWitch = new EntityWitch(this.worldObj);
         entityWitch.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         entityWitch.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(entityWitch)), (IEntityLivingData)null);
         entityWitch.setNoAI(this.isAIDisabled());
         if (this.hasCustomName()) {
            entityWitch.setCustomNameTag(this.getCustomNameTag());
            entityWitch.setAlwaysRenderNameTag(this.getAlwaysRenderNameTag());
         }

         this.worldObj.spawnEntityInWorld(entityWitch);
         this.setDead();
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
   }

   @Override
   public void useRecipe(MerchantRecipe merchantRecipe) {
      merchantRecipe.incrementToolUses();
      this.livingSoundTime = -this.getTalkInterval();
      this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
      int n = 3 + this.rand.nextInt(4);
      if (merchantRecipe.getToolUses() == 1 || this.rand.nextInt(5) == 0) {
         this.timeUntilReset = 40;
         this.needsInitilization = true;
         this.isWillingToMate = true;
         if (this.buyingPlayer != null) {
            this.lastBuyingPlayer = this.buyingPlayer.getName();
         } else {
            this.lastBuyingPlayer = null;
         }

         n += 5;
      }

      if (merchantRecipe.getItemToBuy().getItem() == Items.emerald) {
         this.wealth = this.wealth + merchantRecipe.getItemToBuy().stackSize;
      }

      if (merchantRecipe.getRewardsExp()) {
         this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY + 0.5, this.posZ, n));
      }
   }

   public void setProfession(int n) {
      this.dataWatcher.updateObject(16, n);
   }

   @Override
   public void verifySellingItem(ItemStack itemStack) {
      if (!this.worldObj.isRemote && this.livingSoundTime > -this.getTalkInterval() + 20) {
         this.livingSoundTime = -this.getTalkInterval();
         if (itemStack != null) {
            this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
         } else {
            this.playSound("mob.villager.no", this.getSoundVolume(), this.getSoundPitch());
         }
      }
   }

   @Override
   public String getLivingSound() {
      return this.isTrading() ? "mob.villager.haggle" : "mob.villager.idle";
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5);
   }

   @Override
   public String getHurtSound() {
      return "mob.villager.hit";
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setProfession(nbtTagCompound.getInteger("Profession"));
      this.wealth = nbtTagCompound.getInteger("Riches");
      this.careerId = nbtTagCompound.getInteger("Career");
      this.careerLevel = nbtTagCompound.getInteger("CareerLevel");
      this.isWillingToMate = nbtTagCompound.getBoolean("Willing");
      if (nbtTagCompound.hasKey("Offers", 10)) {
         NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Offers");
         this.buyingList = new MerchantRecipeList(nbtTagCompound2);
      }

      NBTTagList nbtTagList = nbtTagCompound.getTagList("Inventory", 10);

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         ItemStack itemStack = ItemStack.loadItemStackFromNBT(nbtTagList.getCompoundTagAt(i));
         if (itemStack != null) {
            this.villagerInventory.addItem(itemStack);
         }
      }

      this.setCanPickUpLoot(true);
      this.setAdditionalAItasks();
   }

   @Override
   public String getDeathSound() {
      return "mob.villager.death";
   }

   public boolean isFarmItemInInventory() {
      for (int i = 0; i < this.villagerInventory.getSizeInventory(); i++) {
         ItemStack itemStack = this.villagerInventory.getStackInSlot(i);
         if (itemStack != null && (itemStack.getItem() == Items.wheat_seeds || itemStack.getItem() == Items.potato || itemStack.getItem() == Items.carrot)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public IChatComponent getDisplayName() {
      String customNameTag = this.getCustomNameTag();
      if (customNameTag != null && !customNameTag.isEmpty()) {
         ChatComponentText chatComponentText = new ChatComponentText(customNameTag);
         chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
         chatComponentText.getChatStyle().setInsertion(this.getUUID().toString());
         return chatComponentText;
      } else {
         if (this.buyingList == null) {
            this.populateBuyingList();
         }

         String string = null;
         switch (this.getProfession()) {
            case 0:
               if (this.careerId == 1) {
                  string = "farmer";
               } else if (this.careerId == 2) {
                  string = "fisherman";
               } else if (this.careerId == 3) {
                  string = "shepherd";
               } else if (this.careerId == 4) {
                  string = "fletcher";
               }
               break;
            case 1:
               string = "librarian";
               break;
            case 2:
               string = "cleric";
               break;
            case 3:
               if (this.careerId == 1) {
                  string = "armor";
               } else if (this.careerId == 2) {
                  string = "weapon";
               } else if (this.careerId == 3) {
                  string = "tool";
               }
               break;
            case 4:
               if (this.careerId == 1) {
                  string = "butcher";
               } else if (this.careerId == 2) {
                  string = "leather";
               }
         }

         if (string != null) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("entity.Villager." + string);
            chatComponentTranslation.getChatStyle().setChatHoverEvent(this.getHoverEvent());
            chatComponentTranslation.getChatStyle().setInsertion(this.getUUID().toString());
            return chatComponentTranslation;
         } else {
            return super.getDisplayName();
         }
      }
   }

   public void setMating(boolean flag) {
      this.isMating = flag;
   }

   private boolean canVillagerPickupItem(Item item) {
      return item == Items.bread || item == Items.potato || item == Items.carrot || item == Items.wheat || item == Items.wheat_seeds;
   }

   @Override
   public boolean replaceItemInInventory(int n, ItemStack itemStack) {
      if (super.replaceItemInInventory(n, itemStack)) {
         return true;
      } else {
         int n2 = n - 300;
         if (n2 >= 0 && n2 < this.villagerInventory.getSizeInventory()) {
            this.villagerInventory.setInventorySlotContents(n2, itemStack);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public void setRecipes(MerchantRecipeList merchantRecipeList) {
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 12) {
         this.spawnParticles(EnumParticleTypes.HEART);
      } else if (b == 13) {
         this.spawnParticles(EnumParticleTypes.VILLAGER_ANGRY);
      } else if (b == 14) {
         this.spawnParticles(EnumParticleTypes.VILLAGER_HAPPY);
      } else {
         super.handleStatusUpdate(b);
      }
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      iEntityLivingData = super.onInitialSpawn(difficultyInstance, iEntityLivingData);
      this.setProfession(this.worldObj.rand.nextInt(5));
      this.setAdditionalAItasks();
      return iEntityLivingData;
   }

   @Override
   public boolean canDespawn() {
      return false;
   }

   public static class EmeraldForItems implements EntityVillager.ITradeList {
      public Item sellItem;
      public EntityVillager.PriceInfo price;

      public EmeraldForItems(Item sellItem, EntityVillager.PriceInfo price) {
         this.sellItem = sellItem;
         this.price = price;
      }

      @Override
      public void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random) {
         int n = 1;
         if (this.price != null) {
            n = this.price.getPrice(random);
         }

         merchantRecipeList.add(new MerchantRecipe(new ItemStack(this.sellItem, n, 0), Items.emerald));
      }
   }

   public interface ITradeList {
      void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random);
   }

   public static class ItemAndEmeraldToItem implements EntityVillager.ITradeList {
      public EntityVillager.PriceInfo sellingPriceInfo;
      public EntityVillager.PriceInfo buyingPriceInfo;
      public ItemStack buyingItemStack;
      public ItemStack sellingItemstack;

      @Override
      public void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random) {
         int n = 1;
         if (this.buyingPriceInfo != null) {
            n = this.buyingPriceInfo.getPrice(random);
         }

         int n2 = 1;
         if (this.sellingPriceInfo != null) {
            n2 = this.sellingPriceInfo.getPrice(random);
         }

         merchantRecipeList.add(
            new MerchantRecipe(
               new ItemStack(this.buyingItemStack.getItem(), n, this.buyingItemStack.getMetadata()),
               new ItemStack(Items.emerald),
               new ItemStack(this.sellingItemstack.getItem(), n2, this.sellingItemstack.getMetadata())
            )
         );
      }

      public ItemAndEmeraldToItem(Item item, EntityVillager.PriceInfo buyingPriceInfo, Item item2, EntityVillager.PriceInfo sellingPriceInfo) {
         this.buyingItemStack = new ItemStack(item);
         this.buyingPriceInfo = buyingPriceInfo;
         this.sellingItemstack = new ItemStack(item2);
         this.sellingPriceInfo = sellingPriceInfo;
      }
   }

   public static class ListEnchantedBookForEmeralds implements EntityVillager.ITradeList {
      @Override
      public void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random) {
         Enchantment enchantment = Enchantment.enchantmentsBookList[random.nextInt(Enchantment.enchantmentsBookList.length)];
         int n = MathHelper.getRandomIntegerInRange(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
         ItemStack itemStack = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, n));
         int n2 = 2 + random.nextInt(5 + n * 10) + 3 * n;
         if (n2 > 64) {
            n2 = 64;
         }

         merchantRecipeList.add(new MerchantRecipe(new ItemStack(Items.book), new ItemStack(Items.emerald, n2), itemStack));
      }
   }

   public static class ListEnchantedItemForEmeralds implements EntityVillager.ITradeList {
      public EntityVillager.PriceInfo priceInfo;
      public ItemStack enchantedItemStack;

      public ListEnchantedItemForEmeralds(Item item, EntityVillager.PriceInfo priceInfo) {
         this.enchantedItemStack = new ItemStack(item);
         this.priceInfo = priceInfo;
      }

      @Override
      public void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random) {
         int n = 1;
         if (this.priceInfo != null) {
            n = this.priceInfo.getPrice(random);
         }

         ItemStack itemStack = new ItemStack(Items.emerald, n, 0);
         ItemStack itemStack2 = new ItemStack(this.enchantedItemStack.getItem(), 1, this.enchantedItemStack.getMetadata());
         itemStack2 = EnchantmentHelper.addRandomEnchantment(random, itemStack2, 5 + random.nextInt(15));
         merchantRecipeList.add(new MerchantRecipe(itemStack, itemStack2));
      }
   }

   public static class ListItemForEmeralds implements EntityVillager.ITradeList {
      public EntityVillager.PriceInfo priceInfo;
      public ItemStack itemToBuy;

      public ListItemForEmeralds(Item item, EntityVillager.PriceInfo priceInfo) {
         this.itemToBuy = new ItemStack(item);
         this.priceInfo = priceInfo;
      }

      @Override
      public void modifyMerchantRecipeList(MerchantRecipeList merchantRecipeList, Random random) {
         int n = 1;
         if (this.priceInfo != null) {
            n = this.priceInfo.getPrice(random);
         }

         ItemStack itemStack;
         ItemStack itemStack2;
         if (n < 0) {
            itemStack = new ItemStack(Items.emerald, 1, 0);
            itemStack2 = new ItemStack(this.itemToBuy.getItem(), -n, this.itemToBuy.getMetadata());
         } else {
            itemStack = new ItemStack(Items.emerald, n, 0);
            itemStack2 = new ItemStack(this.itemToBuy.getItem(), 1, this.itemToBuy.getMetadata());
         }

         merchantRecipeList.add(new MerchantRecipe(itemStack, itemStack2));
      }

      public ListItemForEmeralds(ItemStack itemToBuy, EntityVillager.PriceInfo priceInfo) {
         this.itemToBuy = itemToBuy;
         this.priceInfo = priceInfo;
      }
   }

   public static class PriceInfo extends Tuple<Integer, Integer> {
      public PriceInfo(int a2, int b2) {
         super(a2, b2);
      }

      public int getPrice(Random random) {
         return this.getFirst() >= this.getSecond() ? this.getFirst() : this.getFirst() + random.nextInt(this.getSecond() - this.getFirst() + 1);
      }
   }
}
