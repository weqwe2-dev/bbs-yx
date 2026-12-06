package mchorse.bbs_mod.utils.resources;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.resources.Link;

public class MultiLinkManager {
   private static int id = 0;
   private static Map<Link, List<MultiLinkManager.Pair>> map = new HashMap<>();

   public static int getId(MultiLink location) {
      if (location.children.isEmpty()) {
         return -1;
      } else {
         Link keyRL = location.children.get(0).path;
         List<MultiLinkManager.Pair> pairs = map.computeIfAbsent(keyRL, k -> new ArrayList<>());

         for (MultiLinkManager.Pair pair : pairs) {
            if (pair.link.equals(location)) {
               return pair.id;
            }
         }

         int newId = id;
         pairs.add(new MultiLinkManager.Pair(newId, (MultiLink)location.copy()));
         id++;
         return newId;
      }
   }

   private static class Pair {
      public int id;
      public MultiLink link;

      public Pair(int id, MultiLink link) {
         this.id = id;
         this.link = link;
      }
   }
}
