package de.abas.ceks.jedp;

public interface EDPCredentialsProvider {
   String getUserName();

   String getPassword();

   boolean useWebLogin();

   String getWebApplication();

   boolean forceLicence();
}
