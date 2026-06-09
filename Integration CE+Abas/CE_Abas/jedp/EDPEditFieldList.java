package de.abas.ceks.jedp;

import java.util.Arrays;
import java.util.Hashtable;

public class EDPEditFieldList extends Hashtable<String, EDPEditField> {
   private static final long serialVersionUID = 1L;
   protected String[] fieldList;
   protected int row;
   protected int fieldCount;
   private static final int initialFieldCount = 50;

   public int hashCode() {
      int prime = true;
      int result = super.hashCode();
      result = 31 * result + this.fieldCount;
      result = 31 * result + Arrays.hashCode(this.fieldList);
      result = 31 * result + this.row;
      return result;
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!super.equals(obj)) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         EDPEditFieldList other = (EDPEditFieldList)obj;
         if (this.fieldCount != other.fieldCount) {
            return false;
         } else if (!Arrays.equals(this.fieldList, other.fieldList)) {
            return false;
         } else {
            return this.row == other.row;
         }
      }
   }

   public EDPEditFieldList(int row) {
      this(row, 50);
   }

   public EDPEditFieldList(int row, int fieldCount) {
      super(fieldCount);
      this.fieldList = null;
      this.fieldCount = 0;
      this.fieldList = new String[fieldCount];
      this.row = row;
   }

   public EDPEditFieldList(int row, String[] fieldList) {
      this(row, fieldList.length);

      for(int idx = 1; idx <= fieldList.length; ++idx) {
         this.addField((EDPEditField)(new EDPEditFieldImpl(row, fieldList[idx - 1])));
      }

   }

   public EDPEditFieldList(int row, String[] fieldList, String[] newFieldValues) throws CantChangeFieldValException {
      this(row, fieldList.length);

      for(int idx = 1; idx <= fieldList.length; ++idx) {
         this.addField((EDPEditField)(new EDPEditFieldImpl(row, fieldList[idx - 1], newFieldValues[idx - 1])));
      }

   }

   public EDPEditFieldList(String[] fieldList) {
      this(0, fieldList);
   }

   public EDPEditFieldList(String[] fieldList, String[] newFieldValues) throws CantChangeFieldValException {
      this(0, fieldList, newFieldValues);
   }

   public void addField(EDPEditField field) {
      this.put(field.getName(), field);
      this.addFieldName(field.getName());
   }

   public void addField(String name) {
      try {
         this.addField(name, (String)null);
      } catch (CantChangeFieldValException var3) {
      }

   }

   public void addField(String name, String newValue) throws CantChangeFieldValException {
      EDPEditField fld = new EDPEditFieldImpl(this.row, name);
      this.addField((EDPEditField)fld);
      if (newValue != null) {
         fld.setNewValue(newValue);
      }

   }

   void addFieldName(String fieldName) {
      if (this.fieldList.length <= this.fieldCount) {
         String[] newFieldList = new String[this.fieldList.length * 2];
         System.arraycopy(this.fieldList, 0, newFieldList, 0, this.fieldList.length);
         this.fieldList = newFieldList;
      }

      this.fieldList[this.fieldCount] = fieldName;
      ++this.fieldCount;
   }

   public int getFieldCount() {
      return this.fieldCount;
   }

   public int getRow() {
      return this.row;
   }

   void setRow(int row) {
      this.row = row;
   }

   public EDPEditField getField(String fieldName) {
      return (EDPEditField)this.get(fieldName);
   }

   public EDPEditField getField(int index) {
      return (EDPEditField)this.get(this.fieldList[index - 1]);
   }

   public String[] getFieldNames() {
      String[] fieldNames = new String[this.fieldCount];
      System.arraycopy(this.fieldList, 0, fieldNames, 0, this.fieldCount);
      return fieldNames;
   }
}
