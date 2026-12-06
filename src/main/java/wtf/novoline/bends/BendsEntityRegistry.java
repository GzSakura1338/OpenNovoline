package wtf.novoline.bends;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import wtf.novoline.bends.animation.AttackAnimation;
import wtf.novoline.bends.animation.AxeAnimation;
import wtf.novoline.bends.animation.BendsAnimation;
import wtf.novoline.bends.animation.BowAnimation;
import wtf.novoline.bends.animation.JumpAnimation;
import wtf.novoline.bends.animation.MiningAnimation;
import wtf.novoline.bends.animation.RidingAnimation;
import wtf.novoline.bends.animation.SneakAnimation;
import wtf.novoline.bends.animation.SprintAnimation;
import wtf.novoline.bends.animation.StandAnimation;
import wtf.novoline.bends.animation.SwimmingAnimation;
import wtf.novoline.bends.animation.WalkAnimation;
import wtf.novoline.bends.render.RenderBendsPlayer;

public class BendsEntityRegistry {
   public static List<BendsEntityRegistry> list = new ArrayList();
   public static Map map = Maps.newHashMap();
   public String text;
   public String text2;
   public Entity entity;
   public Render render;
   public Class<? extends Entity> classValue;
   public static RenderBendsPlayer renderBendsPlayer;
   public boolean flag;
   public List<BendsAnimation> list2 = new ArrayList();

   public BendsAnimation computeBendsAnimation(String string) {
      int n = 0;

      for (boolean flag = false; n < this.list2.size(); n++) {
         if (((BendsAnimation)this.list2.get(n)).getName().equalsIgnoreCase(string)) {
            return (BendsAnimation)this.list2.get(n);
         }
      }

      return null;
   }

   public static RenderBendsPlayer createRenderBendsPlayer(AbstractClientPlayer abstractClientPlayer) {
      String skinType = abstractClientPlayer.getSkinType();
      int n = 103;
      RenderBendsPlayer renderBendsPlayer2 = (RenderBendsPlayer)map.get(skinType);
      return renderBendsPlayer2 != null ? renderBendsPlayer2 : renderBendsPlayer;
   }

   public static void handleBendsEntityRegistry(BendsEntityRegistry bendsEntityRegistry) {
      BendsLogLevel.handleText("Registering " + bendsEntityRegistry.text2, BendsLogLevel.INFO);
      list.add(bendsEntityRegistry);
   }

   public static BendsEntityRegistry createBendsEntityRegistry(Entity entity) {
      int n = 0;

      for (boolean flag = false; n < list.size(); n++) {
         if (((BendsEntityRegistry)list.get(n)).classValue.isInstance(entity)) {
            return (BendsEntityRegistry)list.get(n);
         }
      }

      return null;
   }

   public BendsEntityRegistry computeBendsEntityRegistry(BendsAnimation bendsAnimation) {
      this.list2.add(bendsAnimation);
      return this;
   }

   public BendsEntityRegistry(String text, String text2, Entity entity, Class<? extends Entity> classValue, Render render) {
      this.flag = true;
      this.text = text;
      this.text2 = text2;
      this.classValue = classValue;
      this.render = render;
      boolean flag = false;
      this.entity = entity;
      this.flag = true;
   }

   public static void run() {
      BendsLogLevel.handleText("Registering Animated Entities...", BendsLogLevel.INFO);
      list.clear();
      handleBendsEntityRegistry(
         new BendsEntityRegistry(
               "player", "Player", Minecraft.getMinecraft().thePlayer, EntityPlayer.class, new RenderBendsPlayer(Minecraft.getMinecraft().getRenderManager())
            )
            .computeBendsEntityRegistry(new StandAnimation())
            .computeBendsEntityRegistry(new WalkAnimation())
            .computeBendsEntityRegistry(new SneakAnimation())
            .computeBendsEntityRegistry(new SprintAnimation())
            .computeBendsEntityRegistry(new JumpAnimation())
            .computeBendsEntityRegistry(new AttackAnimation())
            .computeBendsEntityRegistry(new SwimmingAnimation())
            .computeBendsEntityRegistry(new BowAnimation())
            .computeBendsEntityRegistry(new RidingAnimation())
            .computeBendsEntityRegistry(new MiningAnimation())
            .computeBendsEntityRegistry(new AxeAnimation())
      );

      for (int i = 0; i < list.size(); i++) {
         ((BendsEntityRegistry)list.get(i)).flag = true;
      }

      for (int j = 0; j < list.size(); j++) {
         if (((BendsEntityRegistry)list.get(j)).flag) {
            Minecraft.getMinecraft().getRenderManager().entityRenderMap.put(((BendsEntityRegistry)list.get(j)).classValue, ((BendsEntityRegistry)list.get(j)).render);
         }
      }

      renderBendsPlayer = new RenderBendsPlayer(Minecraft.getMinecraft().getRenderManager());
      map.put("default", renderBendsPlayer);
      map.put("slim", new RenderBendsPlayer(Minecraft.getMinecraft().getRenderManager(), true));
   }
}
