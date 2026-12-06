package mchorse.bbs_mod.ui.model_editor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record ModelNode(ModelNode.Kind kind, String group, int cube) {
   public static ModelNode group(String id) {
      return new ModelNode(ModelNode.Kind.GROUP, id, -1);
   }

   public static ModelNode cube(String group, int index) {
      return new ModelNode(ModelNode.Kind.CUBE, group, index);
   }

   public boolean isGroup() {
      return this.kind == ModelNode.Kind.GROUP;
   }

   public boolean isCube() {
      return this.kind == ModelNode.Kind.CUBE;
   }

   public String key() {
      return this.isCube() ? "c:" + this.group + "#" + this.cube : "g:" + this.group;
   }

   @Environment(EnvType.CLIENT)
   public static enum Kind {
      GROUP,
      CUBE;
   }
}
