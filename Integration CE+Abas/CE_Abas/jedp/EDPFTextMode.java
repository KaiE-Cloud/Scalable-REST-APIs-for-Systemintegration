package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPFTextMode implements Serializable {
   private static final long serialVersionUID = -8288362872671100296L;
   private int ftMode = 0;
   private int ftLen = 300;
   public static final int FTMODE_EXT = 0;
   public static final int FTMODE_TEXT = 1;
   public static final int FTMODE_TEXT_CURRLEN = 2;
   public static final int FTMODE_TEXT_ALL = 3;

   EDPFTextMode(String ftModeStr) {
      if (ftModeStr.equals("EXT")) {
         this.ftMode = 0;
      } else {
         if (!ftModeStr.startsWith("TEXT")) {
            throw new IllegalArgumentException("invalid free text mode string: " + ftModeStr);
         }

         int pos = ftModeStr.indexOf(58);
         int len = 0;
         if (pos >= 0) {
            len = Integer.parseInt(ftModeStr.substring(pos + 1));
         }

         if (len == 0) {
            this.ftMode = 3;
         } else {
            this.ftMode = 1;
            this.ftLen = len;
         }
      }

   }

   public EDPFTextMode(int dispMode) {
      this.ftMode = dispMode;
   }

   public EDPFTextMode(int dispMode, int len) {
      this.ftMode = dispMode;
      if (dispMode == 1) {
         this.ftLen = len;
      }

   }

   public int getDisplayMode() {
      return this.ftMode;
   }

   public int getLen() {
      return this.ftMode == 1 ? this.ftLen : 0;
   }

   public String toString() {
      String modeStr;
      switch(this.ftMode) {
      case 0:
         modeStr = "EXT";
         break;
      case 1:
         modeStr = "TEXT:" + this.ftLen;
         break;
      case 2:
         modeStr = "TEXT_CURRLEN";
         break;
      case 3:
         modeStr = "TEXT_ALL";
         break;
      default:
         modeStr = "UNDEF";
      }

      return modeStr;
   }

   public String toServerString() {
      String ftModeStr;
      if (this.ftMode == 1) {
         ftModeStr = "TEXT:" + this.ftLen;
      } else if (this.ftMode == 2) {
         ftModeStr = "TEXT";
      } else if (this.ftMode == 3) {
         ftModeStr = "TEXT:0";
      } else {
         ftModeStr = "EXT";
      }

      return ftModeStr;
   }
}
