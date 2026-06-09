package de.abas.ceks.jedp;

public interface EDPQueryFieldMetaData {
   String getName();

   String getOutputName();

   String getOrigName();

   String getDescription();

   boolean isTabField();

   int getLength();

   String getType();

   String getOrigType();
}
