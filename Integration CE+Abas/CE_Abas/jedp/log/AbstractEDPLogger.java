package de.abas.ceks.jedp.log;

public abstract class AbstractEDPLogger implements EDPLogger {
   private boolean closeWhenFinished = false;
   private boolean enabled = true;

   public void setCloseWhenFinished(boolean closeWhenFinished) {
      this.closeWhenFinished = closeWhenFinished;
   }

   public boolean closeWhenFinished() {
      return this.closeWhenFinished;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public boolean isEnabled() {
      return this.enabled;
   }
}
