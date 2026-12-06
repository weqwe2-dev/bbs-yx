package mchorse.bbs_mod.ui.framework.elements.layout;

import java.util.Set;
import mchorse.bbs_mod.settings.values.ui.EditorLayoutNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ILayoutSource {
   EditorLayoutNode getRoot();

   void setRoot(EditorLayoutNode var1);

   EditorLayoutNode getDefault();

   Set<String> getHiddenPanels();

   void setHiddenPanels(Set<String> var1);
}
