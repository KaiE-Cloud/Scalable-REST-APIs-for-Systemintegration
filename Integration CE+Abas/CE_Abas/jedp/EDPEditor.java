package de.abas.ceks.jedp;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Map;

public interface EDPEditor extends EDPMessageSource {
   String REFTYPE_EMPTY = EDPEditRefType.EMPTY.name();
   String REFTYPE_REF = EDPEditRefType.REF.name();
   String REFTYPE_NUMSW = EDPEditRefType.NUMSW.name();
   String EDIT_NEW = EDPEditAction.NEW.name();
   String EDIT_COPY = EDPEditAction.COPY.name();
   String EDIT_UPDATE = EDPEditAction.UPDATE.name();
   String EDIT_STORE = EDPEditAction.STORE.name();
   String EDIT_MODIFY = EDPEditAction.MODIFY.name();
   String EDIT_DELETE = EDPEditAction.DELETE.name();
   String EDIT_REMOVE = EDPEditAction.REMOVE.name();
   String EDIT_VIEW = EDPEditAction.VIEW.name();
   String EDIT_GET = EDPEditAction.GET.name();
   String EDIT_RELEASE = EDPEditAction.RELEASE.name();
   String EDIT_DELIVERY = EDPEditAction.DELIVERY.name();
   String EDIT_INVOICE = EDPEditAction.INVOICE.name();
   String EDIT_PAYMENT = EDPEditAction.PAYMENT.name();
   String EDIT_REVERSAL = EDPEditAction.REVERSAL.name();
   String EDIT_CALCULATE = EDPEditAction.CALCULATE.name();
   String EDIT_TRANSFER = EDPEditAction.TRANSFER.name();
   String EDIT_DONE = EDPEditAction.DONE.name();
   String EDIT_DO = EDPEditAction.DO.name();
   int ROWTYPE_ALL = 0;
   int ROWTYPE_ORIG = 1;
   int ROWTYPE_WILD = 2;

   void beginEdit(String var1, String var2, String var3, String var4, String var5, String var6) throws CantBeginEditException;

   void beginEdit(EDPEditAction var1, String var2, String var3, EDPEditRefType var4, String var5, String var6) throws CantBeginEditException;

   void beginEdit(EDPEditAction var1, String var2, String var3, EDPEditRefType var4, String var5) throws CantBeginEditException;

   void beginEdit(String var1, String var2, String var3, String var4, String var5) throws CantBeginEditException;

   void beginEditCmd(String var1, String var2) throws CantBeginEditException;

   void beginEditNew(String var1, String var2) throws CantBeginEditException;

   void beginEditNewCopy(String var1) throws CantBeginEditException;

   void beginEditNewCopy(String var1, String var2) throws CantBeginEditException;

   void beginEdit(String var1) throws CantBeginEditException;

   void beginEdit(String var1, String var2) throws CantBeginEditException;

   void beginDelete(String var1) throws CantBeginEditException;

   void beginDelete(String var1, String var2) throws CantBeginEditException;

   void beginView(String var1) throws CantBeginEditException;

   void beginView(String var1, String var2) throws CantBeginEditException;

   void endEditSave() throws CantSaveException;

   void endEditCancel();

   void saveReload() throws CantSaveException, CantBeginEditException;

   void breakEditOperation();

   EDPEditor openSubEditor(int var1, String var2) throws CantBeginEditException;

   EDPEditor openSubEditor(String var1, String var2) throws CantBeginEditException;

   EDPEditor openSubEditor(String var1) throws CantBeginEditException;

   EDPEditor openSubEditor(EDPFieldAddress var1) throws CantBeginEditException;

   boolean isSubEditor();

   EDPEditor getParentEditor();

   void setFieldVal(String var1, String var2, boolean var3) throws CantChangeFieldValException;

   void setFieldVal(int var1, String var2, String var3, boolean var4) throws CantChangeFieldValException;

   void setFieldVal(String var1, String var2, String var3, boolean var4) throws CantChangeFieldValException;

   void setFieldVal(String var1, String var2) throws CantChangeFieldValException;

   void setFieldVal(int var1, String var2, String var3) throws CantChangeFieldValException;

   void setFieldVal(String var1, String var2, String var3) throws CantChangeFieldValException;

   void setFText(String var1, String var2) throws CantChangeFieldValException;

   void setFText(int var1, String var2, String var3) throws CantChangeFieldValException;

   void setFText(String var1, String var2, String var3) throws CantChangeFieldValException;

   Writer getFTextWriter(String var1);

   Writer getFTextWriter(int var1, String var2);

   Writer getFTextWriter(String var1, String var2);

   /** @deprecated */
   @Deprecated
   void setFTextFromReader(String var1, Reader var2) throws CantChangeFieldValException, IOException;

   /** @deprecated */
   @Deprecated
   void setFTextFromReader(int var1, String var2, Reader var3) throws CantChangeFieldValException, IOException;

   /** @deprecated */
   @Deprecated
   void setFTextFromReader(String var1, String var2, Reader var3) throws CantChangeFieldValException, IOException;

   void setFTextFromReader2(String var1, Reader var2) throws CantChangeFieldValException, IOException;

   void setFTextFromReader2(int var1, String var2, Reader var3) throws CantChangeFieldValException, IOException;

   void setFTextFromReader2(String var1, String var2, Reader var3) throws CantChangeFieldValException, IOException;

   void invokeButton(EDPFieldAddress var1, EDPFieldAddress var2) throws CantInvokeButtonException;

   String getFieldVal(String var1) throws CantReadFieldPropertyException;

   String getFieldVal(int var1, String var2) throws CantReadFieldPropertyException;

   String getFieldVal(String var1, String var2) throws CantReadFieldPropertyException;

   String getFText(String var1) throws CantReadFieldPropertyException;

   String getFText(int var1, String var2) throws CantReadFieldPropertyException;

   String getFText(String var1, String var2) throws CantReadFieldPropertyException;

   String getFText(String var1, int var2) throws CantReadFieldPropertyException;

   String getFText(int var1, String var2, int var3) throws CantReadFieldPropertyException;

   String getFText(String var1, String var2, int var3) throws CantReadFieldPropertyException;

   /** @deprecated */
   @Deprecated
   void getFTextIntoWriter(String var1, Writer var2) throws CantReadFieldPropertyException, IOException;

   /** @deprecated */
   @Deprecated
   void getFTextIntoWriter(int var1, String var2, Writer var3) throws CantReadFieldPropertyException, IOException;

   /** @deprecated */
   @Deprecated
   void getFTextIntoWriter(String var1, String var2, Writer var3) throws CantReadFieldPropertyException, IOException;

   void getFTextIntoWriter2(String var1, Writer var2) throws CantReadFieldPropertyException, IOException;

   void getFTextIntoWriter2(int var1, String var2, Writer var3) throws CantReadFieldPropertyException, IOException;

   void getFTextIntoWriter2(String var1, String var2, Writer var3) throws CantReadFieldPropertyException, IOException;

   Reader getFTextReader(String var1);

   Reader getFTextReader(int var1, String var2);

   Reader getFTextReader(String var1, String var2);

   String getOldFieldVal(String var1) throws CantReadFieldPropertyException;

   String getOldFieldVal(int var1, String var2) throws CantReadFieldPropertyException;

   String getOldFieldVal(String var1, String var2) throws CantReadFieldPropertyException;

   void resetFieldVal(String var1) throws CantChangeFieldValException;

   void resetFieldVal(int var1, String var2) throws CantChangeFieldValException;

   void resetFieldVal(String var1, String var2) throws CantChangeFieldValException;

   boolean fieldIsModified(String var1) throws CantReadFieldPropertyException;

   boolean fieldIsModified(int var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsModified(String var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsModifiable(String var1) throws CantReadFieldPropertyException;

   boolean fieldIsModifiable(int var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsModifiable(String var1, String var2) throws CantReadFieldPropertyException;

   String getFieldEKSArt(String var1) throws CantReadFieldPropertyException;

   String getFieldEKSArt(int var1, String var2) throws CantReadFieldPropertyException;

   String getFieldEKSArt(String var1, String var2) throws CantReadFieldPropertyException;

   String getFieldEDPType(String var1) throws CantReadFieldPropertyException;

   String getFieldEDPType(int var1, String var2) throws CantReadFieldPropertyException;

   String getFieldEDPType(String var1, String var2) throws CantReadFieldPropertyException;

   int getFieldLength(String var1) throws CantReadFieldPropertyException;

   int getFieldLength(int var1, String var2) throws CantReadFieldPropertyException;

   int getFieldLength(String var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsSkip(String var1) throws CantReadFieldPropertyException;

   boolean fieldIsSkip(int var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsSkip(String var1, String var2) throws CantReadFieldPropertyException;

   int getFieldScrProtection(String var1) throws CantReadFieldPropertyException;

   int getFieldScrProtection(int var1, String var2) throws CantReadFieldPropertyException;

   int getFieldScrProtection(String var1, String var2) throws CantReadFieldPropertyException;

   char getFieldPrioDisp(String var1) throws CantReadFieldPropertyException;

   char getFieldPrioDisp(int var1, String var2) throws CantReadFieldPropertyException;

   char getFieldPrioDisp(String var1, String var2) throws CantReadFieldPropertyException;

   char getFieldPrioEdit(String var1) throws CantReadFieldPropertyException;

   char getFieldPrioEdit(int var1, String var2) throws CantReadFieldPropertyException;

   char getFieldPrioEdit(String var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsCustom(String var1) throws CantReadFieldPropertyException;

   boolean fieldIsCustom(int var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsCustom(String var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsAlias(String var1) throws CantReadFieldPropertyException;

   boolean fieldIsAlias(int var1, String var2) throws CantReadFieldPropertyException;

   boolean fieldIsAlias(String var1, String var2) throws CantReadFieldPropertyException;

   int getRowFromRowSpec(String var1) throws CantReadFieldPropertyException;

   EDPEditField getEditField(String var1) throws CantReadFieldPropertyException;

   EDPEditField getEditField(int var1, String var2) throws CantReadFieldPropertyException;

   EDPEditField getEditField(String var1, String var2) throws CantReadFieldPropertyException;

   EDPBoundEditField getBoundEditField(String var1) throws CantReadFieldPropertyException;

   EDPBoundEditField getBoundEditField(int var1, String var2) throws CantReadFieldPropertyException;

   EDPBoundEditField getBoundEditField(String var1, String var2) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList() throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(int var1) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(String[] var1) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(int var1, String[] var2) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(String var1, String[] var2) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(String var1) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(int var1, String var2) throws CantReadFieldPropertyException;

   EDPEditFieldList getEditFieldList(String var1, String var2) throws CantReadFieldPropertyException;

   EDPEditFieldList refreshEditFieldList(EDPEditFieldList var1) throws CantReadFieldPropertyException;

   EDPEditFieldList updateEditFields(EDPEditFieldList var1, boolean var2) throws CantChangeFieldValException, CantReadFieldPropertyException;

   void updateEditFields(EDPEditFieldList var1) throws CantChangeFieldValException;

   EDPEditFieldList[] getEditRows(String[] var1, String var2) throws CantReadFieldPropertyException;

   EDPEditFieldList[] getEditRows(String var1, String var2) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject();

   EDPEditObject getEditObject(String[] var1) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject(String var1) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject(String[] var1, String[] var2, int var3) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject(String[] var1, String[] var2) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject(String var1, String var2) throws CantReadFieldPropertyException;

   EDPEditObject getEditObject(String var1, String var2, int var3) throws CantReadFieldPropertyException;

   EDPEditObject refreshEditObject(EDPEditObject var1) throws CantReadFieldPropertyException;

   EDPEditObject updateEditObject(EDPEditObject var1, boolean var2) throws CantChangeFieldValException, InvalidRowOperationException, CantReadFieldPropertyException;

   void updateEditObject(EDPEditObject var1) throws CantChangeFieldValException, InvalidRowOperationException;

   void insertRow(int var1) throws InvalidRowOperationException;

   void insertRow(String var1) throws InvalidRowOperationException;

   void insertRow(EDPRowAddress var1) throws InvalidRowOperationException;

   void deleteRow(int var1) throws InvalidRowOperationException;

   void deleteRows(String var1) throws InvalidRowOperationException;

   void deleteRows(EDPRowSet var1) throws InvalidRowOperationException;

   void deleteAllRows() throws InvalidRowOperationException;

   void moveRow(int var1, int var2) throws InvalidRowOperationException;

   void moveRows(String var1, String var2) throws InvalidRowOperationException;

   void moveRows(EDPRowSet var1, EDPRowAddress var2) throws InvalidRowOperationException;

   boolean isActive();

   boolean hasTablePart() throws CantReadStatusError;

   int getRowCount() throws CantReadStatusError;

   int getMaxOrigRow() throws CantReadStatusError;

   int getMaxWildRow() throws CantReadStatusError;

   int getCurrentRow() throws CantReadStatusError;

   int getCurrentOrigRow() throws CantReadStatusError;

   boolean isModified() throws CantReadStatusError;

   String getEditRef() throws CantReadStatusError;

   String getEditID() throws CantReadStatusError;

   EDPEditAction getEditAction() throws CantReadStatusError;

   String getTypedCmd() throws CantReadStatusError;

   boolean isExclusive() throws CantReadStatusError;

   int getEditDatabaseNr();

   int getEditGroupNr();

   int getEditScreenNr();

   char getEditPrio();

   String getEditorStatus(String var1) throws CantReadStatusError;

   String getEditorStatus(EDPEditorStatus var1) throws CantReadStatusError;

   Map<EDPEditorStatus, String> getEditorStatus() throws CantReadStatusError;

   String getEditorOption(EDPEditorOption var1) throws CantReadSettingException;

   void setEditorOption(EDPEditorOption var1, String var2) throws CantChangeSettingException;

   void setUpdateMode(String var1) throws CantChangeSettingException;

   String getUpdateMode() throws CantReadSettingException;

   void setStoreRowMode(EDPStoreRowMode var1) throws CantChangeSettingException;

   EDPStoreRowMode getStoreRowMode() throws CantReadSettingException;

   void setTruncateTextValues(boolean var1) throws CantChangeSettingException;

   boolean isTruncateTextValues() throws CantReadSettingException;

   void setAutoRound(boolean var1) throws CantChangeSettingException;

   boolean isAutoRound() throws CantReadSettingException;

   void setMessageContext(String var1) throws CantChangeSettingException;

   String getMessageContext() throws CantReadSettingException;

   EDPSession getSession();

   void setFTextBlockSize(int var1);

   int getFTextBlockSize();
}
