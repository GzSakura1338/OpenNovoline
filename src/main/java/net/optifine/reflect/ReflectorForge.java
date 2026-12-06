package net.optifine.reflect;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class ReflectorForge {
   public static void handleString(String string, Object object) {
      Map map = (Map)Reflector.createObject(Reflector.reflectorField14);
      if (map != null) {
         map.put(string, object);
      }
   }

   public static boolean checkItemStack(ItemStack itemStack) {
      return !Reflector.reflectorMethod79.isActive() ? itemStack.isItemDamaged() : Reflector.checkObject(itemStack.getItem(), Reflector.reflectorMethod79, itemStack);
   }

   public static boolean checkItemArmor(ItemArmor itemArmor, ItemStack itemStack) {
      int n = itemArmor.getColor(itemStack);
      return n != 16777215;
   }

   public static void handleResourceLocation(ResourceLocation resourceLocation) {
      if (!Reflector.reflectorMethod112.isActive()) {
         Object object = Reflector.createObject2(Reflector.reflectorMethod7);
         Reflector.createObject4(object, Reflector.reflectorMethod112, resourceLocation);
      }
   }

   public static boolean checkIBlockState(IBlockState iBlockState) {
      Block block = iBlockState.getBlock();
      return !Reflector.reflectorMethod28.isActive() ? block.hasTileEntity() : Reflector.checkObject(block, Reflector.reflectorMethod28, iBlockState);
   }

   public static void handleResourceLocation2(ResourceLocation resourceLocation, String string) {
      if (!Reflector.reflectorMethod10.isActive()) {
         Object object = Reflector.createObject2(Reflector.reflectorMethod7);
         Reflector.createObject4(object, Reflector.reflectorMethod10, resourceLocation, string);
      }
   }

   public static boolean checkRenderGlobal(RenderGlobal renderGlobal, float f, int n) {
      return !Reflector.reflectorMethod70.isActive() ? false : Reflector.checkReflectorMethod(Reflector.reflectorMethod70, renderGlobal, f, n);
   }

   public static InputStream createInputStream(String string) {
      if (!Reflector.reflectorField59.isActive()) {
         return null;
      } else {
         Object object = Reflector.createObject(Reflector.reflectorField59);
         if (object == null) {
            return null;
         } else {
            if (string.startsWith("/")) {
               string = string.substring(1);
            }

            byte[] bArray = (byte[])Reflector.createObject4(object, Reflector.reflectorClass79, string);
            return bArray == null ? null : new ByteArrayInputStream(bArray);
         }
      }
   }
}
