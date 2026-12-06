package wtf.novoline.utils.animation;

public enum AnimationDirection {
   FORWARDS,
   BACKWARDS;

   public AnimationDirection opposite() {
      return this == FORWARDS ? BACKWARDS : FORWARDS;
   }
}
