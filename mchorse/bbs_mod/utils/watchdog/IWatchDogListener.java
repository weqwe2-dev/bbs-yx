package mchorse.bbs_mod.utils.watchdog;

import java.nio.file.Path;

public interface IWatchDogListener {
   void accept(Path var1, WatchDogEvent var2);
}
