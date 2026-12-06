package wtf.novoline.bends;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BannerTextures;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class SwordTrail {
   public List<SwordTrailPart> parts = new ArrayList();

   public void reset() {
      this.parts.clear();
   }

   public void add(ModelBendsPlayer modelBendsPlayer) {
      SwordTrailPart swordTrailPart = new SwordTrailPart(this, modelBendsPlayer);
      swordTrailPart.modelRendererBends2.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedBody);
      swordTrailPart.modelRendererBends2
         .computeModelRendererBends(modelBendsPlayer.bipedBody.rotationPointX, modelBendsPlayer.bipedBody.rotationPointY, modelBendsPlayer.bipedBody.rotationPointZ);
      swordTrailPart.modelRendererBends2.computeModelRendererBends2(modelBendsPlayer.bipedBody.offsetX, modelBendsPlayer.bipedBody.offsetY, modelBendsPlayer.bipedBody.offsetZ);
      boolean flag = false;
      swordTrailPart.modelRendererBends.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedRightArm);
      swordTrailPart.modelRendererBends.computeModelRendererBends(modelBendsPlayer.bipedRightArm.rotationPointX, modelBendsPlayer.bipedRightArm.rotationPointY, modelBendsPlayer.bipedRightArm.rotationPointZ);
      swordTrailPart.modelRendererBends.computeModelRendererBends2(modelBendsPlayer.bipedRightArm.offsetX, modelBendsPlayer.bipedRightArm.offsetY, modelBendsPlayer.bipedRightArm.offsetZ);
      swordTrailPart.modelRendererBends3.setModelRendererBends(modelBendsPlayer.bipedRightForeArm);
      swordTrailPart.modelRendererBends3
         .computeModelRendererBends(modelBendsPlayer.bipedRightForeArm.rotationPointX, modelBendsPlayer.bipedRightForeArm.rotationPointY, modelBendsPlayer.bipedRightForeArm.rotationPointZ);
      swordTrailPart.modelRendererBends3.computeModelRendererBends2(modelBendsPlayer.bipedRightForeArm.offsetX, modelBendsPlayer.bipedRightForeArm.offsetY, modelBendsPlayer.bipedRightForeArm.offsetZ);
      swordTrailPart.vector3f2.set(modelBendsPlayer.renderOffset.current);
      swordTrailPart.vector3f3.set(modelBendsPlayer.renderRotation.current);
      swordTrailPart.vector3f.set(modelBendsPlayer.renderItemRotation.current);
      this.parts.add(swordTrailPart);
   }

   public void render(ModelBendsPlayer modelBendsPlayer) {
      GL11.glPushMatrix();
      Minecraft.getMinecraft().getTextureManager().bindTexture(BannerTextures.SHIELD_BASE_TEXTURE);
      int n = 64;
      GL11.glDepthFunc(515);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glHint(3152, 4354);
      GL11.glShadeModel(7425);
      GL11.glBegin(7);

      for (int i = 0; i < this.parts.size(); i++) {
         SwordTrailPart swordTrailPart = (SwordTrailPart)this.parts.get(i);
         float f = swordTrailPart.floatValue / 5.0F;
         f = GUtil.min(f, 1.0F);
         f = 1.0F - f;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         Vector3f[] vector3fArray = new Vector3f[]{new Vector3f(0.0F, 0.0F, -8.0F + 8.0F * f), new Vector3f(0.0F, 0.0F, -8.0F - 8.0F * f)};
         GUtil.rotateX(vector3fArray, swordTrailPart.vector3f.getX());
         GUtil.rotateY(vector3fArray, swordTrailPart.vector3f.getY());
         GUtil.rotateZ(vector3fArray, swordTrailPart.vector3f.getZ());
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.translate(vector3fArray, new Vector3f(-1.0F, -6.0F, 0.0F));
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends3.rotateAngleX / (float) Math.PI * 180.0F);
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends3.rotateAngleY / (float) Math.PI * 180.0F);
         GUtil.rotateZ(vector3fArray, swordTrailPart.modelRendererBends3.rotateAngleZ / (float) Math.PI * 180.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends3.preRotation.getX());
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends3.preRotation.getY());
         GUtil.rotateZ(vector3fArray, -swordTrailPart.modelRendererBends3.preRotation.getZ());
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.translate(vector3fArray, new Vector3f(0.0F, -4.0F, 0.0F));
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends.rotateAngleX / (float) Math.PI * 180.0F);
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends.rotateAngleY / (float) Math.PI * 180.0F);
         GUtil.rotateZ(vector3fArray, swordTrailPart.modelRendererBends.rotateAngleZ / (float) Math.PI * 180.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends.preRotation.getX());
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends.preRotation.getY());
         GUtil.rotateZ(vector3fArray, -swordTrailPart.modelRendererBends.preRotation.getZ());
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.translate(vector3fArray, new Vector3f(-5.0F, 10.0F, 0.0F));
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends2.rotateAngleX / (float) Math.PI * 180.0F);
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends2.rotateAngleY / (float) Math.PI * 180.0F);
         GUtil.rotateZ(vector3fArray, swordTrailPart.modelRendererBends2.rotateAngleZ / (float) Math.PI * 180.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.rotateX(vector3fArray, swordTrailPart.modelRendererBends2.preRotation.getX());
         GUtil.rotateY(vector3fArray, swordTrailPart.modelRendererBends2.preRotation.getY());
         GUtil.rotateZ(vector3fArray, swordTrailPart.modelRendererBends2.preRotation.getZ());
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         GUtil.translate(vector3fArray, new Vector3f(0.0F, 12.0F, 0.0F));
         GUtil.rotateX(vector3fArray, swordTrailPart.vector3f3.getX());
         GUtil.rotateY(vector3fArray, swordTrailPart.vector3f3.getY());
         GUtil.translate(vector3fArray, swordTrailPart.vector3f2);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         if (i > 0) {
            GL11.glVertex3f(vector3fArray[1].x, vector3fArray[1].y, vector3fArray[1].z);
            GL11.glVertex3f(vector3fArray[0].x, vector3fArray[0].y, vector3fArray[0].z);
            GL11.glVertex3f(vector3fArray[0].x, vector3fArray[0].y, vector3fArray[0].z);
            GL11.glVertex3f(vector3fArray[1].x, vector3fArray[1].y, vector3fArray[1].z);
         } else {
            GL11.glVertex3f(vector3fArray[0].x, vector3fArray[0].y, vector3fArray[0].z);
            GL11.glVertex3f(vector3fArray[1].x, vector3fArray[1].y, vector3fArray[1].z);
         }

         if (i == this.parts.size() - 1) {
            GL11.glVertex3f(vector3fArray[1].x, vector3fArray[1].y, vector3fArray[1].z);
            GL11.glVertex3f(vector3fArray[0].x, vector3fArray[0].y, vector3fArray[0].z);
         }
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(2884);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   public void setAmount(float f) {
      int n = 0;

      for (int i = 64; n < this.parts.size(); n++) {
         ((SwordTrailPart)this.parts.get(n)).floatValue += f;
      }

      for (int j = 0; j < this.parts.size(); j++) {
         if (((SwordTrailPart)this.parts.get(j)).floatValue > 20.0F) {
            this.parts.remove(this.parts.get(j));
         }
      }
   }
}
