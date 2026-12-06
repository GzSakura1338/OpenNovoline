package wtf.novoline.gui.alt.preview;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.WorldInfo;
import wtf.novoline.utils.Vec3d;

public final class FakeWorld extends World {
   @Override
   public int getHeight() {
      return 256;
   }

   @Override
   public void setTileEntity(TileEntity tileEntity) {
   }

   @Override
   public Chunk getChunkFromChunkCoords(int n, int n2) {
      return null;
   }

   @Override
   public boolean isAnyLiquid(AxisAlignedBB axisAlignedBB) {
      return false;
   }

   @Override
   public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB) {
      return true;
   }

   @Override
   public void updateEntity(Entity entity) {
   }

   @Override
   public void onEntityRemoved(Entity entity) {
   }

   @Override
   public void setItemData(String string, WorldSavedData worldSavedData) {
   }

   @Override
   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2, boolean flag) {
      return null;
   }

   @Override
   public String getProviderName() {
      return "";
   }

   @Override
   public String getDebugLoadedEntities() {
      return "";
   }

   @Override
   public BlockPos getSpawnPoint() {
      return new BlockPos(0, 64, 0);
   }

   @Override
   public int getActualHeight() {
      return 256;
   }

   @Override
   public void setWorldTime(long l) {
   }

   @Override
   public Entity findNearestEntityWithinAABB(Class clazz, AxisAlignedBB axisAlignedBB, Entity entity) {
      return null;
   }

   @Override
   public boolean isChunkLoaded(int n, int n2, boolean flag) {
      return true;
   }

   @Override
   public void updateWeather() {
   }

   @Override
   public void tick() {
   }

   @Override
   public long getTotalWorldTime() {
      return 1L;
   }

   @Override
   public void setThunderStrength(float f) {
   }

   @Override
   public int getRenderDistanceChunks() {
      return 0;
   }

   @Override
   public boolean isMaterialInBB(AxisAlignedBB axisAlignedBB, Material material) {
      return false;
   }

   @Override
   public void removePlayerEntityDangerously(Entity entity) {
   }

   @Override
   public int calculateSkylightSubtracted(float f) {
      return 6;
   }

   @Override
   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2) {
      return null;
   }

   @Override
   public void setState(boolean flag) {
   }

   @Override
   public boolean isThundering() {
      return false;
   }

   @Override
   public void markBlocksDirtyVertical(int n, int n2, int n3, int n4) {
   }

   @Override
   public void updateEntities() {
   }

   @Override
   public boolean checkBlockCollision(AxisAlignedBB axisAlignedBB) {
      return false;
   }

   @Override
   public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB, Entity entity) {
      return true;
   }

   @Override
   public void setEntityState(Entity entity, byte b) {
   }

   @Override
   public boolean extendedLevelsInChunkCache() {
      return false;
   }

   @Override
   public int countEntities(Class clazz) {
      return 0;
   }

   @Override
   public void checkSessionLock() {
   }

   @Override
   public void setRainStrength(float f) {
   }

   @Override
   public boolean isDaytime() {
      return true;
   }

   public FakeWorld() {
      super(new FakeSaveHandler(), new WorldInfo(new NBTTagCompound()), new FakeWorldProvider(), null, false);
   }

   @Override
   public boolean addWeatherEffect(Entity entity) {
      return false;
   }

   @Override
   public IChunkProvider createChunkProvider() {
      return new FakeChunkProvider();
   }

   @Override
   public void makeFireworks(double d, double d2, double d3, double d4, double d5, double d6, NBTTagCompound nbtTagCompound) {
   }

   @Override
   public void removeEntity(Entity entity) {
   }

   @Override
   public Block computeBlock(int n, int n2, int n3) {
      return (Block)(n2 > 63 ? Blocks.air : Blocks.grass);
   }

   @Override
   public void playSound(double d, double d2, double d3, String string, float f, float f2, boolean flag) {
   }

   @Override
   public void playSoundToNearExcept(EntityPlayer entityPlayer, String string, float f, float f2) {
   }

   @Override
   public long getWorldTime() {
      return 1L;
   }

   @Override
   public void updateAllPlayersSleepingFlag() {
   }

   @Override
   public long getSeed() {
      return 1L;
   }

   @Override
   public Entity getEntityByID(int n) {
      return EntityList.createEntityByID(n, this);
   }

   @Override
   public void playSoundEffect(double d, double d2, double d3, String string, float f, float f2) {
   }

   @Override
   public List getPendingBlockUpdates(Chunk chunk, boolean flag) {
      return null;
   }

   @Override
   public void updateEntityWithOptionalForce(Entity entity, boolean flag) {
   }

   @Override
   public void playSoundAtEntity(Entity entity, String string, float f, float f2) {
   }

   @Override
   public boolean isAABBInMaterial(AxisAlignedBB axisAlignedBB, Material material) {
      return false;
   }

   @Override
   public void markTileEntityForRemoval(TileEntity tileEntity) {
   }

   @Override
   public void onEntityAdded(Entity entity) {
   }

   @Override
   public boolean isRaining() {
      return false;
   }

   @Override
   public void joinEntityInSurroundings(Entity entity) {
   }

   @Override
   public float getLightBrightness(BlockPos blockPos) {
      return 14.0F;
   }

   @Override
   public boolean handleMaterialAcceleration(AxisAlignedBB axisAlignedBB, Material material, Entity entity) {
      return false;
   }

   @Override
   public void removeWorldAccess(IWorldAccess iWorldAccess) {
   }

   @Override
   public boolean spawnEntityInWorld(Entity entity) {
      return false;
   }

   @Override
   public void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   @Override
   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2, boolean flag, boolean flag2, boolean flag3) {
      return null;
   }

   @Override
   public float getRainStrength(float f) {
      return 0.0F;
   }
}
