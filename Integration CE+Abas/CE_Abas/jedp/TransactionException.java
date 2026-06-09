package de.abas.ceks.jedp;

public class TransactionException extends EDPException {
   public TransactionException(String message) {
      super(message);
   }

   public TransactionException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   TransactionException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
