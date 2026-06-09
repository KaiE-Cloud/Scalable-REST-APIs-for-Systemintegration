package de.abas.ceks.jedp;

public class CantLoginException extends CantBeginSessionException {
   public CantLoginException(String message) {
      super(message);
   }

   public CantLoginException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   public CantLoginException(Throwable cause) {
      super(cause);
   }

   public CantLoginException(String message, Throwable cause) {
      super(message, cause);
   }
}
