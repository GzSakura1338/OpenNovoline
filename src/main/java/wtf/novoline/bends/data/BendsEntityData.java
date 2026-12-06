package wtf.novoline.bends.data;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.util.vector.Vector3f;

public class BendsEntityData {
   public boolean flag;
   public float floatValue;
   public float ticksAfterPunch;
   public boolean flag2;
   public float floatValue3;
   public float ticksPerFrame;
   public Vector3f vector3f = new Vector3f();
   public float floatValue5;
   public float floatValue6;
   public int entityId;
   public float ticks;
   public String text;
   public Vector3f vector3f2 = new Vector3f();
   public ModelBase modelBase;
   public Vector3f vector3f3 = new Vector3f();
   public float floatValue8;
   public boolean flag3;

   public BendsEntityData(int n) {
      this.ticks = 0.0F;
      this.ticksPerFrame = 0.0F;
      this.floatValue = 0.0F;
      this.floatValue6 = 0.0F;
      this.flag = false;
      this.floatValue5 = 0.0F;
      this.floatValue8 = 0.0F;
      this.ticksAfterPunch = 0.0F;
      this.floatValue3 = 0.0F;
      this.flag3 = false;
      this.entityId = n;
      if (Minecraft.getMinecraft().theWorld.getEntityByID(n) != null) {
         this.text = Minecraft.getMinecraft().theWorld.getEntityByID(n).getName();
      } else {
         this.text = "NULL";
      }

      this.modelBase = null;
   }

   public void run3() {
      this.floatValue5 = 0.0F;
   }

   public void update(float f) {
      if (this.getEntityLivingBase() != null) {
         this.ticksPerFrame = Minecraft.getMinecraft().thePlayer.ticksExisted + f - this.ticks;
         this.ticks = Minecraft.getMinecraft().thePlayer.ticksExisted + f;
         this.flag = false;
         if (this.isEnabled3() & !this.flag2) {
            this.run2();
            this.flag2 = true;
         }

         if (!this.isEnabled3() & this.flag2 | (this.vector3f2.y <= 0.0F && this.vector3f3.y - this.vector3f2.y > 0.4F && this.floatValue5 > 2.0F)) {
            this.run3();
            this.flag2 = false;
         }

         if (this.getEntityLivingBase().swingProgress > 0.0F) {
            if (!this.flag3) {
               this.resetTicksAfterPunch();
               this.flag3 = true;
            }
         } else {
            this.flag3 = false;
         }

         if (this.vector3f2.y <= 0.0F && this.vector3f3.y > 0.0F) {
            this.run4();
         }

         if (!this.isEnabled2()) {
            this.floatValue5 = this.floatValue5 + this.ticksPerFrame;
         }

         if (this.isEnabled2()) {
            this.floatValue8 = this.floatValue8 + this.ticksPerFrame;
         }

         this.ticksAfterPunch = this.ticksAfterPunch + this.ticksPerFrame;
         this.floatValue3 = this.floatValue3 + this.ticksPerFrame;
      }
   }

   public void resetTicksAfterPunch() {
      this.ticksAfterPunch = 0.0F;
   }

   public boolean isEnabled3() {
      Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(this.entityId);
      if (entity == null) {
         return false;
      } else {
         AxisAlignedBB entityBoundingBox = entity.getEntityBoundingBox();
         double d = this.vector3f.y + this.vector3f3.y;
         List list = entity.worldObj.getCollidingBoundingBoxes(entity, entity.getEntityBoundingBox().addCoord(0.0, -0.001F, 0.0));
         int n = 0;
         return n < list.size();
      }
   }

   public void run2() {
      this.floatValue8 = 0.0F;
   }

   public void run4() {
      this.floatValue3 = 0.0F;
   }

   public boolean isEnabled2() {
      return this.flag2;
   }

   public boolean isEnabled() {
      return !this.flag;
   }

   public EntityLivingBase getEntityLivingBase() {
      return Minecraft.getMinecraft().theWorld.getEntityByID(this.entityId) instanceof EntityLivingBase
         ? (EntityLivingBase)Minecraft.getMinecraft().theWorld.getEntityByID(this.entityId)
         : null;
   }

   public boolean isEnabled4() {
      Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(this.entityId);
      if (entity == null) {
         return false;
      } else {
         AxisAlignedBB entityBoundingBox = entity.getEntityBoundingBox();
         List list = entity.worldObj.getCollidingBoundingBoxes(entity, entity.getEntityBoundingBox().addCoord(this.vector3f3.x, 0.0, this.vector3f3.z));
         int n = 0;
         return n < list.size();
      }
   }
}
