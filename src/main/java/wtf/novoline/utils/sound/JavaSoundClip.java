package wtf.novoline.utils.sound;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;

public class JavaSoundClip implements SoundClip {
   private Clip clip;

   @Override
   public void stop() {
      this.clip.loop(0);
      this.clip.setMicrosecondPosition(0L);
      this.clip.stop();
   }

   @Override
   public void start() {
      this.clip.start();
   }

   @Override
   public void load(String string) throws Throwable {
      System.out.println("Trying to get " + string);
      AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(this.getClass().getResourceAsStream("/" + string));
      this.clip = AudioSystem.getClip();
      this.clip.open(audioInputStream);
      FloatControl floatControl = (FloatControl)this.clip.getControl(Type.MASTER_GAIN);
      floatControl.setValue(-15.0F);
   }

   @Override
   public void loop() {
      this.clip.loop(1337);
      this.start();
   }
}
