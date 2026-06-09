package de.abas.ceks.jedp;

public class CantMoveRowsException extends InvalidRowOperationException {
   private String fromRows;
   private String toRow;

   public CantMoveRowsException(String message, String fromRows, String toRow) {
      this(message, 0, fromRows, toRow);
   }

   public CantMoveRowsException(String message, int messageNumber, String fromRows, String toRow) {
      super(message, messageNumber);
      this.setRowSpecs(fromRows, toRow);
   }

   CantMoveRowsException(NegativeAcknowledgeException nak, String fromRows, String toRow) {
      super(nak);
      this.setRowSpecs(fromRows, toRow);
   }

   private void setRowSpecs(String fromRows, String toRow) {
      this.fromRows = this.normalizeRowSpec(fromRows);
      this.toRow = this.normalizeRowSpec(toRow);
   }

   public String getFromRows() {
      return this.fromRows;
   }

   public String getToRow() {
      return this.toRow;
   }
}
