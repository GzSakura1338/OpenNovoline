package wtf.novoline.event;

public class StepEvent extends CancellableEvent {
   private StepStage stepStage;

   public StepStage getStepStage() {
      return this.stepStage;
   }

   public StepEvent(StepStage stepStage) {
      this.stepStage = stepStage;
   }
}
