package de.abas.ceks.jedp;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

class LocalEDPConnectionImpl extends StreamEDPConnection {
   private Process process;
   private OutputStream out;
   private InputStream in;

   LocalEDPConnectionImpl(Process process) {
      this(process.getOutputStream(), process.getInputStream());
      this.process = process;
   }

   LocalEDPConnectionImpl(OutputStream outStream, InputStream inStream) {
      this.in = inStream;
      this.out = outStream;
   }

   public void connect() throws IOException {
      this.setIOStreams(this.out, this.in);
   }

   void disconnect0() {
      if (this.process != null) {
         try {
            this.process.getErrorStream().close();
         } catch (Exception var8) {
         }

         try {
            this.process.waitFor();
         } catch (InterruptedException var6) {
         } finally {
            this.process = null;
         }
      }

      this.in = null;
      this.out = null;
   }
}
