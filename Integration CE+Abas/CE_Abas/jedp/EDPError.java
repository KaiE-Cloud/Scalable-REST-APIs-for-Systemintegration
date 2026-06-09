package de.abas.ceks.jedp;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class EDPError extends Error {
   private static final long serialVersionUID = 1L;
   private final int msgNumber;
   protected final List<EDPMessage> errorMessageList;

   EDPError(String message) {
      this(message, 0, (NegativeAcknowledgeException)null);
   }

   EDPError(String message, int messageNumber) {
      this(message, messageNumber, (NegativeAcknowledgeException)null);
   }

   EDPError(NegativeAcknowledgeException nak) {
      this(nak.getMessage(), nak.getMessageNumber(), nak);
   }

   EDPError(String message, int messageNumber, NegativeAcknowledgeException nak) {
      this(message, messageNumber, nak, nak != null ? nak.getErrorMessages() : null);
   }

   EDPError(String message, int messageNumber, Throwable cause, List<EDPMessage> errorMessageList) {
      super(message, cause);
      this.errorMessageList = errorMessageList == null ? Collections.emptyList() : errorMessageList;
      this.msgNumber = messageNumber;
   }

   public int getMessageNumber() {
      return this.msgNumber;
   }

   protected String getDetailedMessage() {
      return super.getMessage();
   }

   public String getMessage() {
      if (this.errorMessageList.size() <= 0) {
         return this.getDetailedMessage();
      } else {
         StringBuilder message = new StringBuilder(this.getDetailedMessage());
         Iterator i$ = this.errorMessageList.iterator();

         while(i$.hasNext()) {
            EDPMessage msg = (EDPMessage)i$.next();
            message.append('\n').append(msg.getMessageText());
         }

         return message.toString();
      }
   }

   public List<EDPMessage> getErrorMessages() {
      return this.errorMessageList;
   }

   NegativeAcknowledgeException getNAK() {
      return this.getCause() != null && this.getCause() instanceof NegativeAcknowledgeException ? (NegativeAcknowledgeException)this.getCause() : null;
   }
}
