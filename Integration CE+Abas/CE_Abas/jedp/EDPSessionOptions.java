package de.abas.ceks.jedp;

import java.io.Serializable;

public final class EDPSessionOptions implements Serializable {
   private static final long serialVersionUID = -7121982499620042470L;
   private int displayMode;
   private int boolMode;
   private int refMode;
   private int dateMode;
   private int enumMode;
   private int numberMode;
   private int decimalPoint;
   private EDPFTextMode fTMode;
   private int lineBreak;
   private boolean trimValues;
   private boolean truncateTextValues;
   private String operatingLanguage;
   private EDPVariableLanguage variableLanguage;
   private boolean enableNotes;
   private boolean enableTextMessages;
   private boolean enableLongLockMessages;
   private EDPLockBehavior lockBehavior;
   private String updateMode;
   private EDPStoreRowMode storeRowMode;

   public EDPSessionOptions() {
      this(0);
   }

   public EDPSessionOptions(int displayMode) {
      this.displayMode = 0;
      this.fTMode = null;
      this.lineBreak = 0;
      this.trimValues = false;
      this.truncateTextValues = true;
      this.operatingLanguage = null;
      this.variableLanguage = null;
      this.enableNotes = true;
      this.enableTextMessages = true;
      this.enableLongLockMessages = false;
      this.lockBehavior = null;
      this.updateMode = null;
      this.storeRowMode = EDPStoreRowMode.DELETE_TAIL;
      if (!this.setDisplayMode(displayMode)) {
         throw new EDPRuntimeException("invalid DISPLAY MODE: " + displayMode);
      }
   }

   private boolean setDisplayMode(int displayMode) {
      this.displayMode = displayMode;
      switch(displayMode) {
      case 0:
         this.boolMode = 0;
         this.refMode = 0;
         this.dateMode = 0;
         this.enumMode = 0;
         this.numberMode = 0;
         this.decimalPoint = 0;
         break;
      case 1:
         this.boolMode = 0;
         this.refMode = 0;
         this.dateMode = 0;
         this.enumMode = 0;
         this.numberMode = 2;
         this.decimalPoint = 0;
         break;
      case 2:
         this.boolMode = 1;
         this.refMode = 1;
         this.dateMode = 2;
         this.enumMode = 1;
         this.numberMode = 1;
         this.decimalPoint = 0;
         break;
      default:
         return false;
      }

      return true;
   }

   public int getDisplayMode() {
      return this.displayMode;
   }

   public void setBoolMode(int boolMode) {
      this.boolMode = boolMode;
   }

   public int getBoolMode() {
      return this.boolMode;
   }

   public void setRefMode(int refMode) {
      this.refMode = refMode;
   }

   public int getRefMode() {
      return this.refMode;
   }

   public void setDecimalPoint(int decimalPoint) {
      if (this.displayMode == 0 && this.numberMode == 0) {
         this.decimalPoint = decimalPoint;
      } else {
         throw new EDPRuntimeException("decimal point can only be set with DISPLAYMODE OPERATING");
      }
   }

   public int getDecimalPoint() {
      return this.decimalPoint;
   }

   public void setDateMode(int dateMode) {
      this.dateMode = dateMode;
   }

   public int getDateMode() {
      return this.dateMode;
   }

   public void setNumberMode(int numberMode) {
      if (this.displayMode != 0 && numberMode == 0) {
         throw new EDPRuntimeException("number mode only be set to EKS with DISPLAYMODE OPERATING");
      } else {
         this.numberMode = numberMode;
      }
   }

   public int getNumberMode() {
      return this.numberMode;
   }

   public void setFTextMode(EDPFTextMode fTMode) {
      this.fTMode = fTMode;
   }

   public EDPFTextMode getFTextMode() {
      return this.fTMode;
   }

   public void setLineBreak(int lineBreak) {
      this.lineBreak = lineBreak;
   }

   public int getLineBreak() {
      return this.lineBreak;
   }

   public void setTrimValues(boolean trim) {
      this.trimValues = trim;
   }

   public boolean isTrimValues() {
      return this.trimValues;
   }

   public void setTruncateTextValues(boolean truncate) {
      this.truncateTextValues = truncate;
   }

   public boolean isTruncateTextValues() {
      return this.truncateTextValues;
   }

   public void setEnumMode(int enumMode) {
      this.enumMode = enumMode;
   }

   public int getEnumMode() {
      return this.enumMode;
   }

   public void setOperatingLanguage(String operatingLanguage) {
      this.operatingLanguage = operatingLanguage;
   }

   public String getOperatingLanguage() {
      return this.operatingLanguage;
   }

   public EDPVariableLanguage getVariableLanguage() {
      return this.variableLanguage;
   }

   public void setVariableLanguage(EDPVariableLanguage lang) {
      this.variableLanguage = lang;
   }

   public void setLockBehavior(EDPLockBehavior lockBehavior) {
      this.lockBehavior = lockBehavior;
   }

   public EDPLockBehavior getLockBehavior() {
      return this.lockBehavior;
   }

   public void enableNotes(boolean enableNotes) {
      this.enableNotes = enableNotes;
   }

   public boolean notesEnabled() {
      return this.enableNotes;
   }

   public void enableTextMessages(boolean enableTextMessages) {
      this.enableTextMessages = enableTextMessages;
   }

   public boolean textMessagesEnabled() {
      return this.enableTextMessages;
   }

   public void enableLongLockMessages(boolean enableLongLockMessages) {
      this.enableLongLockMessages = enableLongLockMessages;
   }

   public boolean longLockMessagesEnabled() {
      return this.enableLongLockMessages;
   }

   public void setUpdateMode(String updateMode) {
      this.updateMode = updateMode;
   }

   public String getUpdateMode() {
      return this.updateMode;
   }

   public void setStoreRowMode(EDPStoreRowMode mode) {
      this.storeRowMode = mode;
   }

   public EDPStoreRowMode getStoreRowMode() {
      return this.storeRowMode;
   }
}
