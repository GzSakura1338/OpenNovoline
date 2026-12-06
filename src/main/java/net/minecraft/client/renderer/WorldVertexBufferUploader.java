package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.SVertexBuilder;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;

public class WorldVertexBufferUploader {
   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void draw(WorldRenderer worldRenderer) {
      if (worldRenderer.getVertexCount() > 0) {
         VertexFormat vertexFormat = worldRenderer.getVertexFormat();
         int nextOffset = vertexFormat.getNextOffset();
         ByteBuffer byteBuffer = worldRenderer.getByteBuffer();
         List elements = vertexFormat.getElements();
         boolean flag = Reflector.reflectorMethod85.isActive();
         boolean active = Reflector.reflectorMethod86.isActive();

         for (int i = 0; i < elements.size(); i++) {
            VertexFormatElement vertexFormatElement = (VertexFormatElement)elements.get(i);
            VertexFormatElement.EnumUsage enumUsage = vertexFormatElement.getUsage();
            if (flag) {
               Reflector.handleObject(enumUsage, Reflector.reflectorMethod85, vertexFormat, i, nextOffset, byteBuffer);
            } else {
               int glConstant = vertexFormatElement.getType().getGlConstant();
               int n = vertexFormatElement.getIndex();
               byteBuffer.position(vertexFormat.getOffset(i));
               switch (enumUsage) {
                  case POSITION:
                     GL11.glVertexPointer(vertexFormatElement.getElementCount(), glConstant, nextOffset, byteBuffer);
                     GL11.glEnableClientState(32884);
                     break;
                  case UV:
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + n);
                     GL11.glTexCoordPointer(vertexFormatElement.getElementCount(), glConstant, nextOffset, byteBuffer);
                     GL11.glEnableClientState(32888);
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                     break;
                  case COLOR:
                     GL11.glColorPointer(vertexFormatElement.getElementCount(), glConstant, nextOffset, byteBuffer);
                     GL11.glEnableClientState(32886);
                     break;
                  case NORMAL:
                     GL11.glNormalPointer(glConstant, nextOffset, byteBuffer);
                     GL11.glEnableClientState(32885);
               }
            }
         }

         if (worldRenderer.isMultiTexture()) {
            worldRenderer.drawMultiTexture();
         } else if (Shaders.shaderPackLoaded) {
            SVertexBuilder.drawArrays(worldRenderer.getDrawMode(), 0, worldRenderer.getVertexCount(), worldRenderer);
         } else {
            GL11.glDrawArrays(worldRenderer.getDrawMode(), 0, worldRenderer.getVertexCount());
         }

         int n4 = 0;

         for (int j = elements.size(); n4 < j; n4++) {
            VertexFormatElement vertexFormatElement2 = (VertexFormatElement)elements.get(n4);
            VertexFormatElement.EnumUsage usage = vertexFormatElement2.getUsage();
            if (active) {
               Reflector.handleObject(usage, Reflector.reflectorMethod86, vertexFormat, n4, nextOffset, byteBuffer);
            } else {
               int index = vertexFormatElement2.getIndex();
               switch (usage) {
                  case POSITION:
                     GL11.glDisableClientState(32884);
                     break;
                  case UV:
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + index);
                     GL11.glDisableClientState(32888);
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                     break;
                  case COLOR:
                     GL11.glDisableClientState(32886);
                     GlStateManager.resetColor();
                     break;
                  case NORMAL:
                     GL11.glDisableClientState(32885);
               }
            }
         }
      }

      worldRenderer.reset();
   }
}
