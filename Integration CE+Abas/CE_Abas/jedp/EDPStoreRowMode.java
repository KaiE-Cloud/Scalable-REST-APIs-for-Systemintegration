package de.abas.ceks.jedp;

public enum EDPStoreRowMode {
   DELETE_TAIL("DELTAIL"),
   DELETE_TAIL_MODIFIED("DELTAILMOD"),
   DELETE_NONE("DELNONE");

   private String modeStr;

   private EDPStoreRowMode(String mode) {
      this.modeStr = mode;
   }

   public String getModeStr() {
      return this.modeStr;
   }

   public static EDPStoreRowMode forModeStr(String modeStr) {
      if (DELETE_TAIL.getModeStr().equals(modeStr)) {
         return DELETE_TAIL;
      } else if (DELETE_TAIL_MODIFIED.getModeStr().equals(modeStr)) {
         return DELETE_TAIL_MODIFIED;
      } else {
         return DELETE_NONE.getModeStr().equals(modeStr) ? DELETE_NONE : null;
      }
   }
}
