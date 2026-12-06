package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import wtf.novoline.bends.data.BendsEntityData;

public abstract class BendsAnimation {
   public abstract String getName();

   public abstract void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData);
}
