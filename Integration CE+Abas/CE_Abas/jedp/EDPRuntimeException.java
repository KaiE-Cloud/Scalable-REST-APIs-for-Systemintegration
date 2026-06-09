package de.abas.ceks.jedp;

public class EDPRuntimeException extends RuntimeException {
   private static final long serialVersionUID = 1L;

   public EDPRuntimeException() {
   }

   public EDPRuntimeException(String message, Throwable cause) {
      super(message, cause);
   }

   public EDPRuntimeException(String message) {
      super(message);
   }

   public EDPRuntimeException(Throwable cause) {
      super(cause);
   }
}
