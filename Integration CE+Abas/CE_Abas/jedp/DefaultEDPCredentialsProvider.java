package de.abas.ceks.jedp;

public class DefaultEDPCredentialsProvider implements EDPCredentialsProvider {
   protected String userName;
   protected String password;
   protected boolean webLogin;
   protected String webApplication;
   protected boolean forceLicence;

   public DefaultEDPCredentialsProvider(String password) {
      this((String)null, password, false, false);
   }

   public DefaultEDPCredentialsProvider(String userName, String password) {
      this(userName, password, false, false);
   }

   public DefaultEDPCredentialsProvider(String userName, String password, boolean webLogin) {
      this(userName, password, webLogin, false);
   }

   public DefaultEDPCredentialsProvider(String userName, String password, boolean webLogin, boolean forceLicence) {
      this(userName, password, webLogin, (String)null, forceLicence);
   }

   public DefaultEDPCredentialsProvider(String userName, String password, boolean webLogin, String webApplication) {
      this(userName, password, webLogin, webApplication, false);
   }

   public DefaultEDPCredentialsProvider(String userName, String password, boolean webLogin, String webApplication, boolean forceLicence) {
      this.userName = userName;
      this.password = password;
      this.webLogin = webLogin;
      this.webApplication = webApplication;
      this.forceLicence = forceLicence;
   }

   public String getPassword() {
      return this.password;
   }

   public String getUserName() {
      return this.userName;
   }

   public boolean useWebLogin() {
      return this.webLogin;
   }

   public String getWebApplication() {
      return this.webApplication;
   }

   public boolean forceLicence() {
      return this.forceLicence;
   }
}
