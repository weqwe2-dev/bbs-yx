package mchorse.bbs_mod.coop.net;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class P2PRelayManager {
   private static final P2PRelayManager INSTANCE = new P2PRelayManager();
   private String publicAddress = "127.0.0.1";
   private int publicPort = 25585;
   private boolean activeRelay = false;

   private P2PRelayManager() {
   }

   public static P2PRelayManager getInstance() {
      return INSTANCE;
   }

   public String getActivePublicAddress() {
      return this.publicAddress;
   }

   public int getActivePort() {
      return this.publicPort;
   }

   public boolean hasActiveRelay() {
      return this.activeRelay;
   }

   public synchronized void openAutoRelay(int var1, Consumer<String> var2) {
      this.publicPort = var1;
      this.activeRelay = false;
      new Thread(() -> {
         String var3 = tryResolvePublicIp();
         if (var3 != null && !var3.isEmpty()) {
            this.publicAddress = var3;
            this.activeRelay = true;
         } else {
            this.publicAddress = tryResolveLocalLanIp();
         }

         trySendUpnpMapping(var1);
         if (var2 != null) {
            var2.accept(this.publicAddress + ":" + this.publicPort);
         }
      }, "BBS-CoOp-P2PRelay").start();
   }

   private static String tryResolvePublicIp() {
      try {
         URI var0 = URI.create("https://api.ipify.org");
         URL var1 = var0.toURL();
         HttpURLConnection var2 = (HttpURLConnection)var1.openConnection();
         var2.setRequestMethod("GET");
         var2.setConnectTimeout(3000);
         var2.setReadTimeout(3000);
         if (var2.getResponseCode() == 200) {
            String var4;
            try (BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream(), StandardCharsets.UTF_8))) {
               var4 = var3.readLine().trim();
            }

            return var4;
         }
      } catch (Exception var8) {
      }

      return null;
   }

   private static String tryResolveLocalLanIp() {
      try {
         return InetAddress.getLocalHost().getHostAddress();
      } catch (Exception var1) {
         return "127.0.0.1";
      }
   }

   private static void trySendUpnpMapping(int var0) {
      try (DatagramSocket var1 = new DatagramSocket()) {
         var1.setSoTimeout(1500);
         String var2 = "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: urn:schemas-upnp-org:device:InternetGatewayDevice:1\r\n\r\n";
         byte[] var3 = var2.getBytes(StandardCharsets.UTF_8);
         DatagramPacket var4 = new DatagramPacket(var3, var3.length, InetAddress.getByName("239.255.255.250"), 1900);
         var1.send(var4);
      } catch (Exception var7) {
      }
   }
}
