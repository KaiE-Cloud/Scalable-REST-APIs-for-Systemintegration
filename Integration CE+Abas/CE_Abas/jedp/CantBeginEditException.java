package de.abas.ceks.jedp;

public class CantBeginEditException extends EDPException {
   public CantBeginEditException(String message) {
      super(message);
   }

   public CantBeginEditException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   CantBeginEditException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
