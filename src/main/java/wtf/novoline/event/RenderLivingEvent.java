package wtf.novoline.event;

import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;

public class RenderLivingEvent extends CancellableEvent {
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private RenderStage renderStage;
   private boolean flag;
   private RendererLivingEntity rendererLivingEntity;
   private Entity entity;

   public RenderLivingEvent(RendererLivingEntity rendererLivingEntity, Entity entity, double doubleValue2, double doubleValue3, double doubleValue, RenderStage renderStage) {
      this.entity = entity;
      this.renderStage = renderStage;
      this.doubleValue2 = doubleValue2;
      this.doubleValue3 = doubleValue3;
      this.doubleValue = doubleValue;
      this.rendererLivingEntity = rendererLivingEntity;
   }

   public RenderLivingEvent(Entity entity, RenderStage renderStage) {
      this.entity = entity;
      this.renderStage = renderStage;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public double getAmount2() {
      return this.doubleValue;
   }

   public RendererLivingEntity getRendererLivingEntity() {
      return this.rendererLivingEntity;
   }

   public RenderStage getRenderStage() {
      return this.renderStage;
   }

   public double getAmount3() {
      return this.doubleValue3;
   }

   public double getAmount() {
      return this.doubleValue2;
   }
}
