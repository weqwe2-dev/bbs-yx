package mchorse.bbs_mod.cubic.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.cubic.CubicLoader;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.MolangHelper;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.model.config.ModelConfig;
import mchorse.bbs_mod.cubic.model.loaders.BOBJModelLoader;
import mchorse.bbs_mod.cubic.model.loaders.CubicModelLoader;
import mchorse.bbs_mod.cubic.model.loaders.GeoCubicModelLoader;
import mchorse.bbs_mod.cubic.model.loaders.IModelLoader;
import mchorse.bbs_mod.cubic.model.loaders.JemModelLoader;
import mchorse.bbs_mod.cubic.model.loaders.VoxModelLoader;
import mchorse.bbs_mod.cubic.physics.ModelPhysicsRuntime;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.math.molang.MolangParser;
import mchorse.bbs_mod.resources.AssetProvider;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.IOUtils;
import mchorse.bbs_mod.utils.PNGEncoder;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.pose.PoseManager;
import mchorse.bbs_mod.utils.pose.ShapeKeysManager;
import mchorse.bbs_mod.utils.resources.Pixels;
import mchorse.bbs_mod.utils.watchdog.IWatchDogListener;
import mchorse.bbs_mod.utils.watchdog.WatchDogEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2f;

@Environment(EnvType.CLIENT)
public class ModelManager implements IWatchDogListener {
   public static final String MODELS_PREFIX = "models/";
   private static final int NEW_MODEL_TEXTURE = 64;
   private static final int NEW_MODEL_CUBE = 16;
   private static final List<Supplier<IModelLoader>> EXTRA_LOADERS = new ArrayList<>();
   public final Map<String, ModelInstance> models = new ConcurrentHashMap<>();
   private final Set<String> requested = ConcurrentHashMap.newKeySet();
   public final List<IModelLoader> loaders = new ArrayList<>();
   public final AssetProvider provider;
   public final MolangParser parser;
   private ModelLoader loader = new ModelLoader(this);

   public ModelManager(AssetProvider provider) {
      this.provider = provider;
      this.parser = new MolangParser();
      MolangHelper.registerVars(this.parser);
      this.setupLoaders();
   }

   private void setupLoaders() {
      this.loaders.clear();
      this.loaders.addAll(createLoaders());
   }

   public static void registerLoader(Supplier<IModelLoader> loader) {
      EXTRA_LOADERS.add(loader);
   }

   private static List<IModelLoader> createLoaders() {
      List<IModelLoader> loaders = new ArrayList<>();
      loaders.add(new BOBJModelLoader());
      loaders.add(new CubicModelLoader());
      loaders.add(new GeoCubicModelLoader());
      loaders.add(new JemModelLoader());
      loaders.add(new VoxModelLoader());

      for (Supplier<IModelLoader> extra : EXTRA_LOADERS) {
         loaders.add(extra.get());
      }

      return loaders;
   }

   public List<String> getAvailableKeys() {
      List<Link> models = new ArrayList<>(BBSMod.getProvider().getLinksFromPath(Link.assets("models"), true));
      Set<String> keys = new HashSet<>();
      models.sort((a, b) -> a.toString().compareToIgnoreCase(b.toString()));

      for (Link link : models) {
         if (this.isRelodable(link)) {
            String path = link.path;
            int slash = path.indexOf(47);
            int lastSlash = path.lastIndexOf(47);
            if (slash != lastSlash) {
               path = path.substring(slash + 1, lastSlash);
               keys.add(path);
            }
         }
      }

      return new ArrayList<>(keys);
   }

   public ModelInstance getModel(String id) {
      ModelInstance model = this.models.get(id);
      if (model != null) {
         return model;
      } else {
         if (this.requested.add(id)) {
            this.loader.add(id);
         }

         return null;
      }
   }

   public ModelInstance loadModel(String id) {
      ModelInstance model = null;
      Link modelLink = Link.assets("models/" + id);
      Collection<Link> links = this.provider.getLinksFromPath(modelLink, true);
      MapType config = this.loadConfig(modelLink);

      for (IModelLoader loader : createLoaders()) {
         model = loader.load(id, this, modelLink, links, config);
         if (model != null) {
            break;
         }
      }

      if (model == null) {
         System.err.println("Model \"" + id + "\" wasn't loaded properly, or was loaded with no top level groups!");
      } else {
         System.out.println("Model \"" + id + "\" was loaded!");
         model.setup();
         this.models.put(id, model);
      }

      return model;
   }

   private MapType loadConfig(Link modelLink) {
      try {
         MapType var4;
         try (InputStream asset = this.provider.getAsset(modelLink.combine("config.json"))) {
            String string = IOUtils.readText(asset);
            var4 = (MapType)DataToString.fromString(string);
         }

         return var4;
      } catch (Exception var7) {
         return null;
      }
   }

   public boolean saveConfig(String id, ModelConfig config) {
      return this.saveConfig(id, config.toData().asMap());
   }

   public boolean saveConfig(String id, MapType data) {
      File file = this.provider.getFile(Link.assets("models/" + id).combine("config.json"));
      if (file == null) {
         return false;
      } else {
         file.getParentFile().mkdirs();
         return DataToString.writeSilently(file, data, true);
      }
   }

   public boolean createModel(String id) {
      Link link = Link.assets("models/" + id);
      File folder = this.provider.getFile(link);
      if (folder != null && !folder.exists() && folder.mkdirs()) {
         Model model = new Model(this.parser);
         ModelGroup group = new ModelGroup("group");
         ModelCube cube = new ModelCube();
         MapType data = new MapType(false);
         model.textureWidth = 64;
         model.textureHeight = 64;
         cube.size.set(16.0F, 16.0F, 16.0F);
         cube.origin.set(-8.0F, 0.0F, -8.0F);
         cube.setupBoxUV(new Vector2f(0.0F, 0.0F), false);
         group.cubes.add(cube);
         model.topGroups.add(group);
         data.put("model", model.toData());
         Pixels pixels = Pixels.fromSize(64, 64);

         label45: {
            boolean var10;
            try {
               pixels.drawRect(0, 0, 64, 64, -1);
               PNGEncoder.writeToFile(pixels, new File(folder, "model.png"));
               break label45;
            } catch (IOException var14) {
               var14.printStackTrace();
               var10 = false;
            } finally {
               pixels.delete();
            }

            return var10;
         }

         if (!DataToString.writeSilently(new File(folder, "model.bbs.json"), data, true)) {
            return false;
         } else {
            this.forget(id);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean saveModel(ModelInstance instance, List<String[]> renames) {
      Link link = instance.getModelFile();
      File file = link == null ? null : this.provider.getFile(link);
      if (file != null && instance.getModel() instanceof Model model) {
         MapType data = this.readModelFile(file);
         data.put("model", model.toData());
         if (!renames.isEmpty() && data.has("animations")) {
            renameAnimationBones(data.getMap("animations"), renames);
         }

         return DataToString.writeSilently(file, data, true);
      } else {
         return false;
      }
   }

   private static void renameAnimationBones(MapType animations, List<String[]> renames) {
      for (Entry<String, BaseType> entry : animations) {
         if (entry.getValue().isMap() && entry.getValue().asMap().has("groups")) {
            MapType groups = entry.getValue().asMap().getMap("groups");

            for (String[] rename : renames) {
               if (groups.has(rename[0])) {
                  BaseType part = groups.get(rename[0]);
                  groups.remove(rename[0]);
                  groups.put(rename[1], part);
               }
            }
         }
      }
   }

   private MapType readModelFile(File file) {
      MapType data = null;

      try {
         data = CubicLoader.loadFile(new FileInputStream(file));
      } catch (IOException var4) {
         System.err.println("Failed to read the model file before saving it: " + file);
      }

      return data == null ? new MapType(false) : data;
   }

   public void reload() {
      for (ModelInstance model : this.models.values()) {
         if (model != null) {
            model.delete();
         }
      }

      this.models.clear();
      this.requested.clear();
      ModelPhysicsRuntime.clearCache();
      PoseManager.INSTANCE.clear();
      ShapeKeysManager.INSTANCE.clear();
      this.setupLoaders();
   }

   public boolean isRelodable(Link link) {
      if (!link.path.startsWith("models/")) {
         return false;
      } else {
         return !link.path.contains("/animations/") && !link.path.contains("/shapes/")
            ? link.path.endsWith(".bbs.json")
               || link.path.endsWith(".geo.json")
               || link.path.endsWith(".bobj")
               || link.path.endsWith(".obj")
               || link.path.endsWith(".animation.json")
               || link.path.endsWith(".jem")
               || link.path.endsWith(".jpm")
               || link.path.endsWith(".vox")
               || link.path.endsWith("/config.json")
            : false;
      }
   }

   @Override
   public void accept(Path path, WatchDogEvent event) {
      Link link = BBSMod.getProvider().getLink(path.toFile());
      if (link != null) {
         if (link.path.startsWith("models/")) {
            String modelPath = link.path.substring("models/".length());
            if (this.isRelodable(link)) {
               this.forget(StringUtils.parentPath(modelPath));
            } else {
               this.forget(modelPath);

               for (String key : new ArrayList<>(this.models.keySet())) {
                  if (key.startsWith(modelPath + "/")) {
                     this.forget(key);
                  }
               }
            }
         }
      }
   }

   public void forgetFolder(String prefix) {
      for (String key : new ArrayList<>(this.models.keySet())) {
         if (key.startsWith(prefix)) {
            this.forget(key);
         }
      }

      for (String keyx : new ArrayList<>(this.requested)) {
         if (keyx.startsWith(prefix)) {
            this.requested.remove(keyx);
         }
      }
   }

   private void forget(String key) {
      if (!key.isEmpty()) {
         ModelInstance model = this.models.remove(key);
         this.requested.remove(key);
         if (model != null) {
            model.delete();
         }
      }
   }
}
