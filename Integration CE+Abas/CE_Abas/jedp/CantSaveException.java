package de.abas.ceks.jedp;

public class CantSaveException extends EDPException {
   public CantSaveException(String message) {
      super(message);
   }

   public CantSaveException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   CantSaveException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
