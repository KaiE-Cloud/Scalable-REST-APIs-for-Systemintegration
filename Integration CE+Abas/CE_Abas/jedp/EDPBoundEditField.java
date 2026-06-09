package de.abas.ceks.jedp;

public interface EDPBoundEditField extends EDPEditField {
   void update() throws CantChangeFieldValException;

   void update(boolean var1) throws CantChangeFieldValException, CantReadFieldPropertyException;

   void refresh() throws CantReadFieldPropertyException;

   EDPEditor getEditor();

   EDPEditor openSubEditor() throws CantBeginEditException;
}
