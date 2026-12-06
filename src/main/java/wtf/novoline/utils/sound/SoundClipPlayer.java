package wtf.novoline.utils.sound;

public class SoundClipPlayer {
   private JavaSoundClip javaSoundClip = new JavaSoundClip();

   public void load(String string) {
      try {
         this.javaSoundClip.load(string);
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public void loop() {
      this.javaSoundClip.loop();
   }

   public void stop() {
      this.javaSoundClip.stop();
   }
}
