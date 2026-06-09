package de.abas.ceks.jedp;

import java.util.List;

public class EDPFatalServerError extends EDPError {
   public EDPFatalServerError(String message, int messageNumber) {
      this(message, messageNumber, (List)null);
   }

   EDPFatalServerError(String message, int messageNumber, List<EDPMessage> edpMessages) {
      super(message, messageNumber, (Throwable)null, edpMessages);
   }

   public EDPFatalServerError(String message) {
      this(message, 0);
   }
}
