package de.abas.ceks.jedp;

enum EDPReceiveCommands {
   ACK(true),
   NAK(true),
   BOD(false),
   EOD(true),
   D(false),
   DC(false),
   DM(false),
   E(false),
   S(false),
   END(true);

   private boolean terminator;

   private EDPReceiveCommands(boolean terminator) {
      this.terminator = terminator;
   }

   boolean isTerminator() {
      return this.terminator;
   }
}
