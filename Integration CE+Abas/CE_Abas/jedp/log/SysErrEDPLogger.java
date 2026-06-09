package de.abas.ceks.jedp.log;

public class SysErrEDPLogger extends PrintStreamEDPLogger {
   public SysErrEDPLogger() {
      super(System.err);
   }
}
