package mchorse.bbs_mod.resources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;

public interface ISourcePack {
   String getPrefix();

   boolean hasAsset(Link var1);

   InputStream getAsset(Link var1) throws IOException;

   File getFile(Link var1);

   Link getLink(File var1);

   void getLinksFromPath(Collection<Link> var1, Link var2, boolean var3);
}
