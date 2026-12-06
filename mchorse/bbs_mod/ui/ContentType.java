package mchorse.bbs_mod.ui;

import java.io.File;
import java.util.function.Function;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.cubic.model.config.ModelConfig;
import mchorse.bbs_mod.cubic.model.config.ModelManagerRepository;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.FilmManager;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.particles.ParticleScheme;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.UIDataDashboardPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.model_editor.UIModelEditorPanel;
import mchorse.bbs_mod.ui.particles.UIParticleSchemePanel;
import mchorse.bbs_mod.utils.repos.FilmRepository;
import mchorse.bbs_mod.utils.repos.FolderManagerRepository;
import mchorse.bbs_mod.utils.repos.IRepository;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class ContentType {
   private static final IRepository<ModelConfig> MODEL_REPOSITORY = new ModelManagerRepository();
   private static final IRepository<ParticleScheme> PARTICLE_REPOSITORY = new FolderManagerRepository<>(BBSModClient.getParticles());
   private static final IRepository<Film> FILMS_REPOSITORY = new FolderManagerRepository<>(BBSMod.getFilms());
   private static final IRepository<Film> FILMS_LOCAL_REPOSITORY = new FolderManagerRepository<>(
      new FilmManager(() -> new File(BBSMod.getAssetsFolder().getParentFile(), "data/films"))
   );
   private static final IRepository<Film> FILMS_REMOTE_REPOSITORY = new FilmRepository();
   public static final ContentType MODELS = new ContentType("models", () -> MODEL_REPOSITORY, dashboard -> dashboard.getPanel(UIModelEditorPanel.class));
   public static final ContentType PARTICLES = new ContentType(
      "particles", () -> PARTICLE_REPOSITORY, dashboard -> dashboard.getPanel(UIParticleSchemePanel.class)
   );
   public static final ContentType FILMS = new ContentType("films", ContentType::getFilmsRepository, dashboard -> dashboard.getPanel(UIFilmPanel.class));
   private final String id;
   private Supplier<IRepository<? extends ValueGroup>> manager;
   private Function<UIDashboard, UIDataDashboardPanel> dashboardPanel;

   private static IRepository<? extends ValueGroup> getFilmsRepository() {
      if (class_310.method_1551().method_1496()) {
         return FILMS_REPOSITORY;
      } else {
         return ClientNetwork.isIsBBSModOnServer() ? FILMS_REMOTE_REPOSITORY : FILMS_LOCAL_REPOSITORY;
      }
   }

   public ContentType(String id, Supplier<IRepository<? extends ValueGroup>> manager, Function<UIDashboard, UIDataDashboardPanel> dashboardPanel) {
      this.id = id;
      this.manager = manager;
      this.dashboardPanel = dashboardPanel;
   }

   public String getId() {
      return this.id;
   }

   public IRepository<? extends ValueGroup> getRepository() {
      return this.manager.get();
   }

   public UIDataDashboardPanel get(UIDashboard dashboard) {
      return this.dashboardPanel.apply(dashboard);
   }
}
