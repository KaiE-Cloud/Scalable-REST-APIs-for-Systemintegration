package de.abas.ceks.jedp;

import java.util.Enumeration;
import java.util.Hashtable;

class BatchOperationException extends Exception {
   private Hashtable<Integer, Exception> exceptions = new Hashtable();

   BatchOperationException(String message) {
      super(message);
   }

   void add(Exception exc) {
      this.exceptions.put(this.exceptions.size() + 1, exc);
   }

   public Enumeration getExceptions() {
      return this.exceptions.elements();
   }

   public int getExceptionCount() {
      return this.exceptions.size();
   }

   public String getMessage() {
      StringBuilder allMessages = new StringBuilder(super.getMessage());
      Enumeration exc = this.exceptions.elements();

      while(exc.hasMoreElements()) {
         Exception e = (Exception)exc.nextElement();
         allMessages.append('\n').append(e.getMessage());
      }

      return allMessages.toString();
   }
}
