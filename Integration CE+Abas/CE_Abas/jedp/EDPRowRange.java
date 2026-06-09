package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPRowRange implements Serializable {
   private static final long serialVersionUID = 1L;
   protected final String fromRowSpec;
   protected final String toRowSpec;

   public EDPRowRange(int from, int to) {
      this(String.valueOf(from), String.valueOf(to));
   }

   public EDPRowRange(String fromRowSpec, String toRowSpec) {
      this.fromRowSpec = fromRowSpec == null ? "" : fromRowSpec;
      this.toRowSpec = toRowSpec == null ? "" : toRowSpec;
   }

   public String getFromRowSpec() {
      return this.fromRowSpec;
   }

   public String getToRowSpec() {
      return this.toRowSpec;
   }

   public String toString() {
      return (this.fromRowSpec.length() == 0 ? "1" : this.fromRowSpec) + "-" + this.toRowSpec;
   }
}
