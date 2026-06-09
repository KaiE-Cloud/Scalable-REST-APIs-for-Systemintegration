package de.abas.ceks.jedp.log;

import java.io.IOException;
import java.io.PrintStream;

public class PrintStreamEDPLogger extends AbstractEDPLogger {
   private final PrintStream ps;

   public PrintStreamEDPLogger(PrintStream ps) {
      this.ps = ps;
   }

   public void log(EDPLoggerEvent event) throws IOException {
      this.ps.println(event);
   }

   public void flush() throws IOException {
      this.ps.flush();
   }

   public void close() throws IOException {
      this.ps.close();
   }
}
