package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPEditorSelectionCriteria extends BaseSelectionCriteria implements Serializable {
   private static final long serialVersionUID = 1L;

   public EDPEditorSelectionCriteria() {
   }

   public EDPEditorSelectionCriteria(String criteria) {
      this.criteria = new StringBuilder(criteria);
   }

   public EDPEditorSelectionCriteria set(String criteria) {
      super.set(criteria);
      return this;
   }

   public EDPEditorSelectionCriteria setAndJunction(boolean andJunction) {
      super.setAndJunction(andJunction);
      return this;
   }

   public EDPEditorSelectionCriteria setForward(boolean forward) {
      super.setForward(forward);
      return this;
   }

   public EDPEditorSelectionCriteria addOrder(String fieldName) {
      super.addOrder(fieldName);
      return this;
   }

   public EDPEditorSelectionCriteria addOrder(String fieldName, boolean ascending) {
      super.addOrder(fieldName, ascending);
      return this;
   }

   public EDPEditorSelectionCriteria setOrder(String order) {
      super.setOrder(order);
      return this;
   }

   public EDPEditorSelectionCriteria append(String criteria) {
      super.append(criteria);
      return this;
   }

   public String toString() {
      return super.toString();
   }
}
