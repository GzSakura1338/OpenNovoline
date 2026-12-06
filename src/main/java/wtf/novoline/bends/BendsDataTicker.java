package wtf.novoline.bends;

import wtf.novoline.event.EventTarget;
import wtf.novoline.bends.data.BendsPlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.event.RunTickEvent;

public class BendsDataTicker {
   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      if (Minecraft.getMinecraft().theWorld != null) {
         for (int i = 0; i < BendsPlayerData.list.size(); i++) {
            BendsPlayerData bendsPlayerData = (BendsPlayerData)BendsPlayerData.list.get(i);
            Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(bendsPlayerData.entityId);
            if (entity != null) {
               if (!bendsPlayerData.text.equalsIgnoreCase(entity.getName())) {
                  BendsPlayerData.list.remove(bendsPlayerData);
                  BendsPlayerData.handleBendsPlayerData(new BendsPlayerData(entity.getEntityId()));
                  BendsLogLevel.handleText("Reset entity", BendsLogLevel.DEBUG);
               } else {
                  bendsPlayerData.vector3f2.set(bendsPlayerData.vector3f3);
                  bendsPlayerData.vector3f3.x = (float)entity.posX - bendsPlayerData.vector3f.x;
                  bendsPlayerData.vector3f3.y = (float)entity.posY - bendsPlayerData.vector3f.y;
                  bendsPlayerData.vector3f3.z = (float)entity.posZ - bendsPlayerData.vector3f.z;
                  bendsPlayerData.vector3f = new Vector3f((float)entity.posX, (float)entity.posY, (float)entity.posZ);
               }
            } else {
               BendsPlayerData.list.remove(bendsPlayerData);
               BendsLogLevel.handleText("No entity", BendsLogLevel.DEBUG);
            }
         }
      }
   }
}
