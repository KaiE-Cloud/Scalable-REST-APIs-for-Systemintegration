package de.abas.ceks.jedp;

import java.io.Serializable;

public final class EDPConnectionProperties implements Serializable {
   private static final long serialVersionUID = -7552594103039457177L;
   public static final int DEFAULT_EDP_PORT = 6550;
   private final String mandant;
   private final int port;
   private final String host;
   private final String appName;

   public EDPConnectionProperties(String host, int port, String mandant, String appName) {
      this.mandant = mandant;
      this.appName = appName;
      this.host = host;
      this.port = port;
   }

   public EDPConnectionProperties(String mandant, String appName) {
      this((String)null, 6550, mandant, appName);
   }

   public String getHost() {
      return this.host;
   }

   public String getMandant() {
      return this.mandant;
   }

   public int getPort() {
      return this.port;
   }

   public String getAppName() {
      return this.appName;
   }

   public boolean isRemote() {
      return this.host != null;
   }
}
