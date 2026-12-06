package mchorse.bbs_mod.ui.textures;

import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.input.items.ItemDrag;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IFolderTreeHost {
   void navigate(Link var1);

   boolean isCurrentFolder(Link var1);

   default boolean isCurrentTexture(Link link) {
      return false;
   }

   default void openPinned(Link link) {
      this.navigate(TextureEntry.folderLink(link.parent()));
   }

   default ItemDrag<TextureEntry> getDrag() {
      return null;
   }

   default void release() {
   }
}
