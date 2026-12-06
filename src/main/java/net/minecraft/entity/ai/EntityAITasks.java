package net.minecraft.entity.ai;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.profiler.Profiler;

public class EntityAITasks {
   private static final int CONSTANT_3 = 3;
   private int tickCount;
   private final List<EntityAITasks.EntityAITaskEntry> taskEntries = Lists.<EntityAITasks.EntityAITaskEntry>newArrayList();
   private final List<EntityAITasks.EntityAITaskEntry> executingTaskEntries = Lists.<EntityAITasks.EntityAITaskEntry>newArrayList();
   private final Profiler theProfiler;

   private boolean areTasksCompatible(EntityAITasks.EntityAITaskEntry entityAITaskEntry, EntityAITasks.EntityAITaskEntry entityAITaskEntry2) {
      return (entityAITaskEntry.action.getMutexBits() & entityAITaskEntry2.action.getMutexBits()) == 0;
   }

   public EntityAITasks(Profiler theProfiler) {
      this.theProfiler = theProfiler;
   }

   private boolean canUse(EntityAITasks.EntityAITaskEntry entityAITaskEntry) {
      for (EntityAITasks.EntityAITaskEntry entityAITaskEntry2 : this.taskEntries) {
         if (entityAITaskEntry2 != entityAITaskEntry) {
            if (entityAITaskEntry.priority >= entityAITaskEntry2.priority) {
               if (!this.areTasksCompatible(entityAITaskEntry, entityAITaskEntry2) && this.executingTaskEntries.contains(entityAITaskEntry2)) {
                  return false;
               }
            } else if (!entityAITaskEntry2.action.isInterruptible() && this.executingTaskEntries.contains(entityAITaskEntry2)) {
               return false;
            }
         }
      }

      return true;
   }

   public void onUpdateTasks() {
      this.theProfiler.startSection("goalSetup");
      if (this.tickCount++ % 3 == 0) {
         for (EntityAITasks.EntityAITaskEntry entityAITaskEntry : this.taskEntries) {
            boolean flag = this.executingTaskEntries.contains(entityAITaskEntry);
            if (flag) {
               if (this.canUse(entityAITaskEntry) && !this.canContinue(entityAITaskEntry)) {
                  continue;
               }

               entityAITaskEntry.action.resetTask();
               this.executingTaskEntries.remove(entityAITaskEntry);
            }

            if (this.canUse(entityAITaskEntry) && entityAITaskEntry.action.shouldExecute()) {
               entityAITaskEntry.action.startExecuting();
               this.executingTaskEntries.add(entityAITaskEntry);
            }
         }
      } else {
         Iterator iterator = this.executingTaskEntries.iterator();

         while (iterator.hasNext()) {
            EntityAITasks.EntityAITaskEntry entityAITaskEntry2 = (EntityAITasks.EntityAITaskEntry)iterator.next();
            if (this.canContinue(entityAITaskEntry2)) {
               entityAITaskEntry2.action.resetTask();
               iterator.remove();
            }
         }
      }

      this.theProfiler.endSection();
      this.theProfiler.startSection("goalTick");

      for (EntityAITasks.EntityAITaskEntry entityAITaskEntry3 : this.executingTaskEntries) {
         entityAITaskEntry3.action.updateTask();
      }

      this.theProfiler.endSection();
   }

   private boolean canContinue(EntityAITasks.EntityAITaskEntry entityAITaskEntry) {
      return !entityAITaskEntry.action.continueExecuting();
   }

   public void addTask(int n, EntityAIBase entityAIBase) {
      this.taskEntries.add(new EntityAITasks.EntityAITaskEntry(n, entityAIBase));
   }

   public void removeTask(EntityAIBase entityAIBase) {
      Iterator iterator = this.taskEntries.iterator();

      while (iterator.hasNext()) {
         EntityAITasks.EntityAITaskEntry entityAITaskEntry = (EntityAITasks.EntityAITaskEntry)iterator.next();
         EntityAIBase entityAIBase2 = entityAITaskEntry.action;
         if (entityAIBase2 == entityAIBase) {
            if (this.executingTaskEntries.contains(entityAITaskEntry)) {
               entityAIBase2.resetTask();
               this.executingTaskEntries.remove(entityAITaskEntry);
            }

            iterator.remove();
         }
      }
   }

   public static class EntityAITaskEntry {
      public int priority;
      public EntityAIBase action;

      public EntityAITaskEntry(int priority, EntityAIBase action) {
         this.priority = priority;
         this.action = action;
      }
   }
}
