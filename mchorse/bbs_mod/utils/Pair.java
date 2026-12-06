package mchorse.bbs_mod.utils;

import java.util.Objects;

public class Pair<A, B> {
   public A a;
   public B b;

   public Pair() {
   }

   public Pair(A a, B b) {
      this.set(a, b);
   }

   public void set(A a, B b) {
      this.a = a;
      this.b = b;
   }

   @Override
   public boolean equals(Object obj) {
      if (super.equals(obj)) {
         return true;
      } else {
         return !(obj instanceof Pair pair) ? false : Objects.equals(this.a, pair.a) && Objects.equals(this.b, pair.b);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.a, this.b);
   }
}
