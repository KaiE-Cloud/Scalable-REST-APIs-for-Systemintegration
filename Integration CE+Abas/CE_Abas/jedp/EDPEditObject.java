package de.abas.ceks.jedp;

import java.io.Serializable;
import java.util.LinkedHashMap;

public class EDPEditObject implements Serializable {
   private static final long serialVersionUID = 1L;
   String[] headerFieldNames;
   protected EDPEditFieldList header;
   String[] tableFieldNames;
   protected EDPEditFieldList[] table;
   private int rowCount;
   private static final int initialTablePartSize = 256;
   private LinkedHashMap<Integer, Integer> rowMap;

   public EDPEditObject(String[] headerFieldList) {
      this.tableFieldNames = null;
      this.table = null;
      this.rowCount = 0;
      this.rowMap = new LinkedHashMap();
      this.headerFieldNames = headerFieldList;
      this.header = new EDPEditFieldList(headerFieldList);
   }

   public EDPEditObject(EDPEditFieldList headerFields) {
      this(headerFields.getFieldNames());
      this.header = headerFields;
   }

   public EDPEditObject(String[] headerFieldList, String[] tableFieldList) {
      this(headerFieldList);
      this.createTablePart(tableFieldList, 0);
   }

   public EDPEditObject(EDPEditFieldList headerFields, String[] tableFieldList) {
      this(headerFields);
      this.createTablePart(tableFieldList, 0);
   }

   public EDPEditObject(String[] headerFieldList, String[] tableFieldList, int rowNumber) {
      this(headerFieldList);
      this.createTablePart(tableFieldList, rowNumber);
   }

   public EDPEditObject(EDPEditFieldList headerFields, String[] tableFieldList, int rowNumber) {
      this(headerFields);
      this.createTablePart(tableFieldList, rowNumber);
   }

   void createTablePart(String[] tableFieldList, int rowNumber) {
      this.tableFieldNames = tableFieldList;
      if (rowNumber > 0) {
         this.table = new EDPEditFieldList[rowNumber];

         for(int zeile = 1; zeile <= rowNumber; ++zeile) {
            try {
               this.appendRow();
            } catch (InvalidRowOperationException var5) {
               throw new EDPRuntimeException("Can't create table part: \nInvalidRowOperationException in Row " + zeile + var5.getMessage(), var5);
            }
         }
      }

   }

   public EDPEditFieldList getHeaderFields() {
      return this.header;
   }

   public EDPEditFieldList getFields(int rowNumber) {
      if (rowNumber == 0) {
         return this.header;
      } else {
         return this.hasTablePart() && this.rowCount >= rowNumber ? this.table[rowNumber - 1] : null;
      }
   }

   public EDPEditFieldList getFieldsByServerRow(int rowNumber) {
      if (rowNumber == 0) {
         return this.header;
      } else if (this.hasTablePart()) {
         Integer idx = (Integer)this.rowMap.get(rowNumber);
         return idx == null ? null : this.table[idx];
      } else {
         return null;
      }
   }

   public EDPEditField getField(String fieldName) {
      return this.getHeaderFields().getField(fieldName);
   }

   public EDPEditField getField(int rowNumber, String fieldName) {
      EDPEditFieldList fieldList = this.getFields(rowNumber);
      return fieldList != null ? fieldList.getField(fieldName) : null;
   }

   public String[] getHeaderFieldNames() {
      return this.headerFieldNames;
   }

   public String[] getTableFieldNames() {
      return this.tableFieldNames;
   }

   public boolean hasTablePart() {
      return this.tableFieldNames != null;
   }

   public int getRowCount() {
      return this.rowCount;
   }

   public EDPEditFieldList appendRow() throws CantInsertRowException {
      if (this.tableFieldNames == null) {
         throw new CantInsertRowException("object has no table part", Integer.toString(this.rowCount));
      } else {
         this.addRow(0);
         EDPEditFieldList newRow = new EDPEditFieldList(this.rowCount, this.tableFieldNames);
         this.table[this.rowCount - 1] = newRow;
         return newRow;
      }
   }

   void appendRow(EDPEditFieldList rowFields) throws CantInsertRowException {
      if (this.tableFieldNames == null) {
         try {
            this.createTablePart(rowFields.getFieldNames(), 0);
         } catch (EDPRuntimeException var3) {
            if (rowFields != null) {
               throw new CantInsertRowException(var3.getMessage(), String.valueOf(rowFields.getRow()), var3);
            }

            throw new CantInsertRowException(var3.getMessage(), "", var3);
         }
      }

      this.addRow(rowFields.getRow());
      this.table[this.rowCount - 1] = rowFields;
   }

   private void addRow(int editRow) throws CantInsertRowException {
      if (this.table == null) {
         this.table = new EDPEditFieldList[256];
      } else {
         if (this.rowCount >= 65535) {
            throw new CantInsertRowException("too many rows: " + this.rowCount, Integer.toString(this.rowCount));
         }

         if (this.rowCount >= this.table.length) {
            int newLength = this.table.length * 2;
            EDPEditFieldList[] newTable = new EDPEditFieldList[newLength];
            System.arraycopy(this.table, 0, newTable, 0, this.table.length);
            this.table = newTable;
         }
      }

      if (editRow != 0) {
         this.rowMap.put(editRow, this.rowCount);
      }

      ++this.rowCount;
   }
}
