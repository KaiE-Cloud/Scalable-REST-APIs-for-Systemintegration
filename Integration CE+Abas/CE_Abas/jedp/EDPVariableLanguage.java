package de.abas.ceks.jedp;

import java.util.HashMap;
import java.util.Map;

public enum EDPVariableLanguage {
   GERMAN("de"),
   ENGLISH("en");

   private static final Map<String, EDPVariableLanguage> m = new HashMap(values().length);
   private final String langCode;

   private EDPVariableLanguage(String langCode) {
      this.langCode = langCode;
   }

   public static EDPVariableLanguage forLangCode(String langCode) {
      return (EDPVariableLanguage)m.get(langCode.toLowerCase());
   }

   public String getLangCode() {
      return this.langCode;
   }

   static {
      EDPVariableLanguage[] arr$ = values();
      int len$ = arr$.length;

      for(int i$ = 0; i$ < len$; ++i$) {
         EDPVariableLanguage lang = arr$[i$];
         m.put(lang.langCode, lang);
      }

   }
}
