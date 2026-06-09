package de.abas.ceks.jedp;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

class RemoteEDPConnectionImpl extends StreamEDPConnection {
   private Socket socket = null;
   private final InetSocketAddress sockAddr;
   private final int connectTimeout;

   RemoteEDPConnectionImpl(String host, int port, int connectTimeout) {
      this.sockAddr = new InetSocketAddress(host, port);
      this.connectTimeout = connectTimeout;
   }

   public void connect() throws IOException {
      this.socket = new Socket();
      this.socket.connect(this.sockAddr, this.connectTimeout);
      this.setIOStreams(this.socket.getOutputStream(), this.socket.getInputStream());
   }

   public boolean isConnected() {
      return this.socket != null && this.socket.isConnected();
   }

   void disconnect0() {
      if (this.isConnected()) {
         try {
            this.socket.close();
         } catch (IOException var2) {
         }

         this.socket = null;
      }

   }

   public String toString() {
      return this.sockAddr.getHostName() + "/" + this.sockAddr.getPort();
   }
}
