package de.abas.ceks.jedp;

import de.abas.ceks.jedp.internal.common.type.meta.ERPType;
import java.util.ArrayList;
import java.util.List;

public class EDPTools {
   public static final int EDP_UNKNOWNTYPE = -1;
   public static final int EDP_INTEGER = 0;
   public static final int EDP_SHORT = 1;
   public static final int EDP_BYTE = 2;
   public static final int EDP_DOUBLE = 3;
   public static final int EDP_BOOLEAN = 4;
   public static final int EDP_REFERENCE = 5;
   public static final int EDP_TIME = 6;
   public static final int EDP_DATE = 7;
   public static final int EDP_WEEK = 8;
   public static final int EDP_BUTTON = 9;
   public static final int EDP_FTEXT = 10;
   public static final int EDP_ENUMERATION = 11;
   public static final int EDP_DATETIME = 12;
   public static final int EDP_PERIOD = 13;
   public static final int EDP_CHART = 14;
   public static final int EDP_ENUMREFERENCE = 15;
   public static final int EDP_ROWREFERENCE = 16;
   public static final int EDP_STRING = 999;

   private EDPTools() {
   }

   public static int getDataType(String eksArt) {
      if (eksArt == null) {
         throw new IllegalArgumentException("eksArt: null");
      } else {
         ERPType erpType = ERPType.valueOfType(eksArt);
         return erpType.getCode();
      }
   }

   public static final boolean isNullRef(String ref) {
      return ref.equals("(0,0,0)") || ref.equals("");
   }

   public static final String getNullRef() {
      return "(0,0,0)";
   }

   static boolean isNumber(String numberString) {
      return isNumber(numberString, 0);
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

   static String boolean2Token(boolean value) {
      return value ? "1" : "0";
   }

   static boolean token2Boolean(String token) {
      if ("1".equals(token)) {
         return true;
      } else if (token != null && token.length() != 0 && !"0".equals(token)) {
         String toUpper = token.toUpperCase();
         return toUpper.equals("JA") || toUpper.equals("J") || toUpper.equals("YES") || toUpper.equals("TRUE") || toUpper.equals("T");
      } else {
         return false;
      }
   }

   static CharSequence fieldArray2String(String[] fieldList) {
      return stringArray2String(fieldList, ',');
   }

   static CharSequence stringArray2String(String[] strings, char delim) {
      if (strings != null && strings.length > 0) {
         StringBuilder fieldListStr = new StringBuilder();
         fieldListStr.append(strings[0] == null ? "" : strings[0]);

         for(int idx = 1; idx < strings.length; ++idx) {
            fieldListStr.append(delim).append(strings[idx] == null ? "" : strings[idx]);
         }

         return fieldListStr;
      } else {
         return "";
      }
   }

   static String[] fieldList2StringArray(String fieldList) {
      if (fieldList == null) {
         return null;
      } else if (fieldList.length() == 0) {
         return new String[0];
      } else {
         List<String> l = new ArrayList();
         StringBuilder s = new StringBuilder();

         for(int i = 0; i < fieldList.length(); ++i) {
            char c = fieldList.charAt(i);
            switch(c) {
            case ' ':
               break;
            case ',':
               if (s.length() > 0) {
                  l.add(s.toString());
                  s = new StringBuilder();
               }
               break;
            default:
               s.append(c);
            }
         }

         if (s.length() > 0) {
            l.add(s.toString());
         }

         return (String[])l.toArray(new String[l.size()]);
      }
   }
}
