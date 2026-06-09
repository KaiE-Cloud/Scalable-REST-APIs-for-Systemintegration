package de.abas.ceks.jedp;

import java.util.List;

public abstract class FieldOperationException extends EDPException {
   private final EDPFieldAddress field;

   public FieldOperationException(String message, int messageNumber, String rowSpec, String fieldName) {
      this(message, messageNumber, (EDPFieldAddress)(new EDPFieldAddress(rowSpec, fieldName)), (String)null);
   }

   public FieldOperationException(String message, int messageNumber, String rowSpec, String fieldName, String context) {
      this(message, messageNumber, new EDPFieldAddress(rowSpec, fieldName), context);
   }

   public FieldOperationException(String message, int messageNumber, EDPFieldAddress field, String context) {
      this(message, messageNumber, field, context, (List)null, (Throwable)null);
   }

   FieldOperationException(NegativeAcknowledgeException nak, EDPFieldAddress field) {
      this(nak.getMessage(), nak.getMessageNumber(), field, nak.getContext(), nak.getErrorMessages(), nak);
   }

   FieldOperationException(String message, int messageNumber, EDPFieldAddress field, String context, List<EDPMessage> errorMessages, Throwable cause) {
      super(message, messageNumber, context, errorMessages, cause);
      this.field = field;
   }

   /** @deprecated */
   public int getFieldRow() {
      return Integer.parseInt(this.field.getRowAddress().toString());
   }

   public EDPFieldAddress getFieldAddress() {
      return this.field;
   }

   public String getFieldRowSpec() {
      return this.field.getRowAddress().toString();
   }

   public String getFieldName() {
      return this.field.getFieldName();
   }

   protected String getDetailedMessage() {
      return super.getDetailedMessage() + " " + this.field.toString();
   }
}
