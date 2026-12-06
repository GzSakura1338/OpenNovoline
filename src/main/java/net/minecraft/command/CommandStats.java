/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class CommandStats
extends CommandBase {
    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    public List<String> getObjectiveNames() {
        Collection<ScoreObjective> scoreObjectives = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard().getScoreObjectives();
        ArrayList<String> arrayList = Lists.newArrayList();
        for (ScoreObjective scoreObjective : scoreObjectives) {
            if (scoreObjective.getCriteria().isReadOnly()) continue;
            arrayList.add(scoreObjective.getName());
        }
        return arrayList;
    }

    public String[] getEntityNames() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
        CommandResultStats commandResultStats;
        Object object;
        Object object2;
        CommandResultStats.Type type;
        int n2;
        boolean bl;
        if (stringArray.length < 1) {
            throw new WrongUsageException("commands.stats.usage", new Object[0]);
        }
        if (stringArray[0].equals("entity")) {
            bl = false;
        } else {
            if (!stringArray[0].equals("block")) {
                throw new WrongUsageException("commands.stats.usage", new Object[0]);
            }
            bl = true;
        }
        if (bl) {
            if (stringArray.length < 5) {
                throw new WrongUsageException("commands.stats.block.usage", new Object[0]);
            }
            n2 = 4;
        } else {
            if (stringArray.length < 3) {
                throw new WrongUsageException("commands.stats.entity.usage", new Object[0]);
            }
            n2 = 2;
        }
        String string = stringArray[n2++];
        if ("set".equals(string)) {
            if (stringArray.length < n2 + 3) {
                if (n2 == 5) {
                    throw new WrongUsageException("commands.stats.block.set.usage", new Object[0]);
                }
                throw new WrongUsageException("commands.stats.entity.set.usage", new Object[0]);
            }
        } else {
            if (!"clear".equals(string)) {
                throw new WrongUsageException("commands.stats.usage", new Object[0]);
            }
            if (stringArray.length < n2 + 1) {
                if (n2 == 5) {
                    throw new WrongUsageException("commands.stats.block.clear.usage", new Object[0]);
                }
                throw new WrongUsageException("commands.stats.entity.clear.usage", new Object[0]);
            }
        }
        if ((type = CommandResultStats.Type.getTypeByName(stringArray[n2++])) == null) {
            throw new CommandException("commands.stats.failed", new Object[0]);
        }
        World entityWorld = iCommandSender.getEntityWorld();
        if (bl) {
            object2 = CommandBase.parseBlockPos(iCommandSender, stringArray, 1, false);
            object = entityWorld.getTileEntity((BlockPos)object2);
            if (object == null) {
                throw new CommandException("commands.stats.noCompatibleBlock", ((Vec3i)object2).getX(), ((Vec3i)object2).getY(), ((Vec3i)object2).getZ());
            }
            if (object instanceof TileEntityCommandBlock) {
                commandResultStats = ((TileEntityCommandBlock)object).getCommandResultStats();
            } else {
                if (!(object instanceof TileEntitySign)) {
                    throw new CommandException("commands.stats.noCompatibleBlock", ((Vec3i)object2).getX(), ((Vec3i)object2).getY(), ((Vec3i)object2).getZ());
                }
                commandResultStats = ((TileEntitySign)object).getStats();
            }
        } else {
            object2 = CommandBase.getEntity(iCommandSender, stringArray[1], Entity.class);
            commandResultStats = ((Entity)object2).getCommandStats();
        }
        if ("set".equals(string)) {
            object2 = stringArray[n2++];
            object = stringArray[n2];
            if (((String)object2).isEmpty() || ((String)object).isEmpty()) {
                throw new CommandException("commands.stats.failed", new Object[0]);
            }
            CommandResultStats.setScoreBoardStat(commandResultStats, type, (String)object2, (String)object);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.stats.success", type.getTypeName(), object, object2);
        } else if ("clear".equals(string)) {
            CommandResultStats.setScoreBoardStat(commandResultStats, type, null, null);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.stats.cleared", type.getTypeName());
        }
        if (bl) {
            object2 = CommandBase.parseBlockPos(iCommandSender, stringArray, 1, false);
            object = entityWorld.getTileEntity((BlockPos)object2);
            ((TileEntity)object).markDirty();
        }
    }

    @Override
    public String getCommandName() {
        return "stats";
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("entity", "block")) : (stringArray.length == 2 && stringArray[0].equals("entity") ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getEntityNames())) : (stringArray.length >= 2 && stringArray.length <= 4 && stringArray[0].equals("block") ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos) : (!(stringArray.length == 3 && stringArray[0].equals("entity") || stringArray.length == 5 && stringArray[0].equals("block")) ? (!(stringArray.length == 4 && stringArray[0].equals("entity") || stringArray.length == 6 && stringArray[0].equals("block")) ? (!(stringArray.length == 6 && stringArray[0].equals("entity") || stringArray.length == 8 && stringArray[0].equals("block")) ? null : CommandBase.getListOfStringsMatchingLastWord(stringArray, this.getObjectiveNames())) : CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(CommandResultStats.Type.getTypeNames()))) : CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("set", "clear")))));
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return stringArray.length > 0 && stringArray[0].equals("entity") && n == 1;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.stats.usage";
    }
}

