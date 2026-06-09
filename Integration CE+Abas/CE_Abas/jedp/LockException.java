package de.abas.ceks.jedp;

public class LockException extends EDPException {
   public LockException(String message) {
      super(message);
   }

   public LockException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   LockException(NegativeAcknowledgeException nak) {
      this(nak.getMessage(), nak.getMessageNumber());
   }
}
