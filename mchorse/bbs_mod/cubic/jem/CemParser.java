package mchorse.bbs_mod.cubic.jem;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mchorse.bbs_mod.cubic.jem.functions.Between;
import mchorse.bbs_mod.cubic.jem.functions.CemLerp;
import mchorse.bbs_mod.cubic.jem.functions.CemMax;
import mchorse.bbs_mod.cubic.jem.functions.CemMin;
import mchorse.bbs_mod.cubic.jem.functions.CemRandom;
import mchorse.bbs_mod.cubic.jem.functions.EqualsEpsilon;
import mchorse.bbs_mod.cubic.jem.functions.Fmod;
import mchorse.bbs_mod.cubic.jem.functions.Frac;
import mchorse.bbs_mod.cubic.jem.functions.If;
import mchorse.bbs_mod.cubic.jem.functions.In;
import mchorse.bbs_mod.cubic.jem.functions.Print;
import mchorse.bbs_mod.cubic.jem.functions.Signum;
import mchorse.bbs_mod.cubic.jem.functions.Tan;
import mchorse.bbs_mod.cubic.jem.functions.ToDeg;
import mchorse.bbs_mod.cubic.jem.functions.ToRad;
import mchorse.bbs_mod.cubic.jem.functions.WrapRad;
import mchorse.bbs_mod.math.Constant;
import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.MathBuilder;
import mchorse.bbs_mod.math.Variable;
import mchorse.bbs_mod.math.functions.classic.Ln;

public class CemParser extends MathBuilder {
   private static final Pattern NBT_CALL = Pattern.compile("(?<![A-Za-z0-9_.])nbt\\s*\\(");

   public CemParser() {
      this.register("pi", Math.PI);
      this.register("true", 1.0);
      this.register("false", 0.0);
      this.functions.put("tan", Tan.class);
      this.functions.put("frac", Frac.class);
      this.functions.put("signum", Signum.class);
      this.functions.put("fmod", Fmod.class);
      this.functions.put("torad", ToRad.class);
      this.functions.put("todeg", ToDeg.class);
      this.functions.put("log", Ln.class);
      this.functions.put("wraprad", WrapRad.class);
      this.functions.put("between", Between.class);
      this.functions.put("equals", EqualsEpsilon.class);
      this.functions.put("in", In.class);
      this.functions.put("if", If.class);
      this.functions.put("ifb", If.class);
      this.functions.put("print", Print.class);
      this.functions.put("printb", Print.class);
      this.functions.put("lerp", CemLerp.class);
      this.functions.put("random", CemRandom.class);
      this.functions.put("max", CemMax.class);
      this.functions.put("min", CemMin.class);
   }

   public IExpression parseExpression(String expression) {
      try {
         return this.parse(this.preprocess(expression));
      } catch (Exception var3) {
         System.err.println("Failed to parse CEM expression: " + expression);
         return new Constant(0.0);
      }
   }

   private String preprocess(String expression) {
      expression = stripNbtCalls(expression);
      return expression.replaceAll("(^|[-+*/%^&|<>=!(,])\\s*\\+", "$1");
   }

   static String stripNbtCalls(String expression) {
      Matcher matcher = NBT_CALL.matcher(expression);
      StringBuilder out = new StringBuilder(expression.length());
      int from = 0;

      while (matcher.find(from)) {
         int close = closingParen(expression, matcher.end() - 1);
         out.append(expression, from, matcher.start()).append('0');
         from = close < 0 ? expression.length() : close + 1;
      }

      return out.append(expression, from, expression.length()).toString();
   }

   private static int closingParen(String expression, int open) {
      int depth = 0;

      for (int i = open; i < expression.length(); i++) {
         char c = expression.charAt(i);
         if (c == '(') {
            depth++;
         } else if (c == ')') {
            if (--depth == 0) {
               return i;
            }
         }
      }

      return -1;
   }

   public Variable getOrCreateVariable(String name) {
      return this.getVariable(name);
   }

   public void setValue(String name, double value) {
      this.getVariable(name).set(value);
   }

   @Override
   protected boolean isOperator(String s) {
      return !s.equals(":") && !s.equals("?") ? super.isOperator(s) : false;
   }

   @Override
   protected Variable getVariable(String name) {
      Variable variable = this.variables.get(name);
      if (variable == null) {
         variable = new Variable(name, 0.0);
         this.register(variable);
      }

      return variable;
   }
}
