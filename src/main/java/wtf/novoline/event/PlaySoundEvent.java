package wtf.novoline.event;

public class PlaySoundEvent extends CancellableEvent {
   private String soundName;

   public PlaySoundEvent(String soundName) {
      this.soundName = soundName;
   }

   public String getSoundName() {
      return this.soundName;
   }
}
