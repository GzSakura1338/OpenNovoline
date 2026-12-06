package wtf.novoline.module.player;

import java.awt.Color;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.event.EventBus;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.font.SfBold20;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class ScaffoldBlockCounter {
   public final Scaffold scaffold;

   public ScaffoldBlockCounter(Scaffold scaffold) {
      this.scaffold = scaffold;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (Scaffold.scaleAnimationOf(this.scaffold).getScale() <= 0.0) {
         EventBus.unregister(this);
      } else {
         ScaledResolution scaledResolution = new ScaledResolution(Scaffold.minecraftOf2(this.scaffold));
         double d = scaledResolution.getAmount2();
         double d2 = scaledResolution.getAmount();
         boolean flag = Scaffold.iconOf(this.scaffold).getValue();
         double d3 = d / 2.0;
         double d4 = d2 - (flag ? 158 : 131) + (flag ? 46 : 18) / 2;
         Scaffold.scaleAnimationOf(this.scaffold)
            .render(
               d3,
               d4,
               0.14,
               () -> {
                  String string = String.valueOf(this.scaffold.countBlocks());
                  if (Scaffold.backgroundOf(this.scaffold).getValue()) {
                     double d5 = 10 * (flag ? 4 : string.length());
                     MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
                        .draw(
                           d / 2.0 - d5 / 2.0,
                           d2 - (flag ? 158 : 131),
                           d5,
                           flag ? 46.0 : 18.0,
                           Math.min(flag ? 24.0 : 18.0, Scaffold.roundnessOf(this.scaffold).getValue()),
                           Scaffold.smoothnessOf(this.scaffold).getValue().intValue(),
                           new Color(0, 0, 0, Scaffold.alphaOf(this.scaffold).getValue()),
                           true
                        );
                  }

                  if (flag) {
                     ItemStack itemStack = Scaffold.minecraftOf(this.scaffold)
                        .thePlayer
                        .inventory
                        .getStackInSlot(Scaffold.slotOf(this.scaffold).getValue() - 1);
                     if (itemStack != null && itemStack.getItem() != null && itemStack.getItem() instanceof ItemBlock) {
                        RenderUtils.renderItem(itemStack, d / 2.0 - 8.0, d2 - 150.0, 0.75);
                     }
                  }

                  SfBold20.FONT.drawCenteredString(string, d / 2.0, d2 - 125.0, 16777215, true);
               },
               200L
            );
      }
   }
}
