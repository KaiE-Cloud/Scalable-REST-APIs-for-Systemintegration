package de.abas.ceks.jedp;

class EDPBoundEditFieldImpl extends EDPEditFieldImpl implements EDPBoundEditField {
   private static final long serialVersionUID = 2880038047527023583L;
   private transient EDPEditorImpl editor = null;

   public EDPBoundEditFieldImpl(int row, String fieldName, EDPEditorImpl editor) {
      super(row, fieldName);
      this.setEditor(editor);
   }

   public void update() throws CantChangeFieldValException {
      try {
         this.update(false);
      } catch (CantReadFieldPropertyException var2) {
         throw new EDPRuntimeException("Unexpected Exception: " + var2.getClass().getName(), var2);
      }
   }

   public void update(boolean reload) throws CantChangeFieldValException, CantReadFieldPropertyException {
      if (this.properties.hasNewValue) {
         this.editor.setFieldVal(this.address.getRowAddress().toString(), this.address.getFieldName(), this.properties.newValue);
      }

      if (reload) {
         this.refresh();
      }

   }

   public void refresh() throws CantReadFieldPropertyException {
      EDPResultSet result = this.editor.processFieldQuery(this.address, "ALL");
      this.editor.setEditFieldPropsFromResultSetRow(this, result);
   }

   void setEditor(EDPEditorImpl editor) {
      this.editor = editor;
   }

   public EDPEditor getEditor() {
      return this.editor;
   }

   public EDPEditor openSubEditor() throws CantBeginEditException {
      return this.editor.openSubEditor(this.address.getRowAddress().toString(), this.getAddress().getFieldName());
   }
}
