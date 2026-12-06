package net.minecraft.client.renderer;

import cc.novoline.synthetic.EnumFaceDirectionAccess;
import net.minecraft.util.EnumFacing;

public enum EnumFaceDirection {
   DOWN(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         )
      }
   ),
   UP(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         )
      }
   ),
   NORTH(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         )
      }
   ),
   SOUTH(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         )
      }
   ),
   WEST(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.WEST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         )
      }
   ),
   EAST(
      new EnumFaceDirection.VertexInformation[]{
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.SOUTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.DOWN_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         ),
         new EnumFaceDirection.VertexInformation(
            EnumFaceDirection.Constants.EAST_INDEX, EnumFaceDirection.Constants.UP_INDEX, EnumFaceDirection.Constants.NORTH_INDEX, null
         )
      }
   );

   private static final EnumFaceDirection[] facings = new EnumFaceDirection[6];
   private final EnumFaceDirection.VertexInformation[] vertexInfos;

   private EnumFaceDirection(EnumFaceDirection.VertexInformation[] vertexInfos) {
      this.vertexInfos = vertexInfos;
   }

   public EnumFaceDirection.VertexInformation getVertexInformation(int n) {
      return this.vertexInfos[n];
   }

   public static EnumFaceDirection getFacing(EnumFacing enumFacing) {
      return facings[enumFacing.getIndex()];
   }

   static {
      facings[EnumFaceDirection.Constants.DOWN_INDEX] = DOWN;
      facings[EnumFaceDirection.Constants.UP_INDEX] = UP;
      facings[EnumFaceDirection.Constants.NORTH_INDEX] = NORTH;
      facings[EnumFaceDirection.Constants.SOUTH_INDEX] = SOUTH;
      facings[EnumFaceDirection.Constants.WEST_INDEX] = WEST;
      facings[EnumFaceDirection.Constants.EAST_INDEX] = EAST;
   }

   public static final class Constants {
      public static final int SOUTH_INDEX = EnumFacing.SOUTH.getIndex();
      public static final int UP_INDEX = EnumFacing.UP.getIndex();
      public static final int EAST_INDEX = EnumFacing.EAST.getIndex();
      public static final int NORTH_INDEX = EnumFacing.NORTH.getIndex();
      public static final int DOWN_INDEX = EnumFacing.DOWN.getIndex();
      public static final int WEST_INDEX = EnumFacing.WEST.getIndex();
   }

   public static class VertexInformation {
      public final int yIndex;
      public final int zIndex;
      public final int xIndex;

      public VertexInformation(int xIndex, int yIndex, int zIndex, EnumFaceDirectionAccess enumFaceDirectionAccess) {
         this(xIndex, yIndex, zIndex);
      }

      private VertexInformation(int xIndex, int yIndex, int zIndex) {
         this.xIndex = xIndex;
         this.yIndex = yIndex;
         this.zIndex = zIndex;
      }
   }
}
