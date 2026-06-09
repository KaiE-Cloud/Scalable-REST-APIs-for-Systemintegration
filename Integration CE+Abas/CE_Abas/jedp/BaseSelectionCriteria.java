package de.abas.ceks.jedp;

abstract class BaseSelectionCriteria {
   StringBuilder criteria = null;
   Boolean andJunction = null;
   Boolean forward = null;
   StringBuilder order = null;

   BaseSelectionCriteria() {
   }

   BaseSelectionCriteria(String criteria) {
      this.criteria = new StringBuilder(criteria);
   }

   BaseSelectionCriteria(boolean forward, boolean andJunction, String criteria) {
      this.forward = forward;
      this.andJunction = andJunction;
      if (criteria != null) {
         this.criteria = new StringBuilder(criteria);
      }

   }

   public boolean isAndJunction() {
      return this.andJunction == null ? true : this.andJunction;
   }

   BaseSelectionCriteria setAndJunction(boolean andJunction) {
      this.andJunction = andJunction;
      return this;
   }

   public boolean isForward() {
      return this.forward == null ? true : this.forward;
   }

   BaseSelectionCriteria setForward(boolean forward) {
      this.forward = forward;
      return this;
   }

   String getDirectionStr(boolean ascending) {
      return ascending ? "vorw" : "rueckw";
   }

   String getFieldOrderString(String fieldName, Boolean ascending) {
      StringBuilder orderStr = new StringBuilder(fieldName);
      if (ascending != null) {
         orderStr.append(".").append(this.getDirectionStr(ascending));
      }

      return orderStr.toString();
   }

   public String getOrder() {
      return this.order == null ? "" : this.order.toString();
   }

   BaseSelectionCriteria addOrder(String fieldName) {
      this.addOrderB(fieldName, (Boolean)null);
      return this;
   }

   BaseSelectionCriteria addOrder(String fieldName, boolean ascending) {
      this.addOrderB(fieldName, ascending);
      return this;
   }

   BaseSelectionCriteria addOrderB(String fieldName, Boolean ascending) {
      if (this.order == null) {
         this.order = new StringBuilder(this.getFieldOrderString(fieldName, ascending));
      } else {
         this.order.append(",").append(this.getFieldOrderString(fieldName, ascending));
      }

      return this;
   }

   BaseSelectionCriteria setOrder(String order) {
      this.order = order == null ? null : new StringBuilder(order);
      return this;
   }

   BaseSelectionCriteria set(String criteria) {
      this.criteria = criteria == null ? null : new StringBuilder(criteria);
      return this;
   }

   BaseSelectionCriteria append(String criteria) {
      if (criteria != null) {
         if (this.criteria == null) {
            this.criteria = new StringBuilder();
         }

         this.appendQueryString(this.criteria, "", criteria);
      }

      return this;
   }

   CharSequence appendQueryString(StringBuilder queryString, CharSequence selOption, CharSequence optionValue) {
      if (optionValue != null && optionValue.length() > 0) {
         if (queryString.length() > 0) {
            queryString.append(';');
         }

         queryString.append(selOption).append(optionValue);
      }

      return queryString;
   }

   public String toString() {
      StringBuilder queryString = new StringBuilder();
      this.appendQueryString(queryString, "@ordnung=", this.order == null ? null : this.order.toString());
      this.appendQueryString(queryString, "@richtung=", this.forward == null ? null : this.getDirectionStr(this.forward));
      this.appendQueryString(queryString, "@verkn=", this.andJunction == null ? null : (this.andJunction ? "und" : "oder"));
      this.appendQueryString(queryString, "", this.criteria);
      return queryString.toString();
   }

   String toStringAllFields() {
      StringBuilder selString = new StringBuilder();
      selString.append("order=" + this.order);
      selString.append(" forward=" + this.forward);
      selString.append(" andJunction=" + this.andJunction);
      selString.append(" criteria=" + this.criteria);
      return selString.toString();
   }
}
