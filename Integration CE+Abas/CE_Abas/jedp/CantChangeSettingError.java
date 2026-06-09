package de.abas.ceks.jedp;

public class CantChangeSettingError extends EDPError {
   CantChangeSettingError(String message) {
      super(message);
   }

   CantChangeSettingError(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
