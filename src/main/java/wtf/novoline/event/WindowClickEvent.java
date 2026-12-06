package wtf.novoline.event;

import net.minecraft.network.play.client.C0EPacketClickWindow;

public class WindowClickEvent extends CancellableEvent {
   private WindowClickStage windowClickStage;
   private C0EPacketClickWindow c0EPacketClickWindow;

   public C0EPacketClickWindow getC0EPacketClickWindow() {
      return this.c0EPacketClickWindow;
   }

   public WindowClickStage getWindowClickStage() {
      return this.windowClickStage;
   }

   public WindowClickEvent(C0EPacketClickWindow c0EPacketClickWindow, WindowClickStage windowClickStage) {
      this.c0EPacketClickWindow = c0EPacketClickWindow;
      this.windowClickStage = windowClickStage;
   }
}
