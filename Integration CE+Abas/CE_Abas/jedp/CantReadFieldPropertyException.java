package de.abas.ceks.jedp;

public class CantReadFieldPropertyException extends FieldOperationException {
   private String fieldProperty;

   public CantReadFieldPropertyException(String message, String rowSpec, String fieldName, String fieldProperty) {
      this(message, rowSpec, fieldName, fieldProperty, (String)null);
   }

   public CantReadFieldPropertyException(String message, String rowSpec, String fieldName, String fieldProperty, String messageContext) {
      super(message, 0, rowSpec, fieldName, messageContext);
   }

   public CantReadFieldPropertyException(String message, EDPFieldAddress field, String fieldProperty, String messageContext) {
      super(message, 0, (EDPFieldAddress)field, messageContext);
   }

   CantReadFieldPropertyException(NegativeAcknowledgeException nak, EDPFieldAddress field, String fieldProperty) {
      super(nak, field);
      this.fieldProperty = fieldProperty;
   }

   public String getFieldProperty() {
      return this.fieldProperty;
   }

   protected String getDetailedMessage() {
      return super.getDetailedMessage() + " " + this.fieldProperty;
   }
}
