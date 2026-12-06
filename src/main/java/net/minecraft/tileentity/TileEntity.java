package net.minecraft.tileentity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class TileEntity {
   private static final Logger logger = LogManager.getLogger();
   private static final Map<String, Class<? extends TileEntity>> nameToClassMap = Maps.<String, Class<? extends TileEntity>>newHashMap();
   private static final Map<Class<? extends TileEntity>, String> classToNameMap = Maps.<Class<? extends TileEntity>, String>newHashMap();
   public boolean tileEntityInvalid;
   public BlockPos pos = BlockPos.ORIGIN;
   public World worldObj;
   public Block blockType;
   private int blockMetadata = -1;

   public void addInfoToCrashReport(CrashReportCategory crashReportCategory) {
      crashReportCategory.addCrashSectionCallable("Name", () -> (String)classToNameMap.get(this.getClass()) + " // " + this.getClass().getCanonicalName());
      if (this.worldObj != null) {
         CrashReportCategory.addBlockInfo(crashReportCategory, this.pos, this.getBlockType(), this.getBlockMetadata());
         crashReportCategory.addCrashSectionCallable(
            "Actual block type",
            () -> {
               int n = Block.getIdFromBlock(this.worldObj.getBlockState(this.pos).getBlock());

               try {
                  return String.format(
                     "ID #%d (%s // %s)", n, Block.getBlockById(n).getUnlocalizedName(), Block.getBlockById(n).getClass().getCanonicalName()
                  );
               } catch (Throwable throwable) {
                  return "ID #" + n;
               }
            }
         );
         crashReportCategory.addCrashSectionCallable("Actual block data value", () -> {
            IBlockState iBlockState = this.worldObj.getBlockState(this.pos);
            int n2 = iBlockState.getBlock().getMetaFromState(iBlockState);
            if (n2 < 0) {
               return "Unknown? (Got " + n2 + ")";
            } else {
               String string = String.format("%4s", Integer.toBinaryString(n2)).replace(" ", "0");
               return String.format("%1$d / 0x%1$X / 0b%2$s", n2, string);
            }
         });
      }
   }

   public Packet getDescriptionPacket() {
      return null;
   }

   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      String string = (String)classToNameMap.get(this.getClass());
      if (string == null) {
         throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
      } else {
         nbtTagCompound.setString("id", string);
         nbtTagCompound.setInteger("x", this.pos.getX());
         nbtTagCompound.setInteger("y", this.pos.getY());
         nbtTagCompound.setInteger("z", this.pos.getZ());
      }
   }

   public double getDistanceSq(double d, double d2, double d3) {
      double d4 = this.pos.getX() + 0.5 - d;
      double d5 = this.pos.getY() + 0.5 - d2;
      double d6 = this.pos.getZ() + 0.5 - d3;
      return d4 * d4 + d5 * d5 + d6 * d6;
   }

   public void validate() {
      this.tileEntityInvalid = false;
   }

   public boolean hasWorldObj() {
      return this.worldObj != null;
   }

   public boolean isInvalid() {
      return this.tileEntityInvalid;
   }

   public void invalidate() {
      this.tileEntityInvalid = true;
   }

   public Block getBlockType() {
      if (this.blockType == null) {
         this.blockType = this.worldObj.getBlockState(this.pos).getBlock();
      }

      return this.blockType;
   }

   public void markDirty() {
      if (this.worldObj != null) {
         IBlockState iBlockState = this.worldObj.getBlockState(this.pos);
         this.blockMetadata = iBlockState.getBlock().getMetaFromState(iBlockState);
         this.worldObj.markChunkDirty(this.pos, this);
         if (this.getBlockType() != Blocks.air) {
            this.worldObj.updateComparatorOutputLevel(this.pos, this.getBlockType());
         }
      }
   }

   public boolean onlyOpsCanSetNbt() {
      return false;
   }

   public void setWorldObj(World world) {
      this.worldObj = world;
   }

   private static void addMapping(Class<? extends TileEntity> clazz, String string) {
      if (nameToClassMap.containsKey(string)) {
         throw new IllegalArgumentException("Duplicate id: " + string);
      } else {
         nameToClassMap.put(string, clazz);
         classToNameMap.put(clazz, string);
      }
   }

   public void updateContainingBlockInfo() {
      this.blockType = null;
      this.blockMetadata = -1;
   }

   public double getMaxRenderDistanceSquared() {
      return 4096.0;
   }

   public static TileEntity createAndLoadEntity(NBTTagCompound nbtTagCompound) {
      TileEntity tileEntity = null;

      try {
         Class clazz = (Class)nameToClassMap.get(nbtTagCompound.getString("id"));
         if (clazz != null) {
            tileEntity = (TileEntity)clazz.newInstance();
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (tileEntity != null) {
         tileEntity.readFromNBT(nbtTagCompound);
      } else {
         logger.warn("Skipping BlockEntity with id " + nbtTagCompound.getString("id"));
      }

      return tileEntity;
   }

   public World getWorld() {
      return this.worldObj;
   }

   public void setPos(BlockPos blockPos) {
      this.pos = blockPos;
   }

   public boolean receiveClientEvent(int n, int n2) {
      return false;
   }

   public int getBlockMetadata() {
      if (this.blockMetadata == -1) {
         IBlockState iBlockState = this.worldObj.getBlockState(this.pos);
         this.blockMetadata = iBlockState.getBlock().getMetaFromState(iBlockState);
      }

      return this.blockMetadata;
   }

   static {
      addMapping(TileEntityFurnace.class, "Furnace");
      addMapping(TileEntityChest.class, "Chest");
      addMapping(TileEntityEnderChest.class, "EnderChest");
      addMapping(BlockJukebox.TileEntityJukebox.class, "RecordPlayer");
      addMapping(TileEntityDispenser.class, "Trap");
      addMapping(TileEntityDropper.class, "Dropper");
      addMapping(TileEntitySign.class, "Sign");
      addMapping(TileEntityMobSpawner.class, "MobSpawner");
      addMapping(TileEntityNote.class, "Music");
      addMapping(TileEntityPiston.class, "Piston");
      addMapping(TileEntityBrewingStand.class, "Cauldron");
      addMapping(TileEntityEnchantmentTable.class, "EnchantTable");
      addMapping(TileEntityEndPortal.class, "Airportal");
      addMapping(TileEntityCommandBlock.class, "Control");
      addMapping(TileEntityBeacon.class, "Beacon");
      addMapping(TileEntitySkull.class, "Skull");
      addMapping(TileEntityDaylightDetector.class, "DLDetector");
      addMapping(TileEntityHopper.class, "Hopper");
      addMapping(TileEntityComparator.class, "Comparator");
      addMapping(TileEntityFlowerPot.class, "FlowerPot");
      addMapping(TileEntityBanner.class, "Banner");
   }

   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.pos = new BlockPos(nbtTagCompound.getInteger("x"), nbtTagCompound.getInteger("y"), nbtTagCompound.getInteger("z"));
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
