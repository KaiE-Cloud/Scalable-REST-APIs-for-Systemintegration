package de.abas.ceks.jedp;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.UnsupportedEncodingException;

abstract class StreamEDPConnection extends EDPConnectionImpl {
   private BufferedWriter writer;
   private Reader reader;
   private final char[] cbuf = new char[8192];
   private int pos = 0;
   private int cbuflen = 0;

   final void setIOStreams(OutputStream out, InputStream in) throws UnsupportedEncodingException {
      this.writer = new BufferedWriter(new OutputStreamWriter(out, this.getEncoding()));
      this.reader = new InputStreamReader(in, this.getEncoding());
   }

   public boolean isConnected() {
      return this.reader != null && this.writer != null;
   }

   public int read() throws IOException {
      ++this.pos;

      do {
         if (this.pos < this.cbuflen) {
            return this.cbuf[this.pos];
         }

         this.pos = 0;
         this.cbuflen = this.reader.read(this.cbuf, this.pos, this.cbuf.length);
      } while(this.cbuflen != -1);

      return -1;
   }

   final void writeLine(CharSequence line) throws IOException {
      this.writer.append(line);
      this.writer.newLine();
   }

   final void flush0() throws IOException {
      this.writer.flush();
   }

   public final void disconnect() {
      if (this.writer != null) {
         try {
            this.writer.close();
         } catch (IOException var14) {
         } finally {
            this.writer = null;
         }
      }

      if (this.reader != null) {
         try {
            this.reader.close();
         } catch (IOException var12) {
         } finally {
            this.reader = null;
         }
      }

      this.disconnect0();
   }

   abstract void disconnect0();

   public String toString() {
      return "streams";
   }
}
