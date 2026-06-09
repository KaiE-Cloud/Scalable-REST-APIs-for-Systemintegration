package de.abas.ceks.jedp;

public class CantExecuteShellException extends EDPException {
   public CantExecuteShellException(String message) {
      super(message);
   }

   public CantExecuteShellException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   CantExecuteShellException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
