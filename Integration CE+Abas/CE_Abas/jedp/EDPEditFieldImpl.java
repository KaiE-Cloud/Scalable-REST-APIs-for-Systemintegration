package de.abas.ceks.jedp;

import java.io.Serializable;

class EDPEditFieldImpl implements EDPEditField, Serializable {
   private static final long serialVersionUID = 1L;
   protected EDPFieldAddress address;
   protected EDPEditFieldProperties properties;

   public EDPEditFieldImpl(int row, String fieldName) {
      this.properties = null;
      this.address = new EDPFieldAddress(row, fieldName);
      this.properties = new EDPEditFieldProperties(this.address);
   }

   public EDPEditFieldImpl(int row, String fieldName, String newValue) throws CantChangeFieldValException {
      this(row, fieldName);
      this.setNewValue(newValue);
   }

   void setProperties(EDPEditFieldProperties properties) {
      this.properties = properties;
   }

   EDPEditFieldProperties getProperties() {
      return this.properties;
   }

   public int getRow() {
      return this.address.getRowAddress().getRowNumber();
   }

   public String getName() {
      return this.address.getFieldName();
   }

   public EDPFieldAddress getAddress() {
      return this.address;
   }

   public String getTrueName() {
      return this.properties.trueName == null ? this.address.getFieldName() : this.properties.trueName;
   }

   public String getValue() {
      return this.properties.fieldVal;
   }

   public String getOldValue() {
      return this.properties.oldFieldVal;
   }

   public boolean isTabField() {
      return this.address.getRowAddress().getRowNumber() > 0;
   }

   public boolean isModifiable() {
      return this.properties.modifiable;
   }

   public boolean isModified() {
      return this.properties.modified;
   }

   public String getEKSArt() {
      return this.properties.eksArt;
   }

   public void setNewValue(String fieldValue) throws CantChangeFieldValException {
      this.properties.setNewValue(fieldValue);
   }

   public boolean hasNewValue() {
      return this.properties.hasNewValue && !this.properties.fieldVal.equals(this.properties.newValue);
   }

   public String getNewValue() {
      return this.properties.newValue;
   }

   public void clearNewValue() {
      this.properties.clearNewValue();
   }

   public String getEDPType() {
      return this.properties.edpType;
   }

   public int getLength() {
      return this.properties.length;
   }

   public boolean isSkip() {
      return this.properties.isSkip;
   }

   public int getScrProtection() {
      return this.properties.scrProtection;
   }

   public char getPrioDisp() {
      return this.properties.prioDisp;
   }

   public char getPrioEdit() {
      return this.properties.prioEdit;
   }

   public boolean isCustom() {
      return this.properties.isCustom;
   }

   public boolean isAlias() {
      return this.properties.isAlias;
   }

   public String toString() {
      StringBuilder fldStr = new StringBuilder(this.address.toString());
      fldStr.append(":");
      fldStr.append(this.properties.toString());
      return fldStr.toString();
   }
}
