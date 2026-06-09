package de.abas.ceks.jedp;

import java.util.List;

public class CantChangeFieldValException extends FieldOperationException {
   private final String fieldVal;

   CantChangeFieldValException(String message, int messageNumber, EDPFieldAddress field, String fieldVal, String context) {
      this(message, messageNumber, field, fieldVal, context, (List)null, (Throwable)null);
   }

   CantChangeFieldValException(NegativeAcknowledgeException nak, EDPFieldAddress field, String fieldVal) {
      super(nak, field);
      this.fieldVal = fieldVal;
   }

   CantChangeFieldValException(String message, int messageNumber, EDPFieldAddress field, String fieldVal, String context, List<EDPMessage> errorMessages, Throwable cause) {
      super(message, messageNumber, field, context, errorMessages, cause);
      this.fieldVal = fieldVal;
   }

   public String getFieldVal() {
      return this.fieldVal;
   }

   protected String getDetailedMessage() {
      String message = super.getDetailedMessage();
      String msgFieldVal;
      if (this.fieldVal != null && this.fieldVal.length() > 30) {
         msgFieldVal = this.fieldVal.substring(0, 30) + "...";
      } else {
         msgFieldVal = this.fieldVal;
      }

      return message + " = [" + msgFieldVal + "]";
   }
}
