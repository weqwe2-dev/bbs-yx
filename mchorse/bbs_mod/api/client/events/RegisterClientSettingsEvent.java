package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.api.events.BaseRegisterSettingsEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterClientSettingsEvent extends BaseRegisterSettingsEvent {
}
