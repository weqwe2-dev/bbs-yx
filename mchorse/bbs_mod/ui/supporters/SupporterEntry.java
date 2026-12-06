package mchorse.bbs_mod.ui.supporters;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.resources.Link;

public final class SupporterEntry {
   public static final String ATROCHAOS_URL = "https://www.youtube.com/@AtroChaosMC";
   public static final List<SupporterEntry> ALL = Collections.unmodifiableList(
      Arrays.asList(
         new SupporterEntry(
            "AtroChaos",
            "BBS MS Creator",
            "CREATOR",
            "https://www.youtube.com/@AtroChaosMC",
            -38091,
            true,
            Link.assets("textures/supporters/atrochaos_logo.png"),
            Link.assets("textures/supporters/atrochaos_banner.png")
         ),
         new SupporterEntry(
            "GarlianMC",
            "Featured Supporter",
            "SUPPORTER",
            "https://www.youtube.com/channel/UCu0pEM-EMWuB6WNMk4XMe9A",
            -13058568,
            false,
            Link.assets("textures/supporters/garlianmc_logo.png"),
            Link.assets("textures/supporters/garlianmc_banner.png")
         ),
         new SupporterEntry(
            "StandBy",
            "Featured Supporter",
            "SUPPORTER",
            "https://www.youtube.com/channel/UCa0JqLZtXSRVTsN5ly4QbxQ",
            -5745161,
            false,
            Link.assets("textures/supporters/standby_logo.png"),
            Link.assets("textures/supporters/standby_banner.png")
         ),
         new SupporterEntry(
            "RytixMC",
            "Featured Supporter",
            "SUPPORTER",
            "https://www.youtube.com/channel/UCdAWGAkfIjtYFWV2llOyMDQ",
            -14498466,
            false,
            Link.assets("textures/supporters/rytixmc_logo.png"),
            Link.assets("textures/supporters/rytixmc_banner.png")
         ),
         new SupporterEntry(
            "yloeMC",
            "Featured Supporter",
            "SUPPORTER",
            "https://www.youtube.com/@yloeMC",
            -680437,
            false,
            Link.assets("textures/supporters/yloemc_logo.png"),
            Link.assets("textures/supporters/yloemc_banner.png")
         )
      )
   );
   public final String name;
   public final String role;
   public final String badge;
   public final String url;
   public final int accentColor;
   public final boolean creator;
   public final Link logo;
   public final Link banner;

   public SupporterEntry(String var1, String var2, String var3, String var4, int var5, boolean var6, Link var7, Link var8) {
      this.name = var1;
      this.role = var2;
      this.badge = var3;
      this.url = var4;
      this.accentColor = var5;
      this.creator = var6;
      this.logo = var7;
      this.banner = var8;
   }

   public static SupporterEntry getRotatingSpotlight(long var0) {
      int var2 = (int)(Math.max(0L, System.currentTimeMillis() - var0) / 4500L % (long)ALL.size());
      return ALL.get(var2);
   }
}
