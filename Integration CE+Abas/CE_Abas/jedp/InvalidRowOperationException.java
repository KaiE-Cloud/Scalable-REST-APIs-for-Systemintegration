package de.abas.ceks.jedp;

public class InvalidRowOperationException extends EDPException {
   public InvalidRowOperationException(String message) {
      super(message);
   }

   public InvalidRowOperationException(String message, Throwable cause) {
      super(message, cause);
   }

   public InvalidRowOperationException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   InvalidRowOperationException(NegativeAcknowledgeException nak) {
      super(nak);
   }

   protected String normalizeRowSpec(String rowSpec) {
      return rowSpec == null ? "" : rowSpec;
   }
}
