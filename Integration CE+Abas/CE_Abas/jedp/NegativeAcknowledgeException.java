package de.abas.ceks.jedp;

import java.util.LinkedList;
import java.util.List;

class NegativeAcknowledgeException extends Exception {
   private int messageNumber;
   private String context;
   private final List<EDPMessage> errorMessages;

   public NegativeAcknowledgeException(String message, Throwable cause) {
      this(message, 0, (String)null, (List)null, cause);
   }

   NegativeAcknowledgeException(String message, int messageNumber, String context, List<EDPMessage> errorMessages, Throwable cause) {
      super(message, cause);
      this.context = "";
      this.messageNumber = messageNumber;
      this.context = context;
      this.errorMessages = errorMessages == null ? new LinkedList() : new LinkedList(errorMessages);
   }

   int getMessageNumber() {
      return this.messageNumber;
   }

   String getContext() {
      return this.context;
   }

   List<EDPMessage> getErrorMessages() {
      return this.errorMessages;
   }
}
