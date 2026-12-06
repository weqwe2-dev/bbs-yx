package mchorse.bbs_mod.cubic.jem;

import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.cubic.IModelInstance;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.cubic.animation.IAnimator;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;

public class CemAnimator implements IAnimator {
   private final CemAnimation program;
   private final ICemVanillaStage stage;
   private final CemVariables own = new CemVariables();
   private CemState state;
   private CemVariables bound;
   private final StubEntity preview = new StubEntity();
   public final CemStatus status = new CemStatus();
   private double previewTicks;
   private long previewNanos;
   private int previewTicked = -1;

   public CemAnimator(CemAnimation program, ICemVanillaStage stage) {
      this.program = program;
      this.stage = stage;
   }

   @Override
   public List<String> getActions() {
      return Collections.emptyList();
   }

   @Override
   public void setup(IModelInstance model, ActionsConfig actionsConfig, boolean fade) {
   }

   @Override
   public void applyActions(IEntity entity, IModelInstance cubicModel, float transition) {
      boolean inGui = entity == null;
      if (inGui) {
         entity = this.preview();
         transition = (float)(this.previewTicks - Math.floor(this.previewTicks));
      }

      CemVanillaSeed seed = this.stage == null ? null : this.stage.seed(entity, transition);
      this.program.apply(this.state(entity), entity, transition, inGui, this.status, seed);
   }

   private IEntity preview() {
      long now = System.nanoTime();
      if (this.previewNanos != 0L) {
         this.previewTicks = this.previewTicks + Math.min(0.5, (double)(now - this.previewNanos) / 1.0E9) * 20.0;
      }

      this.previewNanos = now;
      int tick = (int)this.previewTicks;
      this.preview.setAge(tick);
      if (this.stage != null && tick != this.previewTicked) {
         this.previewTicked = tick;
         this.stage.tick(this.preview);
      }

      return this.preview;
   }

   private CemState state(IEntity entity) {
      CemVariables variables = entity == null ? null : entity.getCemVariables();
      if (variables == null) {
         variables = this.own;
      }

      if (this.state == null || this.bound != variables) {
         this.state = new CemState(variables);
         this.bound = variables;
      }

      return this.state;
   }

   @Override
   public void playAnimation(String name) {
   }

   @Override
   public void update(IEntity entity) {
      if (this.stage != null) {
         this.stage.tick(entity);
      }
   }
}
