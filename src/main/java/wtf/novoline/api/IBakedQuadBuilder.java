package wtf.novoline.api;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;

public interface IBakedQuadBuilder {
   void setQuadOrientation(EnumFacing enumFacing);

   void setNumber(int n);

   void handleNumber(int n, float... fArray);

   VertexFormat getVertexFormat();

   void update();
}
