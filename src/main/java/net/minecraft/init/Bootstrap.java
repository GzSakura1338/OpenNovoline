package net.minecraft.init;

import net.minecraft.entity.IProjectile;
import com.mojang.authlib.GameProfile;
import java.io.PrintStream;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.LoggingPrintStream;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Bootstrap {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final PrintStream SYSOUT = System.out;
   private static boolean alreadyRegistered = false;

   public static boolean isRegistered() {
      return alreadyRegistered;
   }

   public static void printToSYSOUT(String string) {
      SYSOUT.println(string);
   }

   private static void redirectOutputToLog() {
      System.setErr(new LoggingPrintStream("STDERR", System.err));
      System.setOut(new LoggingPrintStream("STDOUT", SYSOUT));
   }

   public static void register() {
      if (!alreadyRegistered) {
         alreadyRegistered = true;
         if (LOGGER.isDebugEnabled()) {
            redirectOutputToLog();
         }

         Block.registerBlocks();
         Blocks.fire.setFireInfo(Blocks.planks, 5, 20);
         Blocks.fire.setFireInfo(Blocks.double_wooden_slab, 5, 20);
         Blocks.fire.setFireInfo(Blocks.wooden_slab, 5, 20);
         Blocks.fire.setFireInfo(Blocks.oak_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.spruce_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.birch_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.jungle_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.dark_oak_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.acacia_fence_gate, 5, 20);
         Blocks.fire.setFireInfo(Blocks.oak_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.spruce_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.birch_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.jungle_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.dark_oak_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.acacia_fence, 5, 20);
         Blocks.fire.setFireInfo(Blocks.oak_stairs, 5, 20);
         Blocks.fire.setFireInfo(Blocks.birch_stairs, 5, 20);
         Blocks.fire.setFireInfo(Blocks.spruce_stairs, 5, 20);
         Blocks.fire.setFireInfo(Blocks.jungle_stairs, 5, 20);
         Blocks.fire.setFireInfo(Blocks.log, 5, 5);
         Blocks.fire.setFireInfo(Blocks.log2, 5, 5);
         Blocks.fire.setFireInfo(Blocks.leaves, 30, 60);
         Blocks.fire.setFireInfo(Blocks.leaves2, 30, 60);
         Blocks.fire.setFireInfo(Blocks.bookshelf, 30, 20);
         Blocks.fire.setFireInfo(Blocks.tnt, 15, 100);
         Blocks.fire.setFireInfo(Blocks.tallgrass, 60, 100);
         Blocks.fire.setFireInfo(Blocks.double_plant, 60, 100);
         Blocks.fire.setFireInfo(Blocks.yellow_flower, 60, 100);
         Blocks.fire.setFireInfo(Blocks.red_flower, 60, 100);
         Blocks.fire.setFireInfo(Blocks.deadbush, 60, 100);
         Blocks.fire.setFireInfo(Blocks.wool, 30, 60);
         Blocks.fire.setFireInfo(Blocks.vine, 15, 100);
         Blocks.fire.setFireInfo(Blocks.coal_block, 5, 5);
         Blocks.fire.setFireInfo(Blocks.hay_block, 60, 20);
         Blocks.fire.setFireInfo(Blocks.carpet, 60, 20);
         Item.registerItems();
         StatList.init();
         registerDispenserBehaviors();
      }
   }

   public static void registerDispenserBehaviors() {
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.arrow, new BehaviorProjectileDispense() {
         @Override
         public IProjectile getProjectileEntity(World world, IPosition iPosition) {
            EntityArrow entityArrow = new EntityArrow(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            entityArrow.canBePickedUp = 1;
            return entityArrow;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.egg, new BehaviorProjectileDispense() {
         @Override
         public IProjectile getProjectileEntity(World world2, IPosition iPosition2) {
            return new EntityEgg(world2, iPosition2.getX(), iPosition2.getY(), iPosition2.getZ());
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.snowball, new BehaviorProjectileDispense() {
         @Override
         public IProjectile getProjectileEntity(World world3, IPosition iPosition3) {
            return new EntitySnowball(world3, iPosition3.getX(), iPosition3.getY(), iPosition3.getZ());
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.experience_bottle, new BehaviorProjectileDispense() {
         @Override
         public IProjectile getProjectileEntity(World world4, IPosition iPosition4) {
            return new EntityExpBottle(world4, iPosition4.getX(), iPosition4.getY(), iPosition4.getZ());
         }

         @Override
         public float getProjectileInaccuracy() {
            return super.getProjectileInaccuracy() * 0.5F;
         }

         @Override
         public float getProjectileVelocity() {
            return super.getProjectileVelocity() * 1.25F;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.potionitem, new Bootstrap.Anon5());
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.spawn_egg, new BehaviorDefaultDispenseItem() {
         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
            EnumFacing enumFacing = EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7);
            double d = iBlockSource.getX() + enumFacing.getFrontOffsetX();
            double d2 = iBlockSource.getBlockPos().getY() + 0.2F;
            double d3 = iBlockSource.getZ() + enumFacing.getFrontOffsetZ();
            Entity entity = ItemMonsterPlacer.spawnCreature(iBlockSource.getWorld(), itemStack.getMetadata(), d, d2, d3);
            if (entity instanceof EntityLivingBase && itemStack.hasDisplayName()) {
               entity.setCustomNameTag(itemStack.getDisplayName());
            }

            itemStack.splitStack(1);
            return itemStack;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.fireworks, new BehaviorDefaultDispenseItem() {
         @Override
         public void playDispenseSound(IBlockSource iBlockSource2) {
            iBlockSource2.getWorld().playAuxSFX(1002, iBlockSource2.getBlockPos(), 0);
         }

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource3, ItemStack itemStack2) {
            EnumFacing enumFacing2 = EnumFacing.getFront(iBlockSource3.getBlockMetadata() & 7);
            double d4 = iBlockSource3.getX() + enumFacing2.getFrontOffsetX();
            double d5 = iBlockSource3.getBlockPos().getY() + 0.2F;
            double d6 = iBlockSource3.getZ() + enumFacing2.getFrontOffsetZ();
            EntityFireworkRocket entityFireworkRocket = new EntityFireworkRocket(iBlockSource3.getWorld(), d4, d5, d6, itemStack2);
            iBlockSource3.getWorld().spawnEntityInWorld(entityFireworkRocket);
            itemStack2.splitStack(1);
            return itemStack2;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.fire_charge, new BehaviorDefaultDispenseItem() {
         @Override
         public void playDispenseSound(IBlockSource iBlockSource4) {
            iBlockSource4.getWorld().playAuxSFX(1009, iBlockSource4.getBlockPos(), 0);
         }

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource5, ItemStack itemStack3) {
            EnumFacing enumFacing3 = EnumFacing.getFront(iBlockSource5.getBlockMetadata() & 7);
            IPosition iPosition5 = BlockDispenser.getDispensePosition(iBlockSource5);
            double d7 = iPosition5.getX() + enumFacing3.getFrontOffsetX() * 0.3F;
            double d8 = iPosition5.getY() + enumFacing3.getFrontOffsetY() * 0.3F;
            double d9 = iPosition5.getZ() + enumFacing3.getFrontOffsetZ() * 0.3F;
            World world5 = iBlockSource5.getWorld();
            Random random = world5.rand;
            double d10 = random.nextGaussian() * 0.05 + enumFacing3.getFrontOffsetX();
            double d11 = random.nextGaussian() * 0.05 + enumFacing3.getFrontOffsetY();
            double d12 = random.nextGaussian() * 0.05 + enumFacing3.getFrontOffsetZ();
            world5.spawnEntityInWorld(new EntitySmallFireball(world5, d7, d8, d9, d10, d11, d12));
            itemStack3.splitStack(1);
            return itemStack3;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.boat, new BehaviorDefaultDispenseItem() {
         private final BehaviorDefaultDispenseItem defaultBehavior = new BehaviorDefaultDispenseItem();

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource6, ItemStack itemStack4) {
            EnumFacing enumFacing4 = EnumFacing.getFront(iBlockSource6.getBlockMetadata() & 7);
            World world6 = iBlockSource6.getWorld();
            double d13 = iBlockSource6.getX() + enumFacing4.getFrontOffsetX() * 1.125F;
            double d14 = iBlockSource6.getY() + enumFacing4.getFrontOffsetY() * 1.125F;
            double d15 = iBlockSource6.getZ() + enumFacing4.getFrontOffsetZ() * 1.125F;
            BlockPos blockPos = iBlockSource6.getBlockPos().offset(enumFacing4);
            Material material = world6.getBlockState(blockPos).getBlock().getMaterial();
            double d16;
            if (Material.water.equals(material)) {
               d16 = 1.0;
            } else {
               if (!Material.air.equals(material) || !Material.water.equals(world6.getBlockState(blockPos.down()).getBlock().getMaterial())) {
                  return this.defaultBehavior.dispense(iBlockSource6, itemStack4);
               }

               d16 = 0.0;
            }

            EntityBoat entityBoat = new EntityBoat(world6, d13, d14 + d16, d15);
            world6.spawnEntityInWorld(entityBoat);
            itemStack4.splitStack(1);
            return itemStack4;
         }

         @Override
         public void playDispenseSound(IBlockSource iBlockSource7) {
            iBlockSource7.getWorld().playAuxSFX(1000, iBlockSource7.getBlockPos(), 0);
         }
      });
      BehaviorDefaultDispenseItem behaviorDefaultDispenseItem = new BehaviorDefaultDispenseItem() {
         private final BehaviorDefaultDispenseItem defaultBehavior = new BehaviorDefaultDispenseItem();

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource8, ItemStack itemStack5) {
            ItemBucket itemBucket = (ItemBucket)itemStack5.getItem();
            BlockPos blockPos2 = iBlockSource8.getBlockPos().offset(EnumFacing.getFront(iBlockSource8.getBlockMetadata() & 7));
            if (itemBucket.tryPlaceContainedLiquid(iBlockSource8.getWorld(), blockPos2)) {
               itemStack5.setItem(Items.bucket);
               itemStack5.stackSize = 1;
               return itemStack5;
            } else {
               return this.defaultBehavior.dispense(iBlockSource8, itemStack5);
            }
         }
      };
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.lava_bucket, behaviorDefaultDispenseItem);
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.water_bucket, behaviorDefaultDispenseItem);
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.bucket, new BehaviorDefaultDispenseItem() {
         private final BehaviorDefaultDispenseItem defaultBehavior = new BehaviorDefaultDispenseItem();

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource9, ItemStack itemStack6) {
            World world7 = iBlockSource9.getWorld();
            BlockPos blockPos3 = iBlockSource9.getBlockPos().offset(EnumFacing.getFront(iBlockSource9.getBlockMetadata() & 7));
            IBlockState iBlockState = world7.getBlockState(blockPos3);
            Block block = iBlockState.getBlock();
            Material material2 = block.getMaterial();
            Item item;
            if (Material.water.equals(material2) && block instanceof BlockLiquid && (Integer)iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
               item = Items.water_bucket;
            } else {
               if (!Material.lava.equals(material2) || !(block instanceof BlockLiquid) || (Integer)iBlockState.getValue(BlockLiquid.LEVEL) != 0) {
                  return super.dispenseStack(iBlockSource9, itemStack6);
               }

               item = Items.lava_bucket;
            }

            world7.setBlockToAir(blockPos3);
            if (--itemStack6.stackSize == 0) {
               itemStack6.setItem(item);
               itemStack6.stackSize = 1;
            } else if (iBlockSource9.<TileEntityDispenser>getBlockTileEntity().addItemStack(new ItemStack(item)) < 0) {
               this.defaultBehavior.dispense(iBlockSource9, new ItemStack(item));
            }

            return itemStack6;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.flint_and_steel, new BehaviorDefaultDispenseItem() {
         private boolean successful = true;

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource10, ItemStack itemStack7) {
            World world8 = iBlockSource10.getWorld();
            BlockPos blockPos4 = iBlockSource10.getBlockPos().offset(EnumFacing.getFront(iBlockSource10.getBlockMetadata() & 7));
            if (world8.isAirBlock(blockPos4)) {
               world8.setBlockState(blockPos4, Blocks.fire.getDefaultState());
               if (itemStack7.attemptDamageItem(1, world8.rand)) {
                  itemStack7.stackSize = 0;
               }
            } else if (world8.getBlockState(blockPos4).getBlock() == Blocks.tnt) {
               Blocks.tnt.onBlockDestroyedByPlayer(world8, blockPos4, Blocks.tnt.getDefaultState().withProperty(BlockTNT.EXPLODE, Boolean.TRUE));
               world8.setBlockToAir(blockPos4);
            } else {
               this.successful = false;
            }

            return itemStack7;
         }

         @Override
         public void playDispenseSound(IBlockSource iBlockSource11) {
            if (this.successful) {
               iBlockSource11.getWorld().playAuxSFX(1000, iBlockSource11.getBlockPos(), 0);
            } else {
               iBlockSource11.getWorld().playAuxSFX(1001, iBlockSource11.getBlockPos(), 0);
            }
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.dye, new BehaviorDefaultDispenseItem() {
         private boolean successful = true;

         @Override
         public void playDispenseSound(IBlockSource iBlockSource12) {
            if (this.successful) {
               iBlockSource12.getWorld().playAuxSFX(1000, iBlockSource12.getBlockPos(), 0);
            } else {
               iBlockSource12.getWorld().playAuxSFX(1001, iBlockSource12.getBlockPos(), 0);
            }
         }

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource13, ItemStack itemStack8) {
            if (EnumDyeColor.WHITE == EnumDyeColor.byDyeDamage(itemStack8.getMetadata())) {
               World world9 = iBlockSource13.getWorld();
               BlockPos blockPos5 = iBlockSource13.getBlockPos().offset(EnumFacing.getFront(iBlockSource13.getBlockMetadata() & 7));
               if (ItemDye.applyBonemeal(itemStack8, world9, blockPos5)) {
                  if (!world9.isRemote) {
                     world9.playAuxSFX(2005, blockPos5, 0);
                  }
               } else {
                  this.successful = false;
               }

               return itemStack8;
            } else {
               return super.dispenseStack(iBlockSource13, itemStack8);
            }
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Item.getItemFromBlock(Blocks.tnt), new BehaviorDefaultDispenseItem() {
         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource14, ItemStack itemStack9) {
            World world10 = iBlockSource14.getWorld();
            BlockPos blockPos6 = iBlockSource14.getBlockPos().offset(EnumFacing.getFront(iBlockSource14.getBlockMetadata() & 7));
            EntityTNTPrimed entityTNTPrimed = new EntityTNTPrimed(world10, blockPos6.getX() + 0.5, blockPos6.getY(), blockPos6.getZ() + 0.5, null);
            world10.spawnEntityInWorld(entityTNTPrimed);
            world10.playSoundAtEntity(entityTNTPrimed, "game.tnt.primed", 1.0F, 1.0F);
            itemStack9.stackSize--;
            return itemStack9;
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Items.skull, new BehaviorDefaultDispenseItem() {
         private boolean successful = true;

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource15, ItemStack itemStack10) {
            World world11 = iBlockSource15.getWorld();
            EnumFacing enumFacing5 = EnumFacing.getFront(iBlockSource15.getBlockMetadata() & 7);
            BlockPos blockPos7 = iBlockSource15.getBlockPos().offset(enumFacing5);
            BlockSkull blockSkull = Blocks.skull;
            if (!world11.isAirBlock(blockPos7) || !blockSkull.canDispenserPlace(world11, blockPos7, itemStack10)) {
               this.successful = false;
            } else if (!world11.isRemote) {
               world11.setBlockState(blockPos7, blockSkull.getDefaultState().withProperty(BlockSkull.FACING, EnumFacing.UP), 3);
               TileEntity tileEntity = world11.getTileEntity(blockPos7);
               if (tileEntity instanceof TileEntitySkull) {
                  if (itemStack10.getMetadata() == 3) {
                     GameProfile gameProfile = null;
                     if (itemStack10.hasTagCompound()) {
                        NBTTagCompound tagCompound = itemStack10.getTagCompound();
                        if (tagCompound.hasKey("SkullOwner", 10)) {
                           gameProfile = NBTUtil.readGameProfileFromNBT(tagCompound.getCompoundTag("SkullOwner"));
                        } else if (tagCompound.hasKey("SkullOwner", 8)) {
                           String string = tagCompound.getString("SkullOwner");
                           if (!StringUtils.isEmpty(string)) {
                              gameProfile = new GameProfile(null, string);
                           }
                        }
                     }

                     ((TileEntitySkull)tileEntity).setPlayerProfile(gameProfile);
                  } else {
                     ((TileEntitySkull)tileEntity).setType(itemStack10.getMetadata());
                  }

                  ((TileEntitySkull)tileEntity).setSkullRotation(enumFacing5.getOpposite().getHorizontalIndex() * 4);
                  Blocks.skull.checkWitherSpawn(world11, blockPos7, (TileEntitySkull)tileEntity);
               }

               itemStack10.stackSize--;
            }

            return itemStack10;
         }

         @Override
         public void playDispenseSound(IBlockSource iBlockSource16) {
            if (this.successful) {
               iBlockSource16.getWorld().playAuxSFX(1000, iBlockSource16.getBlockPos(), 0);
            } else {
               iBlockSource16.getWorld().playAuxSFX(1001, iBlockSource16.getBlockPos(), 0);
            }
         }
      });
      BlockDispenser.dispenseBehaviorRegistry.putObject(Item.getItemFromBlock(Blocks.pumpkin), new BehaviorDefaultDispenseItem() {
         private boolean successful = true;

         @Override
         public void playDispenseSound(IBlockSource iBlockSource17) {
            if (this.successful) {
               iBlockSource17.getWorld().playAuxSFX(1000, iBlockSource17.getBlockPos(), 0);
            } else {
               iBlockSource17.getWorld().playAuxSFX(1001, iBlockSource17.getBlockPos(), 0);
            }
         }

         @Override
         public ItemStack dispenseStack(IBlockSource iBlockSource18, ItemStack itemStack11) {
            World world12 = iBlockSource18.getWorld();
            BlockPos blockPos8 = iBlockSource18.getBlockPos().offset(EnumFacing.getFront(iBlockSource18.getBlockMetadata() & 7));
            BlockPumpkin blockPumpkin = (BlockPumpkin)Blocks.pumpkin;
            if (world12.isAirBlock(blockPos8) && blockPumpkin.canDispenserPlace(world12, blockPos8)) {
               if (!world12.isRemote) {
                  world12.setBlockState(blockPos8, blockPumpkin.getDefaultState(), 3);
               }

               itemStack11.stackSize--;
            } else {
               this.successful = false;
            }

            return itemStack11;
         }
      });
   }

   public static final class Anon5 implements IBehaviorDispenseItem {
      private final BehaviorDefaultDispenseItem defaultBehavior = new BehaviorDefaultDispenseItem();

      @Override
      public ItemStack dispense(IBlockSource iBlockSource, final ItemStack itemStack) {
         return ItemPotion.isSplash(itemStack.getMetadata()) ? (new BehaviorProjectileDispense() {
            @Override
            public float getProjectileInaccuracy() {
               return super.getProjectileInaccuracy() * 0.5F;
            }

            @Override
            public IProjectile getProjectileEntity(World world, IPosition iPosition) {
               return new EntityPotion(world, iPosition.getX(), iPosition.getY(), iPosition.getZ(), itemStack.copy());
            }

            @Override
            public float getProjectileVelocity() {
               return super.getProjectileVelocity() * 1.25F;
            }
         }).dispense(iBlockSource, itemStack) : this.defaultBehavior.dispense(iBlockSource, itemStack);
      }
   }
}
