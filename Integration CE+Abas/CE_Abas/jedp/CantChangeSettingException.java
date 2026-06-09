package de.abas.ceks.jedp;

public class CantChangeSettingException extends EDPException {
   private String settingName;
   private String settingValue;

   public CantChangeSettingException(String message) {
      super(message);
   }

   public CantChangeSettingException(Throwable cause) {
      super(cause);
   }

   public CantChangeSettingException(String message, int messageNumber) {
      super(message, messageNumber);
   }

   public CantChangeSettingException(String message, int messageNumber, String setting, String value) {
      super(message == null ? "Invalid setting value" : message, messageNumber);
      this.settingName = setting;
      this.settingValue = value;
   }

   CantChangeSettingException(NegativeAcknowledgeException nak) {
      super(nak);
   }

   public String getSettingName() {
      return this.settingName;
   }

   public String getSettingValue() {
      return this.settingValue;
   }
}
