package de.abas.ceks.jedp;

import java.util.List;

public class InvalidQueryException extends EDPException {
   public InvalidQueryException(String message) {
      this(message, 0);
   }

   public InvalidQueryException(String message, int messageNumber) {
      this(message, messageNumber, (List)null);
   }

   public InvalidQueryException(String message, List<EDPMessage> errorMessages) {
      this(message, 0, errorMessages);
   }

   public InvalidQueryException(String message, int messageNumber, List<EDPMessage> errorMessages) {
      super(message, messageNumber, (String)null, errorMessages, (Throwable)null);
   }

   InvalidQueryException(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
