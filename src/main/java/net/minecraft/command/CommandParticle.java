/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import wtf.novoline.utils.Vec3d;
import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class CommandParticle
extends CommandBase {
    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.particle.usage";
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(EnumParticleTypes.getParticleNames())) : (stringArray.length > 1 && stringArray.length <= 4 ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos) : (stringArray.length == 10 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("normal", "force")) : null));
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
        World world;
        if (stringArray.length < 8) {
            throw new WrongUsageException("commands.particle.usage", new Object[0]);
        }
        boolean bl = false;
        EnumParticleTypes enumParticleTypes = null;
        for (EnumParticleTypes enumParticleTypes2 : EnumParticleTypes.values()) {
            if (enumParticleTypes2.hasArguments()) {
                if (!stringArray[0].startsWith(enumParticleTypes2.getParticleName())) continue;
                bl = true;
                enumParticleTypes = enumParticleTypes2;
                break;
            }
            if (!stringArray[0].equals(enumParticleTypes2.getParticleName())) continue;
            bl = true;
            enumParticleTypes = enumParticleTypes2;
            break;
        }
        if (!bl) {
            throw new CommandException("commands.particle.notFound", stringArray[0]);
        }
        String string = stringArray[0];
        Vec3d helper19 = iCommandSender.getPositionVector();
        double d = (float)CommandBase.parseDouble(helper19.doubleValue, stringArray[1], true);
        double d2 = (float)CommandBase.parseDouble(helper19.doubleValue3, stringArray[2], true);
        double d3 = (float)CommandBase.parseDouble(helper19.doubleValue2, stringArray[3], true);
        double d4 = (float)CommandBase.parseDouble(stringArray[4]);
        double d5 = (float)CommandBase.parseDouble(stringArray[5]);
        double d6 = (float)CommandBase.parseDouble(stringArray[6]);
        double d7 = (float)CommandBase.parseDouble(stringArray[7]);
        int n2 = 0;
        if (stringArray.length > 8) {
            n2 = CommandBase.parseInt(stringArray[8], 0, Integer.MAX_VALUE);
        }
        boolean bl2 = false;
        if (stringArray.length > 9 && "force".equals(stringArray[9])) {
            bl2 = true;
        }
        if ((world = iCommandSender.getEntityWorld()) instanceof WorldServer) {
            WorldServer worldServer = (WorldServer)world;
            int[] nArray = new int[enumParticleTypes.getArgumentCount()];
            if (enumParticleTypes.hasArguments()) {
                String[] stringArray2 = stringArray[0].split("_", 3);
                int n3 = 1;
                while (true) {
                    try {
                        if (n3 >= stringArray2.length) break;
                        try {
                            nArray[n3 - 1] = Integer.parseInt(stringArray2[n3]);
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw new CommandException("commands.particle.notFound", stringArray[0]);
                        }
                    }
                    catch (CommandException commandException) {
                        throw CommandParticle.createException(commandException);
                    }
                    ++n3;
                }
            }
            worldServer.spawnParticle(enumParticleTypes, bl2, d, d2, d3, n2, d4, d5, d6, d7, nArray);
            CommandBase.notifyOperators(iCommandSender, (ICommand)this, "commands.particle.success", string, Math.max(n2, 1));
        }
    }

    private static <T extends Exception> T createException(T exception) {
        return exception;
    }

    @Override
    public String getCommandName() {
        return "particle";
    }
}

