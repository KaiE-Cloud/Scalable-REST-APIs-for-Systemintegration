package de.abas.ceks.jedp.log;

import java.io.IOException;

public interface EDPLogger {
   boolean closeWhenFinished();

   boolean isEnabled();

   void log(EDPLoggerEvent var1) throws IOException;

   void flush() throws IOException;

   void close() throws IOException;
}
