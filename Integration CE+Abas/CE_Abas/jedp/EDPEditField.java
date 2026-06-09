package de.abas.ceks.jedp;

public interface EDPEditField {
   int SCRPROT_MODIFIABLE = 3;
   int SCRPROT_PROTECTED = 1;
   int SCRPROT_CORECONTROLLED = 2;

   String getName();

   String getTrueName();

   int getRow();

   EDPFieldAddress getAddress();

   boolean isTabField();

   boolean isModifiable();

   boolean isModified();

   String getEKSArt();

   String getValue();

   String getOldValue();

   void setNewValue(String var1) throws CantChangeFieldValException;

   boolean hasNewValue();

   String getNewValue();

   void clearNewValue();

   String getEDPType();

   int getLength();

   boolean isSkip();

   int getScrProtection();

   char getPrioDisp();

   char getPrioEdit();

   boolean isCustom();

   boolean isAlias();
}
