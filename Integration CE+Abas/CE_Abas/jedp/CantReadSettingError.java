package de.abas.ceks.jedp;

/** @deprecated */
public class CantReadSettingError extends EDPError {
   CantReadSettingError(String message) {
      super(message);
   }

   CantReadSettingError(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
