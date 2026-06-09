package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPFieldAddress implements Serializable {
   private static final long serialVersionUID = 1L;
   private final EDPRowAddress rowAddress;
   private final String fieldName;

   public EDPFieldAddress(String fieldName) {
      this(EDPRowAddress.HEAD, fieldName);
   }

   public EDPFieldAddress(int row, String fieldName) {
      this(new EDPRowAddress(row), fieldName);
   }

   public EDPFieldAddress(String rowSpec, String fieldName) {
      this(new EDPRowAddress(rowSpec), fieldName);
   }

   public EDPFieldAddress(EDPRowAddress rowAddress, String fieldName) {
      this.rowAddress = rowAddress == null ? EDPRowAddress.HEAD : rowAddress;
      if (fieldName == null) {
         throw new NullPointerException("field name must not be null");
      } else {
         this.fieldName = fieldName;
      }
   }

   public EDPRowAddress getRowAddress() {
      return this.rowAddress;
   }

   public String getFieldName() {
      return this.fieldName;
   }

   public String toString() {
      String rowSpec = this.rowAddress.toString();
      return rowSpec.length() == 0 ? this.fieldName : this.fieldName + "(" + rowSpec + ")";
   }
}
