package de.abas.ceks.jedp.internal.common.type.meta;

public enum ERPType {
   UNKNOWN(-1),
   INTEGER(0),
   SHORT(1),
   BYTE(2),
   REAL(3),
   BOOLEAN(4),
   REFERENCE(5),
   TIME(6),
   DATE(7),
   WEEK(8),
   BUTTON(9),
   FREETEXT(10),
   ENUMERATION(11),
   DATETIME(12),
   PERIOD(13),
   CHART(14),
   ENUMREFERENCE(15),
   ROWREFERENCE(16),
   UNIT(11),
   FISCAL_YEAR(999),
   SUBEDITBUTTON(9),
   STRING(999);

   private final int code;

   private ERPType(int code) {
      this.code = code;
   }

   public static ERPType valueOfType(String erpType) {
      if (erpType == null) {
         throw new IllegalArgumentException("eksArt: null");
      } else {
         int endPos = erpType.length() - 1;
         if (erpType.charAt(0) != 'R' && erpType.charAt(0) != 'M') {
            if (erpType.startsWith("ARTR")) {
               return REAL;
            } else if (erpType.charAt(0) != 'K' && !erpType.startsWith("iKU") && !erpType.startsWith("uKU") && !erpType.startsWith("KU") && !erpType.startsWith("GRN") && !erpType.startsWith("GRDN")) {
               if (!erpType.startsWith("uSH") && !erpType.startsWith("iSH") && !erpType.equals("TZN") && !erpType.startsWith("J")) {
                  if (!isArtMitZahl(erpType, "I", true) && !erpType.startsWith("IU") && !erpType.startsWith("IN") && !erpType.startsWith("IP") && !erpType.startsWith("IN") && !erpType.startsWith("iI") && !erpType.startsWith("uI")) {
                     if (!erpType.equals("B") && !erpType.equals("B1") && !erpType.equals("ZAE0")) {
                        if (erpType.startsWith("IDZ")) {
                           return ROWREFERENCE;
                        } else if (erpType.startsWith("VL") || erpType.startsWith("VP") || erpType.startsWith("VID") || erpType.startsWith("ID") && erpType.charAt(2) != 'Z' || (erpType.startsWith("L") || erpType.startsWith("P")) && Character.isDigit(erpType.charAt(endPos)) || erpType.startsWith("C") && Character.isDigit(erpType.charAt(endPos))) {
                           return REFERENCE;
                        } else if (erpType.equals("Z")) {
                           return TIME;
                        } else if (erpType.equals("D")) {
                           return DATE;
                        } else {
                           int buttonNumber;
                           if (!erpType.startsWith("GD") || erpType.length() != 2 && !isNumber(erpType, 2)) {
                              if (erpType.startsWith("ARTD")) {
                                 return DATE;
                              } else if (!erpType.equals("W") && !erpType.startsWith("GW")) {
                                 if (erpType.startsWith("GP")) {
                                    return PERIOD;
                                 } else if (erpType.startsWith("BU") && isNumber(erpType, 2)) {
                                    buttonNumber = Integer.parseInt(erpType.substring(2));
                                    return buttonNumber < 8 ? BUTTON : SUBEDITBUTTON;
                                 } else if (!erpType.startsWith("DVB") && !erpType.startsWith("DVMB") && !erpType.startsWith("DVZ") && !erpType.startsWith("DVMZ")) {
                                    if (!erpType.startsWith("TN") && !erpType.startsWith("ARTF")) {
                                       if (erpType.startsWith("A") && isNumber(erpType, 1) || erpType.startsWith("AK") && isNumber(erpType, 2) || erpType.startsWith("AN") && isNumber(erpType, 2) || erpType.startsWith("AU") && isNumber(erpType, 2) || erpType.startsWith("AS") && isNumber(erpType, 2)) {
                                          return ENUMERATION;
                                       } else if (erpType.startsWith("TAZ")) {
                                          return UNIT;
                                       } else if (erpType.startsWith("AZ")) {
                                          return ENUMREFERENCE;
                                       } else if (erpType.equals("GJ")) {
                                          return FISCAL_YEAR;
                                       } else if (erpType.equals("CH")) {
                                          return CHART;
                                       } else {
                                          return erpType.equals("-") ? UNKNOWN : STRING;
                                       }
                                    } else {
                                       return FREETEXT;
                                    }
                                 } else {
                                    return BUTTON;
                                 }
                              } else {
                                 return WEEK;
                              }
                           } else {
                              buttonNumber = 0;
                              if (erpType.length() > 2) {
                                 buttonNumber = Integer.parseInt(erpType.substring(2));
                              }

                              return buttonNumber >= 14 ? DATETIME : DATE;
                           }
                        }
                     } else {
                        return BOOLEAN;
                     }
                  } else {
                     return INTEGER;
                  }
               } else {
                  return SHORT;
               }
            } else {
               return BYTE;
            }
         } else {
            return REAL;
         }
      }
   }

   private static boolean isArtMitZahl(String art, String prefix, boolean zahlIsOptional) {
      if (art.startsWith(prefix)) {
         int suffixPos = prefix.length();
         if (zahlIsOptional && art.length() == suffixPos) {
            return true;
         }

         if (isNumber(art, suffixPos)) {
            return true;
         }
      }

      return false;
   }

   static boolean isNumber(String numberString, int startPos) {
      if (numberString != null && numberString.length() > startPos) {
         for(int i = startPos; i < numberString.length(); ++i) {
            if (!Character.isDigit(numberString.charAt(i))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public int getCode() {
      return this.code;
   }
}
