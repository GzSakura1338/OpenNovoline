package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.EntitySelectors;

public class EntityAIAvoidEntity<T extends Entity> extends EntityAIBase {
   public EntityCreature theEntity;
   private PathEntity entityPathEntity;
   public T closestLivingEntity;
   private Predicate<? super T> avoidTargetSelector;
   private final Predicate<Entity> canBeSeenSelector = new Predicate<Entity>() {
      public boolean apply(Entity entity) {
         return entity.isEntityAlive() && EntityAIAvoidEntity.this.theEntity.getEntitySenses().canSee(entity);
      }
   };
   private double farSpeed;
   private double nearSpeed;
   private PathNavigate entityPathNavigate;
   private Class<T> classToAvoid;
   private float avoidDistance;

   @Override
   public void resetTask() {
      this.closestLivingEntity = null;
   }

   @Override
   public void updateTask() {
      if (this.theEntity.getDistanceSqToEntity(this.closestLivingEntity) < 49.0) {
         this.theEntity.getNavigator().setSpeed(this.nearSpeed);
      } else {
         this.theEntity.getNavigator().setSpeed(this.farSpeed);
      }
   }

   public EntityAIAvoidEntity(EntityCreature entityCreature, Class<T> classToAvoid, float avoidDistance, double farSpeed, double nearSpeed) {
      this(entityCreature, classToAvoid, Predicates.alwaysTrue(), avoidDistance, farSpeed, nearSpeed);
   }

   @Override
   public void startExecuting() {
      this.entityPathNavigate.setPath(this.entityPathEntity, this.farSpeed);
   }

   public EntityAIAvoidEntity(EntityCreature entityCreature, Class<T> classToAvoid, Predicate<? super T> avoidTargetSelector, float avoidDistance, double farSpeed, double nearSpeed) {
      this.theEntity = entityCreature;
      this.classToAvoid = classToAvoid;
      this.avoidTargetSelector = avoidTargetSelector;
      this.avoidDistance = avoidDistance;
      this.farSpeed = farSpeed;
      this.nearSpeed = nearSpeed;
      this.entityPathNavigate = entityCreature.getNavigator();
      this.setMutexBits(1);
   }

   @Override
   public boolean continueExecuting() {
      return !this.entityPathNavigate.noPath();
   }

   @Override
   public boolean shouldExecute() {
      List list = this.theEntity
         .worldObj
         .getEntitiesWithinAABB(
            this.classToAvoid,
            this.theEntity.getEntityBoundingBox().expand(this.avoidDistance, 3.0, this.avoidDistance),
            Predicates.and(EntitySelectors.NOT_SPECTATING, this.canBeSeenSelector, this.avoidTargetSelector)
         );
      if (list.isEmpty()) {
         return false;
      } else {
         this.closestLivingEntity = (T)list.get(0);
         Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockAwayFrom(
            this.theEntity, 16, 7, new Vec3d(this.closestLivingEntity.posX, this.closestLivingEntity.posY, this.closestLivingEntity.posZ)
         );
         if (vec3d == null) {
            return false;
         } else if (this.closestLivingEntity.getDistanceSq(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2)
            < this.closestLivingEntity.getDistanceSqToEntity(this.theEntity)) {
            return false;
         } else {
            this.entityPathEntity = this.entityPathNavigate.getPathToXYZ(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
            return this.entityPathEntity != null && this.entityPathEntity.isDestinationSame(vec3d);
         }
      }
   }
}
