/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.profiler;

import com.google.common.collect.Maps;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.util.HttpUtil;

public class PlayerUsageSnooper {
    private final long minecraftStartTimeMillis;
    private final Map<String, Object> clientStats;
    private final IPlayerUsage playerStatsCollector;
    private final Object syncLock;
    private final Map<String, Object> snooperStats = Maps.newHashMap();
    private final Timer threadTrigger;
    private int selfCounter;
    private final String uniqueID;
    private boolean running;
    private final URL serverUrl;

    public static Map clientStatsOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.clientStats;
    }

    public static IPlayerUsage playerStatsCollectorOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.playerStatsCollector;
    }

    public String getUniqueID() {
        return this.uniqueID;
    }

    public static int calculateNumber(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.selfCounter++;
    }

    public void addMemoryStatsToSnooper() {
        this.addStatToSnooper("memory_total", Runtime.getRuntime().totalMemory());
        this.addStatToSnooper("memory_max", Runtime.getRuntime().maxMemory());
        this.addStatToSnooper("memory_free", Runtime.getRuntime().freeMemory());
        this.addStatToSnooper("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.playerStatsCollector.addServerStatsToSnooper(this);
    }

    public long getMinecraftStartTimeMillis() {
        return this.minecraftStartTimeMillis;
    }

    public static Object syncLockOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.syncLock;
    }

    public static URL serverUrlOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.serverUrl;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Map<String, String> getCurrentStats() {
        LinkedHashMap<String, String> linkedHashMap = Maps.newLinkedHashMap();
        Object object = this.syncLock;
        synchronized (object) {
            this.addMemoryStatsToSnooper();
            for (Map.Entry<String, Object> entry : this.snooperStats.entrySet()) {
                linkedHashMap.put(entry.getKey(), entry.getValue().toString());
            }
            for (Map.Entry<String, Object> entry : this.clientStats.entrySet()) {
                linkedHashMap.put(entry.getKey(), entry.getValue().toString());
            }
            return linkedHashMap;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void addStatToSnooper(String string, Object object) {
        Object object2 = this.syncLock;
        synchronized (object2) {
            this.snooperStats.put(string, object);
        }
    }

    private void addOSData() {
        this.run();
        this.addClientStat("snooper_token", this.uniqueID);
        this.addStatToSnooper("snooper_token", this.uniqueID);
        this.addStatToSnooper("os_name", System.getProperty("os.name"));
        this.addStatToSnooper("os_version", System.getProperty("os.version"));
        this.addStatToSnooper("os_architecture", System.getProperty("os.arch"));
        this.addStatToSnooper("java_version", System.getProperty("java.version"));
        this.addClientStat("version", "1.8.8");
        this.playerStatsCollector.addServerTypeToSnooper(this);
    }

    public static int selfCounterOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.selfCounter;
    }

    public void startSnooper() {
        if (!this.running) {
            this.running = true;
            this.addOSData();
            this.threadTrigger.schedule(new TimerTask(){

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 */
                @Override
                public void run() {
                    if (PlayerUsageSnooper.playerStatsCollectorOf(PlayerUsageSnooper.this).isSnooperEnabled()) {
                        HashMap<String, Object> hashMap;
                        Object object = PlayerUsageSnooper.syncLockOf(PlayerUsageSnooper.this);
                        synchronized (object) {
                            hashMap = Maps.newHashMap(PlayerUsageSnooper.clientStatsOf(PlayerUsageSnooper.this));
                            if (PlayerUsageSnooper.selfCounterOf(PlayerUsageSnooper.this) == 0) {
                                hashMap.putAll(PlayerUsageSnooper.snooperStatsOf(PlayerUsageSnooper.this));
                            }
                            hashMap.put("snooper_count", PlayerUsageSnooper.calculateNumber(PlayerUsageSnooper.this));
                            hashMap.put("snooper_token", PlayerUsageSnooper.uniqueIDOf(PlayerUsageSnooper.this));
                        }
                        HttpUtil.createText(PlayerUsageSnooper.serverUrlOf(PlayerUsageSnooper.this), hashMap);
                    }
                }
            }, 0L, 900000L);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void addClientStat(String string, Object object) {
        Object object2 = this.syncLock;
        synchronized (object2) {
            this.clientStats.put(string, object);
        }
    }

    private void run() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        List<String> inputArguments = runtimeMXBean.getInputArguments();
        int n = 0;
        for (String string : inputArguments) {
            if (!string.startsWith("-X")) continue;
            this.addClientStat("jvm_arg[" + n++ + "]", string);
        }
        this.addClientStat("jvm_args", n);
    }

    public static String uniqueIDOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.uniqueID;
    }

    public PlayerUsageSnooper(String string, IPlayerUsage playerStatsCollector, long minecraftStartTimeMillis) {
        this.clientStats = Maps.newHashMap();
        this.uniqueID = UUID.randomUUID().toString();
        this.threadTrigger = new Timer("Snooper Timer", true);
        this.syncLock = new Object();
        try {
            this.serverUrl = new URL("http://snoop.minecraft.net/" + string + "?version=" + 2);
        }
        catch (MalformedURLException malformedURLException) {
            throw new IllegalArgumentException();
        }
        this.playerStatsCollector = playerStatsCollector;
        this.minecraftStartTimeMillis = minecraftStartTimeMillis;
    }

    public boolean isSnooperRunning() {
        return this.running;
    }

    public static Map snooperStatsOf(PlayerUsageSnooper playerUsageSnooper) {
        return playerUsageSnooper.snooperStats;
    }

    public void stopSnooper() {
        this.threadTrigger.cancel();
    }
}

