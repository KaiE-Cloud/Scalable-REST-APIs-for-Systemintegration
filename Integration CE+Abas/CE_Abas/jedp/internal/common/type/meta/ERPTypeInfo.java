package de.abas.ceks.jedp.internal.common.type.meta;

import de.abas.ceks.jedp.internal.common.type.meta.internal.AbstractERPNumberTypeConfiguration;
import java.util.StringTokenizer;

public class ERPTypeInfo {
   private final String erpType;
   private final String originalErpType;
   private final ERPType dataType;
   private long maxLen = 0L;
   private boolean universal = false;
   private int intDigits = 0;
   private int fracDigits = 0;
   private boolean positiveOnly = false;
   private boolean hasIntegerGrouping = false;
   private boolean blankWhenZero = false;
   private boolean hasTrailingFractionZeroes = false;
   private boolean isRowReference = false;
   private int refDatabaseNumber = -1;
   private int refGroupNumber = -1;
   private ERPTypeInfo.ReferenceEcho refEcho;
   private long maxLineLen;
   private boolean multiLine;
   private int enumNumber;
   private ERPTypeInfo.EnumEcho enumEcho;
   private int userEnumNumber;
   private int unitType;
   private static final long MAXTEXT = 3000L;
   private static final long MAX_TEXTLEN = 2999L;
   private static final long MAXSTR_V = 255L;
   private static final long MAXLEN_NUM = 33L;
   private static final long MAXLEN_SW = 30L;
   private static final long LEZAEHLER = 22L;
   private static final long M_ATEXTLZ = 40L;
   private static final long TAZ_MAX_EXT_LGE = 40L;
   private static final long AZVERW_LEN_L = 50L;
   private static final long AZVERW_LEN_K = 15L;
   private static final long MAXVERWTEXT = 30L;
   private static final ERPTypeInfoContext DEFAULT_TYPE_INFO_CONTEXT = new ERPTypeInfo.DefaultTypeInfoContext();

   private static String getMainType(String str) {
      int ret;
      for(ret = 0; ret < str.length() && Character.isUpperCase(str.charAt(ret)); ++ret) {
      }

      return str.substring(0, ret);
   }

   ERPTypeInfo(String erpType, ERPTypeInfoContext ctx) {
      this.refEcho = ERPTypeInfo.ReferenceEcho.UNKNOWN;
      this.maxLineLen = 0L;
      this.multiLine = false;
      this.enumEcho = ERPTypeInfo.EnumEcho.UNKNOWN;
      this.originalErpType = erpType;
      ERPTypeInfoContext erpTypeInfoCtx = ctx != null ? ctx : DEFAULT_TYPE_INFO_CONTEXT;
      this.erpType = erpTypeInfoCtx.getNamedTypeMapping().resolveNamedType(erpType);
      this.dataType = ERPType.valueOfType(this.erpType);
      String mainType = getMainType(this.erpType);
      switch(this.dataType) {
      case BYTE:
      case SHORT:
      case INTEGER:
         if (!this.erpType.startsWith("GRN") && !this.erpType.startsWith("GRDN")) {
            if (this.erpType.equals("TZN")) {
               this.intDigits = 5;
               this.positiveOnly = true;
               this.blankWhenZero = false;
            } else if (this.dataType == ERPType.SHORT && (this.erpType.startsWith("u") || this.erpType.equals("TZN"))) {
               this.intDigits = 5;
            } else {
               char intDigitsChar = this.erpType.charAt(this.erpType.length() - 1);
               if (Character.isDigit(intDigitsChar)) {
                  this.intDigits = Character.getNumericValue(intDigitsChar);
               } else {
                  this.intDigits = 9;
               }

               this.positiveOnly = this.erpType.indexOf(80) > 0;
               this.blankWhenZero = this.erpType.indexOf(78) > 0;
               this.universal = this.erpType.indexOf(85) > 0;
            }
         } else {
            this.intDigits = 2;
            this.positiveOnly = true;
            this.blankWhenZero = false;
         }

         this.universal = this.erpType.indexOf(85) > 0;
         this.maxLen = (long)this.intDigits;
         break;
      case REAL:
         int intStart;
         for(intStart = 0; intStart < this.erpType.length() && !Character.isDigit(this.erpType.charAt(intStart)); ++intStart) {
         }

         this.hasIntegerGrouping = hasIntegerGrouping(this.erpType, erpTypeInfoCtx.getNumberTypeConfiguration());
         this.positiveOnly = this.erpType.indexOf(80) > 0;
         this.blankWhenZero = this.erpType.indexOf(78) > 0;
         this.hasTrailingFractionZeroes = this.erpType.charAt(0) != 'M';
         this.universal = this.erpType.indexOf(85) > 0;
         if (intStart < this.erpType.length()) {
            int commaPos = this.erpType.indexOf(46, intStart + 1);
            if (commaPos < 0) {
               this.setIndeterminedReal();
            } else {
               this.intDigits = Integer.parseInt(this.erpType.substring(intStart, commaPos));
               this.fracDigits = Integer.parseInt(this.erpType.substring(commaPos + 1));
               int groupingChars = this.hasIntegerGrouping ? (this.intDigits - 1) / 3 : 0;
               this.maxLen = (long)(this.intDigits + groupingChars + (this.fracDigits > 0 ? 1 + this.fracDigits : 0));
            }
         } else {
            this.setIndeterminedReal();
         }
         break;
      case BOOLEAN:
         if (this.erpType.equals("B1")) {
            this.universal = true;
            this.maxLen = 1L;
         } else {
            this.maxLen = 4L;
         }
         break;
      case REFERENCE:
      case ROWREFERENCE:
         this.maxLen = 30L;
         this.refEcho = ERPTypeInfo.ReferenceEcho.REFERENCE;
         if (this.erpType.charAt(0) == 'V') {
            this.refEcho = this.getRefEchoType(this.erpType);
         } else if (this.erpType.charAt(0) == 'C') {
            this.refEcho = ERPTypeInfo.ReferenceEcho.NUMBER;
         } else {
            this.refEcho = this.getRefEchoType(this.erpType);
         }

         this.processReference(this.dataType, this.erpType);
         break;
      case TIME:
         this.maxLen = 5L;
         break;
      case DATE:
         if (this.erpType.equals("GD8")) {
            this.universal = true;
            this.maxLen = 8L;
         } else {
            this.maxLen = 10L;
         }
         break;
      case DATETIME:
         if (this.erpType.equals("GD14")) {
            this.universal = true;
            this.maxLen = 14L;
         } else {
            this.maxLen = 19L;
         }
         break;
      case WEEK:
         this.maxLen = 8L;
         break;
      case PERIOD:
         this.maxLen = 20L;
         break;
      case SUBEDITBUTTON:
      case BUTTON:
         this.maxLen = 1L;
         break;
      case FREETEXT:
         this.maxLen = 2147483647L;
         this.multiLine = true;
         this.maxLineLen = 2999L;
         break;
      case UNIT:
         if (this.erpType.startsWith("TAZU")) {
            this.maxLen = 7L;
            this.universal = true;
            this.unitType = Integer.parseInt(this.erpType.substring(4));
         } else if (this.erpType.startsWith("TAZI")) {
            this.maxLen = 3L;
            this.unitType = Integer.parseInt(this.erpType.substring(4));
         } else if (this.erpType.startsWith("TAZV")) {
            this.maxLen = 2L;
            this.unitType = Integer.parseInt(this.erpType.substring(4));
         } else if (this.erpType.startsWith("TAZS")) {
            this.maxLen = 5L;
            this.unitType = Integer.parseInt(this.erpType.substring(4));
         } else {
            this.maxLen = 40L;
            this.unitType = Integer.parseInt(this.erpType.substring(3));
         }
         break;
      case ENUMREFERENCE:
         boolean isKurzText = this.erpType.indexOf(75) >= 0;
         boolean isSymbol = this.erpType.indexOf(83) >= 0;
         this.maxLen = isSymbol ? 1L : (isKurzText ? 15L : 50L);

         int nrPos;
         for(nrPos = 3; !Character.isDigit(this.erpType.charAt(nrPos)); ++nrPos) {
         }

         this.userEnumNumber = Integer.parseInt(this.erpType.substring(nrPos));
         break;
      case ENUMERATION:
         char subType = this.erpType.charAt(1);
         switch(subType) {
         case 'K':
            this.enumEcho = ERPTypeInfo.EnumEcho.ABBREV;
            this.enumNumber = Integer.parseInt(this.erpType.substring(2));
            this.maxLen = 1L;
            return;
         case 'N':
            this.enumEcho = ERPTypeInfo.EnumEcho.NUMBER;
            this.enumNumber = Integer.parseInt(this.erpType.substring(2));
            this.maxLen = 3L;
            return;
         case 'U':
            this.enumEcho = ERPTypeInfo.EnumEcho.INTERNAL;
            this.enumNumber = Integer.parseInt(this.erpType.substring(2));
            this.maxLen = 5L;
            this.universal = true;
            return;
         default:
            if (Character.isDigit(subType)) {
               this.enumEcho = ERPTypeInfo.EnumEcho.TEXT;
               this.enumNumber = Integer.parseInt(this.erpType.substring(1));
            } else {
               try {
                  this.enumNumber = Integer.parseInt(this.erpType.substring(2));
               } catch (NumberFormatException var11) {
               }
            }

            this.maxLen = 40L;
            return;
         }
      case FISCAL_YEAR:
         this.maxLen = 6L;
         break;
      case UNKNOWN:
         this.maxLen = 0L;
         break;
      default:
         if (this.erpType.startsWith("GRDB")) {
            this.maxLen = 20L;
         } else if (this.erpType.startsWith("GRB")) {
            this.maxLen = 80L;
         } else if (this.erpType.charAt(0) == 'N' && (this.erpType.charAt(1) == 'L' || this.erpType.charAt(1) == 'K' || Character.isDigit(this.erpType.charAt(1)))) {
            this.maxLen = 33L;
         } else if (this.erpType.startsWith("SW")) {
            this.maxLen = 30L;
         } else if (this.erpType.equals("ZAE0")) {
            this.maxLen = 4L;
         } else if (this.erpType.equals("ZAE1")) {
            this.maxLen = 22L;
         } else if (this.erpType.startsWith("DV")) {
            if (this.erpType.indexOf(90) > 0) {
               this.maxLen = 1L;
            } else {
               this.maxLen = 255L;
            }
         } else if (!mainType.equals("ST") && !mainType.equals("BT") && !mainType.equals("TU") && !mainType.equals("T")) {
            if (!mainType.equals("BGLU") && !mainType.equals("BGLP") && !mainType.equals("BGL") && !mainType.equals("GLU") && !mainType.equals("GLA") && !mainType.equals("GL") && !mainType.equals("NT")) {
               if (this.erpType.startsWith("CH")) {
                  this.maxLen = 1L;
               } else {
                  this.maxLen = 2999L;
               }
            } else if (mainType.equals(this.erpType)) {
               this.maxLen = 2999L;
            } else {
               this.maxLen = (long)Integer.parseInt(this.erpType.substring(mainType.length()));
            }
         } else {
            this.maxLen = 2999L;
            this.multiLine = true;
            if (mainType.equals(this.erpType)) {
               this.maxLineLen = 2999L;
            } else {
               this.maxLineLen = (long)Integer.parseInt(this.erpType.substring(mainType.length()));
            }
         }
      }

   }

   private void setIndeterminedReal() {
      this.intDigits = 15;
      this.fracDigits = 9;
      int groupingChars = this.hasIntegerGrouping ? 4 : 0;
      this.maxLen = (long)(16 + groupingChars + 1);
   }

   private static boolean hasIntegerGrouping(String erpType, ERPNumberTypeConfiguration c) {
      if (erpType.indexOf(84) > 0) {
         return true;
      } else {
         return erpType.indexOf(68) > 0 ? false : c.isGroupingSeparatorAlwaysShown();
      }
   }

   private void processReference(ERPType dataType, String type) throws IllegalArgumentException {
      StringTokenizer stok = new StringTokenizer(type);
      String first = stok.nextToken("0123456789");
      String next;
      if (!first.equals("VL") && !first.equals("VLS") && !first.equals("VP") && !first.equals("VPS") && !first.equals("VID") && !first.equals("VPB") && !first.equals("VPN") && !first.equals("VPK") && !first.equals("VPBS") && !first.equals("VPNS") && !first.equals("VPKS")) {
         if (first.equals("C")) {
            this.refDatabaseNumber = 12;
            next = stok.nextToken("");
            this.refGroupNumber = Integer.parseInt(next);
            if (stok.hasMoreTokens()) {
               throw new IllegalArgumentException(type + ": unknown type");
            }
         } else {
            if (!first.equals("ID") && !first.equals("IDZ") && !first.equals("P") && !first.equals("PS") && !first.equals("L") && !first.equals("LS")) {
               throw new IllegalArgumentException(type + ": not a reference type");
            }

            this.isRowReference = dataType == ERPType.ROWREFERENCE;
            next = stok.nextToken(":");
            this.refDatabaseNumber = Integer.parseInt(next);
            this.refGroupNumber = -1;
            if (stok.hasMoreTokens()) {
               next = stok.nextToken(":");
               StringTokenizer grtok = new StringTokenizer(next, ".");
               next = grtok.nextToken();
               if (!grtok.hasMoreTokens()) {
                  this.refGroupNumber = Integer.parseInt(next);
               }
            }
         }

      } else {
         next = stok.nextToken("");
         Integer.parseInt(next);
         if (stok.hasMoreTokens()) {
            throw new IllegalArgumentException(type + ": unknown reference type");
         }
      }
   }

   private ERPTypeInfo.ReferenceEcho getRefEchoType(String EKSArt) {
      if (EKSArt.indexOf("ID") >= 0) {
         return ERPTypeInfo.ReferenceEcho.REFERENCE;
      } else {
         return EKSArt.indexOf(83) > 0 ? ERPTypeInfo.ReferenceEcho.SEARCHWORD : ERPTypeInfo.ReferenceEcho.NUMBER;
      }
   }

   public String getERPType() {
      return this.erpType;
   }

   public String getOriginalERPType() {
      return this.originalErpType;
   }

   public ERPType getDataType() {
      return this.dataType;
   }

   public int getIntegerDigits() {
      return this.intDigits;
   }

   public int getFractionDigits() {
      return this.fracDigits;
   }

   public boolean hasIntegerGrouping() {
      return this.hasIntegerGrouping;
   }

   public boolean positiveOnly() {
      return this.positiveOnly;
   }

   public int getRefDatabaseNr() {
      return this.refDatabaseNumber;
   }

   public int getRefGroupNr() {
      return this.refGroupNumber;
   }

   public String getRefTableID() {
      if (this.refDatabaseNumber < 0) {
         return null;
      } else {
         return this.refGroupNumber < 0 ? "" + this.refDatabaseNumber + ":" : "" + this.refDatabaseNumber + ":" + this.refGroupNumber;
      }
   }

   public ERPTypeInfo.ReferenceEcho getRefEcho() {
      return this.refEcho;
   }

   public ERPTypeInfo.EnumEcho getEnumEcho() {
      return this.enumEcho;
   }

   public boolean isRowReference() {
      return this.isRowReference;
   }

   public long getMaxLen() {
      return this.maxLen;
   }

   public boolean isMultiLine() {
      return this.multiLine;
   }

   public long getMaxLineLen() {
      return this.maxLineLen > 0L ? this.maxLineLen : this.maxLen;
   }

   public boolean isBlankWhenZero() {
      return this.blankWhenZero;
   }

   public boolean hasTrailingFractionZeroes() {
      return this.hasTrailingFractionZeroes;
   }

   public boolean isUniversal() {
      return this.universal;
   }

   public String toString() {
      return this.getERPType();
   }

   public int getEnumNumber() {
      return this.enumNumber;
   }

   public static ERPTypeInfo getTypeInfo(String erpType) {
      return getTypeInfo(erpType, (ERPTypeInfoContext)null);
   }

   public static ERPTypeInfo getTypeInfo(String erpType, ERPTypeInfoContext ctx) {
      return new ERPTypeInfo(erpType, ctx);
   }

   public int getUserEnumNumber() {
      return this.userEnumNumber;
   }

   public int getUnitType() {
      return this.unitType;
   }

   public int hashCode() {
      int prime = true;
      int result = 1;
      int result = 31 * result + (this.erpType == null ? 0 : this.erpType.hashCode());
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
         ERPTypeInfo other = (ERPTypeInfo)obj;
         if (this.erpType == null) {
            if (other.erpType != null) {
               return false;
            }
         } else if (!this.erpType.equals(other.erpType)) {
            return false;
         }

         return true;
      }
   }

   private static class DefaultTypeInfoContext implements ERPTypeInfoContext {
      private static final ERPNumberTypeConfiguration DEFAULT_NUMBER_CONFIG = new AbstractERPNumberTypeConfiguration(1) {
      };
      private static final ERPNamedTypeMapping DEFAULT_NAMED_TYPE_MAPPING = new ERPNamedTypeMapping() {
         public String resolveNamedType(String namedType) {
            if (namedType.startsWith("ARTR")) {
               return "RDT";
            } else if (namedType.startsWith("ARTD")) {
               return "GD";
            } else {
               return namedType.startsWith("ARTF") ? "TN" : namedType;
            }
         }
      };

      DefaultTypeInfoContext() {
      }

      public ERPNumberTypeConfiguration getNumberTypeConfiguration() {
         return DEFAULT_NUMBER_CONFIG;
      }

      public ERPNamedTypeMapping getNamedTypeMapping() {
         return DEFAULT_NAMED_TYPE_MAPPING;
      }
   }

   public static enum ReferenceEcho {
      NUMBER(0, "NUM"),
      SEARCHWORD(1, "SW"),
      REFERENCE(2, "REF"),
      UNKNOWN(-1, "-");

      private final int code;
      private final String token;

      private ReferenceEcho(int code, String token) {
         this.code = code;
         this.token = token;
      }

      public int getCode() {
         return this.code;
      }

      public String getToken() {
         return this.token;
      }
   }

   public static enum EnumEcho {
      TEXT,
      ABBREV,
      NUMBER,
      INTERNAL,
      UNKNOWN;
   }
}
