package de.abas.ceks.jedp;

import java.io.IOException;
import java.io.Writer;

public interface EDPQuery extends EDPMessageSource {
   int GROUP_SELECTION = 0;
   int GROUP_NEW = 1;
   int GROUP_ALL = 2;
   String FIELDLIST_QUERY = "QUERY";
   String FIELDLIST_EDIT = "EDIT";
   String FIELDLIST_DBALL = "DBALL";
   String FIELDLIST_INFOSYS = "INFOSYS";

   void getDatabaseNames() throws InvalidQueryException;

   void getDatabaseNames(String var1) throws InvalidQueryException;

   void getGroupNames() throws InvalidQueryException;

   void getGroupNames(String var1) throws InvalidQueryException;

   void getGroupNames(int var1, String var2) throws InvalidQueryException;

   void getEnumerations() throws InvalidQueryException;

   void getEnumerations(String var1) throws InvalidQueryException;

   void getEnumPos(String var1) throws InvalidQueryException;

   void getEnumPos(String var1, boolean var2) throws InvalidQueryException;

   EDPEKSArtInfo getRefInfo(String var1) throws InvalidQueryException;

   void getRefTypeInfo(String var1) throws InvalidQueryException;

   EDPEKSArtInfo[] getRefTypeInfoArray(String var1) throws InvalidQueryException;

   String testFieldValue(String var1, String var2) throws InvalidQueryException;

   EDPMessage testFieldValue2(String var1, String var2) throws InvalidQueryException;

   String testGetFieldValue(String var1, String var2) throws InvalidQueryException;

   void testFieldValues(String[] var1, String[] var2) throws InvalidQueryException;

   String getMessageText(String var1, int var2, String var3) throws InvalidQueryException;

   void getMessageText(String var1, int var2, int var3, String var4) throws InvalidQueryException;

   void getMessageText(String var1, int[] var2, String var3) throws InvalidQueryException;

   void getMessageText(String var1, int[] var2, String[] var3) throws InvalidQueryException;

   int getMessageNumber(String var1, String var2, boolean var3) throws InvalidQueryException;

   void getMessageText(String[] var1, String var2, String[] var3) throws InvalidQueryException;

   void getMessageText(String[] var1, String var2, String[] var3, boolean var4) throws InvalidQueryException;

   void getInfosystemNames(EDPQuery.InfosystemType var1) throws InvalidQueryException;

   void getInfosystemNames(String var1, String var2) throws InvalidQueryException;

   void getInfosystemNames(String var1, EDPQuery.InfosystemType var2) throws InvalidQueryException;

   void getTableNames() throws InvalidQueryException;

   void getTableNames(String var1) throws InvalidQueryException;

   void getFieldNames(String var1, String var2, boolean var3) throws InvalidQueryException;

   void getFieldNames(String var1, String var2, String var3) throws InvalidQueryException;

   void getFieldNames(String var1, String var2) throws InvalidQueryException;

   void getFieldNames(String var1) throws InvalidQueryException;

   void getKeyNames(String var1, String var2) throws InvalidQueryException;

   void getKeyNames(String var1) throws InvalidQueryException;

   void startQuery(EDPSelection var1, String var2) throws InvalidQueryException;

   void startQuery(EDPSelection var1, String[] var2) throws InvalidQueryException;

   void startQuery(EDPSelection var1, String[] var2, int var3, int var4) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3) throws InvalidQueryException;

   void startQuery(String var1, String var2, boolean var3, String var4) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, String var4) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, String var6) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, String var5) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, boolean var5, String var6) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, boolean var5, boolean var6, String var7, int var8, int var9) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, boolean var6, boolean var7, String var8) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, boolean var6, boolean var7, String var8, int var9, int var10) throws InvalidQueryException;

   void startQuery(String var1, String var2, String[] var3) throws InvalidQueryException;

   void startQuery(String var1, String var2, boolean var3, String[] var4) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, String[] var4) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, String[] var5) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, String[] var6) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, boolean var5, String[] var6) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, boolean var5, boolean var6, String[] var7) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, boolean var5, boolean var6, String[] var7, int var8, int var9) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, boolean var6, boolean var7, String[] var8) throws InvalidQueryException;

   void startQuery(String var1, String var2, String var3, boolean var4, int var5, boolean var6, boolean var7, String[] var8, int var9, int var10) throws InvalidQueryException;

   void startFieldQuery(String var1, String var2, String var3, String var4, EDPBoundEditField var5) throws InvalidQueryException;

   void startFieldQuery(String var1, String var2, String var3, String[] var4, EDPBoundEditField var5) throws InvalidQueryException;

   boolean getRecordByRef(String var1, String var2, String var3) throws InvalidQueryException;

   boolean getRecordByRef(String var1, String var2, String[] var3) throws InvalidQueryException;

   boolean getRecordByRef(String var1, String var2, String var3, boolean var4) throws InvalidQueryException;

   boolean getRecordByRef(String var1, String var2, String[] var3, boolean var4) throws InvalidQueryException;

   boolean readRecord(String var1, String var2) throws InvalidQueryException;

   boolean readRecord(String var1, String[] var2) throws InvalidQueryException;

   void readRecords(String var1, String var2, boolean var3) throws InvalidQueryException;

   void readRecords(String var1, String[] var2, boolean var3) throws InvalidQueryException;

   void readRecords(String[] var1, String[] var2, boolean var3) throws InvalidQueryException;

   /** @deprecated */
   void readFText(String var1, String var2, String var3, Writer var4) throws CantReadFieldPropertyException, IOException;

   void readFText(String var1, String var2, Writer var3) throws CantReadFieldPropertyException, IOException;

   boolean getNextRecord();

   boolean getPrevRecord();

   boolean getFirstRecord();

   boolean getLastRecord();

   boolean getRecordRelative(int var1);

   boolean getRecordAbsolute(int var1);

   int getRecordCount();

   int getRecordTotal();

   int getRecordNumber();

   void breakQuery();

   int getFieldCount();

   String[] getFields();

   String getField(int var1);

   String getField(String var1);

   void enableQueryMetaData(boolean var1);

   boolean isQueryMetaDataEnabled();

   EDPQueryMetaData getMetaData();

   int getMaxQueryFields();

   EDPSession getSession();

   void setDataSetSize(int var1);

   int getDataSetSize();

   void setMaxResultsetSize(int var1);

   int getMaxResultsetSize();

   void setTimeout(int var1);

   int getTimeout();

   public static enum InfosystemType {
      ALL,
      STANDARD,
      CUSTOM;
   }
}
