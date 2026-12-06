package net.minecraft.block;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ObjectIntIdentityMap;
import net.minecraft.util.RegistryNamespacedDefaultedByKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import wtf.novoline.module.Module;
import wtf.novoline.module.visuals.XRay;

public class Block {
   public static final ObjectIntIdentityMap BLOCK_STATE_IDS = new ObjectIntIdentityMap();
   public static final Block.SoundType soundTypeStone = new Block.SoundType("stone", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeWood = new Block.SoundType("wood", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeGravel = new Block.SoundType("gravel", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeGrass = new Block.SoundType("grass", 1.0F, 1.0F);
   public static final Block.SoundType soundTypePiston = new Block.SoundType("stone", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeMetal = new Block.SoundType("stone", 1.0F, 1.5F);
   public static final Block.SoundType soundTypeGlass = new Block.SoundType("stone", 1.0F, 1.0F) {
      @Override
      public String getPlaceSound() {
         return "step.stone";
      }

      @Override
      public String getBreakSound() {
         return "dig.glass";
      }
   };
   public static final Block.SoundType soundTypeCloth = new Block.SoundType("cloth", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeSand = new Block.SoundType("sand", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeSnow = new Block.SoundType("snow", 1.0F, 1.0F);
   public static final Block.SoundType soundTypeLadder = new Block.SoundType("ladder", 1.0F, 1.0F) {
      @Override
      public String getBreakSound() {
         return "dig.wood";
      }
   };
   public static final Block.SoundType soundTypeAnvil = new Block.SoundType("anvil", 0.3F, 1.0F) {
      @Override
      public String getBreakSound() {
         return "dig.stone";
      }

      @Override
      public String getPlaceSound() {
         return "random.anvil_land";
      }
   };
   public static final Block.SoundType SLIME_SOUND = new Block.SoundType("slime", 1.0F, 1.0F) {
      @Override
      public String getPlaceSound() {
         return "mob.slime.big";
      }

      @Override
      public String getStepSound() {
         return "mob.slime.small";
      }

      @Override
      public String getBreakSound() {
         return "mob.slime.big";
      }
   };
   private static final ResourceLocation AIR_ID = new ResourceLocation("air");
   public static final RegistryNamespacedDefaultedByKey<ResourceLocation, Block> blockRegistry = new RegistryNamespacedDefaultedByKey<>(AIR_ID);
   public boolean translucent;
   private CreativeTabs displayOnCreativeTab;
   public boolean isBlockContainer;
   public int lightValue;
   public boolean fullBlock;
   public float blockHardness;
   public float blockParticleGravity;
   public double minY;
   public Block.SoundType stepSound;
   public final BlockState blockState;
   public boolean enableStats = true;
   public double maxX;
   private String unlocalizedName;
   public final MapColor blockMapColor;
   public double minZ;
   public boolean needsRandomTick;
   private IBlockState defaultBlockState;
   public float blockResistance;
   public double minX;
   public final Material blockMaterial;
   public int lightOpacity;
   public boolean useNeighborBrightness;
   public double maxZ;
   public float slipperiness;
   public double maxY;

   public Block setStepSound(Block.SoundType soundType) {
      this.stepSound = soundType;
      return this;
   }

   public void onBlockDestroyedByExplosion(World world, BlockPos blockPos, Explosion explosion) {
   }

   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
   }

   public boolean isCollidable() {
      return true;
   }

   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      return new AxisAlignedBB(
         blockPos.getX() + this.minX, blockPos.getY() + this.minY, blockPos.getZ() + this.minZ, blockPos.getX() + this.maxX, blockPos.getY() + this.maxY, blockPos.getZ() + this.maxZ
      );
   }

   public Block setResistance(float f) {
      this.blockResistance = f * 3.0F;
      return this;
   }

   public double getAmount() {
      return this.maxY - this.minY;
   }

   public int getBlockColor() {
      return 16777215;
   }

   public int getLightValue() {
      return this.lightValue;
   }

   public boolean canSilkHarvest() {
      return this.isFullCube() && !this.isBlockContainer;
   }

   public Material getMaterial() {
      return this.blockMaterial;
   }

   public final double getBlockBoundsMaxY() {
      return this.maxY;
   }

   public boolean isReplaceable(World world, BlockPos blockPos) {
      return false;
   }

   public Block setBlockUnbreakable() {
      this.setHardness(-1.0F);
      return this;
   }

   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   public int getRenderColor(IBlockState iBlockState) {
      return 16777215;
   }

   public static boolean isEqualTo(Block block, Block block2) {
      return block != null && block2 != null && (block == block2 || block.isAssociatedBlock(block2));
   }

   public float getPlayerRelativeBlockHardness(EntityPlayer entityPlayer, World world, BlockPos blockPos) {
      float f = this.getBlockHardness(world, blockPos);
      float f2 = entityPlayer.getToolDigEfficiency(this);
      return f < 0.0F ? 0.0F : (entityPlayer.canHarvestBlock(this) ? f2 / f / 30.0F : f2 / f / 100.0F);
   }

   public Block(Material material, MapColor blockMapColor) {
      this.stepSound = soundTypeStone;
      this.blockParticleGravity = 1.0F;
      this.slipperiness = 0.6F;
      this.blockMaterial = material;
      this.blockMapColor = blockMapColor;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.fullBlock = this.isOpaqueCube();
      this.lightOpacity = this.isOpaqueCube() ? 255 : 0;
      this.translucent = !material.blocksLight();
      this.blockState = this.createBlockState();
      this.setDefaultState(this.blockState.getBaseState());
   }

   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      list.add(new ItemStack(item, 1, 0));
   }

   public boolean isAssociatedBlock(Block block) {
      return this == block;
   }

   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState();
   }

   public boolean getTickRandomly() {
      return this.needsRandomTick;
   }

   public Vec3d modifyAcceleration(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
      return vec3d;
   }

   public boolean canReplace(World world, BlockPos blockPos, EnumFacing enumFacing, ItemStack itemStack) {
      return this.canPlaceBlockOnSide(world, blockPos, enumFacing);
   }

   public int quantityDroppedWithBonus(int n, Random random) {
      return this.quantityDropped(random);
   }

   public float getExplosionResistance(Entity entity) {
      return this.blockResistance / 5.0F;
   }

   public int getDamageValue(World world, BlockPos blockPos) {
      return this.damageDropped(world.getBlockState(blockPos));
   }

   public ItemStack createStackedBlock(IBlockState iBlockState) {
      int n = 0;
      Item item = Item.getItemFromBlock(this);
      if (item != null && item.getHasSubtypes()) {
         n = this.getMetaFromState(iBlockState);
      }

      return new ItemStack(item, 1, n);
   }

   public void onBlockDestroyedByPlayer(World world, BlockPos blockPos, IBlockState iBlockState) {
   }

   private static void registerBlock(int n, ResourceLocation resourceLocation, Block block) {
      blockRegistry.register(n, resourceLocation, block);
   }

   public boolean onBlockEventReceived(World world, BlockPos blockPos, IBlockState iBlockState, int n, int n2) {
      return false;
   }

   public void onLanded(World world, Entity entity) {
      entity.motionY = 0.0;
   }

   public final void setBlockBounds(float f, float f2, float f3, float f4, float f5, float f6) {
      this.minX = f;
      this.minY = f2;
      this.minZ = f3;
      this.maxX = f4;
      this.maxY = f5;
      this.maxZ = f6;
   }

   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Item.getItemFromBlock(this);
   }

   public boolean isOpaqueCube() {
      return true;
   }

   public static IBlockState getStateById(int n) {
      int n2 = n & 4095;
      int n3 = n >> 12 & 15;
      return getBlockById(n2).getStateFromMeta(n3);
   }

   public final double getBlockBoundsMinX() {
      return this.minX;
   }

   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
   }

   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
   }

   public final IBlockState getDefaultState() {
      return this.defaultBlockState;
   }

   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return 0;
   }

   public boolean isBlockSolid(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return iBlockAccess.getBlockState(blockPos).getBlock().getMaterial().isSolid();
   }

   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, Entity entity) {
   }

   public boolean isFullBlock() {
      return this.fullBlock;
   }

   public boolean requiresUpdates() {
      return true;
   }

   public final double getBlockBoundsMaxX() {
      return this.maxX;
   }

   public CreativeTabs getCreativeTabToDisplayOn() {
      return this.displayOnCreativeTab;
   }

   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return 16777215;
   }

   public static Block getBlockById(int n) {
      return blockRegistry.getObjectById(n);
   }

   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
   }

   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return this.canPlaceBlockAt(world, blockPos);
   }

   public int getMobilityFlag() {
      return this.blockMaterial.getMaterialMobility();
   }

   public boolean hasTileEntity() {
      return this.isBlockContainer;
   }

   public float getSpeedFactor() {
      return this.blockHardness;
   }

   public static EnumFacing createEnumFacing(BlockPos blockPos) {
      EnumFacing enumFacing = null;
      Minecraft minecraft = Minecraft.getMinecraft();
      if (!minecraft.theWorld.getBlockState(blockPos.add(0, 1, 0)).getBlock().isEnabled()) {
         enumFacing = EnumFacing.UP;
      }

      MovingObjectPosition movingObjectPosition = minecraft.theWorld
         .rayTraceBlocks(
            new Vec3d(minecraft.thePlayer.posX, minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight(), minecraft.thePlayer.posZ),
            new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5)
         );
      return movingObjectPosition != null ? movingObjectPosition.sideHit : enumFacing;
   }

   public Block setCreativeTab(CreativeTabs creativeTabs) {
      this.displayOnCreativeTab = creativeTabs;
      return this;
   }

   public static void registerBlocks() {
      registerBlock(0, AIR_ID, new BlockAir().setUnlocalizedName("air"));
      registerBlock(1, "stone", new BlockStone().setHardness(1.5F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stone"));
      registerBlock(2, "grass", new BlockGrass().setHardness(0.6F).setStepSound(soundTypeGrass).setUnlocalizedName("grass"));
      registerBlock(3, "dirt", new BlockDirt().setHardness(0.5F).setStepSound(soundTypeGravel).setUnlocalizedName("dirt"));
      Block block = new Block(Material.rock)
         .setHardness(2.0F)
         .setResistance(10.0F)
         .setStepSound(soundTypePiston)
         .setUnlocalizedName("stonebrick")
         .setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(4, "cobblestone", block);
      Block block2 = new BlockPlanks().setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("wood");
      registerBlock(5, "planks", block2);
      registerBlock(6, "sapling", new BlockSapling().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("sapling"));
      registerBlock(
         7,
         "bedrock",
         new Block(Material.rock)
            .setBlockUnbreakable()
            .setResistance(6000000.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("bedrock")
            .disableStats()
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         8, "flowing_water", new BlockDynamicLiquid(Material.water).setHardness(100.0F).setLightOpacity(3).setUnlocalizedName("water").disableStats()
      );
      registerBlock(9, "water", new BlockStaticLiquid(Material.water).setHardness(100.0F).setLightOpacity(3).setUnlocalizedName("water").disableStats());
      registerBlock(10, "flowing_lava", new BlockDynamicLiquid(Material.lava).setHardness(100.0F).setLightLevel(1.0F).setUnlocalizedName("lava").disableStats());
      registerBlock(11, "lava", new BlockStaticLiquid(Material.lava).setHardness(100.0F).setLightLevel(1.0F).setUnlocalizedName("lava").disableStats());
      registerBlock(12, "sand", new BlockSand().setHardness(0.5F).setStepSound(soundTypeSand).setUnlocalizedName("sand"));
      registerBlock(13, "gravel", new BlockGravel().setHardness(0.6F).setStepSound(soundTypeGravel).setUnlocalizedName("gravel"));
      registerBlock(14, "gold_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreGold"));
      registerBlock(15, "iron_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreIron"));
      registerBlock(16, "coal_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreCoal"));
      registerBlock(17, "log", new BlockOldLog().setUnlocalizedName("log"));
      registerBlock(18, "leaves", new BlockOldLeaf().setUnlocalizedName("leaves"));
      registerBlock(19, "sponge", new BlockSponge().setHardness(0.6F).setStepSound(soundTypeGrass).setUnlocalizedName("sponge"));
      registerBlock(20, "glass", new BlockGlass(Material.glass, false).setHardness(0.3F).setStepSound(soundTypeGlass).setUnlocalizedName("glass"));
      registerBlock(21, "lapis_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreLapis"));
      registerBlock(
         22,
         "lapis_block",
         new Block(Material.iron, MapColor.lapisColor)
            .setHardness(3.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("blockLapis")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(23, "dispenser", new BlockDispenser().setHardness(3.5F).setStepSound(soundTypePiston).setUnlocalizedName("dispenser"));
      Block block3 = new BlockSandStone().setStepSound(soundTypePiston).setHardness(0.8F).setUnlocalizedName("sandStone");
      registerBlock(24, "sandstone", block3);
      registerBlock(25, "noteblock", new BlockNote().setHardness(0.8F).setUnlocalizedName("musicBlock"));
      registerBlock(26, "bed", new BlockBed().setStepSound(soundTypeWood).setHardness(0.2F).setUnlocalizedName("bed").disableStats());
      registerBlock(27, "golden_rail", new BlockRailPowered().setHardness(0.7F).setStepSound(soundTypeMetal).setUnlocalizedName("goldenRail"));
      registerBlock(28, "detector_rail", new BlockRailDetector().setHardness(0.7F).setStepSound(soundTypeMetal).setUnlocalizedName("detectorRail"));
      registerBlock(29, "sticky_piston", new BlockPistonBase(true).setUnlocalizedName("pistonStickyBase"));
      registerBlock(30, "web", new BlockWeb().setLightOpacity(1).setHardness(4.0F).setUnlocalizedName("web"));
      registerBlock(31, "tallgrass", new BlockTallGrass().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("tallgrass"));
      registerBlock(32, "deadbush", new BlockDeadBush().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("deadbush"));
      registerBlock(33, "piston", new BlockPistonBase(false).setUnlocalizedName("pistonBase"));
      registerBlock(34, "piston_head", new BlockPistonExtension().setUnlocalizedName("pistonBase"));
      registerBlock(35, "wool", new BlockColored(Material.cloth).setHardness(0.8F).setStepSound(soundTypeCloth).setUnlocalizedName("cloth"));
      registerBlock(36, "piston_extension", new BlockPistonMoving());
      registerBlock(37, "yellow_flower", new BlockYellowFlower().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("flower1"));
      registerBlock(38, "red_flower", new BlockRedFlower().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("flower2"));
      Block block4 = new BlockMushroom().setHardness(0.0F).setStepSound(soundTypeGrass).setLightLevel(0.125F).setUnlocalizedName("mushroom");
      registerBlock(39, "brown_mushroom", block4);
      Block block5 = new BlockMushroom().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("mushroom");
      registerBlock(40, "red_mushroom", block5);
      registerBlock(
         41,
         "gold_block",
         new Block(Material.iron, MapColor.goldColor)
            .setHardness(3.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypeMetal)
            .setUnlocalizedName("blockGold")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         42,
         "iron_block",
         new Block(Material.iron, MapColor.ironColor)
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypeMetal)
            .setUnlocalizedName("blockIron")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         43, "double_stone_slab", new BlockDoubleStoneSlab().setHardness(2.0F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stoneSlab")
      );
      registerBlock(
         44, "stone_slab", new BlockHalfStoneSlab().setHardness(2.0F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stoneSlab")
      );
      Block block6 = new Block(Material.rock, MapColor.redColor)
         .setHardness(2.0F)
         .setResistance(10.0F)
         .setStepSound(soundTypePiston)
         .setUnlocalizedName("brick")
         .setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(45, "brick_block", block6);
      registerBlock(46, "tnt", new BlockTNT().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("tnt"));
      registerBlock(47, "bookshelf", new BlockBookshelf().setHardness(1.5F).setStepSound(soundTypeWood).setUnlocalizedName("bookshelf"));
      registerBlock(
         48,
         "mossy_cobblestone",
         new Block(Material.rock)
            .setHardness(2.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("stoneMoss")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(49, "obsidian", new BlockObsidian().setHardness(50.0F).setResistance(2000.0F).setStepSound(soundTypePiston).setUnlocalizedName("obsidian"));
      registerBlock(50, "torch", new BlockTorch().setHardness(0.0F).setLightLevel(0.9375F).setStepSound(soundTypeWood).setUnlocalizedName("torch"));
      registerBlock(51, "fire", new BlockFire().setHardness(0.0F).setLightLevel(1.0F).setStepSound(soundTypeCloth).setUnlocalizedName("fire").disableStats());
      registerBlock(52, "mob_spawner", new BlockMobSpawner().setHardness(5.0F).setStepSound(soundTypeMetal).setUnlocalizedName("mobSpawner").disableStats());
      registerBlock(
         53, "oak_stairs", new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.OAK)).setUnlocalizedName("stairsWood")
      );
      registerBlock(54, "chest", new BlockChest(0).setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("chest"));
      registerBlock(
         55, "redstone_wire", new BlockRedstoneWire().setHardness(0.0F).setStepSound(soundTypeStone).setUnlocalizedName("redstoneDust").disableStats()
      );
      registerBlock(56, "diamond_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreDiamond"));
      registerBlock(
         57,
         "diamond_block",
         new Block(Material.iron, MapColor.diamondColor)
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypeMetal)
            .setUnlocalizedName("blockDiamond")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(58, "crafting_table", new BlockWorkbench().setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("workbench"));
      registerBlock(59, "wheat", new BlockCrops().setUnlocalizedName("crops"));
      Block block7 = new BlockFarmland().setHardness(0.6F).setStepSound(soundTypeGravel).setUnlocalizedName("farmland");
      registerBlock(60, "farmland", block7);
      registerBlock(
         61,
         "furnace",
         new BlockFurnace(false).setHardness(3.5F).setStepSound(soundTypePiston).setUnlocalizedName("furnace").setCreativeTab(CreativeTabs.tabDecorations)
      );
      registerBlock(
         62, "lit_furnace", new BlockFurnace(true).setHardness(3.5F).setStepSound(soundTypePiston).setLightLevel(0.875F).setUnlocalizedName("furnace")
      );
      registerBlock(63, "standing_sign", new BlockStandingSign().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("sign").disableStats());
      registerBlock(64, "wooden_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorOak").disableStats());
      registerBlock(65, "ladder", new BlockLadder().setHardness(0.4F).setStepSound(soundTypeLadder).setUnlocalizedName("ladder"));
      registerBlock(66, "rail", new BlockRail().setHardness(0.7F).setStepSound(soundTypeMetal).setUnlocalizedName("rail"));
      registerBlock(67, "stone_stairs", new BlockStairs(block.getDefaultState()).setUnlocalizedName("stairsStone"));
      registerBlock(68, "wall_sign", new BlockWallSign().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("sign").disableStats());
      registerBlock(69, "lever", new BlockLever().setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("lever"));
      registerBlock(
         70,
         "stone_pressure_plate",
         new BlockPressurePlate(Material.rock, BlockPressurePlate.Sensitivity.MOBS)
            .setHardness(0.5F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("pressurePlateStone")
      );
      registerBlock(71, "iron_door", new BlockDoor(Material.iron).setHardness(5.0F).setStepSound(soundTypeMetal).setUnlocalizedName("doorIron").disableStats());
      registerBlock(
         72,
         "wooden_pressure_plate",
         new BlockPressurePlate(Material.wood, BlockPressurePlate.Sensitivity.EVERYTHING)
            .setHardness(0.5F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("pressurePlateWood")
      );
      registerBlock(
         73,
         "redstone_ore",
         new BlockRedstoneOre(false)
            .setHardness(3.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("oreRedstone")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         74,
         "lit_redstone_ore",
         new BlockRedstoneOre(true).setLightLevel(0.625F).setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreRedstone")
      );
      registerBlock(75, "unlit_redstone_torch", new BlockRedstoneTorch(false).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("notGate"));
      registerBlock(
         76,
         "redstone_torch",
         new BlockRedstoneTorch(true)
            .setHardness(0.0F)
            .setLightLevel(0.5F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("notGate")
            .setCreativeTab(CreativeTabs.tabRedstone)
      );
      registerBlock(77, "stone_button", new BlockButtonStone().setHardness(0.5F).setStepSound(soundTypePiston).setUnlocalizedName("button"));
      registerBlock(78, "snow_layer", new BlockSnow().setHardness(0.1F).setStepSound(soundTypeSnow).setUnlocalizedName("snow").setLightOpacity(0));
      registerBlock(79, "ice", new BlockIce().setHardness(0.5F).setLightOpacity(3).setStepSound(soundTypeGlass).setUnlocalizedName("ice"));
      registerBlock(80, "snow", new BlockSnowBlock().setHardness(0.2F).setStepSound(soundTypeSnow).setUnlocalizedName("snow"));
      registerBlock(81, "cactus", new BlockCactus().setHardness(0.4F).setStepSound(soundTypeCloth).setUnlocalizedName("cactus"));
      registerBlock(82, "clay", new BlockClay().setHardness(0.6F).setStepSound(soundTypeGravel).setUnlocalizedName("clay"));
      registerBlock(83, "reeds", new BlockReed().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("reeds").disableStats());
      registerBlock(84, "jukebox", new BlockJukebox().setHardness(2.0F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("jukebox"));
      registerBlock(
         85,
         "fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.OAK.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("fence")
      );
      Block block8 = new BlockPumpkin().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkin");
      registerBlock(86, "pumpkin", block8);
      registerBlock(87, "netherrack", new BlockNetherrack().setHardness(0.4F).setStepSound(soundTypePiston).setUnlocalizedName("hellrock"));
      registerBlock(88, "soul_sand", new BlockSoulSand().setHardness(0.5F).setStepSound(soundTypeSand).setUnlocalizedName("hellsand"));
      registerBlock(
         89, "glowstone", new BlockGlowstone(Material.glass).setHardness(0.3F).setStepSound(soundTypeGlass).setLightLevel(1.0F).setUnlocalizedName("lightgem")
      );
      registerBlock(90, "portal", new BlockPortal().setHardness(-1.0F).setStepSound(soundTypeGlass).setLightLevel(0.75F).setUnlocalizedName("portal"));
      registerBlock(91, "lit_pumpkin", new BlockPumpkin().setHardness(1.0F).setStepSound(soundTypeWood).setLightLevel(1.0F).setUnlocalizedName("litpumpkin"));
      registerBlock(92, "cake", new BlockCake().setHardness(0.5F).setStepSound(soundTypeCloth).setUnlocalizedName("cake").disableStats());
      registerBlock(
         93, "unpowered_repeater", new BlockRedstoneRepeater(false).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("diode").disableStats()
      );
      registerBlock(
         94, "powered_repeater", new BlockRedstoneRepeater(true).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("diode").disableStats()
      );
      registerBlock(
         95, "stained_glass", new BlockStainedGlass(Material.glass).setHardness(0.3F).setStepSound(soundTypeGlass).setUnlocalizedName("stainedGlass")
      );
      registerBlock(
         96, "trapdoor", new BlockTrapDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("trapdoor").disableStats()
      );
      registerBlock(97, "monster_egg", new BlockSilverfish().setHardness(0.75F).setUnlocalizedName("monsterStoneEgg"));
      Block block9 = new BlockStoneBrick().setHardness(1.5F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stonebricksmooth");
      registerBlock(98, "stonebrick", block9);
      registerBlock(
         99,
         "brown_mushroom_block",
         new BlockHugeMushroom(Material.wood, MapColor.dirtColor, block4).setHardness(0.2F).setStepSound(soundTypeWood).setUnlocalizedName("mushroom")
      );
      registerBlock(
         100,
         "red_mushroom_block",
         new BlockHugeMushroom(Material.wood, MapColor.redColor, block5).setHardness(0.2F).setStepSound(soundTypeWood).setUnlocalizedName("mushroom")
      );
      registerBlock(
         101,
         "iron_bars",
         new BlockPane(Material.iron, true).setHardness(5.0F).setResistance(10.0F).setStepSound(soundTypeMetal).setUnlocalizedName("fenceIron")
      );
      registerBlock(102, "glass_pane", new BlockPane(Material.glass, false).setHardness(0.3F).setStepSound(soundTypeGlass).setUnlocalizedName("thinGlass"));
      Block block10 = new BlockMelon().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("melon");
      registerBlock(103, "melon_block", block10);
      registerBlock(104, "pumpkin_stem", new BlockStem(block8).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkinStem"));
      registerBlock(105, "melon_stem", new BlockStem(block10).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkinStem"));
      registerBlock(106, "vine", new BlockVine().setHardness(0.2F).setStepSound(soundTypeGrass).setUnlocalizedName("vine"));
      registerBlock(
         107,
         "fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.OAK).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("fenceGate")
      );
      registerBlock(108, "brick_stairs", new BlockStairs(block6.getDefaultState()).setUnlocalizedName("stairsBrick"));
      registerBlock(
         109,
         "stone_brick_stairs",
         new BlockStairs(block9.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick.EnumType.DEFAULT))
            .setUnlocalizedName("stairsStoneBrickSmooth")
      );
      registerBlock(110, "mycelium", new BlockMycelium().setHardness(0.6F).setStepSound(soundTypeGrass).setUnlocalizedName("mycel"));
      registerBlock(111, "waterlily", new BlockLilyPad().setHardness(0.0F).setStepSound(soundTypeGrass).setUnlocalizedName("waterlily"));
      Block block11 = new BlockNetherBrick()
         .setHardness(2.0F)
         .setResistance(10.0F)
         .setStepSound(soundTypePiston)
         .setUnlocalizedName("netherBrick")
         .setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(112, "nether_brick", block11);
      registerBlock(
         113,
         "nether_brick_fence",
         new BlockFence(Material.rock, MapColor.netherrackColor)
            .setHardness(2.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("netherFence")
      );
      registerBlock(114, "nether_brick_stairs", new BlockStairs(block11.getDefaultState()).setUnlocalizedName("stairsNetherBrick"));
      registerBlock(115, "nether_wart", new BlockNetherWart().setUnlocalizedName("netherStalk"));
      registerBlock(116, "enchanting_table", new BlockEnchantmentTable().setHardness(5.0F).setResistance(2000.0F).setUnlocalizedName("enchantmentTable"));
      registerBlock(117, "brewing_stand", new BlockBrewingStand().setHardness(0.5F).setLightLevel(0.125F).setUnlocalizedName("brewingStand"));
      registerBlock(118, "cauldron", new BlockCauldron().setHardness(2.0F).setUnlocalizedName("cauldron"));
      registerBlock(119, "end_portal", new BlockEndPortal(Material.portal).setHardness(-1.0F).setResistance(6000000.0F));
      registerBlock(
         120,
         "end_portal_frame",
         new BlockEndPortalFrame()
            .setStepSound(soundTypeGlass)
            .setLightLevel(0.125F)
            .setHardness(-1.0F)
            .setUnlocalizedName("endPortalFrame")
            .setResistance(6000000.0F)
            .setCreativeTab(CreativeTabs.tabDecorations)
      );
      registerBlock(
         121,
         "end_stone",
         new Block(Material.rock, MapColor.sandColor)
            .setHardness(3.0F)
            .setResistance(15.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("whiteStone")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         122,
         "dragon_egg",
         new BlockDragonEgg().setHardness(3.0F).setResistance(15.0F).setStepSound(soundTypePiston).setLightLevel(0.125F).setUnlocalizedName("dragonEgg")
      );
      registerBlock(
         123,
         "redstone_lamp",
         new BlockRedstoneLight(false)
            .setHardness(0.3F)
            .setStepSound(soundTypeGlass)
            .setUnlocalizedName("redstoneLight")
            .setCreativeTab(CreativeTabs.tabRedstone)
      );
      registerBlock(124, "lit_redstone_lamp", new BlockRedstoneLight(true).setHardness(0.3F).setStepSound(soundTypeGlass).setUnlocalizedName("redstoneLight"));
      registerBlock(
         125, "double_wooden_slab", new BlockDoubleWoodSlab().setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("woodSlab")
      );
      registerBlock(
         126, "wooden_slab", new BlockHalfWoodSlab().setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("woodSlab")
      );
      registerBlock(127, "cocoa", new BlockCocoa().setHardness(0.2F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("cocoa"));
      registerBlock(
         128,
         "sandstone_stairs",
         new BlockStairs(block3.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH)).setUnlocalizedName("stairsSandStone")
      );
      registerBlock(129, "emerald_ore", new BlockOre().setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("oreEmerald"));
      registerBlock(
         130,
         "ender_chest",
         new BlockEnderChest().setHardness(22.5F).setResistance(1000.0F).setStepSound(soundTypePiston).setUnlocalizedName("enderChest").setLightLevel(0.5F)
      );
      registerBlock(131, "tripwire_hook", new BlockTripWireHook().setUnlocalizedName("tripWireSource"));
      registerBlock(132, "tripwire", new BlockTripWire().setUnlocalizedName("tripWire"));
      registerBlock(
         133,
         "emerald_block",
         new Block(Material.iron, MapColor.emeraldColor)
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypeMetal)
            .setUnlocalizedName("blockEmerald")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(
         134,
         "spruce_stairs",
         new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE)).setUnlocalizedName("stairsWoodSpruce")
      );
      registerBlock(
         135,
         "birch_stairs",
         new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.BIRCH)).setUnlocalizedName("stairsWoodBirch")
      );
      registerBlock(
         136,
         "jungle_stairs",
         new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.JUNGLE)).setUnlocalizedName("stairsWoodJungle")
      );
      registerBlock(137, "command_block", new BlockCommandBlock().setBlockUnbreakable().setResistance(6000000.0F).setUnlocalizedName("commandBlock"));
      registerBlock(138, "beacon", new BlockBeacon().setUnlocalizedName("beacon").setLightLevel(1.0F));
      registerBlock(139, "cobblestone_wall", new BlockWall(block).setUnlocalizedName("cobbleWall"));
      registerBlock(140, "flower_pot", new BlockFlowerPot().setHardness(0.0F).setStepSound(soundTypeStone).setUnlocalizedName("flowerPot"));
      registerBlock(141, "carrots", new BlockCarrot().setUnlocalizedName("carrots"));
      registerBlock(142, "potatoes", new BlockPotato().setUnlocalizedName("potatoes"));
      registerBlock(143, "wooden_button", new BlockButtonWood().setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("button"));
      registerBlock(144, "skull", new BlockSkull().setHardness(1.0F).setStepSound(soundTypePiston).setUnlocalizedName("skull"));
      registerBlock(145, "anvil", new BlockAnvil().setHardness(5.0F).setStepSound(soundTypeAnvil).setResistance(2000.0F).setUnlocalizedName("anvil"));
      registerBlock(146, "trapped_chest", new BlockChest(1).setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("chestTrap"));
      registerBlock(
         147,
         "light_weighted_pressure_plate",
         new BlockPressurePlateWeighted(Material.iron, 15, MapColor.goldColor)
            .setHardness(0.5F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("weightedPlate_light")
      );
      registerBlock(
         148,
         "heavy_weighted_pressure_plate",
         new BlockPressurePlateWeighted(Material.iron, 150).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("weightedPlate_heavy")
      );
      registerBlock(
         149,
         "unpowered_comparator",
         new BlockRedstoneComparator(false).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("comparator").disableStats()
      );
      registerBlock(
         150,
         "powered_comparator",
         new BlockRedstoneComparator(true).setHardness(0.0F).setLightLevel(0.625F).setStepSound(soundTypeWood).setUnlocalizedName("comparator").disableStats()
      );
      registerBlock(151, "daylight_detector", new BlockDaylightDetector(false));
      registerBlock(
         152,
         "redstone_block",
         new BlockCompressedPowered(Material.iron, MapColor.tntColor)
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypeMetal)
            .setUnlocalizedName("blockRedstone")
            .setCreativeTab(CreativeTabs.tabRedstone)
      );
      registerBlock(
         153,
         "quartz_ore",
         new BlockOre(MapColor.netherrackColor).setHardness(3.0F).setResistance(5.0F).setStepSound(soundTypePiston).setUnlocalizedName("netherquartz")
      );
      registerBlock(154, "hopper", new BlockHopper().setHardness(3.0F).setResistance(8.0F).setStepSound(soundTypeMetal).setUnlocalizedName("hopper"));
      Block block12 = new BlockQuartz().setStepSound(soundTypePiston).setHardness(0.8F).setUnlocalizedName("quartzBlock");
      registerBlock(155, "quartz_block", block12);
      registerBlock(
         156,
         "quartz_stairs",
         new BlockStairs(block12.getDefaultState().withProperty(BlockQuartz.VARIANT, BlockQuartz.EnumType.DEFAULT)).setUnlocalizedName("stairsQuartz")
      );
      registerBlock(157, "activator_rail", new BlockRailPowered().setHardness(0.7F).setStepSound(soundTypeMetal).setUnlocalizedName("activatorRail"));
      registerBlock(158, "dropper", new BlockDropper().setHardness(3.5F).setStepSound(soundTypePiston).setUnlocalizedName("dropper"));
      registerBlock(
         159,
         "stained_hardened_clay",
         new BlockColored(Material.rock).setHardness(1.25F).setResistance(7.0F).setStepSound(soundTypePiston).setUnlocalizedName("clayHardenedStained")
      );
      registerBlock(
         160, "stained_glass_pane", new BlockStainedGlassPane().setHardness(0.3F).setStepSound(soundTypeGlass).setUnlocalizedName("thinStainedGlass")
      );
      registerBlock(161, "leaves2", new BlockNewLeaf().setUnlocalizedName("leaves"));
      registerBlock(162, "log2", new BlockNewLog().setUnlocalizedName("log"));
      registerBlock(
         163,
         "acacia_stairs",
         new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.ACACIA)).setUnlocalizedName("stairsWoodAcacia")
      );
      registerBlock(
         164,
         "dark_oak_stairs",
         new BlockStairs(block2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.DARK_OAK)).setUnlocalizedName("stairsWoodDarkOak")
      );
      registerBlock(165, "slime", new BlockSlime().setUnlocalizedName("slime").setStepSound(SLIME_SOUND));
      registerBlock(166, "barrier", new BlockBarrier().setUnlocalizedName("barrier"));
      registerBlock(
         167,
         "iron_trapdoor",
         new BlockTrapDoor(Material.iron).setHardness(5.0F).setStepSound(soundTypeMetal).setUnlocalizedName("ironTrapdoor").disableStats()
      );
      registerBlock(
         168, "prismarine", new BlockPrismarine().setHardness(1.5F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("prismarine")
      );
      registerBlock(
         169,
         "sea_lantern",
         new BlockSeaLantern(Material.glass).setHardness(0.3F).setStepSound(soundTypeGlass).setLightLevel(1.0F).setUnlocalizedName("seaLantern")
      );
      registerBlock(
         170, "hay_block", new BlockHay().setHardness(0.5F).setStepSound(soundTypeGrass).setUnlocalizedName("hayBlock").setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(171, "carpet", new BlockCarpet().setHardness(0.1F).setStepSound(soundTypeCloth).setUnlocalizedName("woolCarpet").setLightOpacity(0));
      registerBlock(
         172, "hardened_clay", new BlockHardenedClay().setHardness(1.25F).setResistance(7.0F).setStepSound(soundTypePiston).setUnlocalizedName("clayHardened")
      );
      registerBlock(
         173,
         "coal_block",
         new Block(Material.rock, MapColor.blackColor)
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setStepSound(soundTypePiston)
            .setUnlocalizedName("blockCoal")
            .setCreativeTab(CreativeTabs.tabBlock)
      );
      registerBlock(174, "packed_ice", new BlockPackedIce().setHardness(0.5F).setStepSound(soundTypeGlass).setUnlocalizedName("icePacked"));
      registerBlock(175, "double_plant", new BlockDoublePlant());
      registerBlock(
         176,
         "standing_banner",
         new BlockBanner.BlockBannerStanding().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("banner").disableStats()
      );
      registerBlock(
         177, "wall_banner", new BlockBanner.BlockBannerHanging().setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("banner").disableStats()
      );
      registerBlock(178, "daylight_detector_inverted", new BlockDaylightDetector(true));
      Block block13 = new BlockRedSandstone().setStepSound(soundTypePiston).setHardness(0.8F).setUnlocalizedName("redSandStone");
      registerBlock(179, "red_sandstone", block13);
      registerBlock(
         180,
         "red_sandstone_stairs",
         new BlockStairs(block13.getDefaultState().withProperty(BlockRedSandstone.TYPE, BlockRedSandstone.EnumType.SMOOTH))
            .setUnlocalizedName("stairsRedSandStone")
      );
      registerBlock(
         181,
         "double_stone_slab2",
         new BlockDoubleStoneSlabNew().setHardness(2.0F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stoneSlab2")
      );
      registerBlock(
         182, "stone_slab2", new BlockHalfStoneSlabNew().setHardness(2.0F).setResistance(10.0F).setStepSound(soundTypePiston).setUnlocalizedName("stoneSlab2")
      );
      registerBlock(
         183,
         "spruce_fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.SPRUCE)
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("spruceFenceGate")
      );
      registerBlock(
         184,
         "birch_fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.BIRCH).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("birchFenceGate")
      );
      registerBlock(
         185,
         "jungle_fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.JUNGLE)
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("jungleFenceGate")
      );
      registerBlock(
         186,
         "dark_oak_fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.DARK_OAK)
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("darkOakFenceGate")
      );
      registerBlock(
         187,
         "acacia_fence_gate",
         new BlockFenceGate(BlockPlanks.EnumType.ACACIA)
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("acaciaFenceGate")
      );
      registerBlock(
         188,
         "spruce_fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.SPRUCE.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("spruceFence")
      );
      registerBlock(
         189,
         "birch_fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.BIRCH.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("birchFence")
      );
      registerBlock(
         190,
         "jungle_fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.JUNGLE.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("jungleFence")
      );
      registerBlock(
         191,
         "dark_oak_fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.DARK_OAK.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("darkOakFence")
      );
      registerBlock(
         192,
         "acacia_fence",
         new BlockFence(Material.wood, BlockPlanks.EnumType.ACACIA.getMapColor())
            .setHardness(2.0F)
            .setResistance(5.0F)
            .setStepSound(soundTypeWood)
            .setUnlocalizedName("acaciaFence")
      );
      registerBlock(
         193, "spruce_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorSpruce").disableStats()
      );
      registerBlock(
         194, "birch_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorBirch").disableStats()
      );
      registerBlock(
         195, "jungle_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorJungle").disableStats()
      );
      registerBlock(
         196, "acacia_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorAcacia").disableStats()
      );
      registerBlock(
         197, "dark_oak_door", new BlockDoor(Material.wood).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorDarkOak").disableStats()
      );
      blockRegistry.validateKey();

      for (Block block14 : blockRegistry) {
         if (block14.blockMaterial == Material.air) {
            block14.useNeighborBrightness = false;
         } else {
            boolean flag = false;
            boolean flag2 = block14 instanceof BlockStairs;
            boolean flag3 = block14 instanceof BlockSlab;
            boolean flag4 = block14 == block7;
            boolean flag5 = block14.translucent;
            boolean flag6 = block14.lightOpacity == 0;
            if (flag2 || flag3 || flag4 || flag5 || flag6) {
               flag = true;
            }

            block14.useNeighborBrightness = flag;
         }
      }

      for (Block block15 : blockRegistry) {
         for (IBlockState iBlockState : block15.getBlockState().getValidStates()) {
            int n = blockRegistry.getIDForObject(block15) << 4 | block15.getMetaFromState(iBlockState);
            BLOCK_STATE_IDS.put(iBlockState, n);
         }
      }
   }

   public final double getBlockBoundsMinY() {
      return this.minY;
   }

   public int tickRate(World world) {
      return 10;
   }

   public static int getStateId(IBlockState iBlockState) {
      Block block = iBlockState.getBlock();
      return getIdFromBlock(block) + (block.getMetaFromState(iBlockState) << 12);
   }

   public boolean isTranslucent() {
      return this.translucent;
   }

   public final double getBlockBoundsMaxZ() {
      return this.maxZ;
   }

   public MapColor getMapColor(IBlockState iBlockState) {
      return this.blockMapColor;
   }

   public boolean canProvidePower() {
      return false;
   }

   public boolean isFullCube() {
      return true;
   }

   public static int getIdFromBlock(Block block) {
      return blockRegistry.getIDForObject(block);
   }

   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      if (!world.isRemote) {
         int n2 = this.quantityDroppedWithBonus(n, world.rand);

         for (int i = 0; i < n2; i++) {
            if (world.rand.nextFloat() <= f) {
               Item item = this.getItemDropped(iBlockState, world.rand, n);
               if (item != null) {
                  spawnAsEntity(world, blockPos, new ItemStack(item, 1, this.damageDropped(iBlockState)));
               }
            }
         }
      }
   }

   public boolean isEnabled() {
      return this.blockMaterial.blocksMovement() && this.isFullCube();
   }

   public Block setHardness(float f) {
      this.blockHardness = f;
      if (this.blockResistance < f * 5.0F) {
         this.blockResistance = f * 5.0F;
      }

      return this;
   }

   public Block disableStats() {
      this.enableStats = false;
      return this;
   }

   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return new AxisAlignedBB(
         blockPos.getX() + this.minX, blockPos.getY() + this.minY, blockPos.getZ() + this.minZ, blockPos.getX() + this.maxX, blockPos.getY() + this.maxY, blockPos.getZ() + this.maxZ
      );
   }

   public final void dropBlockAsItem(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
      this.dropBlockAsItemWithChance(world, blockPos, iBlockState, 1.0F, n);
   }

   public BlockState createBlockState() {
      return new BlockState(this);
   }

   public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      this.updateTick(world, blockPos, iBlockState, random);
   }

   public Block setLightLevel(float f) {
      this.lightValue = (int)(15.0F * f);
      return this;
   }

   public int quantityDropped(Random random) {
      return 1;
   }

   public float getAmbientOcclusionLightValue() {
      return this.isBlockNormalCube() ? (Modules.XRAY.<Module>getModule().isEnabled() ? 1.0F : 0.2F) : 1.0F;
   }

   public int getMixedBrightnessForBlock(IBlockAccess iBlockAccess, BlockPos blockPos) {
      Block block = iBlockAccess.getBlockState(blockPos).getBlock();
      int n = iBlockAccess.getCombinedLight(blockPos, block.getLightValue());
      if (n == 0 && block instanceof BlockSlab) {
         blockPos = blockPos.down();
         block = iBlockAccess.getBlockState(blockPos).getBlock();
         return iBlockAccess.getCombinedLight(blockPos, block.getLightValue());
      } else {
         return n;
      }
   }

   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      vec3d = vec3d.computeVec3d2(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
      vec3d2 = vec3d2.computeVec3d2(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
      Vec3d vec3d3 = vec3d.computeVec3d3(vec3d2, this.minX);
      Vec3d vec3d4 = vec3d.computeVec3d3(vec3d2, this.maxX);
      Vec3d vec3d5 = vec3d.computeVec3d(vec3d2, this.minY);
      Vec3d vec3d6 = vec3d.computeVec3d(vec3d2, this.maxY);
      Vec3d vec3d7 = vec3d.computeVec3d2(vec3d2, this.minZ);
      Vec3d vec3d8 = vec3d.computeVec3d2(vec3d2, this.maxZ);
      if (!this.checkVec3d3(vec3d3)) {
         vec3d3 = null;
      }

      if (!this.checkVec3d3(vec3d4)) {
         vec3d4 = null;
      }

      if (!this.checkVec3d(vec3d5)) {
         vec3d5 = null;
      }

      if (!this.checkVec3d(vec3d6)) {
         vec3d6 = null;
      }

      if (!this.checkVec3d2(vec3d7)) {
         vec3d7 = null;
      }

      if (!this.checkVec3d2(vec3d8)) {
         vec3d8 = null;
      }

      Vec3d vec3d9 = null;
      if (vec3d3 != null) {
         vec3d9 = vec3d3;
      }

      if (vec3d4 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d4) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d4;
      }

      if (vec3d5 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d5) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d5;
      }

      if (vec3d6 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d6) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d6;
      }

      if (vec3d7 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d7) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d7;
      }

      if (vec3d8 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d8) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d8;
      }

      if (vec3d9 == null) {
         return null;
      } else {
         EnumFacing enumFacing = null;
         if (vec3d9 == vec3d3) {
            enumFacing = EnumFacing.WEST;
         }

         if (vec3d9 == vec3d4) {
            enumFacing = EnumFacing.EAST;
         }

         if (vec3d9 == vec3d5) {
            enumFacing = EnumFacing.DOWN;
         }

         if (vec3d9 == vec3d6) {
            enumFacing = EnumFacing.UP;
         }

         if (vec3d9 == vec3d7) {
            enumFacing = EnumFacing.NORTH;
         }

         if (vec3d9 == vec3d8) {
            enumFacing = EnumFacing.SOUTH;
         }

         return new MovingObjectPosition(vec3d9.computeVec3d2(blockPos.getX(), blockPos.getY(), blockPos.getZ()), enumFacing, blockPos);
      }
   }

   public final void setDefaultState(IBlockState iBlockState) {
      this.defaultBlockState = iBlockState;
   }

   public Item getItem(World world, BlockPos blockPos) {
      return Item.getItemFromBlock(this);
   }

   public boolean canSpawnInBlock() {
      return !this.blockMaterial.isSolid() && !this.blockMaterial.isLiquid();
   }

   public boolean isVisuallyOpaque() {
      return this.blockMaterial.blocksMovement() && this.isFullCube();
   }

   public static Block getBlockFromItem(Item item) {
      return item instanceof ItemBlock ? ((ItemBlock)item).getBlock() : null;
   }

   public boolean getEnableStats() {
      return this.enableStats;
   }

   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
   }

   public boolean isFlowerPot() {
      return false;
   }

   public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
      entityPlayer.triggerAchievement(StatList.mineBlockStatArray[getIdFromBlock(this)]);
      entityPlayer.addExhaustion(0.025F);
      if (this.canSilkHarvest() && EnchantmentHelper.getSilkTouchModifier(entityPlayer)) {
         ItemStack itemStack = this.createStackedBlock(iBlockState);
         if (itemStack != null) {
            spawnAsEntity(world, blockPos, itemStack);
         }
      } else {
         int n = EnchantmentHelper.getFortuneModifier(entityPlayer);
         this.dropBlockAsItem(world, blockPos, iBlockState, n);
      }
   }

   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   public int getRenderType() {
      return 3;
   }

   public boolean isBlockNormalCube() {
      return this.blockMaterial.blocksMovement() && this.isFullCube();
   }

   public static Block getBlockFromName(String string) {
      ResourceLocation resourceLocation = new ResourceLocation(string);
      if (blockRegistry.containsKey(resourceLocation)) {
         return blockRegistry.getObject(resourceLocation);
      } else {
         try {
            return blockRegistry.getObjectById(Integer.parseInt(string));
         } catch (NumberFormatException numberFormatException) {
            return null;
         }
      }
   }

   public Block setUnlocalizedName(String string) {
      this.unlocalizedName = string;
      return this;
   }

   private static void registerBlock(int n, String string, Block block) {
      registerBlock(n, new ResourceLocation(string), block);
   }

   public static void spawnAsEntity(World world, BlockPos blockPos, ItemStack itemStack) {
      if (!world.isRemote && world.getGameRules().getBoolean("doTileDrops")) {
         double d = world.rand.nextFloat() * 0.5F + 0.25;
         double d2 = world.rand.nextFloat() * 0.5F + 0.25;
         double d3 = world.rand.nextFloat() * 0.5F + 0.25;
         EntityItem entityItem = new EntityItem(world, blockPos.getX() + d, blockPos.getY() + d2, blockPos.getZ() + d3, itemStack);
         entityItem.setDefaultPickupDelay();
         world.spawnEntityInWorld(entityItem);
      }
   }

   public int getLightOpacity() {
      return this.lightOpacity;
   }

   public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
   }

   public String toString() {
      return "Block{" + blockRegistry.getNameForObject(this) + "}";
   }

   public final int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return this.colorMultiplier(iBlockAccess, blockPos, 0);
   }

   public boolean hasComparatorInputOverride() {
      return false;
   }

   public String getUnlocalizedName() {
      return "tile." + this.unlocalizedName;
   }

   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
   }

   public void onFallenUpon(World world, BlockPos blockPos, Entity entity, float f) {
      entity.fall(f, 1.0F);
   }

   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return !this.blockMaterial.blocksMovement();
   }

   public boolean isNormalCube() {
      return this.blockMaterial.isOpaque() && this.isFullCube() && !this.canProvidePower();
   }

   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return 0;
   }

   public boolean canCollideCheck(IBlockState iBlockState, boolean flag) {
      return this.isCollidable();
   }

   public EnumWorldBlockLayer getBlockLayer() {
      XRay module = Modules.XRAY.getModule();
      return module.isEnabled()
         ? (module.getVisibleBlockIds().contains(getIdFromBlock(this)) ? EnumWorldBlockLayer.SOLID : EnumWorldBlockLayer.TRANSLUCENT)
         : EnumWorldBlockLayer.SOLID;
   }

   private boolean checkVec3d(Vec3d vec3d) {
      return vec3d != null && vec3d.doubleValue >= this.minX && vec3d.doubleValue <= this.maxX && vec3d.doubleValue2 >= this.minZ && vec3d.doubleValue2 <= this.maxZ;
   }

   public Block(Material material) {
      this(material, material.getMaterialMapColor());
   }

   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState;
   }

   public void dropXpOnBlockBreak(World world, BlockPos blockPos, int n) {
      if (!world.isRemote) {
         while (n > 0) {
            int n2 = EntityXPOrb.getXPSplit(n);
            n -= n2;
            world.spawnEntityInWorld(new EntityXPOrb(world, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, n2));
         }
      }
   }

   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      if (Modules.XRAY.<Module>getModule().isEnabled()) {
         XRay module = Modules.XRAY.getModule();
         if (module.getVisibleBlockIds().contains(getIdFromBlock(this))) {
            EnumFacing[] enumFacingArray = EnumFacing.VALUES;
            int n = 0;

            do {
               EnumFacing enumFacing2 = enumFacingArray[n];
               if (this.shouldSideBeRendered(iBlockAccess, blockPos.offset(enumFacing2), enumFacing2)) {
                  return true;
               }
            } while (++n < enumFacingArray.length);
         }
      }

      return this.shouldSideBeRendered(iBlockAccess, blockPos, enumFacing);
   }

   public final double getBlockBoundsMinZ() {
      return this.minZ;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos).getBlock().blockMaterial.isReplaceable();
   }

   public String getLocalizedName() {
      return StatCollector.translateToLocal(this.getUnlocalizedName() + ".name");
   }

   public int getComparatorInputOverride(World world, BlockPos blockPos) {
      return 0;
   }

   public IBlockState getStateForEntityRender(IBlockState iBlockState) {
      return iBlockState;
   }

   public boolean getUseNeighborBrightness() {
      return this.useNeighborBrightness;
   }

   public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return enumFacing == EnumFacing.DOWN && this.minY > 0.0
         || enumFacing == EnumFacing.UP && this.maxY < 1.0
         || enumFacing == EnumFacing.NORTH && this.minZ > 0.0
         || enumFacing == EnumFacing.SOUTH && this.maxZ < 1.0
         || enumFacing == EnumFacing.WEST && this.minX > 0.0
         || enumFacing == EnumFacing.EAST && this.maxX < 1.0
         || !iBlockAccess.getBlockState(blockPos).getBlock().isOpaqueCube();
   }

   public void fillWithRain(World world, BlockPos blockPos) {
   }

   public Block.EnumOffsetType getOffsetType() {
      return Block.EnumOffsetType.NONE;
   }

   public void setBlockBoundsForItemRender() {
   }

   private boolean checkVec3d2(Vec3d vec3d) {
      return vec3d != null && vec3d.doubleValue >= this.minX && vec3d.doubleValue <= this.maxX && vec3d.doubleValue3 >= this.minY && vec3d.doubleValue3 <= this.maxY;
   }

   public int damageDropped(IBlockState iBlockState) {
      return 0;
   }

   public int getMetaFromState(IBlockState iBlockState) {
      if (iBlockState != null && !iBlockState.getPropertyNames().isEmpty()) {
         throw new IllegalArgumentException("Don't know how to convert " + iBlockState + " back into data...");
      } else {
         return 0;
      }
   }

   private boolean checkVec3d3(Vec3d vec3d) {
      return vec3d != null
         && vec3d.doubleValue3 >= this.minY
         && vec3d.doubleValue3 <= this.maxY
         && vec3d.doubleValue2 >= this.minZ
         && vec3d.doubleValue2 <= this.maxZ;
   }

   public Block setLightOpacity(int n) {
      this.lightOpacity = n;
      return this;
   }

   public float getBlockHardness(World world, BlockPos blockPos) {
      return this.blockHardness;
   }

   public boolean canDropFromExplosion(Explosion explosion) {
      return true;
   }

   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      return false;
   }

   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      AxisAlignedBB axisAlignedBB2 = this.getCollisionBoundingBox(world, blockPos, iBlockState);
      if (entity == Minecraft.getMinecraft().thePlayer) {
         BlockCollisionEvent blockCollisionEvent = new BlockCollisionEvent(this, blockPos, axisAlignedBB2);
         EventBus.post(blockCollisionEvent);
         if (blockCollisionEvent.isCancelled()) {
            return;
         }

         axisAlignedBB2 = blockCollisionEvent.getBoundingBox();
      }

      if (axisAlignedBB2 != null && axisAlignedBB.intersectsWith(axisAlignedBB2)) {
         list.add(axisAlignedBB2);
      }
   }

   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getStateFromMeta(n);
   }

   public Block setTickRandomly(boolean flag) {
      this.needsRandomTick = flag;
      return this;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
   }

   public static enum EnumOffsetType {
      NONE,
      XZ,
      XYZ;
   }

   public static class SoundType {
      public final float volume;
      public final String soundName;
      public final float frequency;

      public float getFrequency() {
         return this.frequency;
      }

      public String getBreakSound() {
         return "dig." + this.soundName;
      }

      public String getStepSound() {
         return "step." + this.soundName;
      }

      public String getPlaceSound() {
         return this.getBreakSound();
      }

      public float getVolume() {
         return this.volume;
      }

      public SoundType(String soundName, float volume, float frequency) {
         this.soundName = soundName;
         this.volume = volume;
         this.frequency = frequency;
      }
   }
}
