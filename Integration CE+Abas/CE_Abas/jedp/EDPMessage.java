package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPMessage implements Serializable {
   private static final long serialVersionUID = -2362321559454403094L;
   public static final int ERROR_MESSAGE = 0;
   public static final int STATUS_MESSAGE = 1;
   public static final int TEXT_MESSAGE = 2;
   private int type;
   private String category;
   private String text;
   private int number;
   private int fieldRow;
   private String fieldName;
   private String context;

   EDPMessage(int messageType, String messageText, String messageContext) {
      this(messageType, messageText, 0, messageContext);
   }

   EDPMessage(int messageType, String messageText, int messageNumber, String messageContext) {
      this(messageType, messageText, messageNumber, 0, "", messageContext);
   }

   EDPMessage(int messageType, String messageCategory, String messageText, int messageNumber, String messageContext) {
      this(messageType, messageCategory, messageText, messageNumber, 0, "", messageContext);
   }

   EDPMessage(int messageType, String messageText, int messageNumber, int messageFieldRow, String messageFieldName, String messageContext) {
      this(messageType, "", messageText, messageNumber, messageFieldRow, messageFieldName, messageContext);
   }

   EDPMessage(int messageType, String messageCategory, String messageText, int messageNumber, int messageFieldRow, String messageFieldName, String messageContext) {
      this.category = "";
      this.text = "";
      this.number = 0;
      this.fieldRow = 0;
      this.fieldName = "";
      this.context = "";
      if (messageCategory.equals("")) {
         if (messageType == 0) {
            messageCategory = "ERROR";
         } else if (messageType == 1) {
            messageCategory = "TEXT";
         }
      }

      this.type = messageType;
      this.category = messageCategory;
      this.text = messageText;
      this.number = messageNumber;
      this.fieldRow = messageFieldRow;
      this.fieldName = messageFieldName == null ? "" : messageFieldName;
      this.context = "".equals(messageContext) ? null : messageContext;
   }

   public int getMessageType() {
      return this.type;
   }

   public String getMessageCategory() {
      return this.category;
   }

   public String getMessageText() {
      return this.text;
   }

   public int getMessageNumber() {
      return this.number;
   }

   public int getMessageFieldRow() {
      return this.fieldRow;
   }

   public String getMessageFieldName() {
      return this.fieldName;
   }

   public String getContext() {
      return this.context;
   }

   public static EDPMessage errorMessage(String messageText) {
      return errorMessage(messageText, (String)null);
   }

   public static EDPMessage errorMessage(String messageText, String messageContext) {
      return new EDPMessage(0, messageText, messageContext);
   }

   public static EDPMessage statusMessage(String messageText) {
      return statusMessage(messageText, (String)null);
   }

   public static EDPMessage statusMessage(String messageText, String messageContext) {
      return new EDPMessage(1, messageText, messageContext);
   }

   public String toString() {
      StringBuilder b = new StringBuilder(200);
      if (this.type == 0) {
         b.append("ERROR_MESSAGE");
      } else if (this.type == 1) {
         b.append("STATUS_MESSAGE");
      } else if (this.type == 2) {
         b.append("TEXT_MESSAGE");
      } else {
         b.append("MESSAGE");
      }

      if (this.context != null && this.context.length() != 0) {
         b.append(" Context=[").append(this.context).append("]");
      }

      if (this.category != null && this.category.length() > 0) {
         b.append(" Cat=").append(this.category);
      }

      if (this.number > 0) {
         b.append(" No=").append(this.number);
      }

      if (this.fieldName.length() > 0) {
         b.append(" Fld=").append(this.fieldName);
         if (this.fieldRow > 0) {
            b.append("(").append(this.fieldRow).append(")");
         }
      }

      return b.append(": ").append(this.text).toString();
   }
}
