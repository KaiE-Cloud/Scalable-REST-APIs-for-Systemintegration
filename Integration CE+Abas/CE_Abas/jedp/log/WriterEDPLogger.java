package de.abas.ceks.jedp.log;

import java.io.IOException;
import java.io.Writer;

public class WriterEDPLogger extends AbstractEDPLogger {
   private final Writer logWriter;
   private boolean autoFlushEnabled = true;

   public WriterEDPLogger(Writer logWriter) {
      this.logWriter = logWriter;
   }

   public boolean isAutoFlushEnabled() {
      return this.autoFlushEnabled;
   }

   public void setAutoFlushEnabled(boolean autoFlushEnabled) {
      this.autoFlushEnabled = autoFlushEnabled;
   }

   public void close() throws IOException {
      this.logWriter.close();
   }

   public void log(EDPLoggerEvent logEvent) throws IOException {
      this.logWriter.write(logEvent.toString());
      this.logWriter.write(10);
      if (this.isAutoFlushEnabled()) {
         this.flush();
      }

   }

   public void flush() throws IOException {
      this.logWriter.flush();
   }
}
