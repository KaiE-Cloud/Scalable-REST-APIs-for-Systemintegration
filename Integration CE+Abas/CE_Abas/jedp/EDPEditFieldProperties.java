package de.abas.ceks.jedp;

import java.io.Serializable;

class EDPEditFieldProperties implements Serializable {
   private static final long serialVersionUID = -8463141158272189785L;
   public final EDPFieldAddress address;
   public final String trueName;
   public final String fieldVal;
   public final String oldFieldVal;
   public final boolean modifiable;
   public final boolean modified;
   public final String eksArt;
   public final String edpType;
   public final int length;
   public final boolean isSkip;
   public final int scrProtection;
   public final char prioDisp;
   public final char prioEdit;
   public final boolean isCustom;
   public final boolean isAlias;
   public String newValue;
   public boolean hasNewValue;

   EDPEditFieldProperties(EDPFieldAddress address) {
      this(address, (String)null, "", "", true, false, "", "-", 0, false, 3, 'A', 'A', false, false, "", false);
   }

   EDPEditFieldProperties(EDPFieldAddress address, String trueName, String fieldVal, String oldFieldVal, boolean modifiable, boolean modified, String eksArt, String edpType, int length, boolean isSkip, int scrProtection, char prioDisp, char prioEdit, boolean isCustom, boolean isAlias, String newValue, boolean hasNewValue) {
      this.address = address;
      this.trueName = trueName;
      this.fieldVal = fieldVal;
      this.oldFieldVal = oldFieldVal;
      this.modifiable = modifiable;
      this.modified = modified;
      this.eksArt = eksArt;
      this.edpType = edpType;
      this.length = length;
      this.isSkip = isSkip;
      this.scrProtection = scrProtection;
      this.prioDisp = prioDisp;
      this.prioEdit = prioEdit;
      this.isCustom = isCustom;
      this.isAlias = isAlias;
      this.newValue = newValue == null ? "" : newValue;
      this.hasNewValue = hasNewValue;
   }

   public void setNewValue(String fieldValue) throws CantChangeFieldValException {
      if (this.modifiable) {
         this.newValue = fieldValue;
         this.hasNewValue = true;
      } else {
         throw new CantChangeFieldValException("Field is write protected", 0, this.address, fieldValue, (String)null);
      }
   }

   public void clearNewValue() {
      this.newValue = this.fieldVal;
      this.hasNewValue = false;
   }

   public String toString() {
      StringBuilder propStr = new StringBuilder();
      propStr.append(" trueName=[").append(this.trueName).append("]");
      propStr.append(" akt=[").append(this.fieldVal);
      propStr.append("] old=[").append(this.oldFieldVal).append("]");
      propStr.append(" new=[").append(this.newValue).append("]");
      propStr.append(" modified=").append(this.modified);
      propStr.append(" modifiable=").append(this.modifiable);
      propStr.append(" EKS-Art=").append(this.eksArt);
      propStr.append(" EDP-Typ=").append(this.edpType);
      propStr.append(" length=").append(this.length);
      propStr.append(" isSkip=").append(this.isSkip);
      propStr.append(" scrProtection=").append(this.scrProtection);
      propStr.append(" prioDisp=").append(this.prioDisp);
      propStr.append(" prioEdit=").append(this.prioEdit);
      propStr.append(" isCustom=").append(this.isCustom);
      propStr.append(" isAlias=").append(this.isAlias);
      return propStr.toString();
   }
}