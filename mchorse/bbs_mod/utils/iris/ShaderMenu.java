package mchorse.bbs_mod.utils.iris;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ShaderMenu {
   public static final String MAIN_SCREEN = "";
   public final ShaderMenu.Screen mainScreen;
   public final Map<String, ShaderMenu.Screen> subScreens;
   public final Set<String> curvableInMenu;
   public final Set<String> nonCurvableInMenu;
   public final Set<String> curvableNotInMenu;

   public ShaderMenu(
      ShaderMenu.Screen mainScreen,
      Map<String, ShaderMenu.Screen> subScreens,
      Set<String> curvableInMenu,
      Set<String> nonCurvableInMenu,
      Set<String> curvableNotInMenu
   ) {
      this.mainScreen = mainScreen;
      this.subScreens = subScreens;
      this.curvableInMenu = curvableInMenu;
      this.nonCurvableInMenu = nonCurvableInMenu;
      this.curvableNotInMenu = curvableNotInMenu;
   }

   public ShaderMenu.Screen getScreen(String id) {
      return id != null && !id.isEmpty() ? this.subScreens.get(id) : this.mainScreen;
   }

   @Environment(EnvType.CLIENT)
   public static class Cell {
      public final ShaderMenu.CellType type;
      public final String optionId;
      public final boolean slider;
      public final boolean booleanOption;
      public final boolean curvable;
      public final String currentValue;
      public final List<String> allowedValues;
      public final int valueIndex;
      public final String targetScreenId;
      public final String profileName;
      public final int profileCount;

      private Cell(
         ShaderMenu.CellType type,
         String optionId,
         boolean slider,
         boolean booleanOption,
         boolean curvable,
         String currentValue,
         List<String> allowedValues,
         int valueIndex,
         String targetScreenId,
         String profileName,
         int profileCount
      ) {
         this.type = type;
         this.optionId = optionId;
         this.slider = slider;
         this.booleanOption = booleanOption;
         this.curvable = curvable;
         this.currentValue = currentValue;
         this.allowedValues = allowedValues;
         this.valueIndex = valueIndex;
         this.targetScreenId = targetScreenId;
         this.profileName = profileName;
         this.profileCount = profileCount;
      }

      public static ShaderMenu.Cell empty() {
         return new ShaderMenu.Cell(ShaderMenu.CellType.EMPTY, null, false, false, false, null, Collections.emptyList(), -1, null, null, 0);
      }

      public static ShaderMenu.Cell option(
         String optionId, boolean slider, boolean booleanOption, boolean curvable, String currentValue, List<String> allowedValues, int valueIndex
      ) {
         return new ShaderMenu.Cell(
            ShaderMenu.CellType.OPTION, optionId, slider, booleanOption, curvable, currentValue, allowedValues, valueIndex, null, null, 0
         );
      }

      public static ShaderMenu.Cell link(String targetScreenId) {
         return new ShaderMenu.Cell(ShaderMenu.CellType.LINK, null, false, false, false, null, Collections.emptyList(), -1, targetScreenId, null, 0);
      }

      public static ShaderMenu.Cell profile(String profileName, int profileCount) {
         return new ShaderMenu.Cell(ShaderMenu.CellType.PROFILE, null, false, false, false, null, Collections.emptyList(), -1, null, profileName, profileCount);
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum CellType {
      EMPTY,
      OPTION,
      LINK,
      PROFILE;
   }

   @Environment(EnvType.CLIENT)
   public static class Screen {
      public final String id;
      public final int columnCount;
      public final List<ShaderMenu.Cell> cells;

      public Screen(String id, int columnCount, List<ShaderMenu.Cell> cells) {
         this.id = id;
         this.columnCount = columnCount;
         this.cells = cells;
      }
   }
}
