package mchorse.bbs_mod.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.actions.ActionState;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.blocks.entities.ModelProperties;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.entity.GunProjectileEntity;
import mchorse.bbs_mod.entity.IEntityFormProvider;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.structure.StructureCut;
import mchorse.bbs_mod.forms.structure.StructureWand;
import mchorse.bbs_mod.items.GunProperties;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.model_blocks.UIModelBlockPanel;
import mchorse.bbs_mod.ui.morphing.UIMorphingPanel;
import mchorse.bbs_mod.utils.DataPath;
import mchorse.bbs_mod.utils.repos.RepositoryOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2586;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class ClientNetwork {
   private static int ids = 0;
   private static Map<Integer, Consumer<BaseType>> callbacks = new HashMap<>();
   private static ClientPacketCrusher crusher = new ClientPacketCrusher();
   private static boolean isBBSModOnServer;

   public static void resetHandshake() {
      isBBSModOnServer = false;
      crusher.reset();
   }

   public static boolean isIsBBSModOnServer() {
      return isBBSModOnServer;
   }

   public static void setup() {
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_CLICKED_MODEL_BLOCK_PACKET),
         (payload, context) -> handleClientModelBlockPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_PLAYER_FORM_PACKET),
         (payload, context) -> handlePlayerFormPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_PLAY_FILM_PACKET), (payload, context) -> handlePlayFilmPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_MANAGER_DATA_PACKET),
         (payload, context) -> handleManagerDataPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_STOP_FILM_PACKET), (payload, context) -> handleStopFilmPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_HANDSHAKE), (payload, context) -> handleHandshakePacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_RECORDED_ACTIONS),
         (payload, context) -> handleRecordedActionsPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_ANIMATION_STATE_TRIGGER),
         (payload, context) -> handleFormTriggerPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_CHEATS_PERMISSION),
         (payload, context) -> handleCheatsPermissionPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_SHARED_FORM), (payload, context) -> handleShareFormPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_ENTITY_FORM), (payload, context) -> handleEntityFormPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_ACTORS), (payload, context) -> handleActorsPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_GUN_PROPERTIES), (payload, context) -> handleGunPropertiesPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_PAUSE_FILM), (payload, context) -> handlePauseFilmPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_SELECTED_SLOT), (payload, context) -> handleSelectedSlotPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_ANIMATION_STATE_MODEL_BLOCK_TRIGGER),
         (payload, context) -> handleAnimationStateModelBlockPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_REFRESH_MODEL_BLOCKS),
         (payload, context) -> handleRefreshModelBlocksPacket(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_REQUEST_FILM_RESYNC),
         (payload, context) -> handleRequestFilmResync(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_STRUCTURE_SAVED), (payload, context) -> handleStructureSaved(context.client(), payload.asPacketByteBuf())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         ServerNetwork.idFor(ServerNetwork.CLIENT_STRUCTURE_CUT), (payload, context) -> handleStructureCut(context.client(), payload.asPacketByteBuf())
      );
   }

   private static void handleStructureCut(class_310 client, class_2540 buf) {
      boolean ok = buf.readBoolean();
      String name = buf.method_19772();
      client.execute(() -> StructureCut.onCut(ok, name));
   }

   private static void handleStructureSaved(class_310 client, class_2540 buf) {
      boolean saved = buf.readBoolean();
      String name = buf.method_19772();
      client.execute(() -> StructureWand.onSaved(saved, name));
   }

   private static void handleClientModelBlockPacket(class_310 client, class_2540 buf) {
      class_2338 pos = buf.method_10811();
      client.execute(() -> {
         class_2586 entity = client.field_1687.method_8321(pos);
         if (entity instanceof ModelBlockEntity) {
            UIBaseMenu menu = UIScreen.getCurrentMenu();
            UIDashboard dashboard = BBSModClient.getDashboard();
            if (menu != dashboard) {
               UIScreen.open(dashboard);
            }

            UIModelBlockPanel panel = dashboard.getPanels().getPanel(UIModelBlockPanel.class);
            dashboard.setPanel(panel);
            panel.fill((ModelBlockEntity)entity, true);
         }
      });
   }

   private static void handlePlayerFormPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         int id = packetByteBuf.readInt();
         Form form = FormUtils.fromData(DataStorageUtils.readFromBytes(bytes));
         client.execute(() -> {
            class_1297 entity = client.field_1687.method_8469(id);
            Morph morph = Morph.getMorph(entity);
            if (morph != null) {
               morph.setForm(form);
            }
         });
      });
   }

   private static void handlePlayFilmPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         String filmId = packetByteBuf.method_19772();
         boolean withCamera = packetByteBuf.readBoolean();
         Film film = new Film();
         film.setId(filmId);
         film.fromData(DataStorageUtils.readFromBytes(bytes));
         client.execute(() -> Films.playFilm(film, withCamera));
      });
   }

   private static void handleManagerDataPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         int callbackId = packetByteBuf.readInt();
         RepositoryOperation op = RepositoryOperation.values()[packetByteBuf.readInt()];
         BaseType data = DataStorageUtils.readFromBytes(bytes);
         client.execute(() -> {
            Consumer<BaseType> callback = callbacks.remove(callbackId);
            if (callback != null) {
               callback.accept(data);
            }
         });
      });
   }

   private static void handleStopFilmPacket(class_310 client, class_2540 buf) {
      String filmId = buf.method_19772();
      client.execute(() -> Films.stopFilm(filmId));
   }

   private static void handleRequestFilmResync(class_310 client, class_2540 buf) {
      String filmId = buf.method_19772();
      client.execute(() -> {
         UIFilmPanel panel = BBSModClient.getDashboard().getPanel(UIFilmPanel.class);
         Film film = panel == null ? null : panel.getData();
         if (film != null && film.getId().equals(filmId)) {
            sendSyncData(filmId, film);
         }
      });
   }

   private static void handleHandshakePacket(class_310 client, class_2540 buf) {
      isBBSModOnServer = true;
   }

   private static void handleRecordedActionsPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         String filmId = packetByteBuf.method_19772();
         int replayId = packetByteBuf.readInt();
         int tick = packetByteBuf.readInt();
         BaseType data = DataStorageUtils.readFromBytes(bytes);
         client.execute(() -> BBSModClient.getDashboard().getPanels().getPanel(UIFilmPanel.class).receiveActions(filmId, replayId, tick, data));
      });
   }

   private static void handleFormTriggerPacket(class_310 client, class_2540 buf) {
      int id = buf.readInt();
      String triggerId = buf.method_19772();
      int type = buf.readInt();
      client.execute(() -> {
         class_1297 entity = client.field_1687.method_8469(id);
         Morph morph = Morph.getMorph(entity);
         if (morph != null && morph.getForm() != null) {
            morph.getForm().playState(triggerId);
         }

         if (entity instanceof class_1309 livingEntity && type > 0) {
            class_1799 stackInHand = livingEntity.method_5998(type == 1 ? class_1268.field_5808 : class_1268.field_5810);
            ModelProperties properties = BBSModClient.getItemStackProperties(stackInHand);
            if (properties != null && properties.getForm() != null) {
               properties.getForm().playState(triggerId);
            }
         }
      });
   }

   private static void handleCheatsPermissionPacket(class_310 client, class_2540 buf) {
      boolean cheats = buf.readBoolean();
      client.execute(() -> client.field_1724.method_3147(cheats ? 4 : 0));
   }

   private static void handleShareFormPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         Form finalForm = FormUtils.fromData(DataStorageUtils.readFromBytes(bytes));
         if (finalForm != null) {
            client.execute(() -> {
               UIBaseMenu menu = UIScreen.getCurrentMenu();
               UIDashboard dashboard = BBSModClient.getDashboard();
               if (menu == null) {
                  UIScreen.open(dashboard);
               }

               dashboard.setPanel(dashboard.getPanel(UIMorphingPanel.class));
               BBSModClient.getFormCategories().getRecentForms().getCategories().get(0).addForm(finalForm);
               dashboard.context.notifyInfo(UIKeys.FORMS_SHARED_NOTIFICATION.format(finalForm.getDisplayName()));
            });
         }
      });
   }

   private static void handleEntityFormPacket(class_310 client, class_2540 buf) {
      crusher.receive(buf, (bytes, packetByteBuf) -> {
         Form finalForm = FormUtils.fromData(DataStorageUtils.readFromBytes(bytes));
         if (finalForm != null) {
            int entityId = buf.readInt();
            client.execute(() -> {
               if (client.field_1687.method_8469(entityId) instanceof IEntityFormProvider provider) {
                  provider.setForm(finalForm);
               }
            });
         }
      });
   }

   private static void handleActorsPacket(class_310 client, class_2540 buf) {
      Map<String, Integer> actors = new HashMap<>();
      String filmId = buf.method_19772();
      boolean merge = buf.readBoolean();
      int i = 0;

      for (int c = buf.readInt(); i < c; i++) {
         String key = buf.method_19772();
         int entityId = buf.readInt();
         actors.put(key, entityId);
      }

      client.execute(() -> {
         BBSModClient.getFilms().updateActors(filmId, actors, merge);
         UIDashboard dashboard = BBSModClient.getDashboardIfCreated();
         UIFilmPanel panel = dashboard == null ? null : dashboard.getPanel(UIFilmPanel.class);
         if (panel != null) {
            panel.updateActors(filmId, BBSModClient.getFilms().getActors(filmId));
         }
      });
   }

   private static void handleGunPropertiesPacket(class_310 client, class_2540 buf) {
      GunProperties properties = new GunProperties();
      int entityId = buf.readInt();
      properties.fromNetwork(buf);
      client.execute(() -> {
         if (client.field_1687.method_8469(entityId) instanceof GunProjectileEntity projectile) {
            projectile.setProperties(properties);
            projectile.method_18382();
         }
      });
   }

   private static void handlePauseFilmPacket(class_310 client, class_2540 buf) {
      String filmId = buf.method_19772();
      client.execute(() -> Films.togglePauseFilm(filmId));
   }

   private static void handleSelectedSlotPacket(class_310 client, class_2540 buf) {
      int slot = buf.readInt();
      client.execute(() -> client.field_1724.method_31548().field_7545 = slot);
   }

   private static void handleAnimationStateModelBlockPacket(class_310 client, class_2540 buf) {
      class_2338 pos = buf.method_10811();
      String state = buf.method_19772();
      client.execute(() -> {
         if (client.field_1687.method_8321(pos) instanceof ModelBlockEntity block && block.getProperties().getForm() != null) {
            block.getProperties().getForm().playState(state);
         }
      });
   }

   private static void handleRefreshModelBlocksPacket(class_310 client, class_2540 buf) {
      int range = buf.readInt();
      client.execute(() -> {
         for (ModelBlockEntity mb : BBSRendering.capturedModelBlocks) {
            ModelProperties properties = mb.getProperties();
            int random = (int)(Math.random() * (double)range);
            properties.setForm(FormUtils.copy(properties.getForm()));

            while (random > 0) {
               properties.update(mb.getEntity());
               random--;
            }
         }
      });
   }

   public static void sendModelBlockForm(class_2338 pos, ModelBlockEntity modelBlock) {
      crusher.send(
         class_310.method_1551().field_1724,
         ServerNetwork.SERVER_MODEL_BLOCK_FORM_PACKET,
         modelBlock.getProperties().toData(),
         packetByteBuf -> packetByteBuf.method_10807(pos)
      );
   }

   public static void sendPlayerForm(Form form) {
      MapType mapType = FormUtils.toData(form);
      crusher.send(class_310.method_1551().field_1724, ServerNetwork.SERVER_PLAYER_FORM_PACKET, mapType == null ? new MapType() : mapType, packetByteBuf -> {
      });
   }

   public static void sendModelBlockTransforms(MapType data) {
      crusher.send(class_310.method_1551().field_1724, ServerNetwork.SERVER_MODEL_BLOCK_TRANSFORMS_PACKET, data, packetByteBuf -> {
      });
   }

   public static void sendManagerDataLoad(String id, Consumer<BaseType> consumer) {
      MapType mapType = new MapType();
      mapType.putString("id", id);
      sendManagerData(RepositoryOperation.LOAD, mapType, consumer);
   }

   public static void sendManagerData(RepositoryOperation op, BaseType data, Consumer<BaseType> consumer) {
      int id = ids;
      callbacks.put(id, consumer);
      sendManagerData(id, op, data);
      ids++;
   }

   public static void sendManagerData(int callbackId, RepositoryOperation op, BaseType data) {
      crusher.send(class_310.method_1551().field_1724, ServerNetwork.SERVER_MANAGER_DATA_PACKET, data, packetByteBuf -> {
         packetByteBuf.method_53002(callbackId);
         packetByteBuf.method_53002(op.ordinal());
      });
   }

   public static void sendActionRecording(String filmId, int replayId, int tick, int countdown, boolean state) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(filmId);
      buf.method_53002(replayId);
      buf.method_53002(tick);
      buf.method_53002(countdown);
      buf.method_52964(state);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_ACTION_RECORDING)));
   }

   public static void sendToggleFilm(String filmId, boolean withCamera) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(filmId);
      buf.method_52964(withCamera);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_TOGGLE_FILM)));
   }

   public static void sendActionState(String filmId, ActionState state, int tick) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(filmId);
      buf.method_52997(state.ordinal());
      buf.method_53002(tick);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_ACTION_CONTROL)));
   }

   public static void sendSyncData(String filmId, BaseValue data) {
      crusher.send(class_310.method_1551().field_1724, ServerNetwork.SERVER_FILM_DATA_SYNC, data.toData(), packetByteBuf -> {
         DataPath path = data.getPath();
         packetByteBuf.method_10814(filmId);
         packetByteBuf.method_53002(path.strings.size());

         for (String string : path.strings) {
            packetByteBuf.method_10814(string);
         }
      });
   }

   public static void sendCutStructure(String name, class_2338 from, class_2338 to) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(name);
      buf.method_10807(from);
      buf.method_10807(to);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_CUT_STRUCTURE)));
   }

   public static void sendSaveStructure(String name, class_2338 from, class_2338 to) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(name);
      buf.method_10807(from);
      buf.method_10807(to);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_SAVE_STRUCTURE)));
   }

   public static void sendTeleport(class_1657 entity, double x, double y, double z) {
      sendTeleport(x, y, z, entity.method_5791(), entity.method_5791(), entity.method_36455());
   }

   public static void sendTeleport(double x, double y, double z, float yaw, float bodyYaw, float pitch) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_52940(x);
      buf.method_52940(y);
      buf.method_52940(z);
      buf.method_52941(yaw);
      buf.method_52941(bodyYaw);
      buf.method_52941(pitch);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_PLAYER_TP)));
   }

   public static void sendFormTrigger(String triggerId, int type) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(triggerId);
      buf.method_53002(type);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_ANIMATION_STATE_TRIGGER)));
   }

   public static void sendSharedForm(Form form, UUID uuid) {
      MapType mapType = FormUtils.toData(form);
      crusher.send(
         class_310.method_1551().field_1724,
         ServerNetwork.SERVER_SHARED_FORM,
         mapType == null ? new MapType() : mapType,
         packetByteBuf -> packetByteBuf.method_10797(uuid)
      );
   }

   public static void sendZoom(boolean zoom) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_52964(zoom);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_ZOOM)));
   }

   public static void sendPauseFilm(String filmId) {
      class_2540 buf = PacketByteBufs.create();
      buf.method_10814(filmId);
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_PAUSE_FILM)));
   }

   public static void sendApplyFilmPlayerSettingsToPlayer(Film film, int tick) {
      class_2540 buf = PacketByteBufs.create();
      Replay replay = film.getFirstPersonReplay();
      buf.method_52941(film.hp.get());
      buf.method_52941(film.hunger.get());
      buf.method_53002(film.xpLevel.get());
      buf.method_52941(film.xpProgress.get());
      buf.method_53002(replay == null ? 0 : replay.keyframes.getSelectedSlot((float)tick));
      if (replay == null) {
         buf.method_53002(0);
      } else {
         byte[] dressBytes = DataStorageUtils.writeToBytes(replay.keyframes.packEquipment((float)tick));
         buf.method_53002(dressBytes.length);
         buf.method_52983(dressBytes);
      }

      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(ServerNetwork.SERVER_APPLY_FILM_PLAYER_SETTINGS)));
   }
}
