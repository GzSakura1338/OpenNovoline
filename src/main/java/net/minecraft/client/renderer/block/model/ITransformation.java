package net.minecraft.client.renderer.block.model;

import javax.vecmath.Matrix4f;
import net.minecraft.util.EnumFacing;

public interface ITransformation {
   int rotate(EnumFacing enumFacing, int n);

   Matrix4f getMatrix4f();

   EnumFacing rotate(EnumFacing enumFacing);
}
