package wtf.novoline.gui.test;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiScreen;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.gui.component.Drawable;
import wtf.novoline.Novoline;

public abstract class TestScreen extends GuiScreen {
   private final @NonNull List<Drawable> list;
   private long longValue;

   public void run2() {
   }

   public void setDrawable(@NonNull Drawable hasValue8) {
      this.list.add(hasValue8);
   }

   public TestScreen(@Nullable Collection<Drawable> collection) {
      this.list = collection == null ? new ObjectArrayList<>() : new ObjectArrayList<>(collection);
   }

   public void run3() {
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawGradientRect(0, 0, this.width, this.height, new Color(100, 200, 200).getRGB(), new Color(100, 100, 200).getRGB());

      for (int i = 0; i < this.list.size(); i++) {
         ((Drawable)this.list.get(i)).draw(n, n2);
      }

      if (System.currentTimeMillis() - this.longValue >= 1000L) {
         Novoline.getLogger()
            .info(
               "Drew: {}",
               this.list.stream().map(hasValue8 -> hasValue8.getClass().getSimpleName()).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
            );
         this.longValue = System.currentTimeMillis();
      }

      super.drawScreen(n, n2, f);
   }

   @Override
   public void startClosing() {
      this.run3();
      super.startClosing();
   }

   public TestScreen() {
      this(null);
   }

   @Override
   public final void initGui() {
      this.list.clear();
      this.run2();
      super.initGui();
   }
}
