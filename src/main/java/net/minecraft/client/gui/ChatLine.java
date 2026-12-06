package net.minecraft.client.gui;

import net.minecraft.util.IChatComponent;

public class ChatLine {
   private final int chatLineID;
   private final IChatComponent lineString;
   private final int updateCounterCreated;

   public ChatLine(int updateCounterCreated, IChatComponent lineString, int chatLineID) {
      this.lineString = lineString;
      this.updateCounterCreated = updateCounterCreated;
      this.chatLineID = chatLineID;
   }

   public IChatComponent getChatComponent() {
      return this.lineString;
   }

   public int getChatLineID() {
      return this.chatLineID;
   }

   public int getUpdatedCounter() {
      return this.updateCounterCreated;
   }
}
