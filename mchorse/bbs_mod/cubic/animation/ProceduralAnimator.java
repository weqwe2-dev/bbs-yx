package mchorse.bbs_mod.cubic.animation;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.IModelInstance;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.Animations;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4050;

public class ProceduralAnimator implements IAnimator {
   private static final float RIDING_ARM_PITCH = (float) (-Math.PI / 5);
   private static final float RIDING_LEG_PITCH = -1.4137167F;
   private static final float RIDING_LEG_YAW = (float) (Math.PI / 10);
   private static final float RIDING_LEG_ROLL = 0.07853982F;
   public ActionPlayback basePre;
   public ActionPlayback basePost;
   private IModelInstance model;

   @Override
   public List<String> getActions() {
      return Arrays.asList("base_pre", "base_post");
   }

   @Override
   public void setup(IModelInstance model, ActionsConfig actions, boolean fade) {
      this.model = model;
      this.basePre = this.createAction(this.basePre, actions.getConfig("base_pre"), true);
      this.basePost = this.createAction(this.basePost, actions.getConfig("base_post"), true);
   }

   public ActionPlayback createAction(ActionPlayback old, ActionConfig config, boolean looping) {
      return this.createAction(old, config, looping, 1);
   }

   public ActionPlayback createAction(ActionPlayback old, ActionConfig config, boolean looping, int priority) {
      Animations animations = this.model == null ? null : this.model.getAnimations();
      if (animations == null) {
         return null;
      } else {
         Animation action = animations.get(config.name);
         if (action == null) {
            return null;
         } else if (old != null && old.action == action) {
            old.config = config;
            old.setSpeed(1.0);
            return old;
         } else {
            return new ActionPlayback(action, config, looping, priority);
         }
      }
   }

   @Override
   public void update(IEntity entity) {
      if (this.basePre != null) {
         this.basePre.update();
      }

      if (this.basePost != null) {
         this.basePost.update();
      }
   }

   @Override
   public void applyActions(IEntity target, IModelInstance armature, float transition) {
      if (target != null) {
         if (this.basePre != null) {
            this.basePre.apply(target, armature.getModel(), transition, 1.0F, false);
         }

         IModel model = armature.getModel();
         Map<String, String> assignments = armature.getProceduralBones();
         String headBone = ProceduralBone.HEAD.resolve(model, assignments);
         String torsoBone = ProceduralBone.TORSO.resolve(model, assignments);
         String rightArmBone = ProceduralBone.RIGHT_ARM.resolve(model, assignments);
         String leftArmBone = ProceduralBone.LEFT_ARM.resolve(model, assignments);
         String rightLegBone = ProceduralBone.RIGHT_LEG.resolve(model, assignments);
         String leftLegBone = ProceduralBone.LEFT_LEG.resolve(model, assignments);
         String anchorBone = ProceduralBone.ANCHOR.resolve(model, assignments);
         class_1799 main = target.getEquipmentStack(class_1304.field_6173);
         class_1799 offhand = target.getEquipmentStack(class_1304.field_6171);
         boolean isRolling = target.getRoll() > 4;
         boolean isInSwimmingPose = target.getEntityPose() == class_4050.field_18079;
         float handSwingProgress = target.getHandSwingProgress(transition);
         float age = (float)target.getAge() + transition;
         float bodyYaw = Lerps.lerp(target.getPrevBodyYaw(), target.getBodyYaw(), transition);
         float headYaw = Lerps.lerp(target.getPrevHeadYaw(), target.getHeadYaw(), transition);
         float yaw = headYaw - bodyYaw;
         float pitch = Lerps.lerp(target.getPrevPitch(), target.getPitch(), transition);
         float limbSpeed = target.getLimbSpeed(transition);
         float limbPhase = target.getLimbPos(transition);
         float leaningPitch = target.getLeaningPitch(transition);
         boolean usingItem = ItemUsePose.get(target, true) != null || ItemUsePose.get(target, false) != null;
         float coefficient = 1.0F;
         if (isRolling) {
            coefficient = (float)(target.getVelocity().method_1027() / 0.2);
            coefficient = Math.max(1.0F, coefficient * coefficient * coefficient);
         }

         model.resetPose();
         if (target.isSneaking()) {
            model.applyPose(armature.getSneakingPose());

            for (ModelGroup group : model.getAllGroups()) {
               group.orient = null;
            }

            for (BOBJBone bone : model.getAllBOBJBones()) {
               bone.orient = null;
            }
         }

         if (model instanceof Model) {
            ModelGroup leftArm = null;
            ModelGroup rightArm = null;
            ModelGroup leftLeg = null;
            ModelGroup rightLeg = null;
            ModelGroup torso = null;
            ModelGroup headGroup = null;

            for (ModelGroup group : model.getAllGroups()) {
               if (!anchorBone.isEmpty() && group.id.equals(anchorBone)) {
                  if (target.isUsingRiptide()) {
                     group.current.rotationMode = Transform.RotationMode.QUATERNION;
                     group.current
                        .quat
                        .set(Matrices.toQuaternionZYXDegrees(-90.0F - pitch, 0.0F, 0.0F).mul(Matrices.toQuaternionZYXDegrees(0.0F, age * -75.0F, 0.0F)));
                  }

                  if (target.isFallFlying()) {
                     float roll = (float)target.getRoll() + transition;
                     float riptide = class_3532.method_15363(roll * roll / 100.0F, 0.0F, 1.0F);
                     if (!target.isUsingRiptide()) {
                        group.current.rotate.x = riptide * (-90.0F - pitch);
                     }

                     class_243 look = target.getRotationVec(transition);
                     class_243 velocity = target.lerpVelocity(transition);
                     double vl = velocity.method_37268();
                     double ll = look.method_37268();
                     if (vl > 0.0 && ll > 0.0) {
                        double m = (velocity.field_1352 * look.field_1352 + velocity.field_1350 * look.field_1350) / Math.sqrt(vl * ll);
                        double n = velocity.field_1352 * look.field_1350 - velocity.field_1350 * look.field_1352;
                        group.current.rotate.y = MathUtils.toDeg((float)(Math.signum(n) * Math.acos(m)));
                     }
                  } else if (leaningPitch > 0.0F) {
                     float newPitch = target.isTouchingWater() ? -90.0F - pitch : -90.0F;
                     group.current.rotate.x = class_3532.method_16439(leaningPitch, 0.0F, newPitch);
                     if (target.getEntityPose() == class_4050.field_18079) {
                        group.current.translate.y -= 8.0F;
                        group.current.translate.z += 4.8F;
                     }
                  }
               } else if (!headBone.isEmpty() && group.id.equals(headBone)) {
                  headGroup = group;
                  float sneakX = target.isSneaking() ? group.current.rotate.x - group.initial.rotate.x : 0.0F;
                  float sneakY = target.isSneaking() ? group.current.rotate.y - group.initial.rotate.y : 0.0F;
                  if (target.isSneaking()) {
                     group.current.rotate.x = group.initial.rotate.x;
                  }

                  group.current.rotate.y = -yaw;
                  if (isRolling) {
                     group.current.rotate.x = 45.0F;
                  } else if (leaningPitch > 0.0F) {
                     group.current.rotate.x = this.lerpAngle(leaningPitch, group.current.rotate.x, isInSwimmingPose ? 45.0F : -pitch);
                  } else {
                     group.current.rotate.x = -pitch;
                  }

                  group.current.rotate.x += sneakX;
                  group.current.rotate.y += sneakY;
               } else if (!rightArmBone.isEmpty() && group.id.equals(rightArmBone)) {
                  group.current.rotate.x = group.current.rotate.x
                     + MathUtils.toDeg(class_3532.method_15362(limbPhase * 0.6662F) * 2.0F * limbSpeed * 0.5F / coefficient);
                  group.current.rotate.z = group.current.rotate.z + MathUtils.toDeg(1.0F * (class_3532.method_15362(-age * 0.09F) * 0.05F + 0.05F));
                  group.current.rotate.x = group.current.rotate.x + MathUtils.toDeg(1.0F * class_3532.method_15374(-age * 0.067F) * 0.05F);
                  rightArm = group;
               } else if (!leftArmBone.isEmpty() && group.id.equals(leftArmBone)) {
                  group.current.rotate.x = group.current.rotate.x
                     + MathUtils.toDeg(class_3532.method_15362(limbPhase * 0.6662F + (float) Math.PI) * 2.0F * limbSpeed * 0.5F / coefficient);
                  group.current.rotate.z = group.current.rotate.z + MathUtils.toDeg(-1.0F * (class_3532.method_15362(-age * 0.09F) * 0.05F + 0.05F));
                  group.current.rotate.x = group.current.rotate.x + MathUtils.toDeg(-1.0F * class_3532.method_15374(-age * 0.067F) * 0.05F);
                  leftArm = group;
               } else if (!torsoBone.isEmpty() && group.id.equals(torsoBone)) {
                  torso = group;
               } else if (!rightLegBone.isEmpty() && group.id.equals(rightLegBone)) {
                  group.current.rotate.x = MathUtils.toDeg(class_3532.method_15362(limbPhase * 0.6662F + (float) Math.PI) * 1.4F * limbSpeed / coefficient);
                  rightLeg = group;
               } else if (!leftLegBone.isEmpty() && group.id.equals(leftLegBone)) {
                  group.current.rotate.x = MathUtils.toDeg(class_3532.method_15362(limbPhase * 0.6662F) * 1.4F * limbSpeed / coefficient);
                  leftLeg = group;
               }
            }

            if (target.isRiding()) {
               if (rightArm != null) {
                  rightArm.current.rotate.x = rightArm.current.rotate.x + -MathUtils.toDeg((float) (-Math.PI / 5));
               }

               if (leftArm != null) {
                  leftArm.current.rotate.x = leftArm.current.rotate.x + -MathUtils.toDeg((float) (-Math.PI / 5));
               }

               if (rightLeg != null) {
                  rightLeg.current.rotate.x = -MathUtils.toDeg(-1.4137167F);
                  rightLeg.current.rotate.y = -MathUtils.toDeg((float) (Math.PI / 10));
                  rightLeg.current.rotate.z = MathUtils.toDeg(0.07853982F);
               }

               if (leftLeg != null) {
                  leftLeg.current.rotate.x = -MathUtils.toDeg(-1.4137167F);
                  leftLeg.current.rotate.y = MathUtils.toDeg((float) (Math.PI / 10));
                  leftLeg.current.rotate.z = -MathUtils.toDeg(0.07853982F);
               }
            }

            if (leftArm != null && rightArm != null) {
               VanillaArmPoses.apply(
                  cubicBone(rightArm),
                  cubicBone(leftArm),
                  headGroup == null ? MathUtils.toRad(pitch) : -MathUtils.toRad(headGroup.current.rotate.x),
                  headGroup == null ? MathUtils.toRad(yaw) : -MathUtils.toRad(headGroup.current.rotate.y),
                  main,
                  offhand,
                  ItemUsePose.get(target, true),
                  ItemUsePose.get(target, false),
                  target.isSneaking(),
                  handSwingProgress > 0.0F
               );
            }

            if (handSwingProgress > 0.0F && torso != null && leftArm != null && rightArm != null) {
               torso.current.rotate.y = -MathUtils.toDeg(class_3532.method_15374(class_3532.method_15355(handSwingProgress) * (float) Math.PI * 2.0F) * 0.2F);
               leftArm.current.translate.z = leftArm.current.translate.z + (float)Math.sin((double)MathUtils.toRad(torso.current.rotate.y)) * 5.0F;
               leftArm.current.translate.x = leftArm.current.translate.x + ((float)Math.cos((double)MathUtils.toRad(torso.current.rotate.y)) * 5.0F - 5.0F);
               rightArm.current.translate.z = rightArm.current.translate.z - (float)Math.sin((double)MathUtils.toRad(torso.current.rotate.y)) * 5.0F;
               rightArm.current.translate.x = rightArm.current.translate.x - ((float)Math.cos((double)MathUtils.toRad(torso.current.rotate.y)) * 5.0F - 5.0F);
               rightArm.current.rotate.y = rightArm.current.rotate.y + torso.current.rotate.y;
               leftArm.current.rotate.y = leftArm.current.rotate.y + torso.current.rotate.y;
               leftArm.current.rotate.x = leftArm.current.rotate.x + torso.current.rotate.y;
               float var60 = 1.0F - handSwingProgress;
               var60 *= var60;
               var60 *= var60;
               var60 = 1.0F - var60;
               float headPitch = 0.0F;
               float swing1 = class_3532.method_15374(var60 * (float) Math.PI);
               float swign2 = class_3532.method_15374(handSwingProgress * (float) Math.PI) * -(headPitch - 0.7F) * 0.75F;
               rightArm.current.rotate.x = leftArm.current.rotate.x + MathUtils.toDeg(swing1 * 1.2F + swign2);
               rightArm.current.rotate.y = rightArm.current.rotate.y + torso.current.rotate.y * 2.0F;
               rightArm.current.rotate.z = rightArm.current.rotate.z + MathUtils.toDeg(class_3532.method_15374(handSwingProgress * (float) Math.PI) * -0.4F);
            }

            if (leaningPitch > 0.0F) {
               VanillaSwimPose.apply(
                  cubicBone(rightArm), cubicBone(leftArm), cubicBone(rightLeg), cubicBone(leftLeg), leaningPitch, limbPhase, handSwingProgress, usingItem
               );
            }
         } else {
            BOBJBone bobjLeftArm = null;
            BOBJBone bobjRightArm = null;
            BOBJBone bobjLeftLeg = null;
            BOBJBone bobjRightLeg = null;
            BOBJBone bobjHead = null;
            BOBJBone bobjTorso = null;

            for (BOBJBone bone : model.getAllBOBJBones()) {
               if (!anchorBone.isEmpty() && bone.name.equals(anchorBone)) {
                  if (target.isUsingRiptide()) {
                     bone.transform.rotationMode = Transform.RotationMode.QUATERNION;
                     bone.transform
                        .quat
                        .set(
                           Matrices.toQuaternionZYXRadians(MathUtils.toRad(-90.0F - pitch), 0.0F, 0.0F)
                              .mul(Matrices.toQuaternionZYXRadians(0.0F, MathUtils.toRad(age * -75.0F), 0.0F))
                        );
                  }

                  if (target.isFallFlying()) {
                     float rollx = (float)target.getRoll() + transition;
                     float riptidex = class_3532.method_15363(rollx * rollx / 100.0F, 0.0F, 1.0F);
                     if (!target.isUsingRiptide()) {
                        bone.transform.rotate.x = MathUtils.toRad(riptidex * (-90.0F - pitch));
                     }

                     class_243 look = target.getRotationVec(transition);
                     class_243 velocity = target.lerpVelocity(transition);
                     double vl = velocity.method_37268();
                     double ll = look.method_37268();
                     if (vl > 0.0 && ll > 0.0) {
                        double m = (velocity.field_1352 * look.field_1352 + velocity.field_1350 * look.field_1350) / Math.sqrt(vl * ll);
                        double n = velocity.field_1352 * look.field_1350 - velocity.field_1350 * look.field_1352;
                        bone.transform.rotate.y = (float)(Math.signum(n) * Math.acos(m));
                     }
                  } else if (leaningPitch > 0.0F) {
                     float newPitch = target.isTouchingWater() ? -90.0F - pitch : -90.0F;
                     bone.transform.rotate.x = MathUtils.toRad(class_3532.method_16439(leaningPitch, 0.0F, newPitch));
                     if (target.getEntityPose() == class_4050.field_18079) {
                        bone.transform.translate.y = bone.transform.translate.y - MathUtils.toRad(8.0F);
                        bone.transform.translate.z = bone.transform.translate.z + MathUtils.toRad(4.8F);
                     }
                  }
               } else if (!torsoBone.isEmpty() && bone.name.equals(torsoBone)) {
                  bobjTorso = bone;
               } else if (!headBone.isEmpty() && bone.name.equals(headBone)) {
                  bobjHead = bone;
                  float sneakXx = target.isSneaking() ? bone.transform.rotate.x : 0.0F;
                  float sneakYx = target.isSneaking() ? bone.transform.rotate.y : 0.0F;
                  if (target.isSneaking()) {
                     bone.transform.rotate.x = 0.0F;
                  }

                  bone.transform.rotate.y = MathUtils.toRad(-yaw);
                  if (isRolling) {
                     bone.transform.rotate.x = -MathUtils.toRad(45.0F);
                  } else if (leaningPitch > 0.0F) {
                     bone.transform.rotate.x = -MathUtils.toRad(this.lerpAngle(leaningPitch, bone.transform.rotate.x, isInSwimmingPose ? 45.0F : -pitch));
                  } else {
                     bone.transform.rotate.x = -MathUtils.toRad(-pitch);
                  }

                  bone.transform.rotate.x += sneakXx;
                  bone.transform.rotate.y += sneakYx;
               } else if (!rightArmBone.isEmpty() && bone.name.equals(rightArmBone)) {
                  bone.transform.rotate.x = bone.transform.rotate.x + class_3532.method_15362(limbPhase * 0.6662F) * 2.0F * limbSpeed * 0.5F / coefficient;
                  bone.transform.rotate.z = bone.transform.rotate.z - 1.0F * (class_3532.method_15362(-age * 0.09F) * 0.05F + 0.05F);
                  bone.transform.rotate.x = bone.transform.rotate.x + 1.0F * class_3532.method_15374(-age * 0.067F) * 0.05F;
                  bobjRightArm = bone;
               } else if (!leftArmBone.isEmpty() && bone.name.equals(leftArmBone)) {
                  bone.transform.rotate.x = bone.transform.rotate.x
                     + class_3532.method_15362(limbPhase * 0.6662F + (float) Math.PI) * 2.0F * limbSpeed * 0.5F / coefficient;
                  bone.transform.rotate.z = bone.transform.rotate.z - -1.0F * (class_3532.method_15362(-age * 0.09F) * 0.05F + 0.05F);
                  bone.transform.rotate.x = bone.transform.rotate.x + -1.0F * class_3532.method_15374(-age * 0.067F) * 0.05F;
                  bobjLeftArm = bone;
               } else if (!rightLegBone.isEmpty() && bone.name.equals(rightLegBone)) {
                  bone.transform.rotate.x = class_3532.method_15362(limbPhase * 0.6662F + (float) Math.PI) * 1.4F * limbSpeed / coefficient;
                  bobjRightLeg = bone;
               } else if (!leftLegBone.isEmpty() && bone.name.equals(leftLegBone)) {
                  bone.transform.rotate.x = class_3532.method_15362(limbPhase * 0.6662F) * 1.4F * limbSpeed / coefficient;
                  bobjLeftLeg = bone;
               }
            }

            if (target.isRiding()) {
               if (bobjRightArm != null) {
                  bobjRightArm.transform.rotate.x += (float) (Math.PI / 5);
               }

               if (bobjLeftArm != null) {
                  bobjLeftArm.transform.rotate.x += (float) (Math.PI / 5);
               }

               if (bobjRightLeg != null) {
                  bobjRightLeg.transform.rotate.x = 1.4137167F;
                  bobjRightLeg.transform.rotate.y = (float) (Math.PI / 10);
                  bobjRightLeg.transform.rotate.z = -0.07853982F;
               }

               if (bobjLeftLeg != null) {
                  bobjLeftLeg.transform.rotate.x = 1.4137167F;
                  bobjLeftLeg.transform.rotate.y = (float) (-Math.PI / 10);
                  bobjLeftLeg.transform.rotate.z = 0.07853982F;
               }
            }

            if (bobjLeftArm != null && bobjRightArm != null) {
               VanillaArmPoses.apply(
                  bobjBone(bobjRightArm),
                  bobjBone(bobjLeftArm),
                  bobjHead == null ? MathUtils.toRad(pitch) : bobjHead.transform.rotate.x,
                  bobjHead == null ? MathUtils.toRad(yaw) : -bobjHead.transform.rotate.y,
                  main,
                  offhand,
                  ItemUsePose.get(target, true),
                  ItemUsePose.get(target, false),
                  target.isSneaking(),
                  handSwingProgress > 0.0F
               );
            }

            if (handSwingProgress > 0.0F && bobjLeftArm != null && bobjRightArm != null) {
               float rotate = -MathUtils.toDeg(class_3532.method_15374(class_3532.method_15355(handSwingProgress) * (float) Math.PI * 2.0F) * 0.2F);
               if (bobjTorso != null) {
                  bobjTorso.transform.rotate.y = -MathUtils.toRad(rotate);
               }

               bobjLeftArm.transform.translate.z = bobjLeftArm.transform.translate.z - (float)Math.sin((double)MathUtils.toRad(rotate)) * 5.0F / 16.0F;
               bobjLeftArm.transform.translate.x = bobjLeftArm.transform.translate.x - ((float)Math.cos((double)MathUtils.toRad(rotate)) * 5.0F - 5.0F) / 16.0F;
               bobjRightArm.transform.translate.z = bobjRightArm.transform.translate.z + (float)Math.sin((double)MathUtils.toRad(rotate)) * 5.0F / 16.0F;
               bobjRightArm.transform.translate.x = bobjRightArm.transform.translate.x
                  + ((float)Math.cos((double)MathUtils.toRad(rotate)) * 5.0F - 5.0F) / 16.0F;
               bobjRightArm.transform.rotate.y = bobjRightArm.transform.rotate.y - MathUtils.toRad(rotate);
               bobjLeftArm.transform.rotate.y = bobjLeftArm.transform.rotate.y - MathUtils.toRad(rotate);
               bobjLeftArm.transform.rotate.x = bobjLeftArm.transform.rotate.x + MathUtils.toRad(rotate);
               float var65 = 1.0F - handSwingProgress;
               var65 *= var65;
               var65 *= var65;
               var65 = 1.0F - var65;
               float headPitch = 0.0F;
               float swing1 = class_3532.method_15374(var65 * (float) Math.PI);
               float swign2 = class_3532.method_15374(handSwingProgress * (float) Math.PI) * -(headPitch - 0.7F) * 0.75F;
               bobjRightArm.transform.rotate.x = MathUtils.toRad(bobjLeftArm.transform.rotate.x + MathUtils.toDeg(swing1 * 1.2F + swign2));
               bobjRightArm.transform.rotate.y = bobjRightArm.transform.rotate.y - MathUtils.toRad(rotate * 2.0F);
               bobjRightArm.transform.rotate.z = bobjRightArm.transform.rotate.z - class_3532.method_15374(handSwingProgress * (float) Math.PI) * -0.4F;
            }

            if (leaningPitch > 0.0F) {
               VanillaSwimPose.apply(
                  bobjBone(bobjRightArm),
                  bobjBone(bobjLeftArm),
                  bobjBone(bobjRightLeg),
                  bobjBone(bobjLeftLeg),
                  leaningPitch,
                  limbPhase,
                  handSwingProgress,
                  usingItem
               );
            }
         }

         if (this.basePost != null) {
            this.basePost.postApply(target, armature.getModel(), transition);
         }
      }
   }

   private static VanillaBone cubicBone(ModelGroup group) {
      return group == null ? null : new VanillaBone() {
         @Override
         public float pitch() {
            return -MathUtils.toRad(group.current.rotate.x);
         }

         @Override
         public void pitch(float pitch) {
            group.current.rotate.x = -MathUtils.toDeg(pitch);
         }

         @Override
         public float yaw() {
            return -MathUtils.toRad(group.current.rotate.y);
         }

         @Override
         public void yaw(float yaw) {
            group.current.rotate.y = -MathUtils.toDeg(yaw);
         }

         @Override
         public float roll() {
            return MathUtils.toRad(group.current.rotate.z);
         }

         @Override
         public void roll(float roll) {
            group.current.rotate.z = MathUtils.toDeg(roll);
         }
      };
   }

   private static VanillaBone bobjBone(BOBJBone bone) {
      return bone == null ? null : new VanillaBone() {
         @Override
         public float pitch() {
            return -bone.transform.rotate.x;
         }

         @Override
         public void pitch(float pitch) {
            bone.transform.rotate.x = -pitch;
         }

         @Override
         public float yaw() {
            return bone.transform.rotate.y;
         }

         @Override
         public void yaw(float yaw) {
            bone.transform.rotate.y = yaw;
         }

         @Override
         public float roll() {
            return -bone.transform.rotate.z;
         }

         @Override
         public void roll(float roll) {
            bone.transform.rotate.z = -roll;
         }
      };
   }

   @Override
   public void playAnimation(String name) {
   }

   protected float lerpAngle(float a, float b, float magnitude) {
      float factor = (magnitude - b) % 360.0F;
      if (factor < -180.0F) {
         factor += 360.0F;
      }

      if (factor >= 180.0F) {
         factor -= 360.0F;
      }

      return b + a * factor;
   }
}
