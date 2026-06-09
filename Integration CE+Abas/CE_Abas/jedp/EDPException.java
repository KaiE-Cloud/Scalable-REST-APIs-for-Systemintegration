package de.abas.ceks.jedp;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class EDPException extends Exception {
   private final int msgNumber;
   private final String context;
   protected final List<EDPMessage> errorMessageList;

   public EDPException() {
      this("");
   }

   public EDPException(String message) {
      this(message, 0);
   }

   public EDPException(Throwable cause) {
      this(cause.getMessage(), cause);
   }

   public EDPException(String message, Throwable cause) {
      this(message, 0, (String)null, (List)null, cause);
   }

   public EDPException(String message, int messageNumber) {
      this(message, messageNumber, (String)null);
   }

   public EDPException(String message, int messageNumber, String messageContext) {
      this(message, messageNumber, messageContext, (List)null, (Throwable)null);
   }

   EDPException(NegativeAcknowledgeException nak) {
      this(nak.getMessage(), nak.getMessageNumber(), nak.getContext(), nak.getErrorMessages(), nak);
   }

   EDPException(String message, int messageNumber, String messageContext, List<EDPMessage> errorMessages, Throwable cause) {
      super(message, cause);
      this.msgNumber = messageNumber;
      this.context = messageContext;
      this.errorMessageList = errorMessages == null ? Collections.emptyList() : errorMessages;
   }

   public int getMessageNumber() {
      return this.msgNumber;
   }

   public String getContext() {
      return this.context;
   }

   public List<EDPMessage> getErrorMessages() {
      return this.errorMessageList;
   }

   protected String getDetailedMessage() {
      return super.getMessage();
   }

   public final String getMessage() {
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
}
