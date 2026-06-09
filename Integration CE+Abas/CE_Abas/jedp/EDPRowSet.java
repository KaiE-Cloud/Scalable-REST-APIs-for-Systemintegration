package de.abas.ceks.jedp;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class EDPRowSet implements Serializable {
   private static final long serialVersionUID = 1L;
   private final List<EDPRowRange> rangeList;
   private final EDPEditorSelectionCriteria selectionCriteria;
   private final EDPRowSet.RowSetType type;
   public static final EDPRowSet ALL_ROWS = new EDPRowSet();

   private EDPRowSet() {
      this.type = EDPRowSet.RowSetType.ALL;
      this.rangeList = null;
      this.selectionCriteria = null;
   }

   public EDPRowSet(EDPRowRange... ranges) {
      this.type = EDPRowSet.RowSetType.RANGE_LIST;
      this.selectionCriteria = null;
      if (ranges == null) {
         this.rangeList = null;
      } else {
         this.rangeList = new ArrayList(Arrays.asList(ranges));
      }

   }

   public EDPRowSet(EDPEditorSelectionCriteria selectionCriteria) {
      this.type = EDPRowSet.RowSetType.SELECTION;
      this.rangeList = null;
      this.selectionCriteria = selectionCriteria;
   }

   public String toString() {
      switch(this.type) {
      case RANGE_LIST:
         if (this.rangeList != null && this.rangeList.size() != 0) {
            Iterator<EDPRowRange> rangeIter = this.rangeList.iterator();
            StringBuilder b = new StringBuilder(((EDPRowRange)rangeIter.next()).toString());

            while(rangeIter.hasNext()) {
               b.append(';').append(((EDPRowRange)rangeIter.next()).toString());
            }

            return b.toString();
         } else {
            return "";
         }
      case ALL:
         return "*";
      case SELECTION:
         return "$,," + this.selectionCriteria.toString();
      default:
         throw new IllegalStateException();
      }
   }

   private static enum RowSetType {
      RANGE_LIST,
      ALL,
      SELECTION;
   }
}
