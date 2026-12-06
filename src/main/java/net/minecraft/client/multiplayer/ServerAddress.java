package net.minecraft.client.multiplayer;


import java.net.IDN;
import java.util.Hashtable;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;

public class ServerAddress {
   private final String ipAddress;
   private final int serverPort;

   public int getPort() {
      return this.serverPort;
   }

   private static int parseIntWithDefault(String string, int n) {
      try {
         return Integer.parseInt(string.trim());
      } catch (Exception exception) {
         return n;
      }
   }

   private ServerAddress(String ipAddress, int serverPort) {
      this.ipAddress = ipAddress;
      this.serverPort = serverPort;
   }

   public static ServerAddress fromString(String string) {
      if (string == null) {
         return null;
      } else {
         String[] stringArray = string.split(":");
         if (string.startsWith("[")) {
            int n = string.indexOf("]");
            if (n > 0) {
               String string2 = string.substring(1, n);
               String string3 = string.substring(n + 1).trim();
               if (string3.startsWith(":") && !string3.isEmpty()) {
                  string3 = string3.substring(1);
                  stringArray = new String[]{string2, string3};
               } else {
                  stringArray = new String[]{string2};
               }
            }
         }

         if (stringArray.length > 2) {
            stringArray = new String[]{string};
         }

         String string4 = stringArray[0];
         int n2 = stringArray.length > 1 ? parseIntWithDefault(stringArray[1], 25565) : 25565;
         if (n2 == 25565) {
            String[] stringArray2 = getServerAddress(string4);
            string4 = stringArray2[0];
            n2 = parseIntWithDefault(stringArray2[1], 25565);
         }

         return new ServerAddress(string4, n2);
      }
   }

   public String getIP() {
      return IDN.toASCII(this.ipAddress);
   }

   private static String[] getServerAddress(String string) {
      try {
         Class.forName("com.sun.jndi.dns.DnsContextFactory");
         Hashtable hashtable = new Hashtable();
         hashtable.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
         hashtable.put("java.naming.provider.url", "dns:");
         hashtable.put("com.sun.jndi.dns.timeout.retries", "1");
         InitialDirContext initialDirContext = new InitialDirContext(hashtable);
         Attributes attributes = initialDirContext.getAttributes("_minecraft._tcp." + string, new String[]{"SRV"});
         String[] stringArray = attributes.get("srv").get().toString().split(" ", 4);
         return new String[]{stringArray[3], stringArray[2]};
      } catch (Throwable throwable) {
         return new String[]{string, Integer.toString(25565)};
      }
   }
}
