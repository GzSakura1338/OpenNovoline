package net.minecraft.world;

import net.minecraft.util.IChatComponent;

public interface IWorldNameable {
   boolean hasCustomName();

   String getName();

   IChatComponent getDisplayName();
}
