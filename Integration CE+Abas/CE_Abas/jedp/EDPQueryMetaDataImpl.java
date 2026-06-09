package de.abas.ceks.jedp;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

class EDPQueryMetaDataImpl implements EDPQueryMetaData {
   private String fieldList;
   private String[] fieldNames;
   private HashMap<String, Integer> fieldIndexMap;
   private EDPQueryFieldMetaData[] fieldMetaData;

   EDPQueryMetaDataImpl() {
      this.fieldList = null;
      this.fieldNames = null;
      this.fieldIndexMap = null;
      this.fieldMetaData = null;
   }

   EDPQueryMetaDataImpl(String fieldList) {
      this(EDPTools.fieldList2StringArray(fieldList));
      this.fieldList = fieldList;
   }

   EDPQueryMetaDataImpl(String[] fieldNames) {
      this.fieldList = null;
      this.fieldNames = null;
      this.fieldIndexMap = null;
      this.fieldMetaData = null;
      this.fieldNames = fieldNames;
      if (fieldNames != null) {
         this.fieldIndexMap = new HashMap();

         for(int idx = 0; idx < fieldNames.length; ++idx) {
            this.fieldIndexMap.put(fieldNames[idx], idx + 1);
         }
      }

   }

   EDPQueryMetaDataImpl(EDPQueryFieldMetaData[] fieldMetaData) {
      this.fieldList = null;
      this.fieldNames = null;
      this.fieldIndexMap = null;
      this.fieldMetaData = null;
      this.fieldNames = new String[fieldMetaData.length];
      this.fieldIndexMap = new HashMap();
      this.fieldMetaData = fieldMetaData;

      for(int idx = 0; idx < fieldMetaData.length; ++idx) {
         String origName = fieldMetaData[idx].getOrigName();
         this.fieldNames[idx] = origName;
         this.fieldIndexMap.put(origName, idx + 1);
      }

   }

   public Map<String, EDPQueryFieldMetaData> getFieldMetaData() {
      if (this.fieldMetaData == null) {
         return null;
      } else {
         LinkedHashMap<String, EDPQueryFieldMetaData> metaDataMap = new LinkedHashMap();

         for(int idx = 0; idx < this.fieldMetaData.length; ++idx) {
            metaDataMap.put(this.fieldMetaData[idx].getOrigName(), this.fieldMetaData[idx]);
         }

         return Collections.unmodifiableMap(metaDataMap);
      }
   }

   public String[] getFieldNames() {
      return this.fieldNames;
   }

   public String getFieldList() {
      if (this.fieldList == null) {
         if (this.fieldNames == null || this.fieldNames.length == 0 || this.fieldNames[0] == null) {
            return "";
         }

         StringBuilder newFieldList = new StringBuilder();
         newFieldList.append(this.fieldNames[0]);

         for(int idx = 1; idx < this.fieldNames.length && this.fieldNames[idx] != null; ++idx) {
            newFieldList.append(',').append(this.fieldNames[idx]);
         }

         this.fieldList = newFieldList.toString();
      }

      return this.fieldList;
   }

   public String getFieldName(int fieldNumber) {
      return fieldNumber >= 1 && fieldNumber <= this.fieldNames.length ? this.fieldNames[fieldNumber - 1] : null;
   }

   public int getFieldNumber(String fieldName) {
      Integer fieldNumber = this.fieldIndexMap == null ? null : (Integer)this.fieldIndexMap.get(fieldName);
      return fieldNumber == null ? 0 : fieldNumber;
   }
}
