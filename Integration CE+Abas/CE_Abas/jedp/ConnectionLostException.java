package de.abas.ceks.jedp;

public class ConnectionLostException extends EDPRuntimeException {
   public ConnectionLostException(String endMessage) {
      super(endMessage);
   }

   public ConnectionLostException(Throwable cause) {
      super(cause);
   }

   public String getMessage() {
      return super.getMessage();
   }
}
