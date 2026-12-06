package wtf.novoline.script.api;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import wtf.novoline.event.ScriptApi;

public class WorldApi {
   private Minecraft minecraft = Minecraft.getMinecraft();

   @ScriptApi
   public void removeEntity(Entity entity) {
      this.minecraft.theWorld.removeEntity(entity);
   }

   @ScriptApi
   public String getBlockName(Block block) {
      return block.getUnlocalizedName();
   }

   @ScriptApi
   public List<EntityPlayer> getPlayerEntities() {
      return this.minecraft.theWorld.getPlayerEntities();
   }

   @ScriptApi
   public boolean isPlayer(Entity entity) {
      return entity instanceof EntityPlayer;
   }

   @ScriptApi
   public Block getBlockAtBlockPos(BlockPos blockPos) {
      return this.minecraft.theWorld.getBlockState(blockPos).getBlock();
   }

   @ScriptApi
   public boolean isAnimal(Entity entity) {
      return entity instanceof EntityAnimal || entity instanceof EntityVillager;
   }

   @ScriptApi
   public boolean isMob(Entity entity) {
      return entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityGolem;
   }

   @ScriptApi
   public List<Entity> getEntityList() {
      return this.minecraft.theWorld.getLoadedEntityList();
   }

   @ScriptApi
   public BlockPos getBlockPos(int n, int n2, int n3) {
      return new BlockPos(n, n2, n3);
   }
}
