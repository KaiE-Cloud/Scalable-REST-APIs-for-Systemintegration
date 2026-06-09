package de.abas.ceks.jedp;

public class RecordLockedException extends CantBeginEditException {
   RecordLockedException(String message) {
      super(message);
   }

   public RecordLockedException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   RecordLockedException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
