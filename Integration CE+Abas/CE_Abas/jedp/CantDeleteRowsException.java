package de.abas.ceks.jedp;

public class CantDeleteRowsException extends InvalidRowOperationException {
   private String rows;

   public CantDeleteRowsException(String message, String rowSpec) {
      this(message, 0, rowSpec);
   }

   public CantDeleteRowsException(String message, int messageNumber, String rowSpec) {
      super(message, messageNumber);
      this.rows = this.normalizeRowSpec(rowSpec);
   }

   CantDeleteRowsException(NegativeAcknowledgeException nak, String rowSpec) {
      super(nak);
      this.rows = this.normalizeRowSpec(rowSpec);
   }

   public String getRowSpec() {
      return this.rows;
   }
}
