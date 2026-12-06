/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

public class CommandScoreboard
extends CommandBase {
    public void performPlayerOperation(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String string = CommandBase.getEntityName(iCommandSender, stringArray[n++]);
        ScoreObjective scoreObjective = this.getObjective(stringArray[n++], true);
        String string2 = stringArray[n++];
        String string3 = CommandBase.getEntityName(iCommandSender, stringArray[n++]);
        ScoreObjective scoreObjective2 = this.getObjective(stringArray[n], false);
        if (string.length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", string, 40);
        }
        if (string3.length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", string3, 40);
        }
        Score score = scoreboard.getValueFromObjective(string, scoreObjective);
        if (!scoreboard.entityHasObjective(string3, scoreObjective2)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", scoreObjective2.getName(), string3);
        }
        Score score2 = scoreboard.getValueFromObjective(string3, scoreObjective2);
        if (string2.equals("+=")) {
            score.setScorePoints(score.getScorePoints() + score2.getScorePoints());
        } else if (string2.equals("-=")) {
            score.setScorePoints(score.getScorePoints() - score2.getScorePoints());
        } else if (string2.equals("*=")) {
            score.setScorePoints(score.getScorePoints() * score2.getScorePoints());
        } else if (string2.equals("/=")) {
            if (score2.getScorePoints() != 0) {
                score.setScorePoints(score.getScorePoints() / score2.getScorePoints());
            }
        } else if (string2.equals("%=")) {
            if (score2.getScorePoints() != 0) {
                score.setScorePoints(score.getScorePoints() % score2.getScorePoints());
            }
        } else if (string2.equals("=")) {
            score.setScorePoints(score2.getScorePoints());
        } else if (string2.equals("<")) {
            score.setScorePoints(Math.min(score.getScorePoints(), score2.getScorePoints()));
        } else if (string2.equals(">")) {
            score.setScorePoints(Math.max(score.getScorePoints(), score2.getScorePoints()));
        } else {
            if (!string2.equals("><")) {
                throw new CommandException("commands.scoreboard.players.operation.invalidOperation", string2);
            }
            int scorePoints = score.getScorePoints();
            score.setScorePoints(score2.getScorePoints());
            score2.setScorePoints(scorePoints);
        }
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.operation.success", new Object[0]);
    }

    @Override
    public String getCommandName() {
        return "scoreboard";
    }

    public ScoreObjective getObjective(String string, boolean bl) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScoreObjective scoreObjective = scoreboard.getObjective(string);
        if (scoreObjective == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", string);
        }
        if (bl && scoreObjective.getCriteria().isReadOnly()) {
            throw new CommandException("commands.scoreboard.objectiveReadOnly", string);
        }
        return scoreObjective;
    }

    public void resetPlayers(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String string = CommandBase.getEntityName(iCommandSender, stringArray[n++]);
        if (stringArray.length > n) {
            ScoreObjective scoreObjective = this.getObjective(stringArray[n++], false);
            scoreboard.removeObjectiveFromEntity(string, scoreObjective);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.resetscore.success", scoreObjective.getName(), string);
        } else {
            scoreboard.removeObjectiveFromEntity(string, null);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.reset.success", string);
        }
    }

    public void setTeamOption(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        ScorePlayerTeam scorePlayerTeam;
        if ((scorePlayerTeam = this.getTeam(stringArray[n++])) != null) {
            String string;
            if (!((string = stringArray[n++].toLowerCase()).equalsIgnoreCase("color") || string.equalsIgnoreCase("friendlyfire") || string.equalsIgnoreCase("seeFriendlyInvisibles") || string.equalsIgnoreCase("nametagVisibility") || string.equalsIgnoreCase("deathMessageVisibility"))) {
                throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
            }
            if (stringArray.length == 4) {
                if (string.equalsIgnoreCase("color")) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false)));
                }
                if (!string.equalsIgnoreCase("friendlyfire") && !string.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!string.equalsIgnoreCase("nametagVisibility") && !string.equalsIgnoreCase("deathMessageVisibility")) {
                        throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
                    }
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceString(Team.EnumVisible.getNames()));
                }
                throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }
            String string2 = stringArray[n];
            if (string.equalsIgnoreCase("color")) {
                EnumChatFormatting enumChatFormatting = EnumChatFormatting.getValueByName(string2);
                if (enumChatFormatting == null || enumChatFormatting.isFancyStyling()) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false)));
                }
                scorePlayerTeam.setChatFormat(enumChatFormatting);
                scorePlayerTeam.setNamePrefix(enumChatFormatting.toString());
                scorePlayerTeam.setNameSuffix(EnumChatFormatting.RESET.toString());
            } else if (string.equalsIgnoreCase("friendlyfire")) {
                if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceStringFromCollection(Arrays.asList("true", "false")));
                }
                scorePlayerTeam.setAllowFriendlyFire(string2.equalsIgnoreCase("true"));
            } else if (string.equalsIgnoreCase("seeFriendlyInvisibles")) {
                if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceStringFromCollection(Arrays.asList("true", "false")));
                }
                scorePlayerTeam.setSeeFriendlyInvisiblesEnabled(string2.equalsIgnoreCase("true"));
            } else if (string.equalsIgnoreCase("nametagVisibility")) {
                Team.EnumVisible enumVisible = Team.EnumVisible.byInternalName(string2);
                if (enumVisible == null) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceString(Team.EnumVisible.getNames()));
                }
                scorePlayerTeam.setNameTagVisibility(enumVisible);
            } else if (string.equalsIgnoreCase("deathMessageVisibility")) {
                Team.EnumVisible enumVisible = Team.EnumVisible.byInternalName(string2);
                if (enumVisible == null) {
                    throw new WrongUsageException("commands.scoreboard.teams.option.noValue", string, CommandBase.joinNiceString(Team.EnumVisible.getNames()));
                }
                scorePlayerTeam.setDeathMessageVisibility(enumVisible);
            }
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.option.success", string, scorePlayerTeam.getRegisteredName(), string2);
        }
    }

    public void emptyTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam scorePlayerTeam = this.getTeam(stringArray[n]);
        if (scorePlayerTeam != null) {
            ArrayList<String> arrayList = Lists.newArrayList(scorePlayerTeam.getMembershipCollection());
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, arrayList.size());
            if (arrayList.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", scorePlayerTeam.getRegisteredName());
            }
            for (String string : arrayList) {
                scoreboard.removePlayerFromTeam(string, scorePlayerTeam);
            }
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.empty.success", arrayList.size(), scorePlayerTeam.getRegisteredName());
        }
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
        long l2 = l << 32 | (long)n << 32 >>> 32;
        long l3 = l2 ^ 0x534203474C14L;
        int n2 = (int)(l3 >>> 32);
        int n3 = (int)(l3 << 32 >>> 48);
        int n4 = (int)(l3 << 48 >>> 48);
        if (!this.checkICommandSender(iCommandSender, n2, (short)n3, n4, stringArray)) {
            if (stringArray.length < 1) {
                throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
            }
            if (stringArray[0].equalsIgnoreCase("objectives")) {
                if (stringArray.length == 1) {
                    throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
                }
                if (stringArray[1].equalsIgnoreCase("list")) {
                    this.listObjectives(iCommandSender);
                } else if (stringArray[1].equalsIgnoreCase("add")) {
                    if (stringArray.length < 4) {
                        throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
                    }
                    this.addObjective(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("remove")) {
                    if (stringArray.length != 3) {
                        throw new WrongUsageException("commands.scoreboard.objectives.remove.usage", new Object[0]);
                    }
                    this.removeObjective(iCommandSender, stringArray[2]);
                } else {
                    if (!stringArray[1].equalsIgnoreCase("setdisplay")) {
                        throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
                    }
                    if (stringArray.length != 3 && stringArray.length != 4) {
                        throw new WrongUsageException("commands.scoreboard.objectives.setdisplay.usage", new Object[0]);
                    }
                    this.setObjectiveDisplay(iCommandSender, stringArray, 2);
                }
            } else if (stringArray[0].equalsIgnoreCase("players")) {
                if (stringArray.length == 1) {
                    throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
                }
                if (stringArray[1].equalsIgnoreCase("list")) {
                    if (stringArray.length > 3) {
                        throw new WrongUsageException("commands.scoreboard.players.list.usage", new Object[0]);
                    }
                    this.listPlayers(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("add")) {
                    if (stringArray.length < 5) {
                        throw new WrongUsageException("commands.scoreboard.players.add.usage", new Object[0]);
                    }
                    this.setPlayer(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("remove")) {
                    if (stringArray.length < 5) {
                        throw new WrongUsageException("commands.scoreboard.players.remove.usage", new Object[0]);
                    }
                    this.setPlayer(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("set")) {
                    if (stringArray.length < 5) {
                        throw new WrongUsageException("commands.scoreboard.players.set.usage", new Object[0]);
                    }
                    this.setPlayer(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("reset")) {
                    if (stringArray.length != 3 && stringArray.length != 4) {
                        throw new WrongUsageException("commands.scoreboard.players.reset.usage", new Object[0]);
                    }
                    this.resetPlayers(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("enable")) {
                    if (stringArray.length != 4) {
                        throw new WrongUsageException("commands.scoreboard.players.enable.usage", new Object[0]);
                    }
                    this.enableTrigger(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("test")) {
                    if (stringArray.length != 5 && stringArray.length != 6) {
                        throw new WrongUsageException("commands.scoreboard.players.test.usage", new Object[0]);
                    }
                    this.testPlayerScore(iCommandSender, stringArray, 2);
                } else {
                    if (!stringArray[1].equalsIgnoreCase("operation")) {
                        throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
                    }
                    if (stringArray.length != 7) {
                        throw new WrongUsageException("commands.scoreboard.players.operation.usage", new Object[0]);
                    }
                    this.performPlayerOperation(iCommandSender, stringArray, 2);
                }
            } else {
                if (!stringArray[0].equalsIgnoreCase("teams")) {
                    throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
                }
                if (stringArray.length == 1) {
                    throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
                }
                if (stringArray[1].equalsIgnoreCase("list")) {
                    if (stringArray.length > 3) {
                        throw new WrongUsageException("commands.scoreboard.teams.list.usage", new Object[0]);
                    }
                    this.listTeams(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("add")) {
                    if (stringArray.length < 3) {
                        throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
                    }
                    this.addTeam(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("remove")) {
                    if (stringArray.length != 3) {
                        throw new WrongUsageException("commands.scoreboard.teams.remove.usage", new Object[0]);
                    }
                    this.removeTeam(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("empty")) {
                    if (stringArray.length != 3) {
                        throw new WrongUsageException("commands.scoreboard.teams.empty.usage", new Object[0]);
                    }
                    this.emptyTeam(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("join")) {
                    if (!(stringArray.length >= 4 || stringArray.length == 3 && iCommandSender instanceof EntityPlayer)) {
                        throw new WrongUsageException("commands.scoreboard.teams.join.usage", new Object[0]);
                    }
                    this.joinTeam(iCommandSender, stringArray, 2);
                } else if (stringArray[1].equalsIgnoreCase("leave")) {
                    if (stringArray.length < 3 && !(iCommandSender instanceof EntityPlayer)) {
                        throw new WrongUsageException("commands.scoreboard.teams.leave.usage", new Object[0]);
                    }
                    this.leaveTeam(iCommandSender, stringArray, 2);
                } else {
                    if (!stringArray[1].equalsIgnoreCase("option")) {
                        throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
                    }
                    if (stringArray.length != 4 && stringArray.length != 5) {
                        throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
                    }
                    this.setTeamOption(iCommandSender, stringArray, 2);
                }
            }
        }
    }

    public void setObjectiveDisplay(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String string = stringArray[n++];
        int n2 = Scoreboard.getObjectiveDisplaySlotNumber(string);
        ScoreObjective scoreObjective = null;
        if (stringArray.length == 4) {
            scoreObjective = this.getObjective(stringArray[n], false);
        }
        if (n2 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", string);
        }
        scoreboard.setObjectiveInDisplaySlot(n2, scoreObjective);
        if (scoreObjective != null) {
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getObjectiveDisplaySlot(n2), scoreObjective.getName());
        } else {
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getObjectiveDisplaySlot(n2));
        }
    }

    public void removeTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam scorePlayerTeam = this.getTeam(stringArray[n]);
        if (scorePlayerTeam != null) {
            scoreboard.removeTeam(scorePlayerTeam);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.remove.success", scorePlayerTeam.getRegisteredName());
        }
    }

    public void listObjectives(ICommandSender iCommandSender) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        Collection<ScoreObjective> scoreObjectives = scoreboard.getScoreObjectives();
        if (scoreObjectives.size() <= 0) {
            throw new CommandException("commands.scoreboard.objectives.list.empty", new Object[0]);
        }
        ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.objectives.list.count", scoreObjectives.size());
        chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
        iCommandSender.addChatMessage(chatComponentTranslation);
        for (ScoreObjective scoreObjective : scoreObjectives) {
            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.objectives.list.entry", scoreObjective.getName(), scoreObjective.getDisplayName(), scoreObjective.getCriteria().getName()));
        }
    }

    public Scoreboard getScoreboard() {
        return MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
    }

    public void leaveTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        HashSet<Object> hashSet = Sets.newHashSet();
        HashSet<Object> hashSet2 = Sets.newHashSet();
        if (iCommandSender instanceof EntityPlayer && n == stringArray.length) {
            String name = CommandBase.getCommandSenderAsPlayer(iCommandSender).getName();
            if (scoreboard.removePlayerFromTeams(name)) {
                hashSet.add(name);
            } else {
                hashSet2.add(name);
            }
        } else {
            while (n < stringArray.length) {
                String string;
                if ((string = stringArray[n++]).startsWith("@")) {
                    for (Entity entity : CommandBase.getEntities(iCommandSender, string)) {
                        String string2 = CommandBase.getEntityName(iCommandSender, entity.getUUID().toString());
                        if (scoreboard.removePlayerFromTeams(string2)) {
                            hashSet.add(string2);
                            continue;
                        }
                        hashSet2.add(string2);
                    }
                    continue;
                }
                String string3 = CommandBase.getEntityName(iCommandSender, string);
                if (scoreboard.removePlayerFromTeams(string3)) {
                    hashSet.add(string3);
                    continue;
                }
                hashSet2.add(string3);
            }
        }
        if (!hashSet.isEmpty()) {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, hashSet.size());
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.leave.success", hashSet.size(), CommandBase.joinNiceString(hashSet.toArray(new String[hashSet.size()])));
        }
        if (!hashSet2.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", hashSet2.size(), CommandBase.joinNiceString(hashSet2.toArray(new String[hashSet2.size()])));
        }
    }

    public void removeObjective(ICommandSender iCommandSender, String string) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScoreObjective scoreObjective = this.getObjective(string, false);
        scoreboard.removeObjective(scoreObjective);
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.remove.success", string);
    }

    public void listPlayers(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if (stringArray.length > n) {
            String string = CommandBase.getEntityName(iCommandSender, stringArray[n]);
            Map<ScoreObjective, Score> map = scoreboard.getObjectivesForEntity(string);
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, map.size());
            if (map.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.player.empty", string);
            }
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.players.list.player.count", map.size(), string);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
            for (Score score : map.values()) {
                iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.players.list.player.entry", score.getScorePoints(), score.getObjective().getDisplayName(), score.getObjective().getName()));
            }
        } else {
            Collection<String> objectiveNames = scoreboard.getObjectiveNames();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, objectiveNames.size());
            if (objectiveNames.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.empty", new Object[0]);
            }
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.players.list.count", objectiveNames.size());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
            iCommandSender.addChatMessage(new ChatComponentText(CommandBase.joinNiceString(objectiveNames.toArray())));
        }
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.scoreboard.usage";
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("objectives", "players", "teams"));
        }
        if (stringArray[0].equalsIgnoreCase("objectives")) {
            if (stringArray.length == 2) {
                return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("list", "add", "remove", "setdisplay"));
            }
            if (stringArray[1].equalsIgnoreCase("add")) {
                if (stringArray.length == 4) {
                    Set<String> set = IScoreObjectiveCriteria.INSTANCES.keySet();
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, set);
                }
            } else if (stringArray[1].equalsIgnoreCase("remove")) {
                if (stringArray.length == 3) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(false));
                }
            } else if (stringArray[1].equalsIgnoreCase("setdisplay")) {
                if (stringArray.length == 3) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(Scoreboard.getDisplaySlotStrings()));
                }
                if (stringArray.length == 4) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(false));
                }
            }
        } else if (stringArray[0].equalsIgnoreCase("players")) {
            if (stringArray.length == 2) {
                return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("set", "add", "remove", "reset", "list", "enable", "test", "operation"));
            }
            if (!(stringArray[1].equalsIgnoreCase("set") || stringArray[1].equalsIgnoreCase("add") || stringArray[1].equalsIgnoreCase("remove") || stringArray[1].equalsIgnoreCase("reset"))) {
                if (stringArray[1].equalsIgnoreCase("enable")) {
                    if (stringArray.length == 3) {
                        return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
                    }
                    if (stringArray.length == 4) {
                        return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getTriggerObjectiveNames());
                    }
                } else if (!stringArray[1].equalsIgnoreCase("list") && !stringArray[1].equalsIgnoreCase("test")) {
                    if (stringArray[1].equalsIgnoreCase("operation")) {
                        if (stringArray.length == 3) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getScoreboard().getObjectiveNames());
                        }
                        if (stringArray.length == 4) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(true));
                        }
                        if (stringArray.length == 5) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><"));
                        }
                        if (stringArray.length == 6) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
                        }
                        if (stringArray.length == 7) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(false));
                        }
                    }
                } else {
                    if (stringArray.length == 3) {
                        return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getScoreboard().getObjectiveNames());
                    }
                    if (stringArray.length == 4 && stringArray[1].equalsIgnoreCase("test")) {
                        return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(false));
                    }
                }
            } else {
                if (stringArray.length == 3) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
                }
                if (stringArray.length == 4) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames(true));
                }
            }
        } else if (stringArray[0].equalsIgnoreCase("teams")) {
            if (stringArray.length == 2) {
                return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("add", "remove", "join", "leave", "empty", "list", "option"));
            }
            if (stringArray[1].equalsIgnoreCase("join")) {
                if (stringArray.length == 3) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getScoreboard().getTeamNames());
                }
                if (stringArray.length >= 4) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
                }
            } else {
                if (stringArray[1].equalsIgnoreCase("leave")) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()));
                }
                if (!(stringArray[1].equalsIgnoreCase("empty") || stringArray[1].equalsIgnoreCase("list") || stringArray[1].equalsIgnoreCase("remove"))) {
                    if (stringArray[1].equalsIgnoreCase("option")) {
                        if (stringArray.length == 3) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getScoreboard().getTeamNames());
                        }
                        if (stringArray.length == 4) {
                            return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility"));
                        }
                        if (stringArray.length == 5) {
                            if (stringArray[3].equalsIgnoreCase("color")) {
                                return CommandBase.getListOfStringsMatchingLastWord(stringArray, EnumChatFormatting.getValidValues(true, false));
                            }
                            if (stringArray[3].equalsIgnoreCase("nametagVisibility") || stringArray[3].equalsIgnoreCase("deathMessageVisibility")) {
                                return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(Team.EnumVisible.getNames()));
                            }
                            if (stringArray[3].equalsIgnoreCase("friendlyfire") || stringArray[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("true", "false"));
                            }
                        }
                    }
                } else if (stringArray.length == 3) {
                    return CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getScoreboard().getTeamNames());
                }
            }
        }
        return null;
    }

    public void setPlayer(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Object object;
        Object object2;
        int n2;
        String string;
        String string2 = stringArray[n - 1];
        int n3 = n;
        if ((string = CommandBase.getEntityName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", string, 40);
        }
        ScoreObjective scoreObjective = this.getObjective(stringArray[n++], true);
        int n4 = n2 = string2.equalsIgnoreCase("set") ? CommandBase.parseInt(stringArray[n++]) : CommandBase.parseInt(stringArray[n++], 0, Integer.MAX_VALUE);
        if (stringArray.length > n) {
            object2 = CommandBase.getEntity(iCommandSender, stringArray[n3], Entity.class);
            try {
                object = JsonToNBT.getTagFromJson(CommandBase.buildString(stringArray, n));
                NBTTagCompound nBTTagCompound = new NBTTagCompound();
                ((Entity)object2).writeToNBT(nBTTagCompound);
                if (!NBTUtil.areNBTEquals((NBTBase)object, nBTTagCompound, true)) {
                    throw new CommandException("commands.scoreboard.players.set.tagMismatch", string);
                }
            }
            catch (NBTException nBTException) {
                throw new CommandException("commands.scoreboard.players.set.tagError", nBTException.getMessage());
            }
        }
        object2 = this.getScoreboard();
        object = ((Scoreboard)object2).getValueFromObjective(string, scoreObjective);
        if (string2.equalsIgnoreCase("set")) {
            ((Score)object).setScorePoints(n2);
        } else if (string2.equalsIgnoreCase("add")) {
            ((Score)object).increseScore(n2);
        } else {
            ((Score)object).decreaseScore(n2);
        }
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.set.success", scoreObjective.getName(), string, ((Score)object).getScorePoints());
    }

    private boolean checkICommandSender(ICommandSender iCommandSender, int n, short s, int n2, String[] stringArray) throws CommandException {
        long l = ((long)n << 32 | (long)s << 48 >>> 32 | (long)n2 << 48 >>> 48) ^ 0x5D4C45804C9DL;
        long l2 = l ^ 0xE0E46C70089L;
        long l3 = l2 >>> 32;
        int n3 = (int)(l2 << 32 >>> 32);
        int n4 = -1;
        for (int i = 0; i < stringArray.length; ++i) {
            if (!this.isUsernameIndex(stringArray, i) || !"*".equals(stringArray[i])) continue;
            if (n4 >= 0) {
                throw new CommandException("commands.scoreboard.noMultiWildcard", new Object[0]);
            }
            n4 = i;
        }
        if (n4 < 0) {
            return false;
        }
        ArrayList<String> arrayList = Lists.newArrayList(this.getScoreboard().getObjectiveNames());
        String string = stringArray[n4];
        ArrayList<String> arrayList2 = Lists.newArrayList();
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            String string2;
            stringArray[n4] = string2 = (String)iterator.next();
            try {
                this.processCommand(iCommandSender, l3, n3, stringArray);
                arrayList2.add(string2);
            }
            catch (CommandException commandException) {
                ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(commandException.getMessage(), commandException.getErrorObjects());
                chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
                iCommandSender.addChatMessage(chatComponentTranslation);
            }
        }
        stringArray[n4] = string;
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, arrayList2.size());
        if (arrayList2.isEmpty()) {
            throw new WrongUsageException("commands.scoreboard.allMatchesFailed", new Object[0]);
        }
        return true;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return !stringArray[0].equalsIgnoreCase("players") ? stringArray[0].equalsIgnoreCase("teams") && n == 2 : (stringArray.length > 1 && stringArray[1].equalsIgnoreCase("operation") ? n == 2 || n == 5 : n == 2);
    }

    public void addTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        String string = stringArray[n++];
        Scoreboard scoreboard = this.getScoreboard();
        if (scoreboard.getTeam(string) != null) {
            throw new CommandException("commands.scoreboard.teams.add.alreadyExists", string);
        }
        if (string.length() > 16) {
            throw new SyntaxErrorException("commands.scoreboard.teams.add.tooLong", string, 16);
        }
        if (string.isEmpty()) {
            throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
        }
        if (stringArray.length > n) {
            String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, n, false).getUnformattedText();
            if (unformattedText.length() > 32) {
                throw new SyntaxErrorException("commands.scoreboard.teams.add.displayTooLong", unformattedText, 32);
            }
            if (!unformattedText.isEmpty()) {
                scoreboard.createTeam(string).setTeamName(unformattedText);
            } else {
                scoreboard.createTeam(string);
            }
        } else {
            scoreboard.createTeam(string);
        }
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.add.success", string);
    }

    public void enableTrigger(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        String string;
        Scoreboard scoreboard = this.getScoreboard();
        if ((string = CommandBase.getPlayerName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", string, 40);
        }
        ScoreObjective scoreObjective = this.getObjective(stringArray[n], false);
        if (scoreObjective.getCriteria() != IScoreObjectiveCriteria.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", scoreObjective.getName());
        }
        Score score = scoreboard.getValueFromObjective(string, scoreObjective);
        score.setLocked(false);
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.enable.success", scoreObjective.getName(), string);
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    public void addObjective(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        String string = stringArray[n++];
        String string2 = stringArray[n++];
        Scoreboard scoreboard = this.getScoreboard();
        IScoreObjectiveCriteria iScoreObjectiveCriteria = IScoreObjectiveCriteria.INSTANCES.get(string2);
        if (iScoreObjectiveCriteria == null) {
            throw new WrongUsageException("commands.scoreboard.objectives.add.wrongType", string2);
        }
        if (scoreboard.getObjective(string) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", string);
        }
        if (string.length() > 16) {
            throw new SyntaxErrorException("commands.scoreboard.objectives.add.tooLong", string, 16);
        }
        if (string.isEmpty()) {
            throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
        }
        if (stringArray.length > n) {
            String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, n, false).getUnformattedText();
            if (unformattedText.length() > 32) {
                throw new SyntaxErrorException("commands.scoreboard.objectives.add.displayTooLong", unformattedText, 32);
            }
            if (!unformattedText.isEmpty()) {
                scoreboard.addScoreObjective(string, iScoreObjectiveCriteria).setDisplayName(unformattedText);
            } else {
                scoreboard.addScoreObjective(string, iScoreObjectiveCriteria);
            }
        } else {
            scoreboard.addScoreObjective(string, iScoreObjectiveCriteria);
        }
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.objectives.add.success", string);
    }

    public void joinTeam(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        String string = stringArray[n++];
        HashSet<Object> hashSet = Sets.newHashSet();
        HashSet<Object> hashSet2 = Sets.newHashSet();
        if (iCommandSender instanceof EntityPlayer && n == stringArray.length) {
            String name = CommandBase.getCommandSenderAsPlayer(iCommandSender).getName();
            if (scoreboard.addPlayerToTeam(name, string)) {
                hashSet.add(name);
            } else {
                hashSet2.add(name);
            }
        } else {
            while (n < stringArray.length) {
                String string3;
                if ((string3 = stringArray[n++]).startsWith("@")) {
                    for (Entity entity : CommandBase.getEntities(iCommandSender, string3)) {
                        String string4 = CommandBase.getEntityName(iCommandSender, entity.getUUID().toString());
                        if (scoreboard.addPlayerToTeam(string4, string)) {
                            hashSet.add(string4);
                            continue;
                        }
                        hashSet2.add(string4);
                    }
                    continue;
                }
                String string5 = CommandBase.getEntityName(iCommandSender, string3);
                if (scoreboard.addPlayerToTeam(string5, string)) {
                    hashSet.add(string5);
                    continue;
                }
                hashSet2.add(string5);
            }
        }
        if (!hashSet.isEmpty()) {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, hashSet.size());
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.teams.join.success", hashSet.size(), string, CommandBase.joinNiceString(hashSet.toArray(new String[hashSet.size()])));
        }
        if (!hashSet2.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", hashSet2.size(), string, CommandBase.joinNiceString(hashSet2.toArray(new String[hashSet2.size()])));
        }
    }

    public List<String> getTriggerObjectiveNames() {
        Collection<ScoreObjective> scoreObjectives = this.getScoreboard().getScoreObjectives();
        ArrayList<String> arrayList = Lists.newArrayList();
        for (ScoreObjective scoreObjective : scoreObjectives) {
            if (scoreObjective.getCriteria() != IScoreObjectiveCriteria.TRIGGER) continue;
            arrayList.add(scoreObjective.getName());
        }
        return arrayList;
    }

    public ScorePlayerTeam getTeam(String string) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        ScorePlayerTeam scorePlayerTeam = scoreboard.getTeam(string);
        if (scorePlayerTeam == null) {
            throw new CommandException("commands.scoreboard.teamNotFound", string);
        }
        return scorePlayerTeam;
    }

    public void testPlayerScore(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        ScoreObjective scoreObjective;
        String string;
        Scoreboard scoreboard = this.getScoreboard();
        if ((string = CommandBase.getEntityName(iCommandSender, stringArray[n++])).length() > 40) {
            throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", string, 40);
        }
        if (!scoreboard.entityHasObjective(string, scoreObjective = this.getObjective(stringArray[n++], false))) {
            throw new CommandException("commands.scoreboard.players.test.notFound", scoreObjective.getName(), string);
        }
        int n2 = stringArray[n].equals("*") ? Integer.MIN_VALUE : CommandBase.parseInt(stringArray[n]);
        int n3 = ++n < stringArray.length && !stringArray[n].equals("*") ? CommandBase.parseInt(stringArray[n], n2, Integer.MAX_VALUE) : Integer.MAX_VALUE;
        Score score = scoreboard.getValueFromObjective(string, scoreObjective);
        if (score.getScorePoints() < n2 || score.getScorePoints() > n3) {
            throw new CommandException("commands.scoreboard.players.test.failed", score.getScorePoints(), n2, n3);
        }
        CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.scoreboard.players.test.success", score.getScorePoints(), n2, n3);
    }

    public void listTeams(ICommandSender iCommandSender, String[] stringArray, int n) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard();
        if (stringArray.length > n) {
            ScorePlayerTeam scorePlayerTeam = this.getTeam(stringArray[n]);
            if (scorePlayerTeam == null) {
                return;
            }
            Collection<String> membershipCollection = scorePlayerTeam.getMembershipCollection();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, membershipCollection.size());
            if (membershipCollection.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.player.empty", scorePlayerTeam.getRegisteredName());
            }
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.teams.list.player.count", membershipCollection.size(), scorePlayerTeam.getRegisteredName());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
            iCommandSender.addChatMessage(new ChatComponentText(CommandBase.joinNiceString(membershipCollection.toArray())));
        } else {
            Collection<ScorePlayerTeam> teams = scoreboard.getTeams();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, teams.size());
            if (teams.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.empty", new Object[0]);
            }
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.scoreboard.teams.list.count", teams.size());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
            for (ScorePlayerTeam scorePlayerTeam : teams) {
                iCommandSender.addChatMessage(new ChatComponentTranslation("commands.scoreboard.teams.list.entry", scorePlayerTeam.getRegisteredName(), scorePlayerTeam.getTeamName(), scorePlayerTeam.getMembershipCollection().size()));
            }
        }
    }

    public List<String> getObjectiveNames(boolean bl) {
        Collection<ScoreObjective> scoreObjectives = this.getScoreboard().getScoreObjectives();
        ArrayList<String> arrayList = Lists.newArrayList();
        for (ScoreObjective scoreObjective : scoreObjectives) {
            if (bl && scoreObjective.getCriteria().isReadOnly()) continue;
            arrayList.add(scoreObjective.getName());
        }
        return arrayList;
    }
}

