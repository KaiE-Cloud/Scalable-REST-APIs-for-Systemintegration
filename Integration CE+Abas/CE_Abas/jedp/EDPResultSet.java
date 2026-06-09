package de.abas.ceks.jedp;

import java.io.IOException;
import java.io.Writer;

interface EDPResultSet extends EDPMessageSource {
   String getTID();

   void sendAsyncCommand(CharSequence var1);

   void sendCommandLineBatch(String var1, CharSequence var2, boolean var3) throws ConnectionLostException;

   void finishBatchCommands(String var1) throws CantChangeFieldValException;

   void processCommand(String var1, CharSequence var2, boolean var3) throws ConnectionLostException, NegativeAcknowledgeException;

   void processCommand(String var1, CharSequence var2, CharSequence var3, boolean var4, Writer var5) throws ConnectionLostException, NegativeAcknowledgeException, IOException;

   void processCommand(String var1, CharSequence var2) throws ConnectionLostException, NegativeAcknowledgeException;

   void processCommand(String var1, CharSequence var2, Writer var3) throws ConnectionLostException, NegativeAcknowledgeException;

   boolean isProcessingCommand();

   void setDataCacheSize(int var1);

   int getDataCacheSize();

   int getRecordCount();

   int getRecordTotal();

   boolean moveNext();

   boolean moveNext(boolean var1);

   int getCurrRecordNr();

   boolean setCurrRecord(int var1, boolean var2);

   boolean atEOF();

   int getFieldCount();

   String[] getFields();

   String getFieldVal(int var1);

   EDPQueryFieldMetaData[] getFieldMetaData();

   void copyListeners(EDPResultSet var1);

   void setMessageContext(String var1);

   String getMessageContext();
}
