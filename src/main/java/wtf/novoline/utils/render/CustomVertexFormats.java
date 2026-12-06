package wtf.novoline.utils.render;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;

public class CustomVertexFormats {
   public static final VertexFormatWrapper BLOCK = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper ITEM = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper OLDMODEL_POSITION_TEX_NORMAL = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper PARTICLE_POSITION_TEX_COLOR_LMAP = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_COLOR = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_TEX = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_NORMAL = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_TEX_COLOR = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_TEX_NORMAL = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_TEX_LMAP_COLOR = new VertexFormatWrapper(new VertexFormat());
   public static final VertexFormatWrapper POSITION_TEX_COLOR_NORMAL = new VertexFormatWrapper(new VertexFormat());
   public static final VertexElementWrapper POSITION_3F = new VertexElementWrapper(
      new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.POSITION, 3)
   );
   public static final VertexElementWrapper COLOR_4UB = new VertexElementWrapper(
      new VertexFormatElement(0, VertexFormatElement.EnumType.UBYTE, VertexFormatElement.EnumUsage.COLOR, 4)
   );
   public static final VertexElementWrapper TEX_2F = new VertexElementWrapper(
      new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.UV, 2)
   );
   public static final VertexElementWrapper TEX_2S = new VertexElementWrapper(
      new VertexFormatElement(1, VertexFormatElement.EnumType.SHORT, VertexFormatElement.EnumUsage.UV, 2)
   );
   public static final VertexElementWrapper NORMAL_3B = new VertexElementWrapper(
      new VertexFormatElement(0, VertexFormatElement.EnumType.BYTE, VertexFormatElement.EnumUsage.NORMAL, 3)
   );
   public static final VertexElementWrapper PADDING_1B = new VertexElementWrapper(
      new VertexFormatElement(0, VertexFormatElement.EnumType.BYTE, VertexFormatElement.EnumUsage.PADDING, 1)
   );

   static {
      BLOCK.computeVertexFormatWrapper(POSITION_3F);
      BLOCK.computeVertexFormatWrapper(COLOR_4UB);
      BLOCK.computeVertexFormatWrapper(TEX_2F);
      BLOCK.computeVertexFormatWrapper(TEX_2S);
      ITEM.computeVertexFormatWrapper(POSITION_3F);
      ITEM.computeVertexFormatWrapper(COLOR_4UB);
      ITEM.computeVertexFormatWrapper(TEX_2F);
      ITEM.computeVertexFormatWrapper(NORMAL_3B);
      ITEM.computeVertexFormatWrapper(PADDING_1B);
      OLDMODEL_POSITION_TEX_NORMAL.computeVertexFormatWrapper(POSITION_3F);
      OLDMODEL_POSITION_TEX_NORMAL.computeVertexFormatWrapper(TEX_2F);
      OLDMODEL_POSITION_TEX_NORMAL.computeVertexFormatWrapper(NORMAL_3B);
      OLDMODEL_POSITION_TEX_NORMAL.computeVertexFormatWrapper(PADDING_1B);
      PARTICLE_POSITION_TEX_COLOR_LMAP.computeVertexFormatWrapper(POSITION_3F);
      PARTICLE_POSITION_TEX_COLOR_LMAP.computeVertexFormatWrapper(TEX_2F);
      PARTICLE_POSITION_TEX_COLOR_LMAP.computeVertexFormatWrapper(COLOR_4UB);
      PARTICLE_POSITION_TEX_COLOR_LMAP.computeVertexFormatWrapper(TEX_2S);
      POSITION.computeVertexFormatWrapper(POSITION_3F);
      POSITION_COLOR.computeVertexFormatWrapper(POSITION_3F);
      POSITION_COLOR.computeVertexFormatWrapper(COLOR_4UB);
      POSITION_TEX.computeVertexFormatWrapper(POSITION_3F);
      POSITION_TEX.computeVertexFormatWrapper(TEX_2F);
      POSITION_NORMAL.computeVertexFormatWrapper(POSITION_3F);
      POSITION_NORMAL.computeVertexFormatWrapper(NORMAL_3B);
      POSITION_NORMAL.computeVertexFormatWrapper(PADDING_1B);
      POSITION_TEX_COLOR.computeVertexFormatWrapper(POSITION_3F);
      POSITION_TEX_COLOR.computeVertexFormatWrapper(TEX_2F);
      POSITION_TEX_COLOR.computeVertexFormatWrapper(COLOR_4UB);
      POSITION_TEX_NORMAL.computeVertexFormatWrapper(POSITION_3F);
      POSITION_TEX_NORMAL.computeVertexFormatWrapper(TEX_2F);
      POSITION_TEX_NORMAL.computeVertexFormatWrapper(NORMAL_3B);
      POSITION_TEX_NORMAL.computeVertexFormatWrapper(PADDING_1B);
      POSITION_TEX_LMAP_COLOR.computeVertexFormatWrapper(POSITION_3F);
      POSITION_TEX_LMAP_COLOR.computeVertexFormatWrapper(TEX_2F);
      POSITION_TEX_LMAP_COLOR.computeVertexFormatWrapper(TEX_2S);
      POSITION_TEX_LMAP_COLOR.computeVertexFormatWrapper(COLOR_4UB);
      POSITION_TEX_COLOR_NORMAL.computeVertexFormatWrapper(POSITION_3F);
      POSITION_TEX_COLOR_NORMAL.computeVertexFormatWrapper(TEX_2F);
      POSITION_TEX_COLOR_NORMAL.computeVertexFormatWrapper(COLOR_4UB);
      POSITION_TEX_COLOR_NORMAL.computeVertexFormatWrapper(NORMAL_3B);
      POSITION_TEX_COLOR_NORMAL.computeVertexFormatWrapper(PADDING_1B);
   }
}
