package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPRowAddress extends EDPRowRange implements Serializable {
   private static final long serialVersionUID = 1L;
   protected final int rowNumber;
   protected final EDPEditorSelectionCriteria selectionCriteria;
   public static final EDPRowAddress HEAD = new EDPRowAddress("");
   public static final EDPRowAddress LAST_ROW = new EDPRowAddress("#");
   public static final EDPRowAddress CURRENT_ROW = new EDPRowAddress(".");

   public EDPRowAddress(int rowNumber) {
      this(rowNumber == 0 ? "" : String.valueOf(rowNumber), rowNumber, (EDPEditorSelectionCriteria)null);
   }

   public EDPRowAddress(String rowSpec) {
      this(rowSpec, -1, (EDPEditorSelectionCriteria)null);
   }

   public EDPRowAddress(EDPEditorSelectionCriteria selectionCriteria) {
      this((String)null, -1, selectionCriteria);
   }

   protected EDPRowAddress(String rowSpec, int rowNumber, EDPEditorSelectionCriteria selectionCriteria) {
      super(rowSpec, rowSpec);
      this.rowNumber = rowNumber;
      this.selectionCriteria = selectionCriteria;
   }

   int getRowNumber() {
      return this.rowNumber;
   }

   public String toString() {
      return this.selectionCriteria == null ? this.fromRowSpec : "$,," + this.selectionCriteria.toString();
   }
}
