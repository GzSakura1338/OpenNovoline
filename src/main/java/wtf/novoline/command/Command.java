package wtf.novoline.command;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.chat.EmptyChatComponent;
import wtf.novoline.utils.chat.UsageMessage;
import wtf.novoline.utils.chat.ClientMessage;
import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.utils.lazy.Lazy;
import cc.novoline.misc.Helper56;
import wtf.novoline.Novoline;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.utils.notification.NotificationType;

public abstract class Command extends CommandBase {
   public static final ClientMessage BASE_SUB34 = ClientMessage.createClientMessage("Novoline", EnumChatFormatting.LIGHT_PURPLE)
      .computeClientMessage(" » ", EnumChatFormatting.GRAY);
   public static final IChatComponent I_CHAT_COMPONENT = new ChatComponentText("");
   public Lazy<Minecraft> lazy = Lazy.simple(Minecraft::getMinecraft);
   public final List<String> list;
   public final String text2;
   private static Helper56[] helper56Array;
   public final Lazy<EntityPlayerSP> lazy2 = Lazy.simple(() -> this.lazy.get().thePlayer);
   public final String text3;
   public final Novoline novoline;

   public void handleClientMessage(@Nullable ClientMessage clientMessage, boolean flag) {
      EntityPlayerSP entityPlayerSP = this.lazy2.get();
      Object object;
      if (clientMessage != null) {
         if (flag) {
            object = clientMessage.computeClientMessage(BASE_SUB34);
         } else {
            object = clientMessage;
         }
      } else {
         object = I_CHAT_COMPONENT;
      }

      entityPlayerSP.printChatMessage((IChatComponent)object);
   }

   public void printChat(@Nullable String string) {
      this.setClientMessage(ClientMessage.createClientMessage(string));
   }

   public void setPacket(Packet packet) {
      this.lazy.get().getNetHandler().addToSendQueueUnregistered(packet);
   }

   @Override
   public final void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      long l2 = l << 32 | (long)n << 32 >>> 32;
      int n2 = (int)((l2 ^ 4046879720664L) >>> 48);
      long l3 = (l2 ^ 4046879720664L) << 16 >>> 16;

      try {
         this.execute((char)n2, l3, stringArray);
      } catch (CommandException commandException) {
         this.getLogger().warn(commandException);
         throw commandException;
      } catch (Throwable throwable) {
         this.getLogger().warn(throwable);
         throwable.printStackTrace();
         throw new CommandException("Unexpected error occurred while executing command", throwable);
      }
   }

   public double parseDoubleArgument(String string) throws NumberInvalidException {
      try {
         return Double.parseDouble(string);
      } catch (NumberFormatException numberFormatException) {
         throw new NumberInvalidException(string + " is not a valid number");
      }
   }

   public void notify(@NotNull String string, int n, @Nullable NotificationType notificationType) {
      Novoline.getInstance().getNotificationManager().show(string, n, notificationType);
   }

   public Logger getLogger() {
      return Novoline.getLogger();
   }

   public Command(@NotNull Novoline novoline, @NotNull String text3, @Nullable String text2, @Nullable String string) {
      this(novoline, text3, text2, string != null ? Collections.singleton(string) : null);
   }

   @Override
   public final int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public final boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
      return true;
   }

   public void notifyError(@NotNull String string) {
      this.notifyError(string, 2000);
   }

   @Nullable
   public List<String> tabComplete(String[] stringArray) {
      return null;
   }

   static {
      handleHelper56Array(null);
   }

   public void setClientMessage(@Nullable ClientMessage clientMessage) {
      this.handleClientMessage(clientMessage, false);
   }

   public static void handleHelper56Array(Helper56[] helper56Array2) {
      helper56Array = helper56Array2;
   }

   public void printChat(@Nullable String string, boolean flag) {
      this.handleClientMessage(ClientMessage.createClientMessage(string), flag);
   }

   public void notify(@NotNull String string, @Nullable NotificationType notificationType) {
      this.notify(string, 2000, notificationType);
   }

   public List<String> filterByPrefix(@NotNull Stream<String> stream, @NotNull String string, boolean flag) {
      if (flag) {
         String string2 = string.toLowerCase(Locale.ROOT);
         return (List<String>)stream.map(string3 -> string3.toLowerCase(Locale.ROOT))
            .filter(string4 -> string4.startsWith(string2))
            .collect(Collectors.toCollection(ObjectArrayList::new));
      } else {
         return (List<String>)stream.filter(string5 -> string5.startsWith(string)).collect(Collectors.toCollection(ObjectArrayList::new));
      }
   }

   public void notifyInfo(@NotNull String string) {
      this.notify(string, 2000, NotificationType.INFO);
   }

   public void notifyWarning(@NotNull String string) {
      this.notifyWarning(string, 2000);
   }

   public void notifyError(@NotNull String string, int n) {
      this.notify(string, n, NotificationType.ERROR);
   }

   public List<String> filterByPrefix(@NotNull Collection<String> collection, @NotNull String string, boolean flag) {
      return this.filterByPrefix(collection.stream(), string, flag);
   }

   public void clearMessage() {
      this.lazy2.get().printChatMessage(EmptyChatComponent.createEmptyChatComponent());
   }

   public void printDetail(@NotNull String string, @NotNull String string2) {
      this.setClientMessage(DetailLine.createDetailLine(string, string2));
   }

   public void notifyWarning(@NotNull String string, int n) {
      this.notify(string, n, NotificationType.WARNING);
   }

   public void notify(@NotNull String string, @NotNull String string2, int n, NotificationType notificationType) {
      this.novoline.getNotificationManager().show(string, string2, n, notificationType);
   }

   public Command(@NotNull Novoline novoline, @NotNull String text3) {
      this(novoline, text3, null, (Iterable<String>)null);
   }

   public int parseIntArgument(String string) throws NumberInvalidException {
      try {
         return Integer.parseInt(string);
      } catch (NumberFormatException numberFormatException) {
         throw new NumberInvalidException(string + " is not a valid number");
      }
   }

   public Lazy<Minecraft> getLazy() {
      return this.lazy;
   }

   @Override
   public final String getCommandName() {
      return this.text3;
   }

   public Command(@NotNull Novoline novoline, @NotNull String text3, @Nullable String string) {
      this(novoline, text3, null, string != null ? Collections.singleton(string) : null);
   }

   @Override
   public final List<String> getCommandAliases() {
      return this.list;
   }

   public Novoline getNovoline() {
      return this.novoline;
   }

   @Nullable
   @Override
   public final String getCommandUsage(ICommandSender iCommandSender) {
      return null;
   }

   public void printChat(@Nullable String string, @NotNull EnumChatFormatting enumChatFormatting) {
      ClientMessage clientMessage = ClientMessage.createClientMessage(string);
      clientMessage.computeIChatComponent(enumChatFormatting);
      this.setClientMessage(clientMessage);
   }

   public void notifyInfo(@NotNull String string, int n) {
      this.notify(string, n, NotificationType.INFO);
   }

   @Nullable
   @Override
   public final List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return this.tabComplete(stringArray);
   }

   public Command(@NotNull Novoline novoline, @NotNull String text3, @Nullable Iterable<String> iterable) {
      this(novoline, text3, null, iterable);
   }

   public Command(@NotNull Novoline novoline, @NotNull String text3, @Nullable String text2, @Nullable Iterable<String> iterable) {
      this.novoline = novoline;
      this.text3 = text3;
      this.text2 = text2;
      this.list = (List<String>)(iterable != null ? Lists.<String>newArrayList(iterable) : Collections.emptyList());
   }

   public abstract void execute(char c, long l, String[] stringArray) throws CommandException, IOException;

   @Override
   public final boolean isUsernameIndex(String[] stringArray, int n) {
      return false;
   }

   public void printUsage(@NotNull String string, @NotNull String string2, @NotNull DetailLine... detailLineArray) {
      this.handleClientMessage(UsageMessage.createUsageMessage(string, string2, detailLineArray), true);
   }

   public void setValue(@Nullable Object object) {
      this.printChat(object != null ? object.toString() : null);
   }
}
