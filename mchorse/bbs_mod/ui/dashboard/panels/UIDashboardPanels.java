package mchorse.bbs_mod.ui.dashboard.panels;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.events.UIEvent;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIDashboardPanels extends UIElement {
   public static final int BAR = 20;
   public static final Direction[] SIDES = new Direction[]{Direction.BOTTOM, Direction.TOP, Direction.LEFT, Direction.RIGHT};
   public List<UIDashboardPanel> panels = new ArrayList<>();
   public UIDashboardPanel panel;
   private boolean shown;
   public UIElement taskBar;
   public UIElement pinned;
   public UIScrollView panelButtons;
   private Direction side;
   private final List<UIDashboardPanels.BarButton> buttons = new ArrayList<>();

   public UIDashboardPanels() {
      this.taskBar = new UIElement();
      this.pinned = new UIElement();
      this.panelButtons = new UIScrollView(ScrollDirection.HORIZONTAL);
      this.panelButtons.scroll.cancelScrolling().noScrollbar();
      this.panelButtons.scroll.scrollSpeed = 5;
      this.taskBar.context(this::fillSideMenu);
      this.taskBar.add(new UIRenderable(this::renderBackground), this.pinned, this.panelButtons);
      this.add(this.taskBar);
      this.applySide(getSettingsSide());
   }

   public static Direction getSettingsSide() {
      return SIDES[MathUtils.clamp(BBSSettings.taskbarSide.get(), 0, SIDES.length - 1)];
   }

   public static IKey[] getSideLabels() {
      IKey[] labels = new IKey[SIDES.length];

      for (int i = 0; i < SIDES.length; i++) {
         labels[i] = getSideLabel(SIDES[i]);
      }

      return labels;
   }

   private static IKey getSideLabel(Direction side) {
      return switch (side) {
         case TOP -> UIKeys.DASHBOARD_TASKBAR_SIDE_TOP;
         case LEFT -> UIKeys.DASHBOARD_TASKBAR_SIDE_LEFT;
         case RIGHT -> UIKeys.DASHBOARD_TASKBAR_SIDE_RIGHT;
         default -> UIKeys.DASHBOARD_TASKBAR_SIDE_BOTTOM;
      };
   }

   private static Icon getSideIcon(Direction side) {
      return switch (side) {
         case TOP -> Icons.ARROW_UP;
         case LEFT -> Icons.ARROW_LEFT;
         case RIGHT -> Icons.ARROW_RIGHT;
         default -> Icons.ARROW_DOWN;
      };
   }

   private static boolean runsHorizontally(Direction side) {
      return side.isVertical();
   }

   public Direction getSide() {
      return this.side;
   }

   public void setSide(Direction side) {
      if (side != null && side != this.side) {
         this.applySide(side);
         if (this.panel != null) {
            this.setPanelPlacement(this.panel);
         }

         this.invalidateLayout();
      }
   }

   private void applySide(Direction side) {
      this.side = side;
      this.taskBar.resetFlex().relative(this);
      this.pinned.resetFlex().relative(this.taskBar);
      this.panelButtons.resetFlex().relative(this.pinned);
      if (runsHorizontally(side)) {
         this.taskBar.w(1.0F).h(20);
         this.pinned.h(20).row(0).resize();
         this.panelButtons.x(1.0F, 5).h(20).wTo(this.taskBar.area, 1.0F).row(0).scroll();
         this.panelButtons.scroll.direction = ScrollDirection.HORIZONTAL;
         if (side == Direction.BOTTOM) {
            this.taskBar.y(1.0F, -20);
         }
      } else {
         this.taskBar.w(20).h(1.0F);
         this.pinned.w(20).column(0).vertical();
         this.panelButtons.y(1.0F, 5).w(20).hTo(this.taskBar.area, 1.0F).column(0).vertical().scroll();
         this.panelButtons.scroll.direction = ScrollDirection.VERTICAL;
         if (side == Direction.RIGHT) {
            this.taskBar.x(1.0F, -20);
         }
      }

      this.panelButtons.scroll.setScroll(0.0);

      for (UIDashboardPanels.BarButton button : this.buttons) {
         button.apply(side);
      }
   }

   private void fillSideMenu(ContextMenuManager menu) {
      for (int i = 0; i < SIDES.length; i++) {
         Direction side = SIDES[i];
         int index = i;
         menu.action(getSideIcon(side), getSideLabel(side), this.side == side, () -> BBSSettings.taskbarSide.set(Integer.valueOf(index)));
      }
   }

   public <T> T getPanel(Class<T> clazz) {
      for (UIDashboardPanel panel : this.panels) {
         if (panel.getClass() == clazz) {
            return (T)panel;
         }
      }

      return null;
   }

   public boolean isFlightSupported() {
      return this.panel instanceof IFlightSupported;
   }

   public void open() {
      this.setSide(getSettingsSide());

      for (UIDashboardPanel panel : this.panels) {
         panel.open();
      }
   }

   public void close() {
      this.hideCurrentPanel();

      for (UIDashboardPanel panel : this.panels) {
         panel.close();
      }
   }

   public void setPanel(UIDashboardPanel panel) {
      UIDashboardPanel lastPanel = this.panel;
      if (this.panel != null) {
         this.hideCurrentPanel();
         this.panel.removeFromParent();
      }

      this.panel = panel;
      this.getEvents().emit(new UIDashboardPanels.PanelEvent(this, lastPanel, panel));
      if (this.panel != null) {
         this.setPanelPlacement(panel);
         this.prepend(this.panel);
         this.shown = true;
         this.panel.appear();
         this.panel.resize();
      }
   }

   private void hideCurrentPanel() {
      if (this.panel != null && this.shown) {
         this.shown = false;
         this.panel.disappear();
      }
   }

   private void setPanelPlacement(UIDashboardPanel panel) {
      panel.resetFlex().relative(this);
      switch (this.side) {
         case TOP:
            panel.y(20).w(1.0F).h(1.0F, -20);
            break;
         case LEFT:
            panel.x(20).w(1.0F, -20).h(1.0F);
            break;
         case RIGHT:
            panel.w(1.0F, -20).h(1.0F);
            break;
         default:
            panel.w(1.0F).h(1.0F, -20);
      }
   }

   public UIIcon registerPanel(UIDashboardPanel panel, IKey tooltip, Icon icon) {
      UIIcon button = new UIIcon(icon, b -> this.setPanel(panel));
      this.panels.add(panel);
      this.panelButtons.add(button);
      return this.addBarButton(new UIDashboardPanels.BarButton(button, tooltip, () -> this.panel == panel));
   }

   public UIIcon pin(UIIcon icon, IKey tooltip) {
      this.pinned.add(icon);
      return this.addBarButton(new UIDashboardPanels.BarButton(icon, tooltip, null));
   }

   private UIIcon addBarButton(UIDashboardPanels.BarButton button) {
      this.buttons.add(button);
      button.apply(this.side);
      return button.icon;
   }

   protected void renderBackground(UIContext context) {
      Area area = this.taskBar.area;
      Area a = this.pinned.area;
      context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), BBSSettings.chromeSurface());
      if (runsHorizontally(this.side)) {
         context.batcher.box((float)(a.ex() + 2), (float)(a.y + 3), (float)(a.ex() + 3), (float)(a.ey() - 3), 1157627903);
      } else {
         context.batcher.box((float)(a.x + 3), (float)(a.ey() + 2), (float)(a.ex() - 3), (float)(a.ey() + 3), 1157627903);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class BarButton {
      public final UIIcon icon;
      public final IKey tooltip;
      public final BooleanSupplier highlight;

      public BarButton(UIIcon icon, IKey tooltip, BooleanSupplier highlight) {
         this.icon = icon;
         this.tooltip = tooltip;
         this.highlight = highlight;
      }

      public void apply(Direction side) {
         this.icon.tooltip(this.tooltip, side.opposite());
         if (this.highlight != null) {
            this.icon.highlight(this.highlight, side);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class PanelEvent extends UIEvent<UIDashboardPanels> {
      public final UIDashboardPanel lastPanel;
      public final UIDashboardPanel panel;

      public PanelEvent(UIDashboardPanels element, UIDashboardPanel lastPanel, UIDashboardPanel panel) {
         super(element);
         this.lastPanel = lastPanel;
         this.panel = panel;
      }
   }
}
