package de.abas.ceks.jedp;

public class StandardEDPSelection implements EDPSelection {
   private String tableName = null;
   private String database = null;
   private String[] groups = null;
   private StandardEDPSelectionCriteria criteria;

   public StandardEDPSelection() {
   }

   public StandardEDPSelection(String tableName) {
      this.setTableName(tableName);
   }

   public StandardEDPSelection(String tableName, StandardEDPSelectionCriteria criteria) {
      this.setTableName(tableName);
      this.setCriteria(criteria);
   }

   public StandardEDPSelection(String database, String[] groups, StandardEDPSelectionCriteria criteria) {
      this.setDatabase(database);
      this.setGroups(groups);
      this.setCriteria(criteria);
   }

   public String getTableName() {
      if (this.tableName == null) {
         if (this.database == null) {
            return null;
         } else {
            StringBuilder tableName = (new StringBuilder(this.database)).append(":");
            if (this.groups != null) {
               tableName.append(EDPTools.stringArray2String(this.groups, '.'));
            }

            return tableName.toString();
         }
      } else {
         return this.tableName;
      }
   }

   public EDPSelection setTableName(String tableName) {
      this.tableName = tableName;
      return this;
   }

   public String getDatabase() {
      return this.database;
   }

   public EDPSelection setDatabase(String database) {
      if (database == null) {
         throw new NullPointerException("database must not be null");
      } else {
         this.database = database;
         return this;
      }
   }

   public String[] getGroups() {
      return this.groups;
   }

   public EDPSelection setGroups(String[] groups) {
      this.groups = groups;
      return this;
   }

   public EDPSelection setGroup(String group) {
      this.groups = new String[]{group};
      return this;
   }

   public StandardEDPSelection setCriteria(StandardEDPSelectionCriteria criteria) {
      this.criteria = criteria;
      return this;
   }

   public StandardEDPSelectionCriteria getCriteria() {
      return this.criteria;
   }

   public String getEDPString() {
      StringBuilder edpString = new StringBuilder();
      String tableName = this.getTableName();
      if (tableName == null) {
         if (this.criteria == null) {
            return "";
         }
      } else {
         edpString.append(tableName);
      }

      if (this.criteria != null) {
         edpString.append(",").append(this.criteria);
      }

      return edpString.toString();
   }
}
