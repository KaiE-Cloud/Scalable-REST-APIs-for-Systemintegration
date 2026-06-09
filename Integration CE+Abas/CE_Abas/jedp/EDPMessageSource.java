package de.abas.ceks.jedp;

public interface EDPMessageSource {
   void setErrorMessageListener(EDPMessageListener var1);

   EDPMessageListener getErrorMessageListener();

   void pushErrorMessageListener(EDPMessageListener var1);

   EDPMessageListener popErrorMessageListener();

   void resetErrorMessageListener();

   void setStatusMessageListener(EDPMessageListener var1);

   EDPMessageListener getStatusMessageListener();

   void pushStatusMessageListener(EDPMessageListener var1);

   EDPMessageListener popStatusMessageListener();

   void resetStatusMessageListener();

   void setTextMessageListener(EDPMessageListener var1);

   EDPMessageListener getTextMessageListener();

   void pushTextMessageListener(EDPMessageListener var1);

   EDPMessageListener popTextMessageListener();

   void resetTextMessageListener();
}
