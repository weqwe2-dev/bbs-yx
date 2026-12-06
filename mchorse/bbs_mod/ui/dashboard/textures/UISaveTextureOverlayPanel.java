package mchorse.bbs_mod.ui.dashboard.textures;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIConfirmOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.textures.IFolderTreeHost;
import mchorse.bbs_mod.ui.textures.TextureEntry;
import mchorse.bbs_mod.ui.textures.TextureFiles;
import mchorse.bbs_mod.ui.textures.UIFolderTree;
import mchorse.bbs_mod.ui.textures.UITexturePickGrid;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.NaturalOrderComparator;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISaveTextureOverlayPanel extends UIOverlayPanel implements IFolderTreeHost {
   private static final int TREE_WIDTH = 170;
   private static final int PREVIEW = 32;
   private static final int PAD = 10;
   public UIFolderTree tree;
   public UITexturePickGrid files;
   public UITextbox name;
   public UIButton save;
   private final UITextureEditor editor;
   private final Predicate<Link> writer;
   private final UIElement right;
   private Link folder = new Link("", "");

   public UISaveTextureOverlayPanel(UITextureEditor editor, Predicate<Link> writer) {
      super(UIKeys.TEXTURES_SAVE_AS);
      this.editor = editor;
      this.writer = writer;
      this.tree = new UIFolderTree(this);
      this.files = new UITexturePickGrid(entry -> this.pickFile(entry), entry -> {
         this.pickFile(entry);
         this.trySave();
      });
      this.files.current(this::target);
      this.files.background();
      this.name = new UITextbox(1000, text -> {
      }).validator(text -> UITextbox.FILENAME_PREDICATE.test(text.replace(" ", "")));
      this.name.placeholder(UIKeys.TEXTURES_SAVE_DIALOG_NAME);
      this.save = new UIButton(UIKeys.GENERAL_SAVE, b -> this.trySave());
      this.right = new UIElement();
      this.tree.relative(this.content).xy(10, 10).w(170).h(1.0F, -20);
      this.right.relative(this.content).x(190).y(10).w(1.0F, -200).h(1.0F, -20);
      this.name.relative(this.right).x(0).y(1.0F, -37).w(1.0F).h(20).anchorY(1.0F);
      this.save.relative(this.right).x(1.0F).y(1.0F, -6).w(100).h(20).anchor(1.0F, 1.0F);
      this.files.relative(this.right).xy(0, 20).w(1.0F).hTo(this.name.area, 0.0F, -5);
      this.right.add(this.name, this.save, this.files);
      this.content.add(this.tree, this.right);
      Link current = editor.getTexture();
      this.navigate(TextureEntry.folderLink(current.parent()));
      this.name.setText(StringUtils.fileName(current.path));
   }

   @Override
   protected void onAdd(UIElement parent) {
      super.onAdd(parent);
      parent.getContext().focus(this.name);
      this.name.selectAll(parent.getContext());
      this.name.textbox.selectFilename();
   }

   @Override
   public void navigate(Link folder) {
      this.folder = TextureEntry.folderLink(folder);
      this.tree.reveal(this.folder);
      this.refreshFiles();
   }

   @Override
   public boolean isCurrentFolder(Link folder) {
      return TextureEntry.folderLink(folder).equals(this.folder);
   }

   @Override
   public void openPinned(Link link) {
      this.navigate(TextureEntry.folderLink(link.parent()));
      this.name.setText(StringUtils.fileName(link.path));
   }

   private void pickFile(TextureEntry entry) {
      if (entry != null) {
         this.name.setText(StringUtils.fileName(entry.link().path));
      }
   }

   private void refreshFiles() {
      List<TextureEntry> entries = new ArrayList<>();
      if (!this.folder.source.isEmpty()) {
         for (Link link : BBSMod.getProvider().getLinksFromPath(this.folder, false)) {
            if (TextureFiles.isTexture(link)) {
               entries.add(TextureEntry.of(link));
            }
         }
      }

      entries.sort((a, b) -> NaturalOrderComparator.compare(true, a.name(), b.name()));
      this.files.setEntries(entries);
      this.save.setEnabled(TextureFiles.isFolder(this.folder));
   }

   private Link target() {
      String name = this.name.getText().trim();
      return !name.isEmpty() && TextureFiles.isFolder(this.folder) ? this.folder.combine(name.endsWith(".png") ? name : name + ".png") : null;
   }

   private void trySave() {
      Link target = this.target();
      if (target != null) {
         File file = TextureFiles.file(target);
         boolean taken = file != null && file.exists() && !target.equals(this.editor.getTexture());
         if (taken) {
            UIConfirmOverlayPanel confirm = new UIConfirmOverlayPanel(
               UIKeys.TEXTURES_SAVE_AS, UIKeys.TEXTURES_SAVE_DIALOG_OVERWRITE.format(file.getName()), yes -> {
                  if (yes) {
                     this.write(target);
                  }
               }
            );
            UIOverlay.addOverlay(this.getContext(), confirm);
         } else {
            this.write(target);
         }
      }
   }

   private void write(Link target) {
      if (this.writer.test(target)) {
         this.close();
      }
   }

   @Override
   public void confirm() {
      this.trySave();
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      FontRenderer font = context.batcher.getFont();
      int x = this.right.area.x;
      int y = this.right.area.y;
      String where = this.folder.source.isEmpty() ? UIKeys.TEXTURES_SAVE_DIALOG_PICK_FOLDER.get() : this.folder.toString();
      boolean writable = TextureFiles.isFolder(this.folder);
      int color = writable ? -5592406 : Colors.mulA(-5592406, 0.4F);
      context.batcher.text(font.limitToWidth(where, this.right.area.w - (x - this.right.area.x)), (float)x, (float)(y + 4), color);
      Texture texture = this.editor.getTemporaryTexture();
      if (texture != null && texture.width > 0) {
         int px = this.right.area.x;
         int py = this.right.area.ey() - 32;
         float scale = Math.min(32.0F / (float)texture.width, 32.0F / (float)texture.height);
         int w = Math.max(1, Math.round((float)texture.width * scale));
         int h = Math.max(1, Math.round((float)texture.height * scale));
         context.batcher.iconArea(Icons.CHECKBOARD, (float)px, (float)(py + (32 - h) / 2), (float)w, (float)h);
         context.batcher.fullTexturedBox(texture, (float)px, (float)(py + (32 - h) / 2), (float)w, (float)h);
         context.batcher.text(texture.width + " × " + texture.height, (float)(px + w + 8), (float)(py + (32 - font.getHeight()) / 2), -7829368);
      }
   }
}
