package de.abas.ceks.jedp;

import de.abas.ceks.jedp.log.EDPLoggerEvent;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class EDPResultSetImpl implements EDPResultSet {
   private final EDPSessionImpl session;
   boolean inProcess = false;
   private int batchCmdCount = 0;
   private static final int MAX_BATCH_CMD_COUNT = 1000;
   boolean[] batchClearData = new boolean[1000];
   private String recvtid;
   private int currDatasetSize = 0;
   private int currRecord;
   private int totalRecords;
   private boolean eof = false;
   private EDPDataFields[] dataLines;
   private int anzDataLines = 0;
   private int dataLinesOffset = 0;
   private static final int initialResultsetSize = 1000;
   private int maxCachedDataLines = 1000;
   private EDPDataFields dataFields = null;
   private EDPDataFields miscFields = null;
   private EDPQueryFieldMetaDataImpl[] metaData = null;
   private String messageContext = null;
   private ArrayDeque<EDPMessageListener> errorMessageListener = new ArrayDeque(2);
   private ArrayDeque<EDPMessageListener> statusMessageListener = new ArrayDeque(2);
   private ArrayDeque<EDPMessageListener> textMessageListener = new ArrayDeque(2);
   private static final EDPMessageListener NULL_MESSAGE_LISTENER = new EDPMessageListener() {
      public void receivedMessage(EDPMessage message) {
      }
   };
   private final List<EDPMessage> errorMessageList = new ArrayList();

   EDPResultSetImpl(EDPSessionImpl session) {
      this.session = session;
   }

   public String getTID() {
      return this.recvtid;
   }

   public void sendAsyncCommand(CharSequence cmdLine) {
      this.sendCommandLine(cmdLine, cmdLine, false);
   }

   private void sendCommandLine(CharSequence cmdLine, CharSequence cmdLine4Log, boolean clearData) {
      if (clearData) {
         this.clearDataLines();
      }

      this.getConnection().sendLine(cmdLine);
      if (this.session.isLogEnabled()) {
         this.session.doLog(EDPLoggerEvent.Type.SEND, cmdLine4Log);
      }

   }

   public void sendCommandLineBatch(String tid, CharSequence cmdLine, boolean clearData) throws ConnectionLostException {
      if (this.batchCmdCount == 0) {
         this.errorMessageList.clear();
      }

      this.batchClearData[this.batchCmdCount] = clearData;
      this.getConnection().sendLine(cmdLine, false);
      if (this.session.isLogEnabled()) {
         this.session.doLog(EDPLoggerEvent.Type.SEND, cmdLine);
      }

      ++this.batchCmdCount;
   }

   public void finishBatchCommands(String tid) throws CantChangeFieldValException {
      this.getConnection().flush();
      int nakCount = 0;

      for(int idx = 0; idx < this.batchCmdCount; ++idx) {
         if (this.batchClearData[idx]) {
            this.clearDataLines();
         }

         try {
            this.readServerAnswer(tid, (Writer)null);
         } catch (NegativeAcknowledgeException var5) {
            this.processErrorMessage(new EDPMessage(0, var5.getMessage(), var5.getMessageNumber(), this.messageContext));
            ++nakCount;
         } catch (ConnectionLostException var6) {
            this.session.disconnect();
            throw var6;
         }
      }

      this.batchCmdCount = 0;
      if (nakCount > 0) {
         throw new CantChangeFieldValException("Errors encountered, see error messages", 0, (EDPFieldAddress)null, "", this.messageContext, this.errorMessageList, (Throwable)null);
      }
   }

   public void processCommand(String tid, CharSequence cmdLine, CharSequence cmdLine4Log, boolean clearData, Writer dataWriter) throws ConnectionLostException, NegativeAcknowledgeException {
      if (this.batchCmdCount > 0) {
         throw new IllegalStateException("single command call while command batch in progress");
      } else {
         this.errorMessageList.clear();
         synchronized(this.getConnection()) {
            this.inProcess = true;

            try {
               this.sendCommandLine(cmdLine, cmdLine4Log, clearData);
               this.readServerAnswer(tid, dataWriter);
            } catch (ConnectionLostException var13) {
               this.session.disconnect();
               throw var13;
            } finally {
               this.inProcess = false;
            }

         }
      }
   }

   public void processCommand(String tid, CharSequence cmdLine, boolean clearData) throws ConnectionLostException, NegativeAcknowledgeException {
      this.processCommand(tid, cmdLine, cmdLine, clearData, (Writer)null);
   }

   public void processCommand(String tid, CharSequence cmdLine) throws ConnectionLostException, NegativeAcknowledgeException {
      this.processCommand(tid, cmdLine, true);
   }

   public void processCommand(String tid, CharSequence cmdLine, Writer dataWriter) throws ConnectionLostException, NegativeAcknowledgeException {
      this.processCommand(tid, cmdLine, cmdLine, true, dataWriter);
   }

   public boolean isProcessingCommand() {
      return this.inProcess;
   }

   private void clearDataLines() {
      if (this.dataLines == null) {
         this.dataLines = new EDPDataFields[1000];
      } else {
         for(int i = 0; i < this.dataLines.length; ++i) {
            this.dataLines[i] = null;
         }
      }

      this.dataFields = null;
      this.metaData = null;
      this.anzDataLines = 0;
      this.totalRecords = 0;
      this.dataLinesOffset = 0;
      this.currRecord = 0;
      this.currDatasetSize = 0;
      this.eof = false;
   }

   public void setDataCacheSize(int size) {
      if (size >= 0) {
         this.maxCachedDataLines = size;
      }

   }

   public int getDataCacheSize() {
      return this.maxCachedDataLines;
   }

   private void readServerAnswer(String tid, Writer dataWriter) throws ConnectionLostException, NegativeAcknowledgeException {
      NegativeAcknowledgeException pendingNAKException = null;
      EDPConnection conn = this.getConnection();

      label190:
      while(true) {
         EDPDataFields line = this.getLine(conn);
         if (line == null && conn.isConnected()) {
            line = this.getLine(conn);
         }

         if (line == null) {
            throw new ConnectionLostException("Empty server answer (null)");
         }

         EDPReceiveCommands cmd;
         try {
            cmd = EDPReceiveCommands.valueOf(line.getCommand());
         } catch (IllegalArgumentException var14) {
            throw new UnknownServerAnswerError(line.toString());
         }

         if (pendingNAKException != null) {
            if (!cmd.isTerminator()) {
               continue;
            }
         } else {
            this.recvtid = line.getTid();
            if (cmd != EDPReceiveCommands.E && cmd != EDPReceiveCommands.S && !this.recvtid.equals("0") && !tid.equals("0") && !this.recvtid.equals(tid)) {
               throw new UnexpectedTIDError(line + "\nExpected TID: " + tid);
            }

            int idx;
            switch(cmd) {
            case NAK:
               this.miscFields = line;
               this.eof = true;
               throw new NegativeAcknowledgeException(this.miscFields.getField(1), this.string2Int(this.miscFields.getField(2)), this.miscFields.getField(3), this.errorMessageList, (Throwable)null);
            case ACK:
               this.eof = true;
               break;
            case END:
               this.miscFields = line;
               StringBuilder msg = (new StringBuilder("Server: ")).append(this.miscFields.getField(1));
               if (this.errorMessageList.size() > 0) {
                  msg.append("\n").append(this.errorMessageList.toString());
               }

               throw new ConnectionLostException(msg.toString());
            case BOD:
               this.miscFields = line;
               this.currDatasetSize = 0;
               this.totalRecords = this.string2Int(this.miscFields.getField(2));
               continue;
            case EOD:
               this.miscFields = line;
               this.eof = EDPTools.token2Boolean(this.miscFields.getField(3));
               break;
            case DM:
               this.miscFields = line;
               String metaDataType = this.miscFields.getField(1);
               int fieldCount = this.miscFields.getFieldCount() - 1;
               if (this.metaData == null) {
                  this.metaData = new EDPQueryFieldMetaDataImpl[fieldCount];
               }

               if (metaDataType.equals("NAME")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     if (this.metaData[idx - 1] == null) {
                        this.metaData[idx - 1] = new EDPQueryFieldMetaDataImpl();
                     }

                     this.metaData[idx - 1].setName(this.miscFields.getField(idx + 1));
                     ++idx;
                  }
               }

               if (metaDataType.equals("OUTNAME")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setOutputName(this.miscFields.getField(idx + 1));
                     ++idx;
                  }
               }

               if (metaDataType.equals("ORIGNAME")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setOrigName(this.miscFields.getField(idx + 1));
                     ++idx;
                  }
               }

               if (metaDataType.equals("DESC")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setDescription(this.miscFields.getField(idx + 1));
                     ++idx;
                  }
               }

               if (metaDataType.equals("TABLEFLAG")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setTabField(EDPTools.token2Boolean(this.miscFields.getField(idx + 1)));
                     ++idx;
                  }
               }

               if (metaDataType.equals("LENGTH")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setLength(this.string2Int(this.miscFields.getField(idx + 1)));
                     ++idx;
                  }
               }

               if (metaDataType.equals("TYPE")) {
                  idx = 1;

                  while(true) {
                     if (idx > fieldCount) {
                        continue label190;
                     }

                     this.metaData[idx - 1].setType(this.miscFields.getField(idx + 1));
                     ++idx;
                  }
               }

               if (!metaDataType.equals("ORIGTYPE")) {
                  continue;
               }

               idx = 1;

               while(true) {
                  if (idx > fieldCount) {
                     continue label190;
                  }

                  this.metaData[idx - 1].setOrigType(this.miscFields.getField(idx + 1));
                  ++idx;
               }
            case D:
               if (dataWriter == null) {
                  if (this.anzDataLines >= this.dataLines.length) {
                     this.increaseDataLines();
                  }

                  this.dataLines[this.anzDataLines] = line;
                  ++this.anzDataLines;
               } else {
                  try {
                     this.miscFields = line;
                     dataWriter.write(this.miscFields.getField(1));
                  } catch (IOException var16) {
                     pendingNAKException = new NegativeAcknowledgeException("Error writing into writer", var16);
                  }
               }

               ++this.currDatasetSize;
               continue;
            case DC:
               if (dataWriter == null) {
                  this.dataLines[this.anzDataLines - 1] = this.dataLines[this.anzDataLines - 1].addAllDataFields(line);
               } else {
                  try {
                     this.miscFields = line;
                     dataWriter.write(this.miscFields.getField(1));
                  } catch (IOException var15) {
                     pendingNAKException = new NegativeAcknowledgeException("Error writing into writer", var15);
                  }
               }
               continue;
            case E:
               this.miscFields = line;
               idx = this.string2Int(this.miscFields.getField(3));
               int msgFieldRow = this.string2Int(this.miscFields.getField(4));
               this.processErrorMessage(new EDPMessage(0, this.miscFields.getField(2), this.miscFields.getField(1), idx, msgFieldRow, this.miscFields.getField(5), this.miscFields.getField(6)));
               continue;
            case S:
               this.miscFields = line;
               EDPMessageListener msgListener = null;
               EDPMessage message = null;
               if (this.miscFields.getField(2).equals("TEXT")) {
                  msgListener = this.getTextMessageListener();
                  message = new EDPMessage(2, this.miscFields.getField(1), this.miscFields.getField(6));
               } else if (!this.miscFields.getField(3).equals("2797")) {
                  idx = this.string2Int(this.miscFields.getField(3));
                  msgListener = this.getStatusMessageListener();
                  message = new EDPMessage(1, this.miscFields.getField(2), this.miscFields.getField(1), idx, this.miscFields.getField(6));
               }

               if (msgListener != null) {
                  msgListener.receivedMessage(message);
               }
               continue;
            default:
               throw new UnknownServerAnswerError(line.toString());
            }
         }

         if (pendingNAKException != null) {
            throw pendingNAKException;
         }

         return;
      }
   }

   final EDPDataFields getLine(EDPConnection connection) {
      if (!connection.isConnected()) {
         throw new ConnectionLostException("Not connected.");
      } else {
         EDPDataFields df = new EDPDataFields();
         StringBuilder appendFld = new StringBuilder();
         StringBuilder logLine = this.session.isLogEnabled() ? new StringBuilder() : null;
         boolean esc = false;
         int fieldCount = 0;

         char c;
         while((c = connection.nextChar()) != '\n' && !connection.isEofReached()) {
            if (logLine != null) {
               logLine.append(c);
            }

            if (c != '\r') {
               if (esc) {
                  esc = false;
                  switch(c) {
                  case '0':
                     appendFld.append('\u0000');
                     break;
                  case 'n':
                     appendFld.append('\n');
                     break;
                  case 'r':
                     appendFld.append('\r');
                     break;
                  default:
                     appendFld.append(c);
                  }
               } else {
                  switch(c) {
                  case '\\':
                     esc = true;
                     break;
                  case '|':
                     if (fieldCount == 0) {
                        df.setCommand(appendFld.toString());
                     } else if (fieldCount == 1) {
                        df.setTid(appendFld.toString());
                     } else {
                        df.addField(appendFld.toString());
                     }

                     ++fieldCount;
                     appendFld.setLength(0);
                     break;
                  default:
                     appendFld.append(c);
                  }
               }
            }
         }

         if (appendFld.length() > 0) {
            if (fieldCount == 0) {
               df.setCommand(appendFld.toString());
            } else if (fieldCount == 1) {
               df.setTid(appendFld.toString());
            } else {
               df.addField(appendFld.toString());
            }

            df.setLastFieldNoFldSep(true);
         }

         if (this.session.isLogEnabled()) {
            this.session.doLog(EDPLoggerEvent.Type.RECEIVE, logLine);
         }

         if (logLine != null) {
            df.setLine(logLine.toString());
         }

         return df.getCommand() != null ? df : null;
      }
   }

   private void increaseDataLines() {
      int oldSize = this.dataLines.length;
      int minCachedDataLines = 2 * this.currDatasetSize;
      int cacheLimit = this.maxCachedDataLines > 0 && this.maxCachedDataLines < minCachedDataLines ? minCachedDataLines : this.maxCachedDataLines;
      int newSize;
      if (cacheLimit > 0 && oldSize >= cacheLimit) {
         newSize = oldSize / 2;
         int dropHaelfte = oldSize - newSize;
         System.arraycopy(this.dataLines, dropHaelfte, this.dataLines, 0, newSize);
         this.dataLinesOffset += dropHaelfte;
         this.anzDataLines = newSize;
      } else {
         newSize = oldSize * 2;
         if (cacheLimit > 0 && newSize > cacheLimit) {
            newSize = cacheLimit;
         }

         EDPDataFields[] oldDataLines = this.dataLines;
         this.dataLines = new EDPDataFields[newSize];
         System.arraycopy(oldDataLines, 0, this.dataLines, 0, oldSize);
      }

   }

   public int getRecordCount() {
      return this.anzDataLines + this.dataLinesOffset;
   }

   public int getRecordTotal() {
      return this.totalRecords;
   }

   public boolean moveNext() {
      return this.setCurrRecord(this.currRecord + 1, true);
   }

   public boolean moveNext(boolean updateFields) {
      return this.setCurrRecord(this.currRecord + 1, updateFields);
   }

   public int getCurrRecordNr() {
      return this.currRecord;
   }

   public boolean setCurrRecord(int recNumber, boolean updateFields) {
      if (recNumber > this.dataLinesOffset && recNumber <= this.getRecordCount()) {
         this.currRecord = recNumber;
         if (updateFields) {
            this.dataFields = this.dataLines[recNumber - this.dataLinesOffset - 1];
         }

         return true;
      } else {
         if (updateFields) {
            this.dataFields = null;
         }

         return false;
      }
   }

   public boolean atEOF() {
      return this.eof;
   }

   public int getFieldCount() {
      return this.dataFields != null ? this.dataFields.getFieldCount() : 0;
   }

   public String[] getFields() {
      return this.dataFields != null ? this.dataFields.getAllFields() : new String[0];
   }

   public String getFieldVal(int fieldNumber) {
      try {
         String fieldVal = this.dataFields != null ? this.dataFields.getField(fieldNumber) : null;
         return fieldVal == null ? "" : fieldVal;
      } catch (IndexOutOfBoundsException var3) {
         return "";
      }
   }

   public String getMessageContext() {
      return this.messageContext;
   }

   public void setMessageContext(String context) {
      this.messageContext = context;
   }

   private void processErrorMessage(EDPMessage message) {
      if ("FATALERROR".equals(message.getMessageCategory())) {
         throw new EDPFatalServerError(message.toString(), message.getMessageNumber(), this.errorMessageList);
      } else {
         this.errorMessageList.add(message);
         if (this.getErrorMessageListener() != null) {
            this.getErrorMessageListener().receivedMessage(message);
         }

      }
   }

   public void setErrorMessageListener(EDPMessageListener listener) {
      this.resetErrorMessageListener();
      this.pushErrorMessageListener(listener);
   }

   public void pushErrorMessageListener(EDPMessageListener listener) {
      this.pushMessageListener(this.errorMessageListener, listener);
   }

   public EDPMessageListener getErrorMessageListener() {
      return this.peekMessageListener(this.errorMessageListener);
   }

   public EDPMessageListener popErrorMessageListener() {
      return this.popMessageListener(this.errorMessageListener);
   }

   public void resetErrorMessageListener() {
      this.errorMessageListener.clear();
   }

   public void setStatusMessageListener(EDPMessageListener listener) {
      this.resetStatusMessageListener();
      this.pushStatusMessageListener(listener);
   }

   public void pushStatusMessageListener(EDPMessageListener listener) {
      this.pushMessageListener(this.statusMessageListener, listener);
   }

   public EDPMessageListener getStatusMessageListener() {
      return this.peekMessageListener(this.statusMessageListener);
   }

   public EDPMessageListener popStatusMessageListener() {
      return this.popMessageListener(this.statusMessageListener);
   }

   public void resetStatusMessageListener() {
      this.statusMessageListener.clear();
   }

   public void setTextMessageListener(EDPMessageListener listener) {
      this.resetTextMessageListener();
      this.pushTextMessageListener(listener);
   }

   public void pushTextMessageListener(EDPMessageListener listener) {
      this.pushMessageListener(this.textMessageListener, listener);
   }

   public EDPMessageListener getTextMessageListener() {
      return this.peekMessageListener(this.textMessageListener);
   }

   public EDPMessageListener popTextMessageListener() {
      return this.popMessageListener(this.textMessageListener);
   }

   public void resetTextMessageListener() {
      this.textMessageListener.clear();
   }

   public void copyListeners(EDPResultSet toResultSet) {
      if (toResultSet instanceof EDPResultSetImpl) {
         EDPResultSetImpl impl = (EDPResultSetImpl)toResultSet;
         impl.errorMessageListener = this.errorMessageListener.clone();
         impl.statusMessageListener = this.statusMessageListener.clone();
         impl.textMessageListener = this.textMessageListener.clone();
      } else {
         Iterator i = this.errorMessageListener.descendingIterator();

         while(i.hasNext()) {
            toResultSet.pushErrorMessageListener((EDPMessageListener)i.next());
         }

         i = this.statusMessageListener.descendingIterator();

         while(i.hasNext()) {
            toResultSet.pushStatusMessageListener((EDPMessageListener)i.next());
         }

         i = this.textMessageListener.descendingIterator();

         while(i.hasNext()) {
            toResultSet.pushTextMessageListener((EDPMessageListener)i.next());
         }
      }

   }

   int string2Int(String intStr) {
      int intVal = 0;

      try {
         intVal = Integer.parseInt(intStr);
      } catch (NumberFormatException var4) {
      }

      return intVal;
   }

   public EDPQueryFieldMetaData[] getFieldMetaData() {
      return this.metaData;
   }

   private EDPConnection getConnection() {
      if (!this.session.isConnected()) {
         throw new ConnectionLostException("not yet connected");
      } else {
         return this.session.getConnection();
      }
   }

   private void pushMessageListener(ArrayDeque<EDPMessageListener> s, EDPMessageListener listener) {
      s.push(listener == null ? NULL_MESSAGE_LISTENER : listener);
   }

   private EDPMessageListener popMessageListener(ArrayDeque<EDPMessageListener> s) {
      if (s.isEmpty()) {
         return null;
      } else {
         EDPMessageListener l = (EDPMessageListener)s.pop();
         return l == NULL_MESSAGE_LISTENER ? null : l;
      }
   }

   private EDPMessageListener peekMessageListener(ArrayDeque<EDPMessageListener> s) {
      EDPMessageListener l = (EDPMessageListener)s.peek();
      return l == NULL_MESSAGE_LISTENER ? null : l;
   }
}
