package de.abas.ceks.jedp;

public class CantBeginSessionException extends EDPException {
   public CantBeginSessionException(Throwable cause) {
      super(cause);
   }

   public CantBeginSessionException(String message) {
      super(message);
   }

   public CantBeginSessionException(String message, Throwable cause) {
      super(message, cause);
   }

   public CantBeginSessionException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   public CantBeginSessionException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
