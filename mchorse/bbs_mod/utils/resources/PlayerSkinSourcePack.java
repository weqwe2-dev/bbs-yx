package mchorse.bbs_mod.utils.resources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import mchorse.bbs_mod.resources.ISourcePack;
import mchorse.bbs_mod.resources.Link;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PlayerSkinSourcePack implements ISourcePack {
   @Override
   public String getPrefix() {
      return "player";
   }

   @Override
   public boolean hasAsset(Link link) {
      return PlayerSkins.nickname(link) != null;
   }

   @Override
   public InputStream getAsset(Link link) throws IOException {
      return PlayerSkins.open(link);
   }

   @Override
   public File getFile(Link link) {
      return null;
   }

   @Override
   public Link getLink(File file) {
      return null;
   }

   @Override
   public void getLinksFromPath(Collection<Link> links, Link link, boolean recursive) {
      if (link.path.isEmpty()) {
         for (String nickname : PlayerSkins.getNicknames()) {
            links.add(new Link(this.getPrefix(), nickname + ".png"));
         }
      }
   }
}
