package mchorse.bbs_mod.math;

import java.util.HashSet;
import java.util.Set;

public enum Operation {
   ADD("+", 1) {
      @Override
      public double calculate(double a, double b) {
         return a + b;
      }
   },
   SUB("-", 1) {
      @Override
      public double calculate(double a, double b) {
         return a - b;
      }
   },
   MUL("*", 2) {
      @Override
      public double calculate(double a, double b) {
         return a * b;
      }
   },
   DIV("/", 2) {
      @Override
      public double calculate(double a, double b) {
         return a / (b == 0.0 ? 1.0 : b);
      }
   },
   MOD("%", 2) {
      @Override
      public double calculate(double a, double b) {
         return a % b;
      }
   },
   POW("^", 3) {
      @Override
      public double calculate(double a, double b) {
         return Math.pow(a, b);
      }
   },
   AND("&&", -3) {
      @Override
      public double calculate(double a, double b) {
         return isTrue(a) && isTrue(b) ? 1.0 : 0.0;
      }
   },
   OR("||", -3) {
      @Override
      public double calculate(double a, double b) {
         return !isTrue(a) && !isTrue(b) ? 0.0 : 1.0;
      }
   },
   SHIFT_LEFT("<<", 0) {
      @Override
      public double calculate(double a, double b) {
         return (double)((int)a << (int)b);
      }
   },
   SHIFT_RIGHT(">>", 0) {
      @Override
      public double calculate(double a, double b) {
         return (double)((int)a >> (int)b);
      }
   },
   BIT_AND("&", -1) {
      @Override
      public double calculate(double a, double b) {
         return (double)((int)a & (int)b);
      }
   },
   BIT_OR("|", -1) {
      @Override
      public double calculate(double a, double b) {
         return (double)((int)a | (int)b);
      }
   },
   BIT_XOR("^^", -1) {
      @Override
      public double calculate(double a, double b) {
         return (double)((int)a ^ (int)b);
      }
   },
   LESS("<", -2) {
      @Override
      public double calculate(double a, double b) {
         return a < b ? 1.0 : 0.0;
      }
   },
   LESS_THAN("<=", -2) {
      @Override
      public double calculate(double a, double b) {
         return !(a < b) && !equals(a, b) ? 0.0 : 1.0;
      }
   },
   GREATER_THAN(">=", -2) {
      @Override
      public double calculate(double a, double b) {
         return !(a > b) && !equals(a, b) ? 0.0 : 1.0;
      }
   },
   GREATER(">", -2) {
      @Override
      public double calculate(double a, double b) {
         return a > b ? 1.0 : 0.0;
      }
   },
   EQUALS("==", -2) {
      @Override
      public double calculate(double a, double b) {
         return equals(a, b) ? 1.0 : 0.0;
      }
   },
   NOT_EQUALS("!=", -2) {
      @Override
      public double calculate(double a, double b) {
         return !equals(a, b) ? 1.0 : 0.0;
      }
   };

   public static final Set<String> OPERATORS = new HashSet<>();
   public final String sign;
   public final int value;

   public static boolean equals(double a, double b) {
      return Math.abs(a - b) < 1.0E-5;
   }

   public static boolean isTrue(double value) {
      return !equals(value, 0.0);
   }

   private Operation(String sign, int value) {
      this.sign = sign;
      this.value = value;
   }

   public abstract double calculate(double var1, double var3);

   static {
      for (Operation op : values()) {
         OPERATORS.add(op.sign);
      }
   }
}
