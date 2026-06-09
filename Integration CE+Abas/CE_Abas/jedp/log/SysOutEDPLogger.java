package de.abas.ceks.jedp.log;

public class SysOutEDPLogger extends PrintStreamEDPLogger {
   public SysOutEDPLogger() {
      super(System.out);
   }
}
