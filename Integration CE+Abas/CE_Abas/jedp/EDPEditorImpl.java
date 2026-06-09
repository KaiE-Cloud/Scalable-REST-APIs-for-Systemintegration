package de.abas.ceks.jedp;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

class EDPEditorImpl implements EDPEditor {
   private final EDPSessionImpl session;
   private String tid;
   private boolean reuseTID;
   private EDPEditorImpl parent;
   private final EDPResultSet result;
   private int ftBlockSize;
   private static final int msgRecordLocked = 2154;
   private EDPEditorImpl.FTextHandle ftextHandle;
   private final Object ftextLock;

   EDPEditorImpl(EDPSessionImpl sess, String initialTID) {
      this.tid = "0";
      this.reuseTID = false;
      this.parent = null;
      this.ftBlockSize = 3900;
      this.ftextLock = new Object();
      this.session = sess;
      this.result = new EDPResultSetImpl(sess);
      this.tid = initialTID;
      if (!this.tid.equals("0")) {
         this.reuseTID = true;
      }

   }

   EDPEditorImpl(EDPSessionImpl sess) {
      this(sess, "0");
   }

   public void beginEdit(String action, String databaseName, String groupName, String refType, String editRefID, String menuChoice) throws CantBeginEditException {
      this.setTID();
      if (action == null) {
         throw new CantBeginEditException("edit action is missing");
      } else {
         this.doStartEditor(EDPCmdBuilder.buildEDI(this.tid, action, databaseName, groupName, refType, editRefID, menuChoice, ""));
      }
   }

   public void beginEdit(EDPEditAction action, String databaseName, String groupName, EDPEditRefType refType, String editRefID, String menuChoice) throws CantBeginEditException {
      if (action == null) {
         throw new CantBeginEditException("edit action is missing");
      } else {
         this.beginEdit(action.name(), databaseName, groupName, refType == null ? null : refType.name(), editRefID, menuChoice);
      }
   }

   public void beginEdit(String action, String databaseName, String groupName, String refType, String editRefID) throws CantBeginEditException {
      if (action == null) {
         throw new CantBeginEditException("edit action is missing");
      } else {
         this.setTID();
         this.doStartEditor(EDPCmdBuilder.buildEDI(this.tid, action, databaseName, groupName, refType, editRefID, "", ""));
      }
   }

   public void beginEdit(EDPEditAction action, String databaseName, String groupName, EDPEditRefType refType, String editRefID) throws CantBeginEditException {
      if (action == null) {
         throw new CantBeginEditException("edit action is missing");
      } else {
         this.beginEdit(action.name(), databaseName, groupName, refType == null ? null : refType.name(), editRefID);
      }
   }

   public void beginEditCmd(String command, String cmdArgs) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildEDI(this.tid, EDIT_DO, command, "", "", cmdArgs, "", ""));
   }

   public void beginEditNew(String databaseName, String groupName) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildNEW(this.tid, databaseName, groupName, REFTYPE_EMPTY, ""));
   }

   public void beginEditNewCopy(String templateRef) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildNEW(this.tid, "", "", REFTYPE_REF, templateRef));
   }

   public void beginEditNewCopy(String databaseName, String templateID) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildNEW(this.tid, databaseName, "", REFTYPE_NUMSW, templateID));
   }

   public void beginEdit(String editRef) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildUPD(this.tid, "", REFTYPE_REF, editRef));
   }

   public void beginEdit(String databaseName, String editID) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildUPD(this.tid, databaseName, REFTYPE_NUMSW, editID));
   }

   public void beginDelete(String deleteRef) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildDEL(this.tid, "", REFTYPE_REF, deleteRef));
   }

   public void beginDelete(String databaseName, String deleteID) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildDEL(this.tid, databaseName, REFTYPE_NUMSW, deleteID));
   }

   public void beginView(String viewRef) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildVIE(this.tid, "", REFTYPE_REF, viewRef));
   }

   public void beginView(String databaseName, String viewID) throws CantBeginEditException {
      this.setTID();
      this.doStartEditor(EDPCmdBuilder.buildVIE(this.tid, databaseName, REFTYPE_NUMSW, viewID));
   }

   private void doStartEditor(CharSequence cmdLine) throws CantBeginEditException {
      this.parent = null;

      try {
         this.processCommandChecked(this.tid, cmdLine);
      } catch (NegativeAcknowledgeException var6) {
         if (var6.getMessageNumber() == 2154) {
            throw new RecordLockedException(var6);
         }

         throw new CantBeginEditException(var6);
      } finally {
         this.closeFTextHandle();
      }

      this.tid = this.result.getTID();
   }

   public void endEditSave() throws CantSaveException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildCOM(this.tid));
      } catch (NegativeAcknowledgeException var5) {
         throw new CantSaveException(var5);
      } finally {
         this.closeFTextHandle();
      }

   }

   public void endEditCancel() {
      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildCAN(this.tid));
      } catch (NegativeAcknowledgeException var5) {
         throw new EDPRuntimeException(var5.getMessage(), var5);
      } finally {
         this.closeFTextHandle();
      }

   }

   public void saveReload() throws CantSaveException, CantBeginEditException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildSAV(this.tid));
      } catch (NegativeAcknowledgeException var5) {
         if (this.isActive()) {
            throw new CantSaveException(var5);
         }

         throw new CantBeginEditException(var5);
      } finally {
         this.closeFTextHandle();
      }

   }

   public void breakEditOperation() {
      this.result.sendAsyncCommand(EDPCmdBuilder.buildBRQ(this.tid));
   }

   public EDPEditor openSubEditor(int row, String subeditButton) throws CantBeginEditException {
      return this.openSubEditor(Integer.toString(row), subeditButton);
   }

   public EDPEditor openSubEditor(String rowSpec, String subeditButton) throws CantBeginEditException {
      EDPEditorImpl subEditor = this.session.createEditorImpl();
      subEditor.parent = this;
      subEditor.setTID();

      try {
         this.processCommandChecked(subEditor.tid, EDPCmdBuilder.buildSUB(subEditor.tid, this.tid, rowSpec, subeditButton));
      } catch (NegativeAcknowledgeException var5) {
         if (var5.getMessageNumber() == 2154) {
            throw new RecordLockedException(var5);
         }

         throw new CantBeginEditException(var5);
      }

      subEditor.tid = this.result.getTID();
      return subEditor;
   }

   public EDPEditor openSubEditor(String subeditButton) throws CantBeginEditException {
      return this.openSubEditor("", subeditButton);
   }

   public EDPEditor openSubEditor(EDPFieldAddress subeditButton) throws CantBeginEditException {
      return this.openSubEditor(subeditButton.getFieldName(), subeditButton.getRowAddress().toString());
   }

   public boolean isSubEditor() {
      return this.parent != null;
   }

   public EDPEditor getParentEditor() {
      return this.parent;
   }

   public void setFieldVal(String fieldName, String fieldValue) throws CantChangeFieldValException {
      this.setFieldVal(0, fieldName, fieldValue);
   }

   public void setFieldVal(String fieldName, String fieldValue, boolean isInitialValue) throws CantChangeFieldValException {
      this.setFieldVal(0, fieldName, fieldValue, isInitialValue);
   }

   public void setFieldVal(int row, String fieldName, String fieldValue) throws CantChangeFieldValException {
      this.setFieldVal(row, fieldName, fieldValue, false);
   }

   public void setFieldVal(String rowSpec, String fieldName, String fieldValue) throws CantChangeFieldValException {
      this.setFieldVal(rowSpec, fieldName, fieldValue, false);
   }

   public void setFieldVal(int row, String fieldName, String fieldValue, boolean isInitialValue) throws CantChangeFieldValException {
      this.setFieldVal(Integer.toString(row), fieldName, fieldValue, isInitialValue);
   }

   public void setFieldVal(String rowSpec, String fieldName, String fieldValue, boolean isInitialValue) throws CantChangeFieldValException {
      EDPFieldAddress field = new EDPFieldAddress(rowSpec, fieldName);

      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildSFV(this.tid, field, fieldValue, isInitialValue, false));
      } catch (NegativeAcknowledgeException var7) {
         throw new CantChangeFieldValException(var7, field, fieldValue);
      }
   }

   public void setFText(String fieldName, String fText) throws CantChangeFieldValException {
      this.setFText("", fieldName, fText);
   }

   public void setFText(int row, String fieldName, String fText) throws CantChangeFieldValException {
      this.setFText(Integer.toString(row), fieldName, fText);
   }

   public void setFText(String rowSpec, String fieldName, String fText) throws CantChangeFieldValException {
      EDPFieldAddress field = new EDPFieldAddress(rowSpec, fieldName);

      try {
         StringReader r = new StringReader(fText);
         Writer w = this.getFTextWriter(field);

         try {
            this.copy(r, w);
         } finally {
            w.close();
         }

         r.close();
      } catch (IOException var16) {
         this.ioExceptionToCantChangeFieldValException(field, fText, var16);
      } finally {
         this.ensureFTextHandleEmpty();
      }

   }

   private void processCommandChecked(String tid, CharSequence cmd) throws ConnectionLostException, NegativeAcknowledgeException {
      this.ensureFTextHandleEmpty();
      this.result.processCommand(tid, cmd);
   }

   public Writer getFTextWriter(String fieldName) {
      return this.getFTextWriter(new EDPFieldAddress(fieldName));
   }

   public Writer getFTextWriter(int row, String fieldName) {
      return this.getFTextWriter(new EDPFieldAddress(row, fieldName));
   }

   public Writer getFTextWriter(String rowSpec, String fieldName) {
      return this.getFTextWriter(new EDPFieldAddress(rowSpec, fieldName));
   }

   Writer getFTextWriter(EDPFieldAddress field) {
      synchronized(this.ftextLock) {
         this.ensureFTextHandleEmpty();
         return new EDPEditorImpl.FTextWriter(field, this);
      }
   }

   private void ensureFTextHandleEmpty() throws IllegalStateException {
      if (this.ftextHandle != null) {
         throw new IllegalStateException("A free text java.io.Writer or java.io.Reader is blocking any other operations on this editor. Please close it first.");
      }
   }

   /** @deprecated */
   public void setFTextFromReader(String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      this.setFTextFromReader("", fieldName, inReader);
   }

   /** @deprecated */
   public void setFTextFromReader(int row, String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      this.setFTextFromReader(Integer.toString(row), fieldName, inReader);
   }

   /** @deprecated */
   public void setFTextFromReader(String rowSpec, String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      this.setFTextFromReader2(rowSpec, fieldName, inReader);
      inReader.close();
   }

   public void setFTextFromReader2(String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      this.setFTextFromReader2("", fieldName, inReader);
   }

   public void setFTextFromReader2(int row, String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      this.setFTextFromReader2(Integer.toString(row), fieldName, inReader);
   }

   public void setFTextFromReader2(String rowSpec, String fieldName, Reader inReader) throws CantChangeFieldValException, IOException {
      EDPFieldAddress field = new EDPFieldAddress(rowSpec, fieldName);
      Writer w = this.getFTextWriter(field);

      try {
         try {
            this.copy(inReader, w);
         } finally {
            w.close();
         }
      } catch (IOException var10) {
         this.ioExceptionToCantChangeFieldValException(field, String.valueOf(inReader), var10);
      }

   }

   public void invokeButton(EDPFieldAddress buttonField, EDPFieldAddress contextField) throws CantInvokeButtonException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildSFV(this.tid, buttonField, (String)null, false, false, contextField));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantInvokeButtonException(var4, buttonField, contextField);
      }
   }

   public String getFieldVal(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldVal(0, fieldName);
   }

   public String getFieldVal(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 3);
   }

   public String getFieldVal(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 3);
   }

   public String getFText(String fieldName) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(fieldName), 0);
   }

   public String getFText(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(row, fieldName), 0);
   }

   public String getFText(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(rowSpec, fieldName), 0);
   }

   public String getFText(String fieldName, int readLen) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(fieldName), readLen);
   }

   public String getFText(int row, String fieldName, int readLen) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(row, fieldName), readLen);
   }

   public String getFText(String rowSpec, String fieldName, int readLen) throws CantReadFieldPropertyException {
      return this.getFTextVal(new EDPFieldAddress(rowSpec, fieldName), readLen);
   }

   /** @deprecated */
   public void getFTextIntoWriter(String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      this.getFTextIntoWriter("", fieldName, outWriter);
   }

   /** @deprecated */
   public void getFTextIntoWriter(int row, String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      this.getFTextIntoWriter(Integer.toString(row), fieldName, outWriter);
   }

   /** @deprecated */
   public void getFTextIntoWriter(String rowSpec, String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      this.getFTextIntoWriter2(rowSpec, fieldName, outWriter);
      outWriter.close();
   }

   public void getFTextIntoWriter2(String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      this.getFTextIntoWriter2("", fieldName, outWriter);
   }

   public void getFTextIntoWriter2(int row, String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      this.getFTextIntoWriter2(Integer.toString(row), fieldName, outWriter);
   }

   public void getFTextIntoWriter2(String rowSpec, String fieldName, Writer outWriter) throws CantReadFieldPropertyException, IOException {
      EDPFieldAddress field = new EDPFieldAddress(rowSpec, fieldName);
      BufferedWriter w = null;
      if (outWriter instanceof BufferedWriter) {
         w = (BufferedWriter)outWriter;
      } else {
         w = new BufferedWriter(outWriter, this.ftBlockSize);
      }

      Reader fTextReader = this.getFTextReader(field);

      try {
         try {
            this.copy(fTextReader, w);
         } finally {
            fTextReader.close();
         }

         w.flush();
      } catch (IOException var11) {
         this.ioExceptionToCantReadFieldPropertyException(field, var11);
      }

   }

   public Reader getFTextReader(String fieldName) {
      return this.getFTextReader(new EDPFieldAddress(fieldName));
   }

   public Reader getFTextReader(int row, String fieldName) {
      return this.getFTextReader(new EDPFieldAddress(row, fieldName));
   }

   public Reader getFTextReader(String rowSpec, String fieldName) {
      return this.getFTextReader(new EDPFieldAddress(rowSpec, fieldName), 0);
   }

   private Reader getFTextReader(EDPFieldAddress field) {
      return this.getFTextReader(field, 0);
   }

   private Reader getFTextReader(EDPFieldAddress field, int maxReadLen) {
      synchronized(this.ftextLock) {
         this.ensureFTextHandleEmpty();
         return new EDPEditorImpl.FTextReader(field, this, maxReadLen);
      }
   }

   private String getFTextVal(EDPFieldAddress field, int readLen) throws CantReadFieldPropertyException {
      StringWriter w = new StringWriter();
      Reader fTextReader = this.getFTextReader(field, readLen);

      try {
         try {
            this.copy(fTextReader, w);
         } finally {
            fTextReader.close();
         }

         w.close();
         String var5 = w.toString();
         return var5;
      } catch (IOException var14) {
         this.ioExceptionToCantReadFieldPropertyException(field, var14);
      } finally {
         this.ensureFTextHandleEmpty();
      }

      return null;
   }

   public String getOldFieldVal(String fieldName) throws CantReadFieldPropertyException {
      return this.getOldFieldVal("", fieldName);
   }

   public String getOldFieldVal(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 4);
   }

   public String getOldFieldVal(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 4);
   }

   public void resetFieldVal(String fieldName) throws CantChangeFieldValException {
      this.resetFieldVal("", fieldName);
   }

   public void resetFieldVal(int row, String fieldName) throws CantChangeFieldValException {
      this.resetFieldVal(Integer.toString(row), fieldName);
   }

   public void resetFieldVal(String rowSpec, String fieldName) throws CantChangeFieldValException {
      EDPFieldAddress field = new EDPFieldAddress(rowSpec, fieldName);

      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildRFV(this.tid, field));
      } catch (NegativeAcknowledgeException var5) {
         throw new CantChangeFieldValException(var5, field, "<oldVal>");
      }
   }

   public boolean fieldIsModified(String fieldName) throws CantReadFieldPropertyException {
      return this.fieldIsModified(0, fieldName);
   }

   public boolean fieldIsModified(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 6).equals("1");
   }

   public boolean fieldIsModified(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 6).equals("1");
   }

   public boolean fieldIsModifiable(String fieldName) throws CantReadFieldPropertyException {
      return this.fieldIsModifiable(0, fieldName);
   }

   public boolean fieldIsModifiable(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 5).equals("1");
   }

   public boolean fieldIsModifiable(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 5).equals("1");
   }

   public String getFieldEKSArt(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldEKSArt(0, fieldName);
   }

   public String getFieldEKSArt(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 7);
   }

   public String getFieldEKSArt(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 7);
   }

   public String getFieldEDPType(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldEDPType(0, fieldName);
   }

   public String getFieldEDPType(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 8);
   }

   public String getFieldEDPType(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 8);
   }

   public int getFieldLength(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldLength(0, fieldName);
   }

   public int getFieldLength(int row, String fieldName) throws CantReadFieldPropertyException {
      return Integer.parseInt(this.getFieldProperty(row, fieldName, 9));
   }

   public int getFieldLength(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return Integer.parseInt(this.getFieldProperty(rowSpec, fieldName, 9));
   }

   public boolean fieldIsSkip(String fieldName) throws CantReadFieldPropertyException {
      return this.fieldIsSkip(0, fieldName);
   }

   public boolean fieldIsSkip(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 10).equals("1");
   }

   public boolean fieldIsSkip(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 10).equals("1");
   }

   private int scrProtStr2Int(String scrProtStr) {
      return scrProtStr.length() == 0 ? 3 : Integer.parseInt(scrProtStr);
   }

   private char prioStr2Char(String prioStr) {
      return prioStr.length() == 0 ? ' ' : prioStr.charAt(0);
   }

   public int getFieldScrProtection(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldScrProtection(0, fieldName);
   }

   public int getFieldScrProtection(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.scrProtStr2Int(this.getFieldProperty(row, fieldName, 11));
   }

   public int getFieldScrProtection(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.scrProtStr2Int(this.getFieldProperty(rowSpec, fieldName, 11));
   }

   public char getFieldPrioDisp(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldPrioDisp(0, fieldName);
   }

   public char getFieldPrioDisp(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.prioStr2Char(this.getFieldProperty(row, fieldName, 12));
   }

   public char getFieldPrioDisp(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.prioStr2Char(this.getFieldProperty(rowSpec, fieldName, 12));
   }

   public char getFieldPrioEdit(String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldPrioEdit(0, fieldName);
   }

   public char getFieldPrioEdit(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.prioStr2Char(this.getFieldProperty(row, fieldName, 13));
   }

   public char getFieldPrioEdit(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.prioStr2Char(this.getFieldProperty(rowSpec, fieldName, 13));
   }

   public boolean fieldIsCustom(String fieldName) throws CantReadFieldPropertyException {
      return this.fieldIsCustom(0, fieldName);
   }

   public boolean fieldIsCustom(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 14).equals("1");
   }

   public boolean fieldIsCustom(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 14).equals("1");
   }

   public boolean fieldIsAlias(String fieldName) throws CantReadFieldPropertyException {
      return this.fieldIsAlias(0, fieldName);
   }

   public boolean fieldIsAlias(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(row, fieldName, 15).equals("1");
   }

   public boolean fieldIsAlias(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      return this.getFieldProperty(rowSpec, fieldName, 15).equals("1");
   }

   public int getRowFromRowSpec(String rowSpec) throws CantReadFieldPropertyException {
      int row = false;
      this.pushErrorMessageListener(new EDPMessageCollector());
      int row;
      if (this.session.getClientEDPVersion() >= 3.09D) {
         row = Integer.parseInt(this.getFieldProperty(rowSpec, "zn", 1));
      } else {
         row = Integer.parseInt(this.getFieldProperty(rowSpec, "tabnr,sn", 1));
      }

      this.popErrorMessageListener();
      return row;
   }

   int rowStr2Int(String rowStr) {
      int row = 0;
      if (rowStr != null && rowStr.length() > 0) {
         try {
            row = Integer.parseInt(rowStr);
         } catch (NumberFormatException var4) {
            throw new RuntimeException("Invalid row number: " + rowStr, var4);
         }
      }

      return row;
   }

   private String getFieldProperty(int row, String fieldName, int propertyNr) throws CantReadFieldPropertyException {
      return this.getFieldProperty(new EDPFieldAddress(row, fieldName), propertyNr);
   }

   private String getFieldProperty(String rowSpec, String fieldName, int propertyNr) throws CantReadFieldPropertyException {
      return this.getFieldProperty(new EDPFieldAddress(rowSpec, fieldName), propertyNr);
   }

   private String getFieldProperty(EDPFieldAddress field, int propertyNr) throws CantReadFieldPropertyException {
      if (field == null) {
         throw new IllegalArgumentException("field is missing");
      } else if (field.getFieldName() != null && field.getFieldName().length() != 0) {
         this.processFieldQuery(field, String.valueOf(propertyNr));
         return this.result.getFieldVal(propertyNr);
      } else {
         throw new IllegalArgumentException("field name is missing");
      }
   }

   public EDPEditField getEditField(String fieldName) throws CantReadFieldPropertyException {
      return this.getEditField(0, fieldName);
   }

   public EDPEditField getEditField(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getEditField(Integer.toString(row), fieldName);
   }

   public EDPEditField getEditField(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      this.processFieldQuery(new EDPFieldAddress(rowSpec, fieldName), "ALL");
      return this.getEditFieldFromResultSetRow(fieldName, this.result);
   }

   EDPEditField getEditFieldFromResultSetRow(int fieldNumber, String[] fieldNames, EDPResultSet result) {
      String fieldName = fieldNames != null && fieldNames.length != 0 ? fieldNames[fieldNumber] : result.getFieldVal(2);
      return this.getEditFieldFromResultSetRow(fieldName, result);
   }

   EDPEditField getEditFieldFromResultSetRow(String fieldName, EDPResultSet result) {
      int row = this.rowStr2Int(result.getFieldVal(1));
      EDPEditFieldImpl field = new EDPEditFieldImpl(row, fieldName);
      this.setEditFieldPropsFromResultSetRow(field, result);
      return field;
   }

   public EDPBoundEditField getBoundEditField(String fieldName) throws CantReadFieldPropertyException {
      return this.getBoundEditField("", fieldName);
   }

   public EDPBoundEditField getBoundEditField(int row, String fieldName) throws CantReadFieldPropertyException {
      return this.getBoundEditField(Integer.toString(row), fieldName);
   }

   public EDPBoundEditField getBoundEditField(String rowSpec, String fieldName) throws CantReadFieldPropertyException {
      this.processFieldQuery(new EDPFieldAddress(rowSpec, fieldName), "ALL");
      return this.getBoundEditFieldFromResultSetRow(this.result);
   }

   EDPBoundEditField getBoundEditFieldFromResultSetRow(EDPResultSet result) {
      int row = this.rowStr2Int(result.getFieldVal(1));
      EDPBoundEditFieldImpl field = new EDPBoundEditFieldImpl(row, result.getFieldVal(2), this);
      this.setEditFieldPropsFromResultSetRow(field, result);
      return field;
   }

   EDPResultSet processFieldQuery(EDPFieldAddress field, String property) throws CantReadFieldPropertyException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildGFV(this.tid, field));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantReadFieldPropertyException(var4, field, property);
      }

      if (this.result.moveNext() && !"-".equals(this.result.getFieldVal(7))) {
         return this.result;
      } else {
         throw new CantReadFieldPropertyException("Field not found", field, property, this.result.getMessageContext());
      }
   }

   void setEditFieldPropsFromResultSetRow(EDPEditFieldImpl field, EDPResultSet result) {
      String fieldLenStr = result.getFieldVal(9);
      int fieldLen = fieldLenStr.length() == 0 ? 0 : Integer.parseInt(fieldLenStr);
      field.setProperties(new EDPEditFieldProperties(new EDPFieldAddress(result.getFieldVal(1), result.getFieldVal(2)), result.getFieldVal(2), result.getFieldVal(3), result.getFieldVal(4), result.getFieldVal(5).equals("1"), result.getFieldVal(6).equals("1"), result.getFieldVal(7), result.getFieldVal(8), fieldLen, result.getFieldVal(10).equals("1"), this.scrProtStr2Int(result.getFieldVal(11)), this.prioStr2Char(result.getFieldVal(12)), this.prioStr2Char(result.getFieldVal(13)), result.getFieldVal(14).equals("1"), result.getFieldVal(15).equals("1"), (String)null, false));
   }

   public EDPEditFieldList getEditFieldList() throws CantReadFieldPropertyException {
      return this.getEditFieldList("", new String[0]);
   }

   public EDPEditFieldList getEditFieldList(int row) throws CantReadFieldPropertyException {
      return this.getEditFieldList(Integer.toString(row), new String[0]);
   }

   public EDPEditFieldList getEditFieldList(String[] fieldList) throws CantReadFieldPropertyException {
      return this.getEditFieldList("", fieldList);
   }

   public EDPEditFieldList getEditFieldList(int row, String[] fieldList) throws CantReadFieldPropertyException {
      return this.getEditFieldList(Integer.toString(row), fieldList);
   }

   public EDPEditFieldList getEditFieldList(String rowSpec, String[] fieldList) throws CantReadFieldPropertyException {
      return this.loadEditFieldList(rowSpec, fieldList);
   }

   public EDPEditFieldList getEditFieldList(String fieldList) throws CantReadFieldPropertyException {
      return this.getEditFieldList("", fieldList);
   }

   public EDPEditFieldList getEditFieldList(int row, String fieldList) throws CantReadFieldPropertyException {
      return this.getEditFieldList(Integer.toString(row), fieldList);
   }

   public EDPEditFieldList getEditFieldList(String rowSpec, String fieldList) throws CantReadFieldPropertyException {
      return this.getEditFieldList(rowSpec, EDPTools.fieldList2StringArray(fieldList));
   }

   private EDPEditFieldList loadEditFieldList(String rowSpec, String[] fieldNames) throws CantReadFieldPropertyException {
      EDPEditFieldList fields = new EDPEditFieldList(0);
      CharSequence fieldList = EDPTools.fieldArray2String(fieldNames);
      EDPFieldAddress fieldAddr = new EDPFieldAddress(rowSpec, fieldList.toString());

      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildGFV(this.tid, fieldAddr));
      } catch (NegativeAcknowledgeException var9) {
         throw new CantReadFieldPropertyException(var9, fieldAddr, "ALL");
      }

      while(this.result.moveNext()) {
         int row = this.rowStr2Int(this.result.getFieldVal(1));
         int fieldCount = fields.getFieldCount();
         if (fieldCount == 0) {
            fields.setRow(row);
         } else if (row != fields.getRow() || fieldNames != null && fieldNames.length > 0 && fieldCount >= fieldNames.length) {
            break;
         }

         EDPEditField field = this.getEditFieldFromResultSetRow(fields.getFieldCount(), fieldNames, this.result);
         fields.addField(field);
      }

      return fields;
   }

   public EDPEditFieldList refreshEditFieldList(EDPEditFieldList fields) throws CantReadFieldPropertyException {
      return this.getEditFieldList(fields.getRow(), fields.getFieldNames());
   }

   public EDPEditFieldList updateEditFields(EDPEditFieldList fields, boolean reload) throws CantChangeFieldValException, CantReadFieldPropertyException {
      for(int idx = 1; idx <= fields.getFieldCount(); ++idx) {
         EDPEditField fld = fields.getField(idx);
         if (fld.hasNewValue()) {
            EDPFieldAddress fieldAddr = new EDPFieldAddress(fld.getRow(), fld.getTrueName());

            try {
               this.result.sendCommandLineBatch(this.tid, EDPCmdBuilder.buildSFV(this.tid, fieldAddr, fld.getNewValue(), false, false), true);
            } catch (ArrayIndexOutOfBoundsException var7) {
               throw new CantChangeFieldValException("too many field changes", 0, fieldAddr, fld.getNewValue(), this.result.getMessageContext());
            }

            fld.clearNewValue();
         }
      }

      this.result.finishBatchCommands(this.tid);
      if (reload) {
         fields = this.refreshEditFieldList(fields);
      }

      return fields;
   }

   public void updateEditFields(EDPEditFieldList fields) throws CantChangeFieldValException {
      try {
         this.updateEditFields(fields, false);
      } catch (CantReadFieldPropertyException var3) {
      }

   }

   public EDPEditFieldList[] getEditRows(String[] fieldList, String rowSpec) throws CantReadFieldPropertyException {
      return this.getEditRows(EDPTools.fieldArray2String(fieldList).toString(), rowSpec);
   }

   public EDPEditFieldList[] getEditRows(String fieldList, String rowSpec) throws CantReadFieldPropertyException {
      return this.getTableRows(rowSpec, EDPTools.fieldList2StringArray(fieldList));
   }

   public EDPEditObject getEditObject() {
      try {
         return this.getEditObject("", "");
      } catch (CantReadFieldPropertyException var2) {
         throw new EDPRuntimeException("Can't read fields\n" + var2.getMessage(), var2);
      }
   }

   public EDPEditObject getEditObject(String[] headerFieldList) throws CantReadFieldPropertyException {
      return this.getEditObject((String[])headerFieldList, (String[])null);
   }

   public EDPEditObject getEditObject(String headerFieldList) throws CantReadFieldPropertyException {
      return this.getEditObject((String)headerFieldList, (String)null);
   }

   public EDPEditObject getEditObject(String[] headerFieldList, String[] tableFieldList) throws CantReadFieldPropertyException {
      return this.getEditObject((String[])headerFieldList, (String[])tableFieldList, 0);
   }

   public EDPEditObject getEditObject(String[] headerFieldList, String[] tableFieldList, int rowType) throws CantReadFieldPropertyException {
      EDPEditObject editObject = new EDPEditObject(this.getEditFieldList(headerFieldList));
      if (tableFieldList != null && this.hasTab()) {
         if (this.session.getClientEDPVersion() >= 3.06D) {
            this.getEditObjectTablePart(editObject, tableFieldList, rowType);
         } else {
            this.getEditObjectTablePartOld(editObject, tableFieldList);
         }
      }

      return editObject;
   }

   private boolean hasTab() {
      if (this.session.getClientEDPVersion() >= 3.03D) {
         return this.hasTablePart();
      } else {
         return this.getRowCount() > 0;
      }
   }

   private EDPEditFieldList[] getTableRows(String rowSpec, String[] fieldNames) throws CantReadFieldPropertyException {
      CharSequence fieldList = EDPTools.fieldArray2String(fieldNames);
      EDPFieldAddress fieldAddr = new EDPFieldAddress(rowSpec, fieldList.toString());

      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildGFV(this.tid, fieldAddr));
      } catch (NegativeAcknowledgeException var12) {
         throw new CantReadFieldPropertyException(var12, fieldAddr, "ALL");
      }

      EDPEditFieldList rowFields = null;
      EDPEditFieldList[] tableRows = new EDPEditFieldList[this.result.getRecordCount()];
      int row = 0;
      int rowCount = 0;
      int fieldNumber = 0;

      while(this.result.moveNext()) {
         int resultRow = this.rowStr2Int(this.result.getFieldVal(1));
         if (resultRow != row) {
            row = resultRow;
            rowFields = new EDPEditFieldList(resultRow);
            tableRows[rowCount] = rowFields;
            ++rowCount;
            fieldNumber = 0;
         } else {
            ++fieldNumber;
         }

         EDPEditField field = this.getEditFieldFromResultSetRow(fieldNumber, fieldNames, this.result);
         rowFields.addField(field);
      }

      if (rowCount == 0) {
         return null;
      } else {
         EDPEditFieldList[] tableRows2 = new EDPEditFieldList[rowCount];
         System.arraycopy(tableRows, 0, tableRows2, 0, rowCount);
         return tableRows2;
      }
   }

   private void getEditObjectTablePart(EDPEditObject editObject, String[] tableFieldList, int rowType) throws CantReadFieldPropertyException {
      String rowSpec = rowType == 0 ? "*" : (rowType == 2 ? "-*" : "!*");
      EDPEditFieldList[] tableRows = this.getTableRows(rowSpec, tableFieldList);
      String[] tableFieldNames = tableRows == null ? tableFieldList : tableRows[0].getFieldNames();
      editObject.createTablePart(tableFieldNames, 0);
      if (tableRows != null) {
         for(int row = 0; row < tableRows.length; ++row) {
            try {
               editObject.appendRow(tableRows[row]);
            } catch (CantInsertRowException var9) {
               throw new CantReadFieldPropertyException("Error appending row " + row + ": " + var9.getMessage(), Integer.toString(row), "ALL", "ALL");
            }
         }

      }
   }

   private void getEditObjectTablePartOld(EDPEditObject editObject, String[] tableFieldList) throws CantReadFieldPropertyException {
      EDPEditFieldList tableRow = this.getEditFieldList(1, (String[])tableFieldList);
      editObject.createTablePart(tableRow.getFieldNames(), 0);

      try {
         editObject.appendRow(tableRow);
         int rowCount = this.getRowCount();

         for(int zeile = 2; zeile <= rowCount; ++zeile) {
            editObject.appendRow(this.getEditFieldList(zeile, tableFieldList));
         }

      } catch (InvalidRowOperationException var6) {
         throw new EDPRuntimeException("Can't build table rows\n" + var6.getMessage(), var6);
      }
   }

   public EDPEditObject getEditObject(String headerFieldList, String tableFieldList) throws CantReadFieldPropertyException {
      return this.getEditObject((String)headerFieldList, (String)tableFieldList, 0);
   }

   public EDPEditObject getEditObject(String headerFieldList, String tableFieldList, int rowType) throws CantReadFieldPropertyException {
      return this.getEditObject(EDPTools.fieldList2StringArray(headerFieldList), EDPTools.fieldList2StringArray(tableFieldList), rowType);
   }

   public EDPEditObject refreshEditObject(EDPEditObject editObject) throws CantReadFieldPropertyException {
      return this.getEditObject(editObject.getHeaderFieldNames(), editObject.getTableFieldNames());
   }

   public EDPEditObject updateEditObject(EDPEditObject editObject, boolean reload) throws CantChangeFieldValException, CantReadFieldPropertyException, CantInsertRowException {
      this.updateEditFields(editObject.getHeaderFields());
      int serverRowCount = this.getRowCount();

      for(int row = 1; row <= editObject.getRowCount(); ++row) {
         if (row > serverRowCount) {
            this.insertRow(row);
         }

         this.updateEditFields(editObject.getFields(row));
      }

      if (reload) {
         editObject = this.refreshEditObject(editObject);
      }

      return editObject;
   }

   public void updateEditObject(EDPEditObject editObject) throws CantChangeFieldValException, CantInsertRowException {
      try {
         this.updateEditObject(editObject, false);
      } catch (CantReadFieldPropertyException var3) {
      }

   }

   public boolean hasTablePart() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.HASTABLE).equals("1");
   }

   public void insertRow(int rowNumber) throws CantInsertRowException {
      this.insertRow(Integer.toString(rowNumber));
   }

   public void insertRow(String rowSpec) throws CantInsertRowException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildRIN(this.tid, rowSpec));
      } catch (NegativeAcknowledgeException var3) {
         throw new CantInsertRowException(var3, rowSpec);
      }
   }

   public void insertRow(EDPRowAddress rowAddr) throws CantInsertRowException {
      this.insertRow(rowAddr.toString());
   }

   public void deleteRow(int rowNumber) throws CantDeleteRowsException {
      this.deleteRows(Integer.toString(rowNumber));
   }

   public void deleteRows(String rowSpec) throws CantDeleteRowsException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildRDL(this.tid, rowSpec));
      } catch (NegativeAcknowledgeException var3) {
         throw new CantDeleteRowsException(var3, rowSpec);
      }
   }

   public void deleteRows(EDPRowSet rowList) throws InvalidRowOperationException {
      this.deleteRows(rowList.toString());
   }

   public void deleteAllRows() throws CantDeleteRowsException {
      this.deleteRows("*");
   }

   public void moveRow(int fromRow, int toRow) throws CantMoveRowsException {
      this.moveRows(Integer.toString(fromRow), Integer.toString(toRow));
   }

   public void moveRows(String fromRows, String toRow) throws CantMoveRowsException {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildRMV(this.tid, fromRows, toRow));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantMoveRowsException(var4, fromRows, toRow);
      }
   }

   public void moveRows(EDPRowSet fromRows, EDPRowAddress toRow) throws InvalidRowOperationException {
      this.moveRows(fromRows.toString(), toRow.toString());
   }

   public boolean isActive() {
      String tatype;
      try {
         tatype = this.getEditorStatus(EDPEditorStatus.TATYPE);
      } catch (CantReadStatusError var3) {
         return false;
      }

      return tatype.equals("EDIT") ? this.getEditorStatus(EDPEditorStatus.STATE).equals("ACTIVE") : false;
   }

   public int getRowCount() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.NUMROWS));
   }

   public int getMaxOrigRow() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.MAXORIGROW));
   }

   public int getMaxWildRow() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.MAXWILDROW));
   }

   public int getCurrentRow() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.ROW));
   }

   public int getCurrentOrigRow() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.ORIGROW));
   }

   public boolean isModified() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.MODIFIED).equals("1");
   }

   public String getEditRef() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.REF);
   }

   public String getEditID() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.NUM);
   }

   public EDPEditAction getEditAction() throws CantReadStatusError {
      return EDPEditAction.valueOf(this.getEditorStatus(EDPEditorStatus.ACTION));
   }

   public String getTypedCmd() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.TYPEDCMD);
   }

   public boolean isExclusive() throws CantReadStatusError {
      return EDPTools.token2Boolean(this.getEditorStatus(EDPEditorStatus.EXCLUSIVE));
   }

   public int getEditDatabaseNr() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.EDITDBNR));
   }

   public int getEditGroupNr() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.EDITGRPNR));
   }

   public char getEditPrio() throws CantReadStatusError {
      return this.getEditorStatus(EDPEditorStatus.PRIO).charAt(0);
   }

   public int getEditScreenNr() throws CantReadStatusError {
      return Integer.parseInt(this.getEditorStatus(EDPEditorStatus.SCRNR));
   }

   public String getEditorStatus(String statusName) throws CantReadStatusError {
      return this.getTAStatusVal(statusName);
   }

   public String getEditorStatus(EDPEditorStatus status) throws CantReadStatusError {
      return this.getEditorStatus(status.name());
   }

   public Map<EDPEditorStatus, String> getEditorStatus() throws CantReadStatusError {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildGTS(this.tid, ""));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantReadStatusError(var4);
      }

      HashMap status = new HashMap();

      while(this.result.moveNext()) {
         try {
            status.put(EDPEditorStatus.valueOf(this.result.getFieldVal(1).toUpperCase()), this.result.getFieldVal(2));
         } catch (IllegalArgumentException var3) {
         }
      }

      return status;
   }

   String getTAStatusVal(String statusFieldName) throws CantReadStatusError {
      try {
         this.processCommandChecked(this.tid, EDPCmdBuilder.buildGTS(this.tid, statusFieldName));
      } catch (NegativeAcknowledgeException var3) {
         throw new CantReadStatusError(var3);
      }

      if (!this.result.moveNext()) {
         throw new CantReadStatusError("moveNext(GTS): No Data");
      } else {
         return this.result.getFieldVal(2);
      }
   }

   public String getEditorOption(EDPEditorOption option) throws CantReadSettingException {
      String optionName = option.toString();
      if (optionName != null && !optionName.equals("")) {
         if (this.tid.equals("0")) {
            throw new CantReadSettingException("Editor is not active");
         } else {
            try {
               this.processCommandChecked(this.tid, EDPCmdBuilder.buildSHO(this.tid, optionName, false));
            } catch (NegativeAcknowledgeException var4) {
               throw new CantReadSettingException(var4);
            }

            if (!this.result.moveNext()) {
               throw new CantReadSettingException("moveNext(SHO): No Data");
            } else {
               return this.result.getFieldVal(2);
            }
         }
      } else {
         throw new CantReadSettingException("optionName is missing");
      }
   }

   public void setEditorOption(EDPEditorOption option, String optionVal) throws CantChangeSettingException {
      String optionName = option.toString();
      if (this.tid.equals("0")) {
         throw new CantChangeSettingException("Editor is not active");
      } else {
         try {
            this.processCommandChecked(this.tid, EDPCmdBuilder.buildSET(this.tid, optionName, optionVal));
         } catch (NegativeAcknowledgeException var5) {
            throw new CantChangeSettingError(var5);
         }
      }
   }

   public String getUpdateMode() throws CantReadSettingException {
      return this.getEditorOption(EDPEditorOption.UPDATEMODE);
   }

   public void setUpdateMode(String updateMode) throws CantChangeSettingException {
      this.setEditorOption(EDPEditorOption.UPDATEMODE, updateMode);
   }

   public EDPStoreRowMode getStoreRowMode() throws CantReadSettingException {
      return EDPStoreRowMode.forModeStr(this.getEditorOption(EDPEditorOption.STOREROWMODE));
   }

   public void setStoreRowMode(EDPStoreRowMode mode) throws CantChangeSettingException {
      this.setEditorOption(EDPEditorOption.STOREROWMODE, mode.getModeStr());
   }

   public boolean isTruncateTextValues() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getEditorOption(EDPEditorOption.TRUNCTEXT));
   }

   public void setTruncateTextValues(boolean truncate) throws CantChangeSettingException {
      this.setEditorOption(EDPEditorOption.TRUNCTEXT, EDPTools.boolean2Token(truncate));
   }

   public boolean isAutoRound() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getEditorOption(EDPEditorOption.AUTOROUND));
   }

   public void setAutoRound(boolean round) throws CantChangeSettingException {
      this.setEditorOption(EDPEditorOption.AUTOROUND, EDPTools.boolean2Token(round));
   }

   public String getMessageContext() throws CantReadSettingException {
      return this.result.getMessageContext();
   }

   public void setMessageContext(String context) throws CantChangeSettingException {
      this.result.setMessageContext(context);
      this.setEditorOption(EDPEditorOption.CONTEXT, context);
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

   EDPResultSet getResultSet() {
      return this.result;
   }

   private void setTID() {
      if (!this.reuseTID) {
         this.tid = "0";
      }

   }

   public void setFTextBlockSize(int size) {
      this.ftBlockSize = size;
   }

   public int getFTextBlockSize() {
      return this.ftBlockSize;
   }

   String getTID() {
      return this.tid;
   }

   private void ioExceptionToCantReadFieldPropertyException(EDPFieldAddress field, IOException e) throws CantReadFieldPropertyException {
      if (e.getCause() != null && e.getCause() instanceof CantReadFieldPropertyException) {
         throw (CantReadFieldPropertyException)e.getCause();
      } else {
         CantReadFieldPropertyException crfpe = new CantReadFieldPropertyException(e.getMessage(), field, "value", (String)null);
         crfpe.setStackTrace(e.getStackTrace());
         throw crfpe;
      }
   }

   private void ioExceptionToCantChangeFieldValException(EDPFieldAddress field, String fieldVal, IOException e) throws CantChangeFieldValException {
      if (e.getCause() != null && e.getCause() instanceof CantChangeFieldValException) {
         throw (CantChangeFieldValException)e.getCause();
      } else {
         CantChangeFieldValException ccfve = new CantChangeFieldValException(e.getMessage(), 0, field, fieldVal, (String)null);
         ccfve.setStackTrace(e.getStackTrace());
         throw ccfve;
      }
   }

   private long copy(Reader input, Writer output) throws IOException {
      char[] buffer = new char[this.ftBlockSize];
      long count = 0L;

      int n;
      for(boolean var6 = false; -1 != (n = input.read(buffer)); count += (long)n) {
         output.write(buffer, 0, n);
      }

      return count;
   }

   private void closeFTextHandle() {
      if (this.ftextHandle != null) {
         this.ftextHandle.invalidate();
      }
   }

   private static class FTextReader extends Reader implements EDPEditorImpl.FTextHandle {
      private final EDPFieldAddress field;
      private final int maxReadLen;
      private EDPEditorImpl editor;
      private long alreadyRead;
      private int blockCount;
      private char[] block;
      private int pos;
      private int remaining;

      private FTextReader(EDPFieldAddress field, EDPEditorImpl editor, int maxReadLen) {
         this.field = field;
         this.editor = editor;
         this.maxReadLen = maxReadLen;
         this.editor.ftextHandle = this;
      }

      public int read(char[] cbuf, int off, int len) throws IOException {
         synchronized(this.lock) {
            int var10000;
            try {
               this.ensureOpen();
               if (this.block == null && !this.nextBlock()) {
                  byte var10 = -1;
                  return var10;
               }

               int copied = 0;

               while(this.remaining > 0 && copied < len && (this.maxReadLen == 0 || this.alreadyRead < (long)this.maxReadLen)) {
                  int toCopy = Math.min(len - copied, this.remaining);
                  if (this.maxReadLen != 0 && this.alreadyRead + (long)toCopy > (long)this.maxReadLen) {
                     toCopy = (int)((long)this.maxReadLen - this.alreadyRead);
                  }

                  System.arraycopy(this.block, this.pos, cbuf, off + copied, toCopy);
                  this.pos += toCopy;
                  copied += toCopy;
                  this.alreadyRead += (long)toCopy;
                  this.remaining -= toCopy;
                  if (this.remaining < 0) {
                     throw new Error("remaining < 0");
                  }

                  if (this.remaining == 0 && !this.nextBlock()) {
                     this.remaining = 0;
                  }
               }

               var10000 = copied == 0 ? -1 : copied;
            } catch (CantReadFieldPropertyException var8) {
               throw new IOException(var8.getMessage(), var8);
            }

            return var10000;
         }
      }

      public void close() throws IOException {
         synchronized(this.lock) {
            if (this.editor != null) {
               this.invalidate();
            }
         }
      }

      public void invalidate() {
         synchronized(this.lock) {
            if (this.editor != null) {
               if (this.editor.ftextHandle != null) {
                  if (this.editor.ftextHandle != this) {
                     throw new IllegalStateException();
                  }

                  this.editor.ftextHandle = null;
               }

               this.block = null;
               this.editor = null;
            }

         }
      }

      private void ensureOpen() throws IOException {
         if (this.editor == null) {
            throw new IOException("Stream closed");
         }
      }

      private boolean nextBlock() throws CantReadFieldPropertyException {
         int blockSize = this.editor.ftBlockSize;
         if (this.maxReadLen != 0) {
            if (this.alreadyRead >= (long)this.maxReadLen) {
               return false;
            }

            if (this.alreadyRead + (long)blockSize > (long)this.maxReadLen) {
               blockSize = (int)((long)this.maxReadLen - this.alreadyRead);
            }
         }

         try {
            this.editor.result.processCommand(this.editor.tid, EDPCmdBuilder.buildGFT(this.editor.tid, this.field, this.blockCount == 0 ? "START" : "NEXT", 0, blockSize));
         } catch (NegativeAcknowledgeException var3) {
            throw new CantReadFieldPropertyException(var3, this.field, "<ftext.get(" + blockSize + ")>");
         }

         if (!this.editor.result.moveNext()) {
            throw new CantReadFieldPropertyException("moveNext: No Data", this.field, "<ftext.get(" + blockSize + ")>", this.editor.result.getMessageContext());
         } else {
            String ftBlock = this.editor.result.getFieldVal(1);
            this.block = ftBlock.toCharArray();
            this.remaining = this.block.length;
            ++this.blockCount;
            this.pos = 0;
            return this.remaining > 0;
         }
      }

      // $FF: synthetic method
      FTextReader(EDPFieldAddress x0, EDPEditorImpl x1, int x2, Object x3) {
         this(x0, x1, x2);
      }
   }

   private static class FTextWriter extends Writer implements EDPEditorImpl.FTextHandle {
      private final EDPFieldAddress field;
      private final int bufsize;
      private char[] cbuffer;
      private EDPEditorImpl editor;
      private int pos;
      private final String tid;
      private boolean dirty;

      private FTextWriter(EDPFieldAddress field, EDPEditorImpl editor) {
         this.pos = 0;
         this.dirty = true;
         this.field = field;
         this.editor = editor;
         this.tid = editor.tid;
         this.bufsize = editor.ftBlockSize;
         this.cbuffer = new char[this.bufsize];
         this.editor.ftextHandle = this;
      }

      public void write(char[] cbuf, int off, int len) throws IOException {
         synchronized(this.lock) {
            this.ensureOpen();
            int written = 0;

            do {
               if (written == len) {
                  return;
               }

               written += this.writeChunk(cbuf, off + written, len - written);
            } while(written <= len);

            throw new Error(written + ">" + len);
         }
      }

      private int writeChunk(char[] cbuf, int off, int len) throws IOException {
         this.dirty = true;
         int toCopy = Math.min(len, this.bufsize - this.pos);
         System.arraycopy(cbuf, off, this.cbuffer, this.pos, toCopy);
         this.pos += toCopy;
         if (this.pos == this.bufsize) {
            this.flush();
         }

         return toCopy;
      }

      public void flush() throws IOException {
         synchronized(this.lock) {
            this.ensureOpen();

            try {
               CharSequence cmd = EDPCmdBuilder.buildSFT(this.tid, this.field, this.cbuffer, 0, this.pos);
               this.editor.result.processCommand(this.tid, cmd);
               this.pos = 0;
            } catch (NegativeAcknowledgeException var10) {
               CantChangeFieldValException ccfve = new CantChangeFieldValException(var10, this.field, new String(this.cbuffer, 0, this.pos));
               throw new IOException(ccfve.getMessage(), ccfve);
            } catch (Exception var11) {
               throw new IOException(var11.getMessage(), var11);
            } finally {
               this.dirty = false;
            }

         }
      }

      public void close() throws IOException {
         synchronized(this.lock) {
            if (this.editor != null) {
               try {
                  if (this.dirty) {
                     this.flush();
                  }
               } finally {
                  this.invalidate();
               }

            }
         }
      }

      private void ensureOpen() throws IOException {
         if (this.editor == null) {
            throw new IOException("Stream closed");
         }
      }

      public void invalidate() {
         synchronized(this.lock) {
            if (this.editor != null) {
               if (this.editor.ftextHandle != null) {
                  if (this.editor.ftextHandle != this) {
                     throw new IllegalStateException();
                  }

                  this.editor.ftextHandle = null;
               }

               this.cbuffer = null;
               this.editor = null;
            }

         }
      }

      // $FF: synthetic method
      FTextWriter(EDPFieldAddress x0, EDPEditorImpl x1, Object x2) {
         this(x0, x1);
      }
   }

   private interface FTextHandle {
      void invalidate();
   }
}
