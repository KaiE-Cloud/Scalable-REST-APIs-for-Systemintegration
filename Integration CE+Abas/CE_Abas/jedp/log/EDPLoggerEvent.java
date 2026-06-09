package de.abas.ceks.jedp.log;

import de.abas.ceks.jedp.EDPConnectionProperties;
import java.io.Serializable;

public class EDPLoggerEvent implements Serializable {
   private static final long serialVersionUID = 4019456883977867833L;
   private final EDPLoggerEvent.Type eventType;
   private final String sessionTag;
   private final String text;
   private final EDPConnectionProperties connectionProperties;
   private String toString;

   public EDPLoggerEvent(EDPLoggerEvent.Type eventType, EDPConnectionProperties connectionProperties, String sessionTag, String text) {
      this.eventType = eventType;
      this.connectionProperties = connectionProperties;
      this.sessionTag = sessionTag;
      this.text = text;
   }

   public EDPConnectionProperties getConnectionProperties() {
      return this.connectionProperties;
   }

   public EDPLoggerEvent.Type getEventType() {
      return this.eventType;
   }

   public String getSessionTag() {
      return this.sessionTag;
   }

   public String getText() {
      return this.text;
   }

   public String toString() {
      if (this.toString == null) {
         StringBuilder s = new StringBuilder();
         s.append('[');
         if (this.connectionProperties != null && this.connectionProperties.getAppName() != null && this.connectionProperties.getAppName().length() > 0) {
            s.append(this.connectionProperties.getAppName()).append(':');
         }

         s.append(this.sessionTag).append("] ");
         s.append(this.eventType);
         if (this.text != null && this.text.length() > 0) {
            s.append(": ").append(this.text);
         }

         this.toString = s.toString();
      }

      return this.toString;
   }

   public static enum Type {
      CONNECT("connect"),
      SEND("send"),
      RECEIVE("recv"),
      DISCONNECT("disconnect");

      private final String description;

      private Type(String description) {
         this.description = description;
      }

      public String toString() {
         return this.description;
      }
   }
}
