package de.abas.ceks.jedp;

public class CantReadStatusError extends EDPError {
   CantReadStatusError(String message) {
      super(message);
   }

   CantReadStatusError(NegativeAcknowledgeException nak) {
      super(nak);
   }
}
