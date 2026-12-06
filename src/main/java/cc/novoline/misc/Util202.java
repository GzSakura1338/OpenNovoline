package cc.novoline.misc;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Util202 {
   public static final int CONSTANT_64 = 64;

   private Util202() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static BufferedImage createBufferedImage(BufferedImage bufferedImage) {
      if (bufferedImage == null) {
         return null;
      } else {
         BufferedImage bufferedImage2 = new BufferedImage(64, 64, 2);
         Graphics graphics = bufferedImage2.getGraphics();
         graphics.drawImage(bufferedImage, 0, 0, 64, 64, null);
         graphics.dispose();
         return bufferedImage2;
      }
   }
}
