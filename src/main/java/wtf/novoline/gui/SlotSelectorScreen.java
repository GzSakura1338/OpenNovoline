package wtf.novoline.gui;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.Item;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.utils.render.GuiScaleUtil;

public class SlotSelectorScreen extends GuiScreen {
   private List<SlotSelectorEntry> list = new CopyOnWriteArrayList();

   private SlotSelectorEntry computeSlotSelectorEntry(int n) {
      for (SlotSelectorEntry slotSelectorEntry : this.list) {
         if (slotSelectorEntry.getNumber() == n) {
            return slotSelectorEntry;
         }
      }

      return null;
   }

   public static Minecraft mcOf(SlotSelectorScreen slotSelectorScreen) {
      return slotSelectorScreen.mc;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      GL11.glPushMatrix();
      GuiScaleUtil.getInverseScale(true);

      for (SlotSelectorEntry slotSelectorEntry : this.list) {
         int n3 = GuiScaleUtil.scaleXInt(n);
         int n4 = GuiScaleUtil.scaleYInt(n2);
         slotSelectorEntry.handleAmount(n3, n4);
      }

      GL11.glPopMatrix();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      int n4 = GuiScaleUtil.scaleXInt(n);
      int n5 = GuiScaleUtil.scaleYInt(n2);
      if (n3 == 0) {
         SlotSelectorEntry slotSelectorEntry = null;

         for (SlotSelectorEntry slotSelectorEntry2 : this.list) {
            if (SlotSelectorEntry.checkSlotSelectorEntry(slotSelectorEntry2)) {
               slotSelectorEntry = slotSelectorEntry2;
            }
         }

         if (slotSelectorEntry != null) {
            for (SlotSelectorEntry slotSelectorEntry3 : this.list) {
               if (slotSelectorEntry3.checkAmount(n4, n5)) {
                  if (slotSelectorEntry3.getItem() != null) {
                     Item item = slotSelectorEntry3.getItem();
                     IntegerValue integerValue = SlotSelectorEntry.integerValueOf(slotSelectorEntry3);
                     slotSelectorEntry3.setItem(slotSelectorEntry.getItem());
                     SlotSelectorEntry.createIntegerValue(slotSelectorEntry3, SlotSelectorEntry.integerValueOf(slotSelectorEntry));
                     SlotSelectorEntry.integerValueOf(slotSelectorEntry3).setValue(SlotSelectorEntry.calculateNumber(slotSelectorEntry3));
                     slotSelectorEntry.setItem(item);
                     SlotSelectorEntry.createIntegerValue(slotSelectorEntry, integerValue);
                     SlotSelectorEntry.integerValueOf(slotSelectorEntry).setValue(SlotSelectorEntry.calculateNumber(slotSelectorEntry));
                  } else {
                     slotSelectorEntry3.setItem(slotSelectorEntry.getItem());
                     slotSelectorEntry3.setState(true);
                     slotSelectorEntry.setItem(null);
                     slotSelectorEntry.setState(false);
                     SlotSelectorEntry.createIntegerValue(slotSelectorEntry3, SlotSelectorEntry.integerValueOf(slotSelectorEntry));
                     SlotSelectorEntry.createIntegerValue(slotSelectorEntry, (wtf.novoline.module.value.IntegerValue) null);
                     SlotSelectorEntry.integerValueOf(slotSelectorEntry3).setValue(SlotSelectorEntry.calculateNumber(slotSelectorEntry3));
                  }

                  for (SlotSelectorEntry slotSelectorEntry4 : this.list) {
                     SlotSelectorEntry.checkSlotSelectorEntry(slotSelectorEntry4, false);
                     slotSelectorEntry4.run();
                  }
               }
            }
         } else {
            for (SlotSelectorEntry slotSelectorEntry5 : this.list) {
               if (slotSelectorEntry5.checkAmount(n4, n5) && slotSelectorEntry5.getItem() != null) {
                  SlotSelectorEntry.checkSlotSelectorEntry(slotSelectorEntry5, true);
               }
            }
         }
      }

      super.mouseClicked(n4, n5, n3);
   }

   public SlotSelectorEntry getSlotSelectorEntry() {
      Iterator iterator = this.list.iterator();
      int n = 119;

      while (iterator.hasNext()) {
         SlotSelectorEntry slotSelectorEntry = (SlotSelectorEntry)iterator.next();
         if (SlotSelectorEntry.checkSlotSelectorEntry(slotSelectorEntry)) {
            return slotSelectorEntry;
         }
      }

      return null;
   }

   @Override
   public void initGui() {
      ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
      scaledResolution.getNumber();
      float f = scaledResolution.getNumber() / 2;
      float f2 = scaledResolution.getNumber2() / 2;
      this.list.clear();
      float f3 = f - 90.0F;

      for (int i = 1; i <= 9; i++) {
         this.list.add(new SlotSelectorEntry(this, i, f3, f2 - 10.0F));
         f3 += 20.0F;
      }

      super.initGui();
   }

   public List<SlotSelectorEntry> getList() {
      return this.list;
   }
}
