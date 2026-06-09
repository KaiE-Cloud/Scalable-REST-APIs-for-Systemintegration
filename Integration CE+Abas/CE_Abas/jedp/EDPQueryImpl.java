package de.abas.ceks.jedp;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

class EDPQueryImpl implements EDPQuery {
   private final EDPSession session;
   private String tid;
   private boolean reuseTID;
   private int datasetSize;
   private int timeout;
   private boolean requestMetaData;
   private final EDPResultSet result;
   private EDPQueryMetaDataImpl metaData;
   private static final int ALIVEFLAG_ALL = 9;

   EDPQueryImpl(EDPSessionImpl session, String initialTID, int initialDatasetSize) {
      this.tid = "0";
      this.reuseTID = false;
      this.datasetSize = 50;
      this.timeout = 0;
      this.requestMetaData = false;
      this.metaData = null;
      this.session = session;
      this.result = new EDPResultSetImpl(session);
      this.tid = initialTID;
      this.setDataSetSize(initialDatasetSize);
      if (!this.tid.equals("0")) {
         this.reuseTID = true;
      }

   }

   EDPQueryImpl(EDPSessionImpl session, int initialDatasetSize) {
      this(session, "0", initialDatasetSize);
   }

   public void getDatabaseNames() throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGDN(this.tid, "", this.requestMetaData));
   }

   public void getDatabaseNames(String databaseName) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGDN(this.tid, databaseName, this.requestMetaData));
   }

   public void getGroupNames() throws InvalidQueryException {
      this.getGroupNames(0, "");
   }

   public void getGroupNames(String databaseName) throws InvalidQueryException {
      this.getGroupNames(0, databaseName);
   }

   public void getGroupNames(int groupType, String databaseName) throws InvalidQueryException {
      this.setTID();
      String groupTypeStr = groupType == 1 ? "NEW" : (groupType == 2 ? "ALL" : "SEL");
      this.startMetaQuery(EDPCmdBuilder.buildGGN(this.tid, databaseName, groupTypeStr, this.requestMetaData));
   }

   public void getEnumerations() throws InvalidQueryException {
      this.getEnumerations("");
   }

   public void getEnumerations(String enumName) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGAZ(this.tid, enumName, "HEAD", false, this.requestMetaData));
   }

   public void getEnumPos(String enumName) throws InvalidQueryException {
      this.getEnumPos(enumName, false);
   }

   public void getEnumPos(String enumName, boolean withEmptyPos) throws InvalidQueryException {
      if (enumName.equals("")) {
         throw new InvalidQueryException("Enumeration name missing");
      } else {
         this.setTID();
         this.startMetaQuery(EDPCmdBuilder.buildGAZ(this.tid, enumName, "POS", withEmptyPos, this.requestMetaData));
      }
   }

   public String getMessageText(String dictionary, int msgNumber, String language) throws InvalidQueryException {
      this.setTID();
      if (language == null) {
         language = "";
      }

      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, dictionary, new int[]{msgNumber}, new String[]{language}, this.requestMetaData));
      return this.result.moveNext() ? this.result.getFieldVal(4) : null;
   }

   public void getMessageText(String dictionary, int fromMsgNumber, int toMsgNumber, String language) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, new String[]{dictionary}, fromMsgNumber + "-" + toMsgNumber, new String[]{language}, (CharSequence)null, false, this.requestMetaData));
   }

   public void getMessageText(String dictionary, int[] msgNumbers, String language) throws InvalidQueryException {
      this.setTID();
      if (language == null) {
         language = "";
      }

      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, dictionary, msgNumbers, new String[]{language}, this.requestMetaData));
   }

   public void getMessageText(String dictionary, int[] msgNumbers, String[] languages) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, dictionary, msgNumbers, languages, this.requestMetaData));
   }

   public int getMessageNumber(String dictionary, String sourceText, boolean ignorecase) throws InvalidQueryException {
      this.setTID();
      if (dictionary == null) {
         dictionary = "";
      }

      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, new String[]{dictionary}, (CharSequence)null, (String[])null, sourceText, ignorecase, this.requestMetaData));
      return this.result.moveNext() ? Integer.parseInt(this.result.getFieldVal(2)) : 0;
   }

   public void getMessageText(String[] dictionaryList, String sourceText, String[] languages) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, dictionaryList, (CharSequence)null, languages, sourceText, false, this.requestMetaData));
   }

   public void getMessageText(String[] dictionaryList, String sourceText, String[] languages, boolean ignoreCase) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGMT(this.tid, dictionaryList, (CharSequence)null, languages, sourceText, ignoreCase, this.requestMetaData));
   }

   public void getTableNames(String startString) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGTN(this.tid, startString, this.getDataSetSize(), this.requestMetaData));
   }

   public void getTableNames() throws InvalidQueryException {
      this.getTableNames("");
   }

   public void getFieldNames(String tableName, String fieldList, boolean strong) throws InvalidQueryException {
      this.doGetFieldNames(tableName, fieldList, (String)null, strong);
   }

   public void getFieldNames(String tableName, String fieldList) throws InvalidQueryException {
      this.doGetFieldNames(tableName, fieldList, (String)null, false);
   }

   public void getFieldNames(String tableName, String fieldList, String listType) throws InvalidQueryException {
      this.doGetFieldNames(tableName, fieldList, listType, false);
   }

   public void getFieldNames(String tableName) throws InvalidQueryException {
      this.getFieldNames(tableName, "", (String)null);
   }

   private void doGetFieldNames(String tableName, String fieldList, String listType, boolean strong) throws InvalidQueryException {
      this.setTID();
      EDPMessageCollector errMsgCollector = new EDPMessageCollector();
      if (strong) {
         this.pushErrorMessageListener(errMsgCollector);
      }

      this.startMetaQuery(EDPCmdBuilder.buildGFN(this.tid, tableName, fieldList, listType, this.getDataSetSize(), this.requestMetaData));
      if (strong) {
         List<EDPMessage> messages = errMsgCollector.getMessageList();
         this.popErrorMessageListener();
         if (messages.size() > 0) {
            throw new InvalidQueryException("Incorrect field list", messages);
         }
      }

   }

   public void getKeyNames(String tableName, String keyName) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGKN(this.tid, tableName, keyName, this.getDataSetSize(), this.requestMetaData));
   }

   public void getKeyNames(String tableName) throws InvalidQueryException {
      this.getKeyNames(tableName, "");
   }

   private void startMetaQuery(CharSequence cmdLine) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl();

      try {
         this.result.processCommand(this.tid, cmdLine);
      } catch (NegativeAcknowledgeException var3) {
         throw new InvalidQueryException(var3);
      }

      this.tid = this.result.getTID();
      this.setMetaDataFromResultSet();
      this.ensureRecordCount(this.datasetSize);
   }

   public EDPEKSArtInfo getRefInfo(String ref) throws InvalidQueryException {
      if (this.session.getClientEDPVersion() < 3.01D) {
         if (this.readRecord(ref, "grust")) {
            int grust = Integer.parseInt(this.getField(1).trim()) & 31;
            int afterFirstKomma = ref.indexOf(44) + 1;
            String db = ref.substring(afterFirstKomma, ref.indexOf(44, afterFirstKomma));
            return new EDPEKSArtInfo("P" + Integer.parseInt(db.trim()) + ":" + grust);
         } else {
            throw new InvalidQueryException("record not found");
         }
      } else if (this.readRecord(ref, "dnr,gruppe,dbez,grbez")) {
         return new EDPEKSArtInfo(Integer.parseInt(this.getField(1).trim().replace("(", "").replace(")", "")), this.getField(3), Integer.parseInt(this.getField(2)), this.getField(4));
      } else {
         throw new InvalidQueryException("record not found");
      }
   }

   public void getRefTypeInfo(String eksArt) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGRI(this.tid, eksArt, this.requestMetaData));
   }

   public EDPEKSArtInfo[] getRefTypeInfoArray(String eksArt) throws InvalidQueryException {
      List<EDPEKSArtInfo> artInfo = this.getRefTypeInfoList(eksArt);
      return (EDPEKSArtInfo[])artInfo.toArray(new EDPEKSArtInfo[artInfo.size()]);
   }

   private List<EDPEKSArtInfo> getRefTypeInfoList(String eksArt) throws InvalidQueryException {
      this.startMetaQuery(EDPCmdBuilder.buildGRI(this.tid, eksArt, this.requestMetaData));
      ArrayList artInfo = new ArrayList();

      while(this.result.moveNext()) {
         artInfo.add(new EDPEKSArtInfo(Integer.parseInt(this.getField(1)), this.getField(2), Integer.parseInt(this.getField(3)), this.getField(4), this.getField(5), Integer.parseInt(this.getField(6))));
      }

      return artInfo;
   }

   public String testFieldValue(String abasArt, String fieldValue) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildTFV(this.tid, abasArt, new String[]{fieldValue}));
      return this.result.moveNext() && EDPTools.token2Boolean(this.getField(EDPConstants.FLDTEST_RC)) ? null : this.getField(EDPConstants.FLDTEST_ERRMSG);
   }

   public EDPMessage testFieldValue2(String abasArt, String fieldValue) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildTFV(this.tid, abasArt, new String[]{fieldValue}));
      if (this.result.moveNext() && EDPTools.token2Boolean(this.getField(EDPConstants.FLDTEST_RC))) {
         return null;
      } else {
         int fehlernr;
         try {
            fehlernr = Integer.parseInt(this.getField(EDPConstants.FLDTEST_ERRNR));
         } catch (NumberFormatException var5) {
            fehlernr = 0;
         }

         return new EDPMessage(0, this.getField(EDPConstants.FLDTEST_ERRMSG), fehlernr, "");
      }
   }

   public String testGetFieldValue(String abasArt, String fieldValue) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildTFV(this.tid, abasArt, new String[]{fieldValue}));
      if (this.result.moveNext() && EDPTools.token2Boolean(this.getField(EDPConstants.FLDTEST_RC))) {
         return this.getField(EDPConstants.FLDTEST_VALUE);
      } else {
         if (this.getErrorMessageListener() != null) {
            this.getErrorMessageListener().receivedMessage(new EDPMessage(0, this.getField(EDPConstants.FLDTEST_ERRMSG), Integer.parseInt(this.getField(EDPConstants.FLDTEST_ERRNR)), ""));
         }

         return null;
      }
   }

   public void testFieldValues(String[] abasArten, String[] fieldValues) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildTFV(this.tid, EDPTools.fieldArray2String(abasArten), fieldValues));
   }

   public void getInfosystemNames(EDPQuery.InfosystemType infosysType) throws InvalidQueryException {
      this.doGetInfosystemNames((String)null, (String)null, infosysType);
   }

   public void getInfosystemNames(String searchWord, String workingDir) throws InvalidQueryException {
      this.doGetInfosystemNames(searchWord, workingDir, EDPQuery.InfosystemType.ALL);
   }

   public void getInfosystemNames(String name, EDPQuery.InfosystemType infosysType) throws InvalidQueryException {
      this.doGetInfosystemNames(name, (String)null, infosysType);
   }

   void doGetInfosystemNames(String name, String workingDir, EDPQuery.InfosystemType infosysType) throws InvalidQueryException {
      this.setTID();
      this.startMetaQuery(EDPCmdBuilder.buildGIS(this.tid, name, workingDir, infosysType.name(), this.getDataSetSize(), this.requestMetaData));
   }

   void doStartQueryFldArray(EDPSelection selection, String[] fieldNames, int offset, int datasetSize) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      this.doStartQueryExecution(selection, this.metaData.getFieldList(), offset, datasetSize, (String)null, (EDPFieldAddress)null);
   }

   private void doStartFieldQueryFldArray(EDPSelection selection, String[] fieldNames, int offset, int datasetSize, EDPBoundEditField refField) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      this.doStartFieldQuery(selection, this.metaData.getFieldList(), offset, datasetSize, refField);
   }

   private void doStartQuery(EDPSelection selection, String fieldList, int offset, int datasetSize) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldList);
      this.doStartQueryExecution(selection, fieldList, offset, datasetSize, (String)null, (EDPFieldAddress)null);
   }

   private void doStartFieldQuery(EDPSelection selection, String fieldList, int offset, int datasetSize, EDPBoundEditField refField) throws InvalidQueryException {
      if (refField == null) {
         throw new NullPointerException("refField is null");
      } else {
         this.metaData = new EDPQueryMetaDataImpl(fieldList);
         this.doStartQueryExecution(selection, fieldList, offset, datasetSize, ((EDPEditorImpl)refField.getEditor()).getTID(), refField.getAddress());
      }
   }

   private void doStartQueryExecution(EDPSelection selection, String fieldList, int offset, int datasetSize, String editorTID, EDPFieldAddress refField) throws InvalidQueryException {
      this.setTID();

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildEXQ(this.tid, selection, fieldList, offset, datasetSize, editorTID, refField, this.timeout, this.requestMetaData));
      } catch (NegativeAcknowledgeException var8) {
         throw new InvalidQueryException(var8);
      }

      this.tid = this.result.getTID();
      this.setMetaDataFromResultSet();
      this.ensureRecordCount(datasetSize);
   }

   private void ensureRecordCount(int recordCount) {
      if (this.tid != "0") {
         while(true) {
            if (!this.result.atEOF() && (recordCount < 0 || this.result.getRecordCount() < recordCount)) {
               try {
                  this.result.processCommand(this.tid, EDPCmdBuilder.buildGNR(this.tid), false);
                  continue;
               } catch (NegativeAcknowledgeException var3) {
               }
            }

            if (this.result.atEOF()) {
               this.setTID();
            }
            break;
         }
      }

   }

   public void startQuery(EDPSelection selection, String fieldList) throws InvalidQueryException {
      this.doStartQuery(selection, fieldList, 0, 0);
   }

   public void startQuery(EDPSelection selection, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(selection, fieldNames, 0, 0);
   }

   public void startQuery(EDPSelection selection, String[] fieldNames, int offset, int datasetSize) throws InvalidQueryException {
      this.doStartQueryFldArray(selection, fieldNames, offset, datasetSize);
   }

   public void startQuery(String tableName, String key, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, boolean byRows, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, new StandardEDPSelectionCriteria(key, byRows)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows)).setAliveFlag(aliveFlag).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows)).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean forward, boolean andJunction, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).setForward(forward).setAndJunction(andJunction).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, boolean forward, boolean andJunction, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, 9, forward, andJunction)).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, boolean forward, boolean andJunction, String fieldList, int offset, int datasetSize) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, 9, forward, andJunction)).append(krit)), fieldList, offset, datasetSize);
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, boolean forward, boolean andJunction, String fieldList) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, aliveFlag, forward, andJunction)).append(krit)), fieldList, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, boolean forward, boolean andJunction, String fieldList, int offset, int datasetSize) throws InvalidQueryException {
      this.doStartQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, aliveFlag, forward, andJunction)).append(krit)), fieldList, offset, datasetSize);
   }

   public void startQuery(String tableName, String key, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, boolean byRows, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, new StandardEDPSelectionCriteria(key, byRows)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows)).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows)).setAliveFlag(aliveFlag).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean forward, boolean andJunction, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).setForward(forward).setAndJunction(andJunction).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, boolean forward, boolean andJunction, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, 9, forward, andJunction)).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, boolean forward, boolean andJunction, String[] fieldNames, int offset, int datasetSize) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, 9, forward, andJunction)).append(krit)), fieldNames, offset, datasetSize);
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, boolean forward, boolean andJunction, String[] fieldNames) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, aliveFlag, forward, andJunction)).append(krit)), fieldNames, 0, this.getDataSetSize());
   }

   public void startQuery(String tableName, String key, String krit, boolean byRows, int aliveFlag, boolean forward, boolean andJunction, String[] fieldNames, int offset, int datasetSize) throws InvalidQueryException {
      this.doStartQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria(key, byRows, aliveFlag, forward, andJunction)).append(krit)), fieldNames, offset, datasetSize);
   }

   public void startFieldQuery(String tableName, String key, String krit, String fieldList, EDPBoundEditField refField) throws InvalidQueryException {
      this.doStartFieldQuery(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).append(krit)), fieldList, 0, this.datasetSize, refField);
   }

   public void startFieldQuery(String tableName, String key, String krit, String[] fieldNames, EDPBoundEditField refField) throws InvalidQueryException {
      this.doStartFieldQueryFldArray(new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).setKey(key).append(krit)), fieldNames, 0, this.datasetSize, refField);
   }

   public boolean getFirstRecord() {
      return this.getRecordAbsolute(1);
   }

   public boolean getLastRecord() {
      this.ensureRecordCount(-1);
      return this.result.setCurrRecord(this.result.getRecordCount(), true);
   }

   public boolean getNextRecord() {
      return this.getRecordAbsolute(this.result.getCurrRecordNr() + 1);
   }

   public boolean getPrevRecord() {
      return this.getRecordAbsolute(this.result.getCurrRecordNr() - 1);
   }

   public boolean getRecordRelative(int moveCount) {
      return this.getRecordAbsolute(this.result.getCurrRecordNr() + moveCount);
   }

   public boolean getRecordAbsolute(int recordNumber) {
      this.ensureRecordCount(recordNumber);
      return this.result.setCurrRecord(recordNumber, true);
   }

   public int getRecordCount() {
      return this.result.getRecordCount();
   }

   public int getRecordTotal() {
      return this.result.getRecordTotal();
   }

   public int getRecordNumber() {
      return this.result.getCurrRecordNr();
   }

   private void doReadRecords(CharSequence ref, String fieldList, boolean byRows) throws InvalidQueryException {
      this.setTID();

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildRDP(this.tid, ref, fieldList, byRows, this.datasetSize, this.requestMetaData));
      } catch (NegativeAcknowledgeException var5) {
      }

      this.tid = this.result.getTID();
      this.setMetaDataFromResultSet();
   }

   public void readRecords(String refList, String fieldList, boolean byRows) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldList);
      this.doReadRecords(refList, fieldList, byRows);
   }

   public void readRecords(String refList, String[] fieldNames, boolean byRows) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      this.doReadRecords(refList, this.metaData.getFieldList(), byRows);
   }

   public void readRecords(String[] refs, String[] fieldNames, boolean byRows) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      if (refs != null && refs.length != 0 && refs[0] != null) {
         StringBuilder refList = new StringBuilder();
         refList.append(refs[0]);

         for(int idx = 1; idx < refs.length; ++idx) {
            refList.append(';').append(refs[idx]);
         }

         this.doReadRecords(refList, this.metaData.getFieldList(), byRows);
      } else {
         throw new InvalidQueryException("reference list must not be empty");
      }
   }

   private boolean doGetRecordByRef(String tableName, String ref, String fieldList) throws InvalidQueryException {
      if (ref != null && !EDPTools.isNullRef(ref)) {
         this.setTID();

         try {
            this.result.processCommand(this.tid, EDPCmdBuilder.buildEXQ(this.tid, new StandardEDPSelection(tableName, (new StandardEDPSelectionCriteria()).append("id=" + ref)), fieldList, 0, 1, (String)null, (EDPFieldAddress)null, this.timeout, this.requestMetaData));
         } catch (NegativeAcknowledgeException var5) {
            this.tid = this.result.getTID();
            return false;
         }

         this.tid = this.result.getTID();
         this.setMetaDataFromResultSet();
         return this.result.moveNext();
      } else {
         throw new InvalidQueryException("reference must not be empty");
      }
   }

   public boolean getRecordByRef(String tableName, String ref, String fieldList) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldList);
      return this.doGetRecordByRef(tableName, ref, fieldList);
   }

   public boolean getRecordByRef(String tableName, String ref, String[] fieldNames) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      return this.doGetRecordByRef(tableName, ref, this.metaData.getFieldList());
   }

   public boolean getRecordByRef(String tableName, String ref, String fieldList, boolean byRows) throws InvalidQueryException {
      if (ref != null && !EDPTools.isNullRef(ref)) {
         try {
            this.startQuery(tableName, "", "id=" + ref, byRows, fieldList);
            return true;
         } catch (InvalidQueryException var6) {
            return false;
         }
      } else {
         throw new InvalidQueryException("reference must not be empty");
      }
   }

   public boolean getRecordByRef(String tableName, String ref, String[] fieldNames, boolean byRows) throws InvalidQueryException {
      if (ref != null && !EDPTools.isNullRef(ref)) {
         try {
            this.startQuery(tableName, "", "id=" + ref, byRows, fieldNames);
            return true;
         } catch (InvalidQueryException var7) {
            if (var7.getCause() instanceof NegativeAcknowledgeException) {
               NegativeAcknowledgeException nak = (NegativeAcknowledgeException)var7.getCause();
               if (nak.getMessageNumber() == 2813) {
                  throw new InvalidQueryException(nak);
               }
            }

            return false;
         }
      } else {
         throw new InvalidQueryException("reference must not be empty");
      }
   }

   private boolean doReadRecord(String ref, String fieldList) throws InvalidQueryException {
      if (ref != null && !EDPTools.isNullRef(ref)) {
         this.setTID();

         try {
            this.result.processCommand(this.tid, EDPCmdBuilder.buildRDP(this.tid, ref, fieldList, false, 1, this.requestMetaData));
         } catch (NegativeAcknowledgeException var4) {
            this.tid = this.result.getTID();
            return false;
         }

         this.tid = this.result.getTID();
         this.setMetaDataFromResultSet();
         return this.result.moveNext();
      } else {
         throw new InvalidQueryException("reference must not be empty");
      }
   }

   public boolean readRecord(String ref, String fieldList) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldList);
      return this.doReadRecord(ref, fieldList);
   }

   public boolean readRecord(String ref, String[] fieldNames) throws InvalidQueryException {
      this.metaData = new EDPQueryMetaDataImpl(fieldNames);
      return this.doReadRecord(ref, this.metaData.getFieldList());
   }

   /** @deprecated */
   public void readFText(String recordID, String rowSpec, String fieldName, Writer writer) throws CantReadFieldPropertyException, IOException {
      this.readFText(recordID, fieldName, writer);
   }

   public void readFText(String recordID, String fieldName, Writer writer) throws CantReadFieldPropertyException, IOException {
      this.setTID();
      if (!(writer instanceof BufferedWriter)) {
         writer = new BufferedWriter((Writer)writer);
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildRDP(this.tid, recordID, fieldName + "(TEXT:0)", false, 0, false), (Writer)writer);
         ((Writer)writer).flush();
      } catch (NegativeAcknowledgeException var6) {
         Throwable cause = var6.getCause();
         if (cause != null && cause instanceof IOException) {
            throw (IOException)cause;
         } else {
            throw new CantReadFieldPropertyException(var6, (EDPFieldAddress)null, "value");
         }
      }
   }

   public void breakQuery() {
      if (!this.tid.equals("0") || this.result.isProcessingCommand()) {
         this.result.sendAsyncCommand(EDPCmdBuilder.buildBRQ(this.tid));
      }

   }

   public int getFieldCount() {
      return this.result.getFieldCount();
   }

   public String[] getFields() {
      return this.result.getFields();
   }

   public String getField(int fieldNumber) {
      return this.result.getFieldVal(fieldNumber);
   }

   public String getField(String fieldName) {
      int fieldNumber = this.metaData.getFieldNumber(fieldName);
      return fieldNumber == 0 ? null : this.getField(fieldNumber);
   }

   public void enableQueryMetaData(boolean flag) {
      this.requestMetaData = flag;
   }

   public boolean isQueryMetaDataEnabled() {
      return this.requestMetaData;
   }

   public EDPQueryMetaData getMetaData() {
      return this.metaData;
   }

   public int getMaxQueryFields() {
      return 5000;
   }

   private void setMetaDataFromResultSet() {
      EDPQueryFieldMetaData[] fieldMetaData = this.result.getFieldMetaData();
      if (fieldMetaData != null) {
         this.metaData = new EDPQueryMetaDataImpl(fieldMetaData);
      }

   }

   public void setErrorMessageListener(EDPMessageListener listener) {
      this.result.setErrorMessageListener(listener);
   }

   public EDPMessageListener getErrorMessageListener() {
      return this.result.getErrorMessageListener();
   }

   public void pushErrorMessageListener(EDPMessageListener listener) {
      this.result.pushErrorMessageListener(listener);
   }

   public EDPMessageListener popErrorMessageListener() {
      return this.result.popErrorMessageListener();
   }

   public void resetErrorMessageListener() {
      this.result.resetErrorMessageListener();
   }

   public void setStatusMessageListener(EDPMessageListener listener) {
      this.result.setStatusMessageListener(listener);
   }

   public EDPMessageListener getStatusMessageListener() {
      return this.result.getStatusMessageListener();
   }

   public void pushStatusMessageListener(EDPMessageListener listener) {
      this.result.pushStatusMessageListener(listener);
   }

   public EDPMessageListener popStatusMessageListener() {
      return this.result.popStatusMessageListener();
   }

   public void resetStatusMessageListener() {
      this.result.resetStatusMessageListener();
   }

   public void setTextMessageListener(EDPMessageListener listener) {
      this.result.setTextMessageListener(listener);
   }

   public EDPMessageListener getTextMessageListener() {
      return this.result.getTextMessageListener();
   }

   public void pushTextMessageListener(EDPMessageListener listener) {
      this.result.pushTextMessageListener(listener);
   }

   public EDPMessageListener popTextMessageListener() {
      return this.result.popTextMessageListener();
   }

   public void resetTextMessageListener() {
      this.result.resetTextMessageListener();
   }

   public EDPSession getSession() {
      return this.session;
   }

   public void setDataSetSize(int datasetSize) {
      if (datasetSize < 1) {
         datasetSize = 1;
      }

      this.datasetSize = datasetSize;
   }

   public int getDataSetSize() {
      return this.datasetSize;
   }

   public void setMaxResultsetSize(int size) {
      this.result.setDataCacheSize(size);
   }

   public int getMaxResultsetSize() {
      return this.result.getDataCacheSize();
   }

   EDPResultSet getResultSet() {
      return this.result;
   }

   public void setTimeout(int millisec) {
      this.timeout = millisec;
   }

   public int getTimeout() {
      return this.timeout;
   }

   private void setTID() {
      if (!this.reuseTID) {
         this.tid = "0";
      }

   }
}
