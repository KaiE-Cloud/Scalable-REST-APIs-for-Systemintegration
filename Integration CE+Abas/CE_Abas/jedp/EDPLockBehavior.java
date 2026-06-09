package de.abas.ceks.jedp;

import java.io.Serializable;

public class EDPLockBehavior implements Serializable {
   private static final long serialVersionUID = -6218648871040339201L;
   private int lockbehavior = 0;
   private int waitduration = 0;
   public static final int WAITINFINITE = 0;
   public static final int WAIT = 1;
   public static final int NOWAIT = 2;

   public EDPLockBehavior(int behavior) {
      this.lockbehavior = behavior;
      this.waitduration = 0;
   }

   EDPLockBehavior(String lockbehavStr) {
      if (lockbehavStr.equals("NOWAIT")) {
         this.lockbehavior = 2;
      } else if (lockbehavStr.equals("WAIT")) {
         this.lockbehavior = 0;
      } else {
         if (!lockbehavStr.startsWith("WAIT")) {
            throw new IllegalArgumentException("invalid lockbehavior string: " + lockbehavStr);
         }

         this.lockbehavior = 1;
         int pos = lockbehavStr.indexOf(":");
         this.waitduration = Integer.parseInt(lockbehavStr.substring(pos + 1));
      }

   }

   public EDPLockBehavior(int behavior, int duration) {
      this.lockbehavior = behavior;
      this.waitduration = duration;
   }

   public int getBehavior() {
      return this.lockbehavior;
   }

   public int getWaitDuration() {
      return this.waitduration;
   }

   public String toString() {
      String lockbehavStr;
      if (this.lockbehavior == 2) {
         lockbehavStr = "NOWAIT";
      } else if (this.lockbehavior == 0) {
         lockbehavStr = "WAIT";
      } else {
         lockbehavStr = "WAIT:" + this.waitduration;
      }

      return lockbehavStr;
   }
}
