package mchorse.bbs_mod.coop.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RemoteCursor {
   private final String username;
   private int color;
   private String filmId;
   private int panelType;
   private int replayIndex;
   private float currentTick;
   private float targetTick;
   private float currentNormY;
   private float targetNormY;
   private String sheetId;
   private List<Integer> selectedKeyframes = Collections.emptyList();
   private long lastUpdateMs;

   public RemoteCursor(String var1, int var2) {
      this.username = var1 == null ? "Unknown" : var1;
      this.color = var2;
      this.lastUpdateMs = System.currentTimeMillis();
   }

   public String getUsername() {
      return this.username;
   }

   public int getColor() {
      return this.color;
   }

   public void setColor(int var1) {
      this.color = var1;
   }

   public String getFilmId() {
      return this.filmId;
   }

   public int getPanelType() {
      return this.panelType;
   }

   public int getReplayIndex() {
      return this.replayIndex;
   }

   public float getCurrentTick() {
      return this.currentTick;
   }

   public float getTargetTick() {
      return this.targetTick;
   }

   public float getCurrentNormY() {
      return this.currentNormY;
   }

   public float getTargetNormY() {
      return this.targetNormY;
   }

   public String getSheetId() {
      return this.sheetId;
   }

   public List<Integer> getSelectedKeyframes() {
      return this.selectedKeyframes;
   }

   public long getLastUpdateMs() {
      return this.lastUpdateMs;
   }

   public boolean isExpired() {
      return System.currentTimeMillis() - this.lastUpdateMs > 7000L;
   }

   public void update(String var1, int var2, int var3, float var4, float var5, String var6, List<Integer> var7) {
      this.filmId = var1 == null ? "" : var1;
      this.panelType = var2;
      this.replayIndex = var3;
      this.targetTick = var4;
      this.targetNormY = var5;
      this.sheetId = var6 == null ? "" : var6;
      this.selectedKeyframes = (List<Integer>)(var7 == null ? Collections.emptyList() : new ArrayList<>(var7));
      this.lastUpdateMs = System.currentTimeMillis();
      if (Math.abs(this.currentTick - this.targetTick) > 200.0F) {
         this.currentTick = this.targetTick;
      }

      if (Math.abs(this.currentNormY - this.targetNormY) > 0.8F) {
         this.currentNormY = this.targetNormY;
      }
   }

   public void interpolate(float var1) {
      float var2 = Math.max(0.05F, Math.min(1.0F, var1 * 0.45F));
      this.currentTick = this.currentTick + (this.targetTick - this.currentTick) * var2;
      this.currentNormY = this.currentNormY + (this.targetNormY - this.currentNormY) * var2;
   }
}
