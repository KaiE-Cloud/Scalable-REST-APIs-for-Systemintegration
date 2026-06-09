package de.abas.ceks.jedp;

public class InvalidSettingValueException extends CantChangeSettingException {
   public InvalidSettingValueException(String message) {
      super(message);
   }

   public InvalidSettingValueException(String message, int messageNumber, String setting, String value) {
      super(message, messageNumber, setting, value);
   }
}
