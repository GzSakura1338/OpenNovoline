package wtf.novoline.utils.task;

import wtf.novoline.module.Module;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class ModuleListRemoveTask extends ScheduledTask {
   public final Module module;

   @Override
   public void execute() {
      HUD module = Modules.HUD.getModule();
      module.getArrayListModules().remove(this.module);
      this.module.getScaleAnimation2().setScale(0.0);
   }

   @Override
   public void tick() {
   }

   public ModuleListRemoveTask(Module module, int delay, TaskTiming timing) {
      super(delay, timing);
      this.module = module;
   }
}
