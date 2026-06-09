package de.abas.ceks.jedp;

import java.util.List;

public class CantInvokeButtonException extends CantChangeFieldValException {
   private final EDPFieldAddress contextField;

   public CantInvokeButtonException(String message, int messageNumber, EDPFieldAddress buttonField, EDPFieldAddress contextField, String context) {
      this(message, messageNumber, buttonField, contextField, (List)null, context);
   }

   CantInvokeButtonException(String message, int messageNumber, EDPFieldAddress buttonField, EDPFieldAddress contextField, List<EDPMessage> errorMessages, String context) {
      super(message, messageNumber, buttonField, (String)null, context, errorMessages, (Throwable)null);
      this.contextField = contextField;
   }

   CantInvokeButtonException(NegativeAcknowledgeException nak, EDPFieldAddress buttonField, EDPFieldAddress contextField) {
      super(nak, buttonField, (String)null);
      this.contextField = contextField;
   }

   public EDPFieldAddress getContextField() {
      return this.contextField;
   }
}
