package Glaxium.POV.integration.access.minecraft;

import java.util.List;
import net.minecraft.class_3728;

public interface BookEditScreenPovAccess {
   List<String> bbsPov$getPages();

   int bbsPov$getCurrentPage();

   boolean bbsPov$isSigning();

   String bbsPov$getTitle();

   class_3728 bbsPov$getPageSelection();

   class_3728 bbsPov$getTitleSelection();
}
