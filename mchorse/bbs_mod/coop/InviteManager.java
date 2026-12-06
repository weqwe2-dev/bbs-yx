package mchorse.bbs_mod.coop;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import mchorse.bbs_mod.coop.net.CoOpChatBridge;
import mchorse.bbs_mod.coop.net.CoOpPacket;
import mchorse.bbs_mod.coop.net.P2PRelayManager;
import mchorse.bbs_mod.coop.world.WorldPlayerScanner;

public class InviteManager {
   private static final InviteManager INSTANCE = new InviteManager();
   private final List<InviteNotification> activeInvites = new CopyOnWriteArrayList<>();
   private final List<Runnable> changeListeners = new CopyOnWriteArrayList<>();

   private InviteManager() {
   }

   public static InviteManager getInstance() {
      return INSTANCE;
   }

   public void addListener(Runnable var1) {
      if (var1 != null && !this.changeListeners.contains(var1)) {
         this.changeListeners.add(var1);
      }
   }

   public void removeListener(Runnable var1) {
      if (var1 != null) {
         this.changeListeners.remove(var1);
      }
   }

   private void notifyListeners() {
      for (Runnable var2 : this.changeListeners) {
         try {
            var2.run();
         } catch (Exception var4) {
         }
      }
   }

   public void sendInvite(String var1, StudioRole var2) {
      if (var1 != null && !var1.trim().isEmpty()) {
         CoOpSession var3 = CoOpSession.getInstance();
         if (!var3.isActive()) {
            var3.hostSameWorldSession(StudioRole.CO_DIRECTOR);
         }

         P2PRelayManager var4 = P2PRelayManager.getInstance();
         String var5 = var4.getActivePublicAddress();
         int var6 = var4.getActivePort();
         String var7 = var3.getLocalUsername();
         String var8 = "BBS Studio - " + var7;
         StudioRole var9 = var2 != null ? var2 : StudioRole.STUNT_ACTOR;
         JsonObject var10 = new JsonObject();
         var10.addProperty("inviteId", String.valueOf(System.currentTimeMillis()));
         var10.addProperty("fromUser", var7);
         var10.addProperty("toUser", var1.trim());
         var10.addProperty("address", var5);
         var10.addProperty("port", var6);
         var10.addProperty("sessionName", var8);
         var10.addProperty("role", var9.getId());
         CoOpPacket var11 = new CoOpPacket("invite", var10);
         var3.broadcastPacket(var11);
         if (WorldPlayerScanner.isConnectedToWorld()) {
            CoOpChatBridge.sendPacket(var1.trim(), var11);
         }
      }
   }

   public void receiveInvite(InviteNotification var1) {
      if (var1 != null && !var1.isExpired()) {
         this.activeInvites.removeIf(var1x -> var1x.getId().equals(var1.getId()) || var1x.isExpired());
         this.activeInvites.add(var1);
         this.notifyListeners();
      }
   }

   public void acceptInvite(String var1) {
      if (var1 != null) {
         InviteNotification var2 = null;

         for (InviteNotification var4 : this.activeInvites) {
            if (var4.getId().equals(var1)) {
               var2 = var4;
               break;
            }
         }

         if (var2 != null) {
            this.activeInvites.remove(var2);
            if (!"same_world".equalsIgnoreCase(var2.getSessionAddress()) && !WorldPlayerScanner.isConnectedToWorld()) {
               try {
                  CoOpSession.getInstance().joinSession(var2.getSessionAddress(), var2.getSessionPort(), var2.getRole());
               } catch (Exception var5) {
               }
            } else {
               CoOpSession.getInstance().joinSameWorldSession(var2.getFromUser(), var2.getRole());
            }

            this.notifyListeners();
         }
      }
   }

   public void declineInvite(String var1) {
      if (var1 != null) {
         this.activeInvites.removeIf(var1x -> var1x.getId().equals(var1));
         this.notifyListeners();
      }
   }

   public List<InviteNotification> getActiveInvites() {
      this.activeInvites.removeIf(InviteNotification::isExpired);
      return Collections.unmodifiableList(new ArrayList<>(this.activeInvites));
   }
}
