package de.abas.ceks.jedp;

import de.abas.ceks.jedp.log.EDPLogger;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.util.Map;

public interface EDPSession extends EDPMessageSource {
   String APPLOCK_SINGLEUSER = "SINGLEUSER";
   String APPLOCK_INTERRUPT = "INTERRUPT";
   String APPLOCK_BACKUP = "BACKUP";
   String APPLOCK_READONLY = "READONLY";
   String LOCKMODE_READONLY = "READONLY";
   String LOCKMODE_MODIFY = "MODIFY";
   String LOCKMODE_EXCLUSIVE = "EXCLUSIVE";
   int VERWMODE_EXT = 0;
   int VERWMODE_REF = 1;
   int VERWMODE_NUM = 2;
   int VERWMODE_SW = 3;
   int DECPOINT_PERIOD = 0;
   int DECPOINT_COMMA = 1;
   int DATEMODE_EKS = 0;
   int DATEMODE_EKS4 = 1;
   int DATEMODE_SORT = 2;
   int LINEBREAK_LF = 0;
   int LINEBREAK_CRLF = 1;
   int NUMMODE_EKS = 0;
   int NUMMODE_RAW = 1;
   int NUMMODE_EXT = 2;
   int BOOLMODE_EKS = 0;
   int BOOLMODE_NUM = 1;
   int ENUMMODE_TEXT = 0;
   int ENUMMODE_CODE = 1;
   int ENUMMODE_BRIEFDESC = 2;
   int DISPLAYMODE_OPERATING = 0;
   int DISPLAYMODE_OUTPUT = 1;
   int DISPLAYMODE_UNIVERSAL = 2;
   /** @deprecated */
   int CHARSET_EKS = 0;
   int CHARSET_ISO8859 = 1;
   int CHARSET_ISO_8859_1 = 1;
   int CHARSET_ISO_8859_5 = 5;
   int CHARSET_ISO_8859_9 = 9;
   int CHARSET_UTF_8 = 8;
   int CHARSET_ANSI = 2;
   String UPDATE_MODE_STANDARD = "STANDARD";
   String UPDATE_MODE_BATCH = "BATCH";
   String UPDATE_MODE_STRICT = "STRICT";
   String UPDATE_MODE_ERRABORT = "ERRABORT";

   Object clone() throws CloneNotSupportedException;

   EDPSession cloneWebUser(String var1, String var2) throws CloneNotSupportedException;

   void beginSession(EDPConnectionProperties var1, EDPCredentialsProvider var2) throws CantBeginSessionException;

   void beginSession(String var1, int var2, String var3, String var4, String var5) throws CantBeginSessionException;

   /** @deprecated */
   void beginSession(String var1, int var2, String var3, String var4, String var5, boolean var6) throws CantBeginSessionException;

   void beginSession(OutputStream var1, InputStream var2, String var3, String var4, String var5) throws CantBeginSessionException;

   /** @deprecated */
   void beginSession(OutputStream var1, InputStream var2, String var3, String var4, String var5, boolean var6) throws CantBeginSessionException;

   Process beginSessionLocal(String var1, String var2, String var3) throws CantBeginSessionException;

   void beginSessionUser(String var1, int var2, String var3, String var4, String var5, String var6) throws CantBeginSessionException;

   void beginSessionWebUser(String var1, int var2, String var3, String var4, String var5, String var6) throws CantBeginSessionException;

   Process beginSessionLocalWebUser(String var1, String var2, String var3, String var4) throws CantBeginSessionException;

   void beginSessionWebUser(String var1, int var2, String var3, String var4, String var5, boolean var6, String var7) throws CantBeginSessionException;

   void endSession();

   void loginUser(EDPCredentialsProvider var1) throws CantLoginException;

   void loginWebUser(String var1, String var2) throws CantLoginException;

   /** @deprecated */
   void loginWebUser(EDPCredentialsProvider var1) throws CantLoginException;

   boolean isConnected();

   boolean isWebUserSession();

   boolean isLocalSession();

   boolean isRemoteSession();

   void startTransaction() throws TransactionException;

   void commitTransaction() throws TransactionException;

   void abortTransaction() throws TransactionException;

   void setAppLock(String var1, EDPLockBehavior var2) throws LockException;

   void setAppLock(String var1) throws LockException;

   void releaseAppLock(String var1) throws LockException;

   void setStringLock(String var1, String var2, EDPLockBehavior var3) throws LockException;

   void setStringLock(String var1) throws LockException;

   void releaseStringLock(String var1) throws LockException;

   void breakOperation();

   EDPQuery createQuery();

   EDPEditor createEditor();

   double getClientEDPVersion();

   String getEDPVersion() throws CantReadSettingException;

   /** @deprecated */
   String getEKSVersion() throws CantReadSettingException;

   String getABASVersion() throws CantReadSettingException;

   String getABASVersionNumber() throws CantReadSettingException;

   String getMandantName() throws CantReadSettingException;

   String getMandantID() throws CantReadSettingException;

   String getMandantDir() throws CantReadSettingException;

   String getMandantDirUNC() throws CantReadSettingException;

   String getHomeDir() throws CantReadSettingException;

   String getHomeDirUNC() throws CantReadSettingException;

   String getPasswordRef() throws CantReadSettingException;

   String getWebUser() throws CantReadSettingException;

   String getOperatorCode() throws CantReadSettingException;

   String getGUIDDESrvName() throws CantReadSettingException;

   String getServerPID() throws CantReadSettingException;

   boolean isMaintMode() throws CantReadSettingException;

   void setVerwMode(int var1) throws InvalidSettingValueException;

   int getVerwMode() throws CantReadSettingException;

   void setDecimalPoint(int var1) throws InvalidSettingValueException;

   int getDecimalPoint() throws CantReadSettingException;

   void setDateMode(int var1) throws InvalidSettingValueException;

   int getDateMode() throws CantReadSettingException;

   void setFTMode(EDPFTextMode var1) throws InvalidSettingValueException;

   EDPFTextMode getFTMode() throws CantReadSettingException;

   void setLineBreak(int var1) throws InvalidSettingValueException;

   int getLineBreak() throws CantReadSettingException;

   void setTrimValues(boolean var1);

   boolean isTrimValues() throws CantReadSettingException;

   void setTruncateTextValues(boolean var1);

   boolean isTruncateTextValues() throws CantReadSettingException;

   void setAutoRound(boolean var1) throws CantChangeSettingException;

   boolean isAutoRound() throws CantReadSettingException;

   void setNumberMode(int var1) throws InvalidSettingValueException;

   int getNumberMode() throws CantReadSettingException;

   void setBoolMode(int var1) throws InvalidSettingValueException;

   int getBoolMode() throws CantReadSettingException;

   void setEnumMode(int var1) throws InvalidSettingValueException;

   int getEnumMode() throws CantReadSettingException;

   void setDisplayMode(int var1);

   int getDisplayMode() throws CantReadSettingException;

   void setFOPMode(boolean var1);

   boolean getFOPMode() throws CantReadSettingException;

   void setEKSLanguage(String var1);

   String getEKSLanguage() throws CantReadSettingException;

   String getLanguageISO() throws CantReadSettingException;

   String getLanguageCode() throws CantReadSettingException;

   void setVariableLanguage(EDPVariableLanguage var1);

   EDPVariableLanguage getVariableLanguage() throws CantReadSettingException;

   void setLockBehavior(EDPLockBehavior var1);

   EDPLockBehavior getLockBehavior() throws CantReadSettingException;

   void setSessionTag(String var1);

   String getSessionTag();

   void setFlag(int var1, boolean var2);

   boolean isFlagSet(int var1) throws CantReadSettingException;

   /** @deprecated */
   void setCharSet(int var1) throws InvalidSettingValueException;

   int getCharSet() throws CantReadSettingException;

   String getOneTimePWD() throws CantReadSettingException;

   String getOneTimePWD(String var1, boolean var2) throws CantReadSettingException;

   String getNewVersionString() throws CantReadSettingException;

   String getDate() throws CantReadSettingException;

   String getDate(int var1) throws CantReadSettingException, InvalidSettingValueException;

   String getDBClientID() throws CantReadSettingException;

   int executeShell(String var1) throws CantExecuteShellException;

   int executeShell(String var1, boolean var2) throws CantExecuteShellException;

   void enableNotes(boolean var1);

   boolean notesEnabled() throws CantReadSettingException;

   void enableTextMessages(boolean var1);

   boolean textMessagesEnabled() throws CantReadSettingException;

   void enableLongLockMessages(boolean var1);

   boolean longLockMessagesEnabled() throws CantReadSettingException;

   void setUpdateMode(String var1) throws InvalidSettingValueException;

   String getUpdateMode() throws CantReadSettingException;

   void setStoreRowMode(EDPStoreRowMode var1) throws CantChangeSettingException;

   EDPStoreRowMode getStoreRowMode() throws CantReadSettingException;

   void setMessageContext(String var1) throws CantChangeSettingException;

   String getMessageContext() throws CantReadSettingException;

   EDPSessionOptions getSessionOptions() throws CantReadSettingException;

   void setSessionOptions(EDPSessionOptions var1) throws InvalidSettingValueException;

   void setSessionOption(String var1, String var2);

   void setSessionOption(EDPSessionOption var1, String var2);

   String getSessionOption(String var1) throws CantReadSettingException;

   String getSessionOption(EDPSessionOption var1) throws CantReadSettingException;

   String getSessionState(EDPSessionState var1) throws CantReadSettingException;

   Map<String, String> getAllSessionOptions() throws CantReadSettingException;

   boolean loggingOn(String var1);

   boolean loggingOn(Writer var1);

   boolean loggingOn(EDPLogger var1);

   void loggingOff();

   void setDataSetSize(int var1);

   int getDataSetSize();

   void setConnectTimeout(int var1);

   int getConnectTimeout();

   void reuseTID(boolean var1);
}
