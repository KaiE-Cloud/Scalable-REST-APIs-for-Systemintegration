package de.abas.ceks.jedp;

class EDPCmdBuilder {
   private static final int INITIAL_STRINGBUILDER_CAP = 25;

   static CharSequence buildCHM(String tid, String mandant) {
      StringBuilder cmdLine = cmdBegin("CHM", tid);
      appendField(cmdLine, mandant);
      return cmdLine;
   }

   static CharSequence buildLGN(String tid, String mandant, String username, String passwort, String clientVersion, String clientHostName, String clientIPAddr, String appName, String terminalID, boolean isWebLogin) {
      if (appName.length() == 0) {
         appName = EDPConstants.defaultAppName;
      }

      StringBuilder cmdLine = cmdBegin("LGN", tid);
      appendField(cmdLine, passwort);
      appendField(cmdLine, mandant);
      appendField(cmdLine, clientVersion);
      appendField(cmdLine, clientHostName);
      appendField(cmdLine, appName);
      appendField(cmdLine, terminalID);
      appendField(cmdLine, clientIPAddr);
      appendField(cmdLine, username);
      appendField(cmdLine, isWebLogin);
      return cmdLine;
   }

   static CharSequence buildEND(String tid) {
      return cmdBegin("END", tid);
   }

   static CharSequence buildGDN(String tid, String databaseName, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GDN", tid);
      appendField(cmdLine, databaseName);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGGN(String tid, String databaseName, String groupType, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GGN", tid);
      appendField(cmdLine, databaseName);
      appendField(cmdLine, groupType);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGAZ(String tid, String enumName, String scope, boolean withEmptyPos, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GAZ", tid);
      appendField(cmdLine, enumName);
      appendField(cmdLine, scope);
      appendField(cmdLine, withEmptyPos);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGRI(String tid, String eksArt, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GRI", tid);
      appendField(cmdLine, eksArt);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildTFV(String tid, CharSequence eksArten, String[] fieldValues) {
      StringBuilder cmdLine = cmdBegin("TFV", tid);
      appendField(cmdLine, eksArten);

      for(int idx = 0; idx < fieldValues.length; ++idx) {
         if (fieldValues[idx] != null) {
            appendField(cmdLine, fieldValues[idx]);
         }
      }

      return cmdLine;
   }

   static CharSequence buildGTN(String tid, String startString, int dataSetSize, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GTN", tid);
      appendField(cmdLine, startString);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGFN(String tid, String tableName, String fieldList, String listType, int dataSetSize, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GFN", tid);
      appendField(cmdLine, tableName);
      appendField(cmdLine, fieldList);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, listType);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGKN(String tid, String tableName, String keyName, int dataSetSize, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GKN", tid);
      appendField(cmdLine, tableName);
      appendField(cmdLine, keyName);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGIS(String tid, String infosysName, String arb, String isType, int dataSetSize, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GIS", tid);
      appendField(cmdLine, infosysName);
      appendField(cmdLine, arb);
      appendField(cmdLine, isType);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildEXQ(String tid, EDPSelection selection, String fieldList, int offset, int dataSetSize, String editTID, EDPFieldAddress refField, int timeout, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("EXQ", tid);
      appendField(cmdLine, selection.getEDPString());
      appendField(cmdLine, fieldList);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, offset);
      appendField(cmdLine, editTID);
      appendField(cmdLine, refField == null ? null : refField.getRowAddress().toString());
      appendField(cmdLine, refField == null ? null : refField.getFieldName());
      appendField(cmdLine, timeout);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildRDP(String tid, CharSequence ref, String fieldList, boolean byRows, int dataSetSize, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("RDP", tid);
      appendField(cmdLine, ref);
      appendField(cmdLine, fieldList);
      appendField(cmdLine, byRows);
      appendField(cmdLine, dataSetSize);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGNR(String tid) {
      if ("0".equals(tid)) {
         throw new IllegalStateException("GNR called with NOTID");
      } else {
         return cmdBegin("GNR", tid);
      }
   }

   static CharSequence buildBRQ(String tid) {
      return cmdBegin("BRQ", tid);
   }

   static CharSequence buildSHO(String tid, String optionName, String optionArg, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("SHO", tid);
      appendField(cmdLine, optionName);
      appendField(cmdLine, optionArg);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildSHO(String tid, String optionName, boolean withMetaData) {
      return buildSHO(tid, optionName, (String)null, withMetaData);
   }

   static CharSequence buildSET(String tid, String optionName, String optionVal, String extOptionVal) {
      StringBuilder cmdLine = cmdBegin("SET", tid);
      appendField(cmdLine, optionName);
      appendField(cmdLine, optionVal);
      appendField(cmdLine, extOptionVal);
      return cmdLine;
   }

   static CharSequence buildSET(String tid, String optionName, String optionVal) {
      return buildSET(tid, optionName, optionVal, "");
   }

   static CharSequence buildXSH(String tid, String cmd, boolean pushDownPWD, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("XSH", tid);
      appendField(cmdLine, cmd);
      appendField(cmdLine, pushDownPWD);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGMT(String tid, String dic, int[] numbers, String[] sprlist, boolean withMetaData) {
      StringBuilder nrlist = new StringBuilder(25);
      if (numbers != null) {
         nrlist.append(numbers[0]);

         for(int idx = 1; idx < numbers.length; ++idx) {
            nrlist.append(',').append(numbers[idx]);
         }
      } else {
         nrlist = new StringBuilder("null");
      }

      return buildGMT(tid, new String[]{dic}, nrlist, sprlist, (CharSequence)null, false, withMetaData);
   }

   static CharSequence buildGMT(String tid, String[] diclist, CharSequence nrlist, String[] sprlist, CharSequence text, boolean ignorecase, boolean withMetaData) {
      StringBuilder cmdLine = cmdBegin("GMT", tid);
      appendField(cmdLine, EDPTools.fieldArray2String(diclist));
      appendField(cmdLine, nrlist);
      appendField(cmdLine, EDPTools.stringArray2String(sprlist, ','));
      appendField(cmdLine, text);
      appendField(cmdLine, ignorecase);
      appendField(cmdLine, withMetaData);
      return cmdLine;
   }

   static CharSequence buildGTS(String tid, String statusVar) {
      StringBuilder cmdLine = cmdBegin("GTS", tid);
      appendField(cmdLine, statusVar);
      return cmdLine;
   }

   static CharSequence buildLCK(String tid, String lockType, String lockName, String lockMode, String lockBehavior) {
      StringBuilder cmdLine = cmdBegin("LCK", tid);
      appendField(cmdLine, lockType);
      appendField(cmdLine, lockName);
      appendField(cmdLine, lockMode);
      appendField(cmdLine, lockBehavior);
      return cmdLine;
   }

   static CharSequence buildEDI(String tid, String action, String databaseName, String groupName, String refObjType, String objRef, String menuDefault, String appParam) {
      StringBuilder cmdLine = cmdBegin("EDI", tid);
      appendField(cmdLine, action);
      StringBuilder dbGruppe = new StringBuilder(25);
      if (databaseName != null) {
         dbGruppe.append(databaseName);
      }

      if (groupName != null && groupName.length() != 0) {
         dbGruppe.append(':').append(groupName);
      }

      appendField(cmdLine, dbGruppe);
      appendField(cmdLine, refObjType);
      appendField(cmdLine, objRef);
      appendField(cmdLine, menuDefault);
      appendField(cmdLine, appParam);
      return cmdLine;
   }

   static CharSequence buildNEW(String tid, String databaseName, String groupName, String refObjType, String objRef) {
      StringBuilder cmdLine = cmdBegin("NEW", tid);
      StringBuilder dbGruppe = new StringBuilder(25);
      if (databaseName != null) {
         dbGruppe.append(databaseName);
      }

      if (groupName != null && groupName.length() != 0) {
         dbGruppe.append(':').append(groupName);
      }

      appendField(cmdLine, dbGruppe);
      appendField(cmdLine, refObjType);
      appendField(cmdLine, objRef);
      return cmdLine;
   }

   static CharSequence buildUPD(String tid, String databaseName, String refObjType, String objRef) {
      StringBuilder cmdLine = cmdBegin("UPD", tid);
      appendField(cmdLine, databaseName);
      appendField(cmdLine, refObjType);
      appendField(cmdLine, objRef);
      return cmdLine;
   }

   static CharSequence buildDEL(String tid, String databaseName, String refObjType, String objRef) {
      StringBuilder cmdLine = cmdBegin("DEL", tid);
      appendField(cmdLine, databaseName);
      appendField(cmdLine, refObjType);
      appendField(cmdLine, objRef);
      return cmdLine;
   }

   static CharSequence buildVIE(String tid, String databaseName, String refObjType, String objRef) {
      StringBuilder cmdLine = cmdBegin("VIE", tid);
      appendField(cmdLine, databaseName);
      appendField(cmdLine, refObjType);
      appendField(cmdLine, objRef);
      return cmdLine;
   }

   static CharSequence buildCOM(String tid) {
      return cmdBegin("COM", tid);
   }

   static CharSequence buildCAN(String tid) {
      return cmdBegin("CAN", tid);
   }

   static CharSequence buildSAV(String tid) {
      return cmdBegin("SAV", tid);
   }

   static CharSequence buildSUB(String tid, String parentTID, String zeile, String subeditButton) {
      StringBuilder cmdLine = cmdBegin("SUB", tid);
      appendField(cmdLine, parentTID);
      appendField(cmdLine, zeile);
      appendField(cmdLine, subeditButton);
      return cmdLine;
   }

   static CharSequence buildSFV(String tid, EDPFieldAddress field, String fieldVal, boolean isInitialValue, boolean skipIfWriteProtected, EDPFieldAddress contextField) {
      StringBuilder cmdLine = cmdBegin("SFV", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      appendField(cmdLine, fieldVal);
      appendField(cmdLine, isInitialValue);
      appendField(cmdLine, skipIfWriteProtected);
      appendField(cmdLine, contextField == null ? null : contextField.getRowAddress().toString());
      appendField(cmdLine, contextField == null ? null : contextField.getFieldName());
      return cmdLine;
   }

   static CharSequence buildSFV(String tid, EDPFieldAddress field, String fieldVal, boolean isInitialValue, boolean skipIfWriteProtected) {
      return buildSFV(tid, field, fieldVal, isInitialValue, skipIfWriteProtected, (EDPFieldAddress)null);
   }

   static CharSequence buildSFT(String tid, EDPFieldAddress field, String fText) {
      StringBuilder cmdLine = cmdBegin("SFT", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      appendField(cmdLine, fText);
      return cmdLine;
   }

   static CharSequence buildSFT(String tid, EDPFieldAddress field, char[] c, int off, int len) {
      StringBuilder cmdLine = cmdBegin("SFT", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      appendField(cmdLine, c, off, len);
      return cmdLine;
   }

   static CharSequence buildGFV(String tid, EDPFieldAddress field) {
      StringBuilder cmdLine = cmdBegin("GFV", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      return cmdLine;
   }

   static CharSequence buildGFT(String tid, EDPFieldAddress field, String posArt, int pos, int blockSize) {
      StringBuilder cmdLine = cmdBegin("GFT", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      appendField(cmdLine, posArt);
      appendField(cmdLine, blockSize);
      appendField(cmdLine, pos);
      return cmdLine;
   }

   static CharSequence buildRFV(String tid, EDPFieldAddress field) {
      StringBuilder cmdLine = cmdBegin("RFV", tid);
      appendField(cmdLine, field.getRowAddress().toString());
      appendField(cmdLine, field.getFieldName());
      return cmdLine;
   }

   static CharSequence buildRIN(String tid, String zeile) {
      StringBuilder cmdLine = cmdBegin("RIN", tid);
      appendField(cmdLine, zeile);
      return cmdLine;
   }

   static CharSequence buildRDL(String tid, String zeile) {
      StringBuilder cmdLine = cmdBegin("RDL", tid);
      appendField(cmdLine, zeile);
      return cmdLine;
   }

   static CharSequence buildRMV(String tid, String vonZeilen, String nachZeile) {
      StringBuilder cmdLine = cmdBegin("RMV", tid);
      appendField(cmdLine, vonZeilen);
      appendField(cmdLine, nachZeile);
      return cmdLine;
   }

   static CharSequence buildTA(String tid, String aktion) {
      StringBuilder cmdLine = cmdBegin("TA", tid);
      appendField(cmdLine, aktion);
      return cmdLine;
   }

   static CharSequence buildCommand(String cmd, String tid, String... dataFields) {
      StringBuilder s = cmdBegin(cmd, tid);

      for(int i = 0; i < dataFields.length; ++i) {
         appendField(s, dataFields[i]);
      }

      return s.append('|');
   }

   private static StringBuilder cmdBegin(String cmd, String tid) {
      StringBuilder cmdLine = new StringBuilder(25);
      return cmdLine.append(cmd).append('|').append(tid);
   }

   private static void appendField(StringBuilder cmdLine, CharSequence field) {
      cmdLine.append('|').append(escapeField(field));
   }

   private static void appendField(StringBuilder cmdLine, char[] field, int off, int len) {
      cmdLine.append('|').append(escapeField(field, off, len));
   }

   private static void appendField(StringBuilder cmdLine, int field) {
      cmdLine.append('|').append(field);
   }

   private static void appendField(StringBuilder cmdLine, boolean field) {
      cmdLine.append('|').append(EDPTools.boolean2Token(field));
   }

   private static CharSequence escapeField(CharSequence field) {
      int fldLen = false;
      if (field == null) {
         return "";
      } else {
         int fldLen;
         if ((fldLen = field.length()) == 0) {
            return field;
         } else {
            StringBuilder escField = new StringBuilder(fldLen + 20);

            for(int idx = 0; idx < fldLen; ++idx) {
               doEscape(escField, field.charAt(idx));
            }

            return escField;
         }
      }
   }

   private static CharSequence escapeField(char[] field, int off, int len) {
      StringBuilder escField = new StringBuilder(len + 20);

      for(int i = off; i < off + len; ++i) {
         doEscape(escField, field[i]);
      }

      return escField;
   }

   private static void doEscape(StringBuilder escField, char c) {
      switch(c) {
      case '\u0000':
         escField.append('\\').append('0');
         break;
      case '\n':
         escField.append('\\').append('n');
         break;
      case '\r':
         escField.append('\\').append('r');
         break;
      case '\\':
         escField.append('\\').append('\\');
         break;
      case '|':
         escField.append('\\').append('|');
         break;
      default:
         escField.append(c);
      }

   }
}
