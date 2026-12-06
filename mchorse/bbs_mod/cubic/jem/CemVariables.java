package mchorse.bbs_mod.cubic.jem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.math.Variable;

public class CemVariables {
   private final Map<String, Double> values = new HashMap<>();

   public void load(List<Variable> variables) {
      for (Variable variable : variables) {
         variable.set(this.values.getOrDefault(variable.getName(), 0.0));
      }
   }

   public void store(List<Variable> variables) {
      for (Variable variable : variables) {
         this.values.put(variable.getName(), variable.doubleValue());
      }
   }

   public void clear() {
      this.values.clear();
   }
}
