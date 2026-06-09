package de.abas.ceks.jedp;

import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

abstract class EDPConnectionImpl implements EDPConnection {
   private String encoding = "ISO-8859-1";
   private ReentrantLock writeLock = new ReentrantLock();
   private boolean eofReached;

   protected final void finalize() throws IOException {
      if (this.isConnected()) {
         this.disconnect();
      }

   }

   public final void sendLine(CharSequence line) {
      this.sendLine(line, true);
   }

   public final void sendLine(CharSequence line, boolean flush) {
      if (!this.isConnected()) {
         throw new ConnectionLostException("not yet connected");
      } else {
         this.writeLock.lock();

         try {
            this.writeLine(line);
            if (flush) {
               this.flush0();
            }
         } catch (IOException var7) {
            this.disconnect();
            throw new ConnectionLostException(var7);
         } finally {
            this.writeLock.unlock();
         }

      }
   }

   public final void flush() {
      if (!this.isConnected()) {
         throw new ConnectionLostException("Not connected.");
      } else {
         try {
            this.flush0();
         } catch (IOException var2) {
            throw new ConnectionLostException(var2);
         }
      }
   }

   public final void setEncoding(String encName) {
      if (this.isConnected()) {
         throw new EDPRuntimeException("Encoding can only be set offline.");
      } else {
         this.encoding = encName;
      }
   }

   String getEncoding() {
      return this.encoding;
   }

   public char nextChar() {
      try {
         int i = this.read();
         if (i == -1) {
            this.eofReached = true;
         }

         return (char)i;
      } catch (IOException var2) {
         this.disconnect();
         throw new ConnectionLostException(var2);
      }
   }

   public boolean isEofReached() {
      return this.eofReached;
   }

   abstract int read() throws IOException;

   abstract void writeLine(CharSequence var1) throws IOException;

   abstract void flush0() throws IOException;
}