package de.abas.ceks.jedp;

import java.io.IOException;

interface EDPConnection {
   void setEncoding(String var1);

   void connect() throws IOException;

   void disconnect();

   boolean isConnected();

   void sendLine(CharSequence var1);

   void sendLine(CharSequence var1, boolean var2);

   void flush();

   boolean isEofReached();

   char nextChar();
}
