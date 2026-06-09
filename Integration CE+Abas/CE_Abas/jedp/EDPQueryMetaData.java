package de.abas.ceks.jedp;

import java.util.Map;

public interface EDPQueryMetaData {
   Map<String, EDPQueryFieldMetaData> getFieldMetaData();

   String[] getFieldNames();

   String getFieldList();

   int getFieldNumber(String var1);

   String getFieldName(int var1);
}
