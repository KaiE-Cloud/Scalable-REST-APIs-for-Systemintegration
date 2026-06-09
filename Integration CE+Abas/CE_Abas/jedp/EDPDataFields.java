package de.abas.ceks.jedp;

import java.util.ArrayList;
import java.util.List;

class EDPDataFields {
   private final List<String> fields;
   private String command;
   private String tid;
   private String line;
   private boolean lastFieldNoFldSep;

   EDPDataFields() {
      this(20);
   }

   EDPDataFields(int estimatedFieldCount) {
      this.fields = new ArrayList(estimatedFieldCount);
   }

   EDPDataFields addAllDataFields(EDPDataFields df) {
      if (EDPReceiveCommands.DC.name().equals(df.getCommand()) && this.isLastFieldNoFldSep() && this.fields.size() > 0 && df.fields.size() > 0) {
         String newValue = (String)this.fields.remove(this.fields.size() - 1) + (String)df.fields.remove(0);
         this.fields.add(newValue);
      }

      this.fields.addAll(df.fields);
      return this;
   }

   boolean isLastFieldNoFldSep() {
      return this.lastFieldNoFldSep;
   }

   void setLastFieldNoFldSep(boolean lastFieldNoFldSep) {
      this.lastFieldNoFldSep = lastFieldNoFldSep;
   }

   String getLine() {
      return this.line;
   }

   void setLine(String line) {
      this.line = line;
   }

   void addField(String fieldVal) {
      this.fields.add(fieldVal);
   }

   int getFieldCount() {
      return this.fields.size();
   }

   String getCommand() {
      return this.command;
   }

   void setCommand(String command) {
      this.command = command;
   }

   String getTid() {
      return this.tid;
   }

   void setTid(String tid) {
      this.tid = tid;
   }

   String getField(int fieldNumber) {
      return fieldNumber > this.getFieldCount() ? "" : (String)this.fields.get(fieldNumber - 1);
   }

   public String[] getAllFields() {
      return (String[])this.fields.toArray(new String[this.getFieldCount()]);
   }

   public String toString() {
      return this.line != null ? this.line : EDPCmdBuilder.buildCommand(this.getCommand(), this.getTid(), this.getAllFields()).toString();
   }
}
