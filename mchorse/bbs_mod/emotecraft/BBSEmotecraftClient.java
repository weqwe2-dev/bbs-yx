package mchorse.bbs_mod.emotecraft;

import mchorse.bbs_mod.coop.CoOpFriendManager;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.cubic.model.ModelAutoImporter;
import net.fabricmc.api.ClientModInitializer;

public class BBSEmotecraftClient implements ClientModInitializer {
   public void onInitializeClient() {
      ModelAutoImporter.ensureBuiltinModels();
      EmoteLibrary.reload();
      CoOpFriendManager.getInstance().load();
      CoOpSession.getInstance().resolveLocalIdentity();
   }
}
