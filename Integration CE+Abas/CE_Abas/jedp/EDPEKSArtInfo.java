package de.abas.ceks.jedp;

import de.abas.ceks.jedp.internal.common.type.meta.ERPTypeInfo;

public class EDPEKSArtInfo {
   public static final int REFECHO_NUM;
   public static final int REFECHO_SW;
   public static final int REFECHO_REF;
   public static final int REFECHO_UNKNOWN;
   private ERPTypeInfo eti;
   private String artInfoStr;
   private String refDatabaseName;
   private String refGroupName;

   EDPEKSArtInfo(int dbNr, String dbName, int grpNr, String grpName, String echo, int echoLen) {
      this.artInfoStr = "***ERROR IN EDPEKSArtInfo INFORMATION***";
      this.refDatabaseName = null;
      this.refGroupName = null;
      StringBuilder verwArt;
      if (echo != null) {
         if (echo.equals("NUM")) {
            verwArt = new StringBuilder("P");
         } else if (echo.equals("SW")) {
            verwArt = new StringBuilder("PS");
         } else if (echo.equals("REF")) {
            verwArt = new StringBuilder("ID");
         } else {
            verwArt = new StringBuilder("-");
         }
      } else {
         verwArt = new StringBuilder("ID");
      }

      verwArt.append(dbNr);
      if (grpNr >= 0) {
         verwArt.append(":").append(grpNr);
      }

      this.eti = ERPTypeInfo.getTypeInfo(verwArt.toString());
      if (echo == null) {
         echo = this.eti.getRefEcho().getToken();
         echoLen = (int)this.eti.getMaxLen();
      }

      this.refDatabaseName = dbName;
      this.refGroupName = grpName;
      this.artInfoStr = "REF(" + dbNr + ":" + grpNr + ") (" + dbName + ":" + grpName + ") ECHO=" + echo + " MAXLEN=" + echoLen;
   }

   EDPEKSArtInfo(int dbNr, String dbName, int grpNr, String grpName) {
      this(dbNr, dbName, grpNr, grpName, (String)null, 0);
   }

   public EDPEKSArtInfo(String EKSArt) {
      this.artInfoStr = "***ERROR IN EDPEKSArtInfo INFORMATION***";
      this.refDatabaseName = null;
      this.refGroupName = null;
      this.eti = ERPTypeInfo.getTypeInfo(EKSArt);
      int dataType = this.eti.getDataType().getCode();
      switch(dataType) {
      case -1:
         this.artInfoStr = "UNKNOWN";
         break;
      case 0:
      case 1:
      case 2:
         if (!EKSArt.startsWith("GRN") && !EKSArt.startsWith("GRDN") && !EKSArt.startsWith("AN")) {
            if (EKSArt.equals("TZN")) {
               this.artInfoStr = "SHORT";
            } else if (dataType == 2) {
               this.artInfoStr = "BYTE";
            } else if (dataType == 1) {
               this.artInfoStr = "SHORT";
            } else {
               this.artInfoStr = "INT";
            }
         } else {
            this.artInfoStr = "BYTE";
         }

         this.artInfoStr = this.artInfoStr + "(" + this.eti.getIntegerDigits() + ")" + " POSITIVE=" + this.eti.positiveOnly() + " BLANK-WHEN-ZERO=" + this.eti.isBlankWhenZero();
         break;
      case 3:
         StringBuilder artInfo = new StringBuilder("DOUBLE");
         if (this.eti.getIntegerDigits() == 15 && this.eti.getFractionDigits() == 9) {
            artInfo.append("(FLOATING)");
         } else {
            artInfo.append("(").append(this.eti.getIntegerDigits()).append(",").append(this.eti.getFractionDigits()).append(")");
         }

         artInfo.append(" GROUPING=").append(this.eti.hasIntegerGrouping()).append(" POSITIVE=").append(this.eti.positiveOnly()).append(" BLANK-WHEN-ZERO=").append(this.eti.isBlankWhenZero()).append(" TRAILINGFRACTZEROES=").append(this.eti.hasTrailingFractionZeroes());
         this.artInfoStr = artInfo.toString();
         break;
      case 4:
         this.artInfoStr = "BOOL";
         break;
      case 5:
      case 16:
         this.artInfoStr = this.eti.isRowReference() ? "TABREF" : "REF";
         if (EKSArt.charAt(0) == 'V') {
            this.artInfoStr = this.artInfoStr + " (VIRTUAL)";
         } else {
            this.artInfoStr = this.artInfoStr + "(" + this.eti.getRefDatabaseNr();
            int refGroupNumber = this.eti.getRefGroupNr();
            if (refGroupNumber >= 0) {
               this.artInfoStr = this.artInfoStr + ":" + refGroupNumber;
            }

            this.artInfoStr = this.artInfoStr + ")";
         }

         this.artInfoStr = this.artInfoStr + " ECHO=" + this.eti.getRefEcho().getToken();
         break;
      case 6:
         this.artInfoStr = "TIME";
         break;
      case 7:
         this.artInfoStr = "DATE";
         break;
      case 8:
         this.artInfoStr = "WEEK";
         break;
      case 9:
         this.artInfoStr = "BUTTON";
         break;
      case 10:
         this.artInfoStr = "FTEXT";
         break;
      case 11:
         this.artInfoStr = "ENUM";
         break;
      case 12:
         this.artInfoStr = "DATETIME";
         break;
      case 13:
         this.artInfoStr = "PERIOD";
         break;
      case 14:
         this.artInfoStr = "CHART";
         break;
      case 15:
         this.artInfoStr = "ENUMREF";
         break;
      default:
         this.artInfoStr = "TEXT";
      }

      if (this.eti.isUniversal()) {
         this.artInfoStr = this.artInfoStr + " UNIVERSAL";
      }

      if (this.eti.getMaxLen() > 0L) {
         this.artInfoStr = this.artInfoStr + " MAXLEN=" + this.eti.getMaxLen();
      }

      if (this.eti.isMultiLine()) {
         this.artInfoStr = this.artInfoStr + " MULTILINE" + " MAXLINELEN=" + this.eti.getMaxLineLen();
      }

   }

   public String getERPArt() {
      return this.eti.getERPType();
   }

   public int getDataType() {
      return this.eti.getDataType().getCode();
   }

   public static int getDataType(String EKSArt) {
      return EDPTools.getDataType(EKSArt);
   }

   public int getIntegerDigits() {
      return this.eti.getIntegerDigits();
   }

   public int getFractionDigits() {
      return this.eti.getFractionDigits();
   }

   public boolean hasIntegerGrouping() {
      return this.eti.hasIntegerGrouping();
   }

   public boolean positiveOnly() {
      return this.eti.positiveOnly();
   }

   public boolean isBlankWhenZero() {
      return this.eti.isBlankWhenZero();
   }

   public boolean hasTrailingFractionZeroes() {
      return this.eti.hasTrailingFractionZeroes();
   }

   public int getRefDatabaseNr() {
      return this.eti.getRefDatabaseNr();
   }

   public String getRefDatabaseName() {
      return this.refDatabaseName;
   }

   public int getRefGroupNr() {
      return this.eti.getRefGroupNr();
   }

   public String getRefGroupName() {
      return this.refGroupName;
   }

   public String getRefTableID() {
      int refDatabaseNumber = this.eti.getRefDatabaseNr();
      int refGroupNumber = this.eti.getRefGroupNr();
      if (refDatabaseNumber < 0) {
         return null;
      } else {
         return refGroupNumber < 0 ? "" + refDatabaseNumber + ":" : "" + refDatabaseNumber + ":" + refGroupNumber;
      }
   }

   public String getRefTableName() {
      if (this.refDatabaseName == null) {
         return null;
      } else {
         return this.refGroupName == null ? this.refDatabaseName + ":" : this.refDatabaseName + ":" + this.refGroupName;
      }
   }

   public int getRefEcho() {
      return this.eti.getRefEcho().getCode();
   }

   public long getMaxLen() {
      return this.eti.getMaxLen();
   }

   public boolean isMultiLine() {
      return this.eti.isMultiLine();
   }

   public long getMaxLineLen() {
      return this.eti.getMaxLineLen();
   }

   public boolean isUniversal() {
      return this.eti.isUniversal();
   }

   public String toString() {
      return this.artInfoStr;
   }

   public int hashCode() {
      int prime = true;
      int result = 1;
      int result = 31 * result + this.eti.getERPType().hashCode();
      return result;
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         String EKSArt = this.eti.getERPType();
         String otherArt = ((EDPEKSArtInfo)obj).getERPArt();
         if (EKSArt == null) {
            if (otherArt != null) {
               return false;
            }
         } else if (!EKSArt.equals(otherArt)) {
            return false;
         }

         return true;
      }
   }

   static {
      REFECHO_NUM = ERPTypeInfo.ReferenceEcho.NUMBER.getCode();
      REFECHO_SW = ERPTypeInfo.ReferenceEcho.SEARCHWORD.getCode();
      REFECHO_REF = ERPTypeInfo.ReferenceEcho.REFERENCE.getCode();
      REFECHO_UNKNOWN = ERPTypeInfo.ReferenceEcho.UNKNOWN.getCode();
   }
}
