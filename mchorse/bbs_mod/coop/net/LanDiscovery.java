package mchorse.bbs_mod.coop.net;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class LanDiscovery {
   public static final int DISCOVERY_PORT = 25584;
   private static final LanDiscovery INSTANCE = new LanDiscovery();
   private final Map<String, LanDiscovery.LanSessionInfo> discovered = new ConcurrentHashMap<>();
   private Thread announcerThread;
   private Thread listenerThread;
   private volatile boolean announcing = false;
   private volatile boolean listening = false;

   private LanDiscovery() {
   }

   public static LanDiscovery getInstance() {
      return INSTANCE;
   }

   public synchronized void startAnnouncing(String var1, int var2, int var3) {
      this.stopAnnouncing();
      this.announcing = true;
      this.announcerThread = new Thread(() -> {
         try (DatagramSocket var4 = new DatagramSocket()) {
            var4.setBroadcast(true);
            InetAddress var5 = InetAddress.getByName("255.255.255.255");

            while (this.announcing) {
               JsonObject var6 = new JsonObject();
               var6.addProperty("studio", "BBS_COOP");
               var6.addProperty("hostName", var1);
               var6.addProperty("port", var2);
               var6.addProperty("crewCount", var3);
               byte[] var7 = var6.toString().getBytes(StandardCharsets.UTF_8);
               DatagramPacket var8 = new DatagramPacket(var7, var7.length, var5, 25584);
               var4.send(var8);
               Thread.sleep(2000L);
            }
         } catch (Exception var11) {
         }
      }, "BBS-CoOp-LanAnnouncer");
      this.announcerThread.setDaemon(true);
      this.announcerThread.start();
   }

   public synchronized void stopAnnouncing() {
      this.announcing = false;
      if (this.announcerThread != null) {
         this.announcerThread.interrupt();
         this.announcerThread = null;
      }
   }

   public synchronized void startListening() {
      if (!this.listening) {
         this.listening = true;
         this.listenerThread = new Thread(() -> {
            try (DatagramSocket var1 = new DatagramSocket(25584)) {
               var1.setBroadcast(true);
               byte[] var2 = new byte[1024];

               while (this.listening) {
                  DatagramPacket var3 = new DatagramPacket(var2, var2.length);
                  var1.receive(var3);
                  String var4 = new String(var3.getData(), var3.getOffset(), var3.getLength(), StandardCharsets.UTF_8);

                  try {
                     JsonObject var5 = JsonParser.parseString(var4).getAsJsonObject();
                     if (var5.has("studio") && "BBS_COOP".equals(var5.get("studio").getAsString())) {
                        String var6 = var5.has("hostName") ? var5.get("hostName").getAsString() : "Host";
                        int var7 = var5.has("port") ? var5.get("port").getAsInt() : 25585;
                        int var8 = var5.has("crewCount") ? var5.get("crewCount").getAsInt() : 1;
                        String var9 = var3.getAddress().getHostAddress();
                        String var10 = var9 + ":" + var7;
                        this.discovered.put(var10, new LanDiscovery.LanSessionInfo(var9, var7, var6, var8));
                     }
                  } catch (Exception var12) {
                  }
               }
            } catch (Exception var14) {
            }
         }, "BBS-CoOp-LanListener");
         this.listenerThread.setDaemon(true);
         this.listenerThread.start();
      }
   }

   public synchronized void stopListening() {
      this.listening = false;
      if (this.listenerThread != null) {
         this.listenerThread.interrupt();
         this.listenerThread = null;
      }
   }

   public List<LanDiscovery.LanSessionInfo> getActiveSessions() {
      ArrayList var1 = new ArrayList();
      long var2 = System.currentTimeMillis();

      for (Entry var5 : this.discovered.entrySet()) {
         if (var2 - ((LanDiscovery.LanSessionInfo)var5.getValue()).lastSeenMs <= 6000L) {
            var1.add((LanDiscovery.LanSessionInfo)var5.getValue());
         } else {
            this.discovered.remove(var5.getKey());
         }
      }

      return Collections.unmodifiableList(var1);
   }

   public static class LanSessionInfo {
      public final String address;
      public final int port;
      public final String hostName;
      public final int crewCount;
      public final long lastSeenMs;

      public LanSessionInfo(String var1, int var2, String var3, int var4) {
         this.address = var1;
         this.port = var2;
         this.hostName = var3;
         this.crewCount = var4;
         this.lastSeenMs = System.currentTimeMillis();
      }

      public boolean isExpired() {
         return System.currentTimeMillis() - this.lastSeenMs > 6000L;
      }
   }
}
