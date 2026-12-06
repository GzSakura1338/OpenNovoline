package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;

public class EntityAILookIdle extends EntityAIBase {
   private int idleTime;
   private double lookX;
   private double lookZ;
   private EntityLiving idleEntity;

   @Override
   public boolean continueExecuting() {
      return this.idleTime >= 0;
   }

   @Override
   public boolean shouldExecute() {
      return this.idleEntity.getRNG().nextFloat() < 0.02F;
   }

   @Override
   public void updateTask() {
      this.idleTime--;
      this.idleEntity
         .getLookHelper()
         .setLookPosition(
            this.idleEntity.posX + this.lookX,
            this.idleEntity.posY + this.idleEntity.getEyeHeight(),
            this.idleEntity.posZ + this.lookZ,
            10.0F,
            this.idleEntity.getVerticalFaceSpeed()
         );
   }

   @Override
   public void startExecuting() {
      double d = (Math.PI * 2) * this.idleEntity.getRNG().nextDouble();
      this.lookX = MathHelper.calculateAmount2(d);
      this.lookZ = MathHelper.calculateAmount(d);
      this.idleTime = 20 + this.idleEntity.getRNG().nextInt(20);
   }

   public EntityAILookIdle(EntityLiving idleEntity) {
      this.idleEntity = idleEntity;
      this.setMutexBits(3);
   }
}
