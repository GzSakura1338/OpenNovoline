package net.minecraft.client.settings;

import wtf.novoline.event.KeyPressEvent;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IntHashMap;

public class KeyBinding implements Comparable<KeyBinding> {
   private static final List<KeyBinding> keybindArray = Lists.<KeyBinding>newArrayList();
   private static final IntHashMap<KeyBinding> hash = new IntHashMap<>();
   private static final Set<String> keybindSet = Sets.<String>newHashSet();
   private int pressTime;
   private boolean flag;
   private boolean pressed;
   private final String keyCategory;
   private int keyCode;
   private final String keyDescription;
   private final int keyCodeDefault;

   public String getKeyCategory() {
      return this.keyCategory;
   }

   public int getPressTime() {
      return this.pressTime;
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public int getKeyCodeDefault() {
      return this.keyCodeDefault;
   }

   public boolean isPressed() {
      if (this.pressTime == 0) {
         return false;
      } else {
         this.pressTime--;
         return true;
      }
   }

   private void setNumber(int n) {
      if (this.isKeyDown()) {
         KeyPressEvent keyPressEvent = new KeyPressEvent(n);
         EventBus.post(keyPressEvent);
         if (!keyPressEvent.isCancelled()) {
            this.pressTime = 0;
            this.pressed = false;
         }
      }
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public static void unPressAllKeys() {
      for (KeyBinding keyBinding : keybindArray) {
         keyBinding.setNumber(keyBinding.getKeyCode());
      }
   }

   public void setKeyCode(int n) {
      this.keyCode = n;
   }

   public static void resetKeyBindingArrayAndHash() {
      hash.clearMap();

      for (KeyBinding keyBinding : keybindArray) {
         hash.addKey(keyBinding.keyCode, keyBinding);
      }
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public static void onTick(int n) {
      if (n != 0) {
         KeyBinding keyBinding = hash.lookup(n);
         if (keyBinding != null) {
            keyBinding.pressTime++;
         }
      }
   }

   public static Set<String> getKeybinds() {
      return keybindSet;
   }

   public KeyBinding(String keyDescription, int n, String string) {
      this.keyDescription = keyDescription;
      this.keyCode = n;
      this.keyCodeDefault = n;
      this.keyCategory = string;
      keybindArray.add(this);
      hash.addKey(n, this);
      keybindSet.add(string);
   }

   public boolean isKeyDown() {
      return this.pressed;
   }

   public void setPressed(boolean flag) {
      this.pressed = flag;
   }

   public int compareTo(KeyBinding keyBinding) {
      int n = I18n.format(this.keyCategory).compareTo(I18n.format(keyBinding.keyCategory));
      if (n == 0) {
         n = I18n.format(this.keyDescription).compareTo(I18n.format(keyBinding.keyDescription));
      }

      return n;
   }

   public String getKeyDescription() {
      return this.keyDescription;
   }

   public static void setKeyBindState(int n, boolean flag) {
      if (n != 0) {
         KeyBinding keyBinding = hash.lookup(n);
         if (keyBinding != null) {
            keyBinding.pressed = flag;
         }
      }
   }

   public static boolean checkNumber(int n) {
      return n != 14
         && n != 157
         && n != 29
         && n != 54
         && n != 42
         && n != 15
         && n != 58
         && n != 211
         && n != 199
         && n != 210
         && n != 200
         && n != 208
         && n != 205
         && n != 203
         && n != 56
         && n != 184
         && n != 197
         && n != 70
         && n != 207
         && n != 201
         && n != 209
         && n != 221
         && n != 59
         && n != 60
         && n != 61
         && n != 62
         && n != 63
         && n != 64
         && n != 65
         && n != 66
         && n != 67
         && n != 68
         && n != 87
         && n != 88;
   }
}
