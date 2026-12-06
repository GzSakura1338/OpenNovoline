package wtf.novoline.utils.sound;

public interface SoundClip {
   void start();

   void stop();

   void loop();

   void load(String string) throws Throwable;
}
