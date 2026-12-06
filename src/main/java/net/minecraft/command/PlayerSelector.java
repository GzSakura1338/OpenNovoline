package net.minecraft.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public class PlayerSelector {
   private static final Pattern tokenPattern = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
   private static final Pattern intListPattern = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
   private static final Pattern keyValueListPattern = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
   private static final Set<String> WORLD_BINDING_ARGS = Sets.<String>newHashSet("x", "y", "z", "dx", "dy", "dz", "rm", "r");

   private static List<Predicate<Entity>> getScorePredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      final Map map2 = getScoreMap(map);
      if (map2 != null && !map2.isEmpty()) {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               Scoreboard scoreboard = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();

               for (Entry entry : (Iterable<Entry>) (map2.entrySet())) {
                  String string = (String)entry.getKey();
                  boolean flag = false;
                  if (string.endsWith("_min") && string.length() > 4) {
                     flag = true;
                     string = string.substring(0, string.length() - 4);
                  }

                  ScoreObjective scoreObjective = scoreboard.getObjective(string);
                  if (scoreObjective == null) {
                     return false;
                  }

                  String string2 = entity instanceof EntityPlayerMP ? entity.getName() : entity.getUUID().toString();
                  if (!scoreboard.entityHasObjective(string2, scoreObjective)) {
                     return false;
                  }

                  Score score = scoreboard.getValueFromObjective(string2, scoreObjective);
                  int scorePoints = score.getScorePoints();
                  if (scorePoints < (Integer)entry.getValue() && flag) {
                     return false;
                  }

                  if (scorePoints > (Integer)entry.getValue() && !flag) {
                     return false;
                  }
               }

               return true;
            }
         });
      }

      return arrayList;
   }

   private static <T extends Entity> List<T> filterResults(
      Map<String, String> map, Class<? extends T> clazz, List<Predicate<Entity>> list, String string, World world, BlockPos blockPos
   ) {
      ArrayList arrayList = Lists.newArrayList();
      String string2 = (String)map.get("type");
      string2 = string2 != null && string2.startsWith("!") ? string2.substring(1) : string2;
      boolean flag = !string.equals("e");
      boolean flag2 = string.equals("r") && string2 != null;
      int n = parseIntWithDefault(map, "dx", 0);
      int n2 = parseIntWithDefault(map, "dy", 0);
      int n3 = parseIntWithDefault(map, "dz", 0);
      int n4 = parseIntWithDefault(map, "r", -1);
      Predicate predicate = Predicates.and(list);
      Predicate predicate2 = Predicates.and(EntitySelectors.selectAnything, predicate);
      if (blockPos != null) {
         int n5 = world.getPlayerEntities().size();
         int n6 = world.getLoadedEntityList().size();
         boolean flag3 = n5 < n6 / 16;
         if (map.containsKey("dx") || map.containsKey("dy") || map.containsKey("dz")) {
            final AxisAlignedBB axisAlignedBB = getAABB(blockPos, n, n2, n3);
            if (flag && flag3 && !flag2) {
               Predicate predicate3 = new Predicate<Entity>() {
                  public boolean apply(Entity entity) {
                     return entity.posX >= axisAlignedBB.minX
                        && entity.posY >= axisAlignedBB.minY
                        && entity.posZ >= axisAlignedBB.minZ
                        && entity.posX < axisAlignedBB.maxX
                        && entity.posY < axisAlignedBB.maxY
                        && entity.posZ < axisAlignedBB.maxZ;
                  }
               };
               arrayList.addAll(world.getPlayers(clazz, Predicates.and(predicate2, predicate3)));
            } else {
               arrayList.addAll(world.getEntitiesWithinAABB(clazz, axisAlignedBB, predicate2));
            }
         } else if (n4 >= 0) {
            AxisAlignedBB axisAlignedBB2 = new AxisAlignedBB(
               blockPos.getX() - n4, blockPos.getY() - n4, blockPos.getZ() - n4, blockPos.getX() + n4 + 1, blockPos.getY() + n4 + 1, blockPos.getZ() + n4 + 1
            );
            if (flag && flag3 && !flag2) {
               arrayList.addAll(world.getPlayers(clazz, predicate2));
            } else {
               arrayList.addAll(world.getEntitiesWithinAABB(clazz, axisAlignedBB2, predicate2));
            }
         } else if (string.equals("a")) {
            arrayList.addAll(world.getPlayers(clazz, predicate));
         } else if (string.equals("p") || string.equals("r") && !flag2) {
            arrayList.addAll(world.getPlayers(clazz, predicate2));
         } else {
            arrayList.addAll(world.getEntities(clazz, predicate2));
         }
      } else if (string.equals("a")) {
         arrayList.addAll(world.getPlayers(clazz, predicate));
      } else if (string.equals("p") || string.equals("r") && !flag2) {
         arrayList.addAll(world.getPlayers(clazz, predicate2));
      } else {
         arrayList.addAll(world.getEntities(clazz, predicate2));
      }

      return arrayList;
   }

   private static List<Predicate<Entity>> getTeamPredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      String team = (String)map.get("team");
      final boolean flag = team != null && team.startsWith("!");
      if (flag) {
         team = team.substring(1);
      }

      final String string = team;

      if (string != null) {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               if (!(entity instanceof EntityLivingBase)) {
                  return false;
               } else {
                  EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
                  Team team2 = entityLivingBase.getTeam();
                  String string2 = team2 == null ? "" : team2.getRegisteredName();
                  return string2.equals(string) != flag;
               }
            }
         });
      }

      return arrayList;
   }

   public static <T extends Entity> List<T> matchEntities(ICommandSender iCommandSender, String string, Class<? extends T> clazz) {
      Matcher matcher = tokenPattern.matcher(string);
      if (matcher.matches() && iCommandSender.canCommandSenderUseCommand(1, "@")) {
         Map map = getArgumentMap(matcher.group(2));
         if (!isEntityTypeValid(iCommandSender, map)) {
            return Collections.emptyList();
         } else {
            String string2 = matcher.group(1);
            BlockPos blockPos = getBlockPosFromArguments(map, iCommandSender.getPosition());
            List list = getWorlds(iCommandSender, map);
            ArrayList arrayList = Lists.newArrayList();

            for (World world : (Iterable<World>) (list)) {
               if (world != null) {
                  ArrayList arrayList2 = Lists.newArrayList();
                  arrayList2.addAll(getEntityTypePredicates(map, string2));
                  arrayList2.addAll(getXpLevelPredicates(map));
                  arrayList2.addAll(getGamemodePredicates(map));
                  arrayList2.addAll(getTeamPredicates(map));
                  arrayList2.addAll(getScorePredicates(map));
                  arrayList2.addAll(getNamePredicates(map));
                  arrayList2.addAll(getRadiusPredicates(map, blockPos));
                  arrayList2.addAll(getRotationsPredicates(map));
                  arrayList.addAll(filterResults(map, clazz, arrayList2, string2, world, blockPos));
               }
            }

            return reduceResults(arrayList, map, iCommandSender, clazz, string2, blockPos);
         }
      } else {
         return Collections.emptyList();
      }
   }

   private static List<Predicate<Entity>> getXpLevelPredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      final int n = parseIntWithDefault(map, "lm", -1);
      final int n2 = parseIntWithDefault(map, "l", -1);
      if (n > -1 || n2 > -1) {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               if (!(entity instanceof EntityPlayerMP)) {
                  return false;
               } else {
                  EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entity;
                  return (n <= -1 || entityPlayerMP.experienceLevel >= n) && (n2 <= -1 || entityPlayerMP.experienceLevel <= n2);
               }
            }
         });
      }

      return arrayList;
   }

   private static boolean hasWorldLimitedArgument(Map<String, String> map) {
      for (String string : WORLD_BINDING_ARGS) {
         if (map.containsKey(string)) {
            return true;
         }
      }

      return false;
   }

   public static int normalizeAngle(int n) {
      n %= 360;
      if (n >= 160) {
         n -= 360;
      }

      if (n < 0) {
         n += 360;
      }

      return n;
   }

   public static Map<String, Integer> getScoreMap(Map<String, String> map) {
      HashMap hashMap = Maps.newHashMap();

      for (String string : map.keySet()) {
         if (string.startsWith("score_") && string.length() > "score_".length()) {
            hashMap.put(string.substring("score_".length()), MathHelper.parseIntWithDefault((String)map.get(string), 1));
         }
      }

      return hashMap;
   }

   private static <T extends Entity> List<T> reduceResults(
      List<T> list, Map<String, String> map, ICommandSender iCommandSender, Class<? extends T> clazz, String string, final BlockPos blockPos
   ) {
      int n = parseIntWithDefault(map, "c", !string.equals("a") && !string.equals("e") ? 1 : 0);
      if (!string.equals("p") && !string.equals("a") && !string.equals("e")) {
         if (string.equals("r")) {
            Collections.shuffle((List)list);
         }
      } else if (blockPos != null) {
         Collections.sort((List)list, new Comparator<Entity>() {
            public int compare(Entity entity, Entity entity2) {
               return ComparisonChain.start().compare(entity.getDistanceSq(blockPos), entity2.getDistanceSq(blockPos)).result();
            }
         });
      }

      Entity commandSenderEntity = iCommandSender.getCommandSenderEntity();
      if (commandSenderEntity != null && clazz.isAssignableFrom(commandSenderEntity.getClass()) && n == 1 && list.contains(commandSenderEntity) && !"r".equals(string)) {
         list = Lists.newArrayList((T)commandSenderEntity);
      }

      if (n != 0) {
         if (n < 0) {
            Collections.reverse((List)list);
         }

         list = list.subList(0, Math.min(Math.abs(n), list.size()));
      }

      return (List<T>)list;
   }

   public static boolean matchesMultiplePlayers(String string) {
      Matcher matcher = tokenPattern.matcher(string);
      if (!matcher.matches()) {
         return false;
      } else {
         Map map = getArgumentMap(matcher.group(2));
         String string2 = matcher.group(1);
         int n = !"a".equals(string2) && !"e".equals(string2) ? 1 : 0;
         return parseIntWithDefault(map, "c", n) != 1;
      }
   }

   private static <T extends Entity> boolean isEntityTypeValid(ICommandSender iCommandSender, Map<String, String> map) {
      String string = (String)map.get("type");
      string = string != null && string.startsWith("!") ? string.substring(1) : string;
      if (string != null && !EntityList.isStringValidEntityName(string)) {
         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.entity.invalidType", string);
         chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
         iCommandSender.addChatMessage(chatComponentTranslation);
         return false;
      } else {
         return true;
      }
   }

   public static IChatComponent matchEntitiesToChatComponent(ICommandSender iCommandSender, String string) {
      List list = matchEntities(iCommandSender, string, Entity.class);
      if (list.isEmpty()) {
         return null;
      } else {
         ArrayList arrayList = Lists.newArrayList();

         for (Entity entity : (Iterable<Entity>) (list)) {
            arrayList.add(entity.getDisplayName());
         }

         return CommandBase.join(arrayList);
      }
   }

   private static BlockPos getBlockPosFromArguments(Map<String, String> map, BlockPos blockPos) {
      return new BlockPos(parseIntWithDefault(map, "x", blockPos.getX()), parseIntWithDefault(map, "y", blockPos.getY()), parseIntWithDefault(map, "z", blockPos.getZ()));
   }

   private static List<World> getWorlds(ICommandSender iCommandSender, Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      if (hasWorldLimitedArgument(map)) {
         arrayList.add(iCommandSender.getEntityWorld());
      } else {
         Collections.addAll(arrayList, MinecraftServer.getServer().worldServers);
      }

      return arrayList;
   }

   private static Map<String, String> getArgumentMap(String string) {
      HashMap hashMap = Maps.newHashMap();
      if (string != null) {
         int n = 0;
         int n2 = -1;

         for (Matcher matcher = intListPattern.matcher(string); matcher.find(); n2 = matcher.end()) {
            String string2 = null;
            switch (n++) {
               case 0:
                  string2 = "x";
                  break;
               case 1:
                  string2 = "y";
                  break;
               case 2:
                  string2 = "z";
                  break;
               case 3:
                  string2 = "r";
            }

            if (string2 != null && !matcher.group(1).isEmpty()) {
               hashMap.put(string2, matcher.group(1));
            }
         }

         if (n2 < string.length()) {
            Matcher matcher2 = keyValueListPattern.matcher(n2 == -1 ? string : string.substring(n2));

            while (matcher2.find()) {
               hashMap.put(matcher2.group(1), matcher2.group(2));
            }
         }
      }

      return hashMap;
   }

   public static <T extends Entity> T matchOneEntity(ICommandSender iCommandSender, String string, Class<? extends T> clazz) {
      List list = matchEntities(iCommandSender, string, clazz);
      return (T)(list.size() == 1 ? list.get(0) : null);
   }

   private static List<Predicate<Entity>> getGamemodePredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      final int n = parseIntWithDefault(map, "m", WorldSettings.GameType.NOT_SET.getID());
      if (n != WorldSettings.GameType.NOT_SET.getID()) {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               if (!(entity instanceof EntityPlayerMP)) {
                  return false;
               } else {
                  EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entity;
                  return entityPlayerMP.theItemInWorldManager.getGameType().getID() == n;
               }
            }
         });
      }

      return arrayList;
   }

   private static int parseIntWithDefault(Map<String, String> map, String string, int n) {
      return map.containsKey(string) ? MathHelper.parseIntWithDefault((String)map.get(string), n) : n;
   }

   private static List<Predicate<Entity>> getNamePredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      String name = (String)map.get("name");
      final boolean flag = name != null && name.startsWith("!");
      if (flag) {
         name = name.substring(1);
      }

      final String string = name;

      if (string != null) {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               return entity.getName().equals(string) != flag;
            }
         });
      }

      return arrayList;
   }

   private static List<Predicate<Entity>> getEntityTypePredicates(Map<String, String> map, String string) {
      ArrayList arrayList = Lists.newArrayList();
      String type = (String)map.get("type");
      final boolean flag = type != null && type.startsWith("!");
      if (flag) {
         type = type.substring(1);
      }

      final String string2 = type;

      boolean flag2 = !string.equals("e");
      boolean flag3 = string.equals("r") && string2 != null;
      if ((string2 == null || !string.equals("e")) && !flag3) {
         if (flag2) {
            arrayList.add(new Predicate<Entity>() {
               public boolean apply(Entity entity) {
                  return entity instanceof EntityPlayer;
               }
            });
         }
      } else {
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity2) {
               return EntityList.isStringEntityName(entity2, string2) != flag;
            }
         });
      }

      return arrayList;
   }

   public static boolean hasArguments(String string) {
      return tokenPattern.matcher(string).matches();
   }

   private static List<Predicate<Entity>> getRadiusPredicates(Map<String, String> map, final BlockPos blockPos) {
      ArrayList arrayList = Lists.newArrayList();
      final int n = parseIntWithDefault(map, "rm", -1);
      final int n2 = parseIntWithDefault(map, "r", -1);
      if (blockPos != null && (n >= 0 || n2 >= 0)) {
         final int n3 = n * n;
         final int n4 = n2 * n2;
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               int n5 = (int)entity.getDistanceSqToCenter(blockPos);
               return (n < 0 || n5 >= n3) && (n2 < 0 || n5 <= n4);
            }
         });
      }

      return arrayList;
   }

   private static List<Predicate<Entity>> getRotationsPredicates(Map<String, String> map) {
      ArrayList arrayList = Lists.newArrayList();
      if (map.containsKey("rym") || map.containsKey("ry")) {
         int n = normalizeAngle(parseIntWithDefault(map, "rym", 0));
         int n2 = normalizeAngle(parseIntWithDefault(map, "ry", 359));
         arrayList.add(new PlayerSelectorLevelPredicate(n, n2));
      }

      if (map.containsKey("rxm") || map.containsKey("rx")) {
         final int n3 = normalizeAngle(parseIntWithDefault(map, "rxm", 0));
         final int n4 = normalizeAngle(parseIntWithDefault(map, "rx", 359));
         arrayList.add(new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               int n5 = PlayerSelector.normalizeAngle((int)Math.floor(entity.rotationPitch));
               return n3 > n4 ? n5 >= n3 || n5 <= n4 : n5 >= n3 && n5 <= n4;
            }
         });
      }

      return arrayList;
   }

   private static AxisAlignedBB getAABB(BlockPos blockPos, int n, int n2, int n3) {
      boolean flag = n < 0;
      boolean flag2 = n2 < 0;
      boolean flag3 = n3 < 0;
      int n4 = blockPos.getX() + (flag ? n : 0);
      int n5 = blockPos.getY() + (flag2 ? n2 : 0);
      int n6 = blockPos.getZ() + (flag3 ? n3 : 0);
      int n7 = blockPos.getX() + (flag ? 0 : n) + 1;
      int n8 = blockPos.getY() + (flag2 ? 0 : n2) + 1;
      int n9 = blockPos.getZ() + (flag3 ? 0 : n3) + 1;
      return new AxisAlignedBB(n4, n5, n6, n7, n8, n9);
   }
}
