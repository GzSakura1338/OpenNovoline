package wtf.novoline.gui.alt;

public abstract class ProfileComponent<T> {
   private T parent;
   private boolean active;
   private float x;
   private float y;

   public void setActive(boolean flag) {
      this.active = flag;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public T getParent() {
      return this.parent;
   }

   public ProfileComponent(T t) {
      this.parent = (T)t;
   }

   public abstract void update(int n, int n2);

   public abstract void keyTyped(char c, int n);

   public abstract void mouseClicked(int n, int n2, int n3);

   public boolean isActive() {
      return this.active;
   }

   public abstract void mouseReleased(int n, int n2);

   public abstract void draw(int n, int n2);
}
