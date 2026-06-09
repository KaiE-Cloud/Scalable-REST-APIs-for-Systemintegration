package de.abas.ceks.jedp;

import java.io.Serializable;

public class StandardEDPSelectionCriteria extends BaseSelectionCriteria implements Serializable {
   private static final long serialVersionUID = 1L;
   private String key = null;
   private Boolean byRows = null;
   private int aliveFlag = 9;

   public StandardEDPSelectionCriteria() {
   }

   public StandardEDPSelectionCriteria(String key, boolean byRows) {
      this.key = key;
      this.byRows = byRows;
   }

   public StandardEDPSelectionCriteria(String key, boolean byRows, int aliveFlag, boolean forward, boolean andJunction) {
      super(forward, andJunction, (String)null);
      this.key = key;
      this.byRows = byRows;
      this.aliveFlag = aliveFlag;
   }

   public String getKey() {
      return this.key;
   }

   public StandardEDPSelectionCriteria setKey(String key) {
      this.key = key;
      return this;
   }

   public boolean isByRows() {
      return this.byRows == null ? false : this.byRows;
   }

   public StandardEDPSelectionCriteria setByRows(boolean byRows) {
      this.byRows = byRows;
      return this;
   }

   public int getAliveFlag() {
      return this.aliveFlag;
   }

   public StandardEDPSelectionCriteria setAliveFlag(int aliveFlag) {
      this.aliveFlag = aliveFlag;
      return this;
   }

   public StandardEDPSelectionCriteria setAndJunction(boolean andJunction) {
      super.setAndJunction(andJunction);
      return this;
   }

   public StandardEDPSelectionCriteria setForward(boolean forward) {
      super.setForward(forward);
      return this;
   }

   public StandardEDPSelectionCriteria addOrder(String fieldName) {
      return this.addOrder(fieldName, true);
   }

   public StandardEDPSelectionCriteria addOrder(String fieldName, boolean ascending) {
      super.addOrder(fieldName, ascending);
      return this;
   }

   public StandardEDPSelectionCriteria setOrder(String order) {
      super.setOrder(order);
      return this;
   }

   public StandardEDPSelectionCriteria set(String criteria) {
      super.set(criteria);
      return this;
   }

   public StandardEDPSelectionCriteria append(String criteria) {
      super.append(criteria);
      return this;
   }

   public String toString() {
      StringBuilder queryString = new StringBuilder();
      this.appendQueryString(queryString, "@sort=", this.key);
      this.appendQueryString(queryString, "@zeilen=", this.byRows == null ? null : (this.byRows ? "ja" : "nein"));
      if (this.aliveFlag != 9) {
         String ablage = null;
         switch(this.aliveFlag) {
         case 0:
            ablage = "programmintern";
            break;
         case 1:
            ablage = "lebendig";
            break;
         case 2:
            ablage = "abgelegt";
            break;
         case 3:
            ablage = "beides";
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         }

         this.appendQueryString(queryString, "@ablageart=", ablage);
      }

      this.appendQueryString(queryString, "", super.toString());
      return queryString.toString();
   }

   String toStringAllFields() {
      StringBuilder selString = new StringBuilder();
      selString.append("key=" + this.key);
      selString.append(" byRows=" + this.byRows);
      selString.append(" aliveFlag=" + this.aliveFlag);
      selString.append(" " + super.toStringAllFields());
      return selString.toString();
   }
}
