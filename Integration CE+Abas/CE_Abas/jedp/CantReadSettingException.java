package de.abas.ceks.jedp;

public class CantReadSettingException extends EDPException {
   public CantReadSettingException(String message) {
      super(message);
   }

   public CantReadSettingException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   CantReadSettingException(NegativeAcknowledgeException nak) {
      super(nak);
   }

   CantReadSettingException(Throwable cause) {
      super(cause);
   }
}
