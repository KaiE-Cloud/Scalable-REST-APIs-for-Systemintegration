package de.abas.ceks.jedp;

class EDPQueryFieldMetaDataImpl implements EDPQueryFieldMetaData {
   private String name;
   private String outputName;
   private String origName;
   private String description;
   private boolean isTabField;
   private int length;
   private String type;
   private String origType;
   private int fieldNumber;

   EDPQueryFieldMetaDataImpl() {
   }

   EDPQueryFieldMetaDataImpl(String name, String outputName, String origName, String description, boolean isTabField, int length, String type, String origType, int fieldNumber) {
      this.name = name;
      this.outputName = outputName;
      this.origName = origName;
      this.description = description;
      this.isTabField = isTabField;
      this.length = length;
      this.type = type;
      this.origType = origType;
      this.fieldNumber = fieldNumber;
   }

   public String getName() {
      return this.name;
   }

   public String getOutputName() {
      return this.outputName;
   }

   public String getOrigName() {
      return this.origName;
   }

   public String getDescription() {
      return this.description;
   }

   public boolean isTabField() {
      return this.isTabField;
   }

   public int getLength() {
      return this.length;
   }

   public String getType() {
      return this.type;
   }

   public String getOrigType() {
      return this.origType;
   }

   int getFieldNumber() {
      return this.fieldNumber;
   }

   void setName(String name) {
      this.name = name;
   }

   void setOutputName(String outputName) {
      this.outputName = outputName;
   }

   void setOrigName(String origName) {
      this.origName = origName;
   }

   void setDescription(String description) {
      this.description = description;
   }

   void setTabField(boolean isTabField) {
      this.isTabField = isTabField;
   }

   void setLength(int length) {
      this.length = length;
   }

   void setType(String type) {
      this.type = type;
   }

   void setOrigType(String type) {
      this.origType = type;
   }

   public String toString() {
      return this.origName + ": name=[" + this.name + "] outputName=[" + this.outputName + "] descr=[" + this.description + "] inTab=[" + this.isTabField + "] length=[" + this.length + "] type=[" + this.type + "] origType=[" + this.origType + "]";
   }
}
