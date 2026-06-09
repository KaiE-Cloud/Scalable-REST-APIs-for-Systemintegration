package de.abas.ceks.jedp;

public class CantInsertRowException extends InvalidRowOperationException {
   private String row;

   public CantInsertRowException(String message, String rowSpec) {
      this(message, 0, rowSpec);
   }

   public CantInsertRowException(String message, String rowSpec, Throwable cause) {
      super(message, cause);
      this.row = this.normalizeRowSpec(rowSpec);
   }

   public CantInsertRowException(String message, int messageNumber, String rowSpec) {
      super(message, messageNumber);
      this.row = this.normalizeRowSpec(rowSpec);
   }

   CantInsertRowException(NegativeAcknowledgeException nak, String rowSpec) {
      super(nak);
      this.row = this.normalizeRowSpec(rowSpec);
   }

   public String getRowSpec() {
      return this.row;
   }
}
