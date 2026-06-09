package de.abas.ceks.jedp.log;

import java.io.IOException;
import java.text.FieldPosition;
import java.text.MessageFormat;
import java.util.Date;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class JavaLoggingEDPLogger extends AbstractEDPLogger {
   private final Logger log;
   private Level level;
   protected static final String DEFAULT_LOG_NAME = "de.abas.ceks.jedp.systemLogger";

   public JavaLoggingEDPLogger() {
      this("de.abas.ceks.jedp.systemLogger");
   }

   public JavaLoggingEDPLogger(String name) {
      this(Logger.getLogger(name));
   }

   public JavaLoggingEDPLogger(Logger log) {
      this.level = Level.INFO;
      this.log = log;
   }

   public void configureSimpleSysErrOutput() {
      this.log.setLevel(this.getLevel());
      this.log.setUseParentHandlers(false);
      ConsoleHandler ch = new ConsoleHandler();
      ch.setFormatter(new JavaLoggingEDPLogger.EDPLogFormatter());
      this.log.addHandler(ch);
   }

   public Level getLevel() {
      return this.level;
   }

   public void setLevel(Level level) {
      if (level == null) {
         throw new NullPointerException();
      } else {
         this.level = level;
      }
   }

   public void log(EDPLoggerEvent event) throws IOException {
      this.log.log(this.getLevel(), event.toString());
   }

   public void flush() throws IOException {
   }

   public void close() throws IOException {
   }

   private static class EDPLogFormatter extends Formatter {
      Date dat;
      private static final String format = "{0,date} {0,time}";
      private MessageFormat formatter;
      private Object[] args;
      private String lineSeparator;

      private EDPLogFormatter() {
         this.dat = new Date();
         this.args = new Object[1];
         this.lineSeparator = System.getProperty("line.separator");
      }

      public String format(LogRecord record) {
         StringBuffer sb = new StringBuffer();
         this.dat.setTime(record.getMillis());
         this.args[0] = this.dat;
         StringBuffer text = new StringBuffer();
         if (this.formatter == null) {
            this.formatter = new MessageFormat("{0,date} {0,time}");
         }

         this.formatter.format(this.args, text, (FieldPosition)null);
         sb.append(text);
         String message = this.formatMessage(record);
         sb.append(" - ");
         sb.append(message);
         sb.append(this.lineSeparator);
         return sb.toString();
      }

      // $FF: synthetic method
      EDPLogFormatter(Object x0) {
         this();
      }
   }
}
