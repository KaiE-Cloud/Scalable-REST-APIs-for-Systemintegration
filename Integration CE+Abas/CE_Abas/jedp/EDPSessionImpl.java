package de.abas.ceks.jedp;

import de.abas.bootstrap.lang.ProcessEnv;
import de.abas.ceks.jedp.log.EDPLogger;
import de.abas.ceks.jedp.log.EDPLoggerEvent;
import de.abas.ceks.jedp.log.JavaLoggingEDPLogger;
import de.abas.ceks.jedp.log.SysErrEDPLogger;
import de.abas.ceks.jedp.log.SysOutEDPLogger;
import de.abas.ceks.jedp.log.WriterEDPLogger;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

class EDPSessionImpl implements EDPSession, Cloneable {
   static final int CHARSET_DEFAULT = -1;
   private static final double minEditorAPIVersion = 2.2D;
   private double clientVersion;
   private int charset;
   private int dataSetSize = 50;
   boolean reuseTID = false;
   int currMaxTID = 1;
   private int connectTimeout = 60000;
   private static final String HOMESRC = System.getenv("HOMESRC");
   private static final String envProvider = System.getProperty("de.abas.bootstrap.lang.ProcessEnvProvider");
   private static final String systemLogger = System.getProperty("de.abas.ceks.jedp.systemLogger");
   private EDPConnection connection;
   private String tid = "0";
   private final EDPResultSetImpl result = new EDPResultSetImpl(this);
   private boolean cloneSupported = true;
   private EDPConnectionProperties sessionConnectionProperties;
   private EDPCredentialsProvider sessionCredentialsProvider;
   private boolean sessionIsWebLogin;
   private boolean sessionIsLoggedIn = false;
   private String sessionTag = null;
   private static final Pattern EPI_CMD_SEP = Pattern.compile("[ ]+");
   private static final String PATESTFLAGGEN = "PATESTFLAGGEN";
   private static final String LOCKTYPE_APP = "APP";
   private static final String LOCKTYPE_STRING = "STRING";
   private static final String LOCKMODE_UNLOCK = "UNLOCK";
   private EDPLogger log;
   private final EDPLogger systemLog;
   private StackTraceElement[] creationStack;

   EDPSessionImpl(double apiVersion, int charset, String defaultSessionTag) {
      this.clientVersion = apiVersion;
      if (charset == -1 && this.clientVersion >= 3.1D) {
         this.charset = 8;
      } else {
         this.charset = charset;
      }

      if (HOMESRC != null && HOMESRC.length() > 0) {
         this.creationStack = Thread.currentThread().getStackTrace();
      }

      this.sessionTag = defaultSessionTag;
      this.systemLog = this.getSystemLogger();
   }

   public Object clone() throws CloneNotSupportedException {
      String sessionUsername = "";
      String sessionPasswort = "";
      if (this.sessionCredentialsProvider != null) {
         sessionUsername = this.sessionCredentialsProvider.getUserName();
      }

      String oneTimePWD = null;
      if (this.clientVersion >= 3.11D && !this.sessionIsWebLogin) {
         try {
            oneTimePWD = this.getOneTimePWD();
         } catch (CantReadSettingException var5) {
            throw new CloneNotSupportedException("Can't get OneTimePasswd: " + var5.getMessage());
         }
      }

      if (oneTimePWD != null) {
         sessionPasswort = oneTimePWD;
      } else if (this.sessionCredentialsProvider != null) {
         sessionPasswort = this.sessionCredentialsProvider.getPassword();
      }

      return this.doClone(sessionUsername, sessionPasswort, this.sessionIsWebLogin);
   }

   public EDPSession cloneWebUser(String username, String password) throws CloneNotSupportedException {
      return this.doClone(username, password, true);
   }

   private EDPSession doClone(String username, String password, boolean isWebLogin) throws CloneNotSupportedException {
      if (this.isConnected() && !this.cloneSupported) {
         throw new CloneNotSupportedException("clone with stream connection is invalid");
      } else {
         EDPSessionImpl newSession = (EDPSessionImpl)EDPFactory.createEDPSession(this.clientVersion, this.charset);
         this.result.copyListeners(newSession.result);
         newSession.reuseTID(this.reuseTID);
         newSession.setDataSetSize(this.getDataSetSize());
         if (this.isConnected()) {
            if (this.sessionConnectionProperties == null) {
               throw new IllegalStateException("Plausibilität: isConnected() == true && sessionConnectionProperties == null!");
            }

            try {
               newSession.beginSession(this.sessionConnectionProperties, new DefaultEDPCredentialsProvider(username, password, isWebLogin));
            } catch (CantBeginSessionException var8) {
               throw new CloneNotSupportedException(var8.getMessage());
            }

            try {
               newSession.setSessionOptions(this.getSessionOptions());
            } catch (CantReadSettingException var6) {
               newSession.endSession();
               throw new CloneNotSupportedException("Can't read setting: " + var6.getMessage());
            } catch (InvalidSettingValueException var7) {
               newSession.endSession();
               throw new CloneNotSupportedException("Can't change setting: " + var7.getMessage());
            }
         }

         return newSession;
      }
   }

   public void beginSession(EDPConnectionProperties connectionProperties, EDPCredentialsProvider credentialsProvider) throws CantBeginSessionException {
      if (connectionProperties == null) {
         throw new IllegalArgumentException("connectionProperties null!");
      } else if (credentialsProvider == null) {
         throw new IllegalArgumentException("credentialsProvider null!");
      } else {
         if (connectionProperties.isRemote()) {
            this.doBeginSession(connectionProperties, credentialsProvider);
         } else {
            this.doBeginSessionLocal(connectionProperties, credentialsProvider);
         }

      }
   }

   public void beginSession(String host, int port, String mandant, String passwort, String appName) throws CantBeginSessionException {
      this.doBeginSession(host, port, mandant, "", passwort, false, appName, false);
   }

   /** @deprecated */
   public void beginSession(String host, int port, String mandant, String passwort, String appName, boolean readOnly) throws CantBeginSessionException {
      this.beginSession(host, port, mandant, passwort, appName);
   }

   public void beginSessionUser(String host, int port, String mandant, String username, String passwort, String appName) throws CantBeginSessionException {
      this.doBeginSession(host, port, mandant, username, passwort, false, appName, false);
   }

   public void beginSessionWebUser(String host, int port, String mandant, String username, String passwort, String appName) throws CantBeginSessionException {
      this.beginSessionWebUser(host, port, mandant, username, passwort, false, appName);
   }

   public void beginSessionWebUser(String host, int port, String mandant, String username, String passwort, boolean forceLicence, String appName) throws CantBeginSessionException {
      this.doBeginSession(host, port, mandant, username, passwort, forceLicence, appName, true);
   }

   void doBeginSession(String host, int port, String mandant, String username, String passwort, boolean forceLicence, String appName, boolean webUser) throws CantBeginSessionException {
      this.doBeginSession(new EDPConnectionProperties(host, port, mandant, appName), new DefaultEDPCredentialsProvider(username, passwort, webUser, forceLicence));
   }

   void doBeginSession(EDPConnectionProperties connectionProperties, EDPCredentialsProvider credentialsProvider) throws CantBeginSessionException {
      EDPSessionImpl.LoginType loginType;
      if ("1".equals(System.getProperty("de.abas.ceks.jedp.impl.nio"))) {
         loginType = this.connect(new RemoteNIOEDPConnectionImpl(connectionProperties.getHost(), connectionProperties.getPort(), this.getConnectTimeout()), connectionProperties);
      } else {
         loginType = this.connect(new RemoteEDPConnectionImpl(connectionProperties.getHost(), connectionProperties.getPort(), this.getConnectTimeout()), connectionProperties);
      }

      this.processInitialLogin(loginType, connectionProperties, credentialsProvider);
   }

   public void beginSession(OutputStream outStream, InputStream inStream, String mandant, String passwort, String appName) throws CantBeginSessionException {
      this.cloneSupported = false;
      this.doBeginSession(outStream, inStream, mandant, "", passwort, appName, false);
   }

   /** @deprecated */
   public void beginSession(OutputStream outStream, InputStream inStream, String mandant, String passwort, String appName, boolean readOnly) throws CantBeginSessionException {
      this.cloneSupported = false;
      this.doBeginSession(outStream, inStream, mandant, "", passwort, appName, false);
   }

   private void doBeginSession(OutputStream outStream, InputStream inStream, String mandant, String username, String passwort, String appName, boolean isWebLogin) throws CantBeginSessionException {
      this.doBeginSession(outStream, inStream, new EDPConnectionProperties(mandant, appName), new DefaultEDPCredentialsProvider(username, passwort, isWebLogin));
   }

   private void doBeginSession(OutputStream outStream, InputStream inStream, EDPConnectionProperties connectionProperties, EDPCredentialsProvider credentialsProvider) throws CantBeginSessionException {
      EDPSessionImpl.LoginType loginType = this.connect(new LocalEDPConnectionImpl(outStream, inStream), connectionProperties);
      this.processInitialLogin(loginType, connectionProperties, credentialsProvider);
   }

   public Process beginSessionLocal(String mandant, String passwort, String appName) throws CantBeginSessionException {
      return this.doBeginSessionLocal(new EDPConnectionProperties(mandant, appName), new DefaultEDPCredentialsProvider(passwort));
   }

   public Process beginSessionLocalWebUser(String mandant, String username, String passwort, String appName) throws CantBeginSessionException {
      return this.doBeginSessionLocal(new EDPConnectionProperties(mandant, appName), new DefaultEDPCredentialsProvider(username, passwort, true));
   }

   private Process doBeginSessionLocal(EDPConnectionProperties connectionProperties, EDPCredentialsProvider credentialsProvider) throws CantBeginSessionException {
      Process process = this.startLocalServer();
      EDPSessionImpl.LoginType loginType = this.connect(new LocalEDPConnectionImpl(process), connectionProperties);
      this.processInitialLogin(loginType, connectionProperties, credentialsProvider);
      return process;
   }

   private EDPSessionImpl.LoginType connect(EDPConnection connection, EDPConnectionProperties connectionProperties) throws CantBeginSessionException {
      this.sessionConnectionProperties = connectionProperties != null ? connectionProperties : new EDPConnectionProperties((String)null, (String)null);
      if (this.charset != -1) {
         try {
            connection.setEncoding(this.charset2encname(this.charset));
         } catch (UnsupportedEncodingException var4) {
            throw new CantBeginSessionException(var4);
         }
      }

      try {
         connection.connect();
         if (this.isLogEnabled()) {
            this.doLog(EDPLoggerEvent.Type.CONNECT, connection);
         }
      } catch (IOException var5) {
         throw new CantBeginSessionException(var5);
      }

      EDPSessionImpl.LoginType loginType = this.readInitialServerMessage(connection);
      this.connection = connection;
      return loginType;
   }

   private void processInitialLogin(EDPSessionImpl.LoginType loginType, EDPConnectionProperties connectionProperties, EDPCredentialsProvider credentialsProvider) throws CantBeginSessionException {
      this.prepareConnectionForLogin(loginType, connectionProperties.getMandant());
      this.processEDPLogin(loginType, credentialsProvider);
   }

   private void setServerEncoding() throws CantBeginSessionException {
      if (this.charset != -1) {
         try {
            this.setSessionOption("CHARSET", this.charset2edpname(this.charset));
         } catch (UnsupportedEncodingException var2) {
            throw new CantBeginSessionException(var2);
         } catch (EDPRuntimeException var3) {
            throw new CantBeginSessionException(var3);
         }
      }

   }

   private void prepareConnectionForLogin(EDPSessionImpl.LoginType loginType, String mandant) throws CantBeginSessionException {
      if (loginType.kannInitialSET) {
         this.setServerEncoding();
      }

      if (loginType.withCHM) {
         try {
            this.result.processCommand(this.tid, EDPCmdBuilder.buildCHM(this.tid, mandant));
         } catch (ConnectionLostException var4) {
            throw new CantBeginSessionException(var4);
         } catch (NegativeAcknowledgeException var5) {
            throw new CantBeginSessionException(var5);
         }

         if (!loginType.kannInitialSET) {
            this.setServerEncoding();
         }
      }

   }

   private Process startLocalServer() throws CantBeginSessionException {
      try {
         return this.prepareForExecution(new ProcessBuilder(new String[0])).redirectErrorStream(true).start();
      } catch (IOException var2) {
         throw new CantBeginSessionException("Can't start EDP server", var2);
      }
   }

   private ProcessBuilder prepareForExecution(ProcessBuilder pb) {
      if (envProvider != null) {
         ProcessEnv.modifyEnv(pb.environment());
      }

      StringBuilder cmdStr = new StringBuilder(50);
      String epiProg = System.getProperty("de.abas.ceks.jedp.epiprog");
      if (epiProg == null) {
         boolean isUpdateRunning = "1".equals(pb.environment().get("UPDATERUNNING"));
         epiProg = isUpdateRunning ? "epid" : "epi";
      }

      cmdStr.append(epiProg);
      String envFlags = (String)pb.environment().get("PATESTFLAGGEN");
      if (envFlags != null) {
         cmdStr.append(' ').append(envFlags);
      }

      if (envProvider == null) {
         String propertyFlags = System.getProperty("PATESTFLAGGEN");
         if (propertyFlags != null) {
            cmdStr.append(' ').append(propertyFlags);
         }
      }

      String[] cmdArray = EPI_CMD_SEP.split(cmdStr.toString().trim());
      List<String> cmd = new ArrayList();

      for(int i = 0; i < cmdArray.length; ++i) {
         if (cmdArray[i].length() > 0) {
            cmd.add(cmdArray[i]);
         }
      }

      return pb.command(cmd);
   }

   private void processEDPLogin(EDPSessionImpl.LoginType loginType, EDPCredentialsProvider credentialsProvider) throws CantLoginException {
      this.sessionCredentialsProvider = credentialsProvider;
      String username = credentialsProvider.getUserName();
      if (username == null) {
         username = "";
      }

      String passwort = credentialsProvider.getPassword();
      if (passwort == null) {
         passwort = "";
      }

      String appName = this.sessionConnectionProperties.getAppName();
      if (appName == null) {
         appName = "";
      }

      String mandant = loginType == EDPSessionImpl.LoginType.MAND_WITH_CHM ? "" : this.sessionConnectionProperties.getMandant();
      if (mandant == null) {
         mandant = "";
      }

      this.sessionIsWebLogin = credentialsProvider.useWebLogin();
      EDPMessageCollector msgColl = new EDPMessageCollector();
      this.pushErrorMessageListener(msgColl);
      String terminalID = null;
      if (!credentialsProvider.forceLicence()) {
         terminalID = this.getTerminalID(username, passwort, this.sessionConnectionProperties.isRemote());
      }

      try {
         String msg;
         try {
            CharSequence cmd4Lgn = EDPCmdBuilder.buildLGN(this.tid, mandant, username, passwort, String.valueOf(this.clientVersion), this.getLocalHostName(), this.getLocalIPAddr(), appName, terminalID, this.sessionIsWebLogin);
            CharSequence cmd4Log = EDPCmdBuilder.buildLGN(this.tid, mandant, username, "*", String.valueOf(this.clientVersion), this.getLocalHostName(), this.getLocalIPAddr(), appName, terminalID, this.sessionIsWebLogin);
            this.result.processCommand(this.tid, cmd4Lgn, cmd4Log, true, (Writer)null);
         } catch (ConnectionLostException var16) {
            msg = var16.getMessage();
            if (msgColl.getMessageCount() > 0) {
               msg = var16.getMessage() + "\n" + msgColl.getAllMessagesText();
            }

            throw new CantLoginException(msg, var16);
         } catch (NegativeAcknowledgeException var17) {
            if (!this.sessionIsLoggedIn) {
               this.disconnect();
            }

            msg = var17.getMessage();
            if (msgColl.getMessageCount() > 0) {
               msg = var17.getMessage() + "\n" + msgColl.getAllMessagesText();
            }

            throw new CantLoginException(msg, var17.getMessageNumber());
         }
      } finally {
         this.popErrorMessageListener();
      }

      this.tid = this.result.getTID();
   }

   void disconnect() {
      if (this.connection != null) {
         this.connection.disconnect();
         this.connection = null;
         if (this.isLogEnabled()) {
            this.doLog(EDPLoggerEvent.Type.DISCONNECT, (Object)null);
         }
      }

   }

   private EDPSessionImpl.LoginType readInitialServerMessage(EDPConnection connection) throws CantBeginSessionException {
      EDPDataFields data = null;

      try {
         data = this.result.getLine(connection);
      } catch (ConnectionLostException var5) {
         throw new CantBeginSessionException(var5);
      }

      if (!EDPReceiveCommands.S.name().equals(data.getCommand())) {
         this.disconnect();
         throw new CantBeginSessionException("Unexpected Server Answer: " + data);
      } else {
         String MsgCat = data.getField(2);
         if (MsgCat.equals("VERSION")) {
            int loginVersion = Integer.parseInt(data.getField(1));
            return (double)loginVersion >= 2.1D ? EDPSessionImpl.LoginType.MAND_WITH_CHM2 : EDPSessionImpl.LoginType.MAND_WITH_CHM;
         } else {
            return EDPSessionImpl.LoginType.MAND_WITH_LGN;
         }
      }
   }

   public void endSession() {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildEND(this.tid));
      } catch (NegativeAcknowledgeException var2) {
      } catch (ConnectionLostException var3) {
      }

      this.disconnect();
      this.tid = "0";
   }

   public void loginUser(EDPCredentialsProvider credentialsProvider) throws CantLoginException {
      this.processEDPLogin((EDPSessionImpl.LoginType)null, credentialsProvider);
   }

   public void loginWebUser(String username, String passwort) throws CantLoginException {
      this.loginUser(new DefaultEDPCredentialsProvider(username, passwort, true, false));
   }

   /** @deprecated */
   public void loginWebUser(EDPCredentialsProvider credentialsProvider) throws CantLoginException {
      this.processEDPLogin((EDPSessionImpl.LoginType)null, credentialsProvider);
   }

   public boolean isConnected() {
      return this.connection != null && this.connection.isConnected();
   }

   public boolean isWebUserSession() {
      return this.sessionIsWebLogin;
   }

   public boolean isLocalSession() {
      if (this.sessionConnectionProperties == null) {
         return false;
      } else {
         return !this.sessionConnectionProperties.isRemote();
      }
   }

   public boolean isRemoteSession() {
      return this.sessionConnectionProperties == null ? false : this.sessionConnectionProperties.isRemote();
   }

   public void startTransaction() throws TransactionException {
      this.doTransaction("START");
   }

   public void commitTransaction() throws TransactionException {
      this.doTransaction("COMMIT");
   }

   public void abortTransaction() throws TransactionException {
      this.doTransaction("ABORT");
   }

   private void doTransaction(String action) throws TransactionException {
      try {
         this.result.processCommand("0", EDPCmdBuilder.buildTA("0", action));
      } catch (NegativeAcknowledgeException var3) {
         throw new TransactionException(var3);
      }
   }

   public void setAppLock(String lockName, EDPLockBehavior lockBehavior) throws LockException {
      this.doLock("APP", lockName, "", lockBehavior.toString());
   }

   public void setAppLock(String lockName) throws LockException {
      this.setAppLock(lockName, new EDPLockBehavior(0));
   }

   public void releaseAppLock(String lockName) throws LockException {
      this.doLock("APP", lockName, "UNLOCK", (String)null);
   }

   public void setStringLock(String lockName, String lockMode, EDPLockBehavior lockBehavior) throws LockException {
      this.doLock("STRING", lockName, lockMode, lockBehavior.toString());
   }

   public void setStringLock(String lockName) throws LockException {
      this.setStringLock(lockName, "EXCLUSIVE", new EDPLockBehavior(0));
   }

   public void releaseStringLock(String lockName) throws LockException {
      this.doLock("STRING", lockName, "UNLOCK", (String)null);
   }

   private void doLock(String lockType, String lockName, String lockMode, String lockBehaviorStr) throws LockException {
      try {
         this.result.processCommand("0", EDPCmdBuilder.buildLCK("0", lockType, lockName, lockMode, lockBehaviorStr));
      } catch (NegativeAcknowledgeException var6) {
         throw new LockException(var6);
      }
   }

   public void breakOperation() {
      this.result.sendAsyncCommand(EDPCmdBuilder.buildBRQ("0"));
   }

   public EDPQuery createQuery() {
      EDPQueryImpl query;
      if (this.reuseTID) {
         ++this.currMaxTID;
         query = new EDPQueryImpl(this, String.valueOf(this.currMaxTID), this.dataSetSize);
      } else {
         query = new EDPQueryImpl(this, this.dataSetSize);
      }

      this.result.copyListeners(query.getResultSet());
      return query;
   }

   public EDPEditor createEditor() {
      if (this.clientVersion < 2.2D) {
         throw new EDPRuntimeException("Client version " + Double.toString(this.clientVersion) + " too small for Editors. Minimum: " + Double.toString(2.2D));
      } else {
         return this.createEditorImpl();
      }
   }

   EDPEditorImpl createEditorImpl() {
      EDPEditorImpl editor;
      if (this.reuseTID) {
         ++this.currMaxTID;
         editor = new EDPEditorImpl(this, String.valueOf(this.currMaxTID));
      } else {
         editor = new EDPEditorImpl(this);
      }

      this.result.copyListeners(editor.getResultSet());
      return editor;
   }

   public double getClientEDPVersion() {
      return this.clientVersion;
   }

   public String getEDPVersion() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.EDPVERSION);
   }

   /** @deprecated */
   public String getEKSVersion() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.EKSVERSION);
   }

   public String getABASVersion() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.ABASVERSION);
   }

   public String getABASVersionNumber() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.ABASVERSNUM);
   }

   public String getMandantName() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.MANDANT);
   }

   public String getMandantID() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.MANDNAME);
   }

   public String getMandantDir() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.MANDDIR);
   }

   public String getMandantDirUNC() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.MANDDIRUNC);
   }

   public String getHomeDir() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.HOMEDIR);
   }

   public String getHomeDirUNC() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.HOMEDIRUNC);
   }

   public String getPasswordRef() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.PWDREF);
   }

   public String getGUIDDESrvName() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.GUIDDESRVNAME);
   }

   public String getServerPID() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.SERVERPID);
   }

   public boolean isMaintMode() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getSessionState(EDPSessionState.MAINTMODE));
   }

   public void setVerwMode(int mode) throws InvalidSettingValueException {
      String verwModeStr;
      if (mode == 1) {
         verwModeStr = "REF";
      } else if (mode == 0) {
         verwModeStr = "EXT";
      } else if (mode == 2) {
         verwModeStr = "NUM";
      } else {
         if (mode != 3) {
            throw new InvalidSettingValueException("setVerwMode: " + mode);
         }

         verwModeStr = "SW";
      }

      this.setSessionOption(EDPSessionOption.VERWMODE, verwModeStr);
   }

   public int getVerwMode() throws CantReadSettingException {
      return this.getVerwMode(this.getSessionOption(EDPSessionOption.VERWMODE));
   }

   private int getVerwMode(String verwModeStr) {
      if (verwModeStr.equals("REF")) {
         return 1;
      } else if (verwModeStr.equals("NUM")) {
         return 2;
      } else {
         return verwModeStr.equals("SW") ? 3 : 0;
      }
   }

   public void setDecimalPoint(int decPoint) throws InvalidSettingValueException {
      String decPointStr;
      if (decPoint == 1) {
         decPointStr = "COMMA";
      } else {
         if (decPoint != 0) {
            throw new InvalidSettingValueException("setDecimalPoint: " + decPoint);
         }

         decPointStr = "PERIOD";
      }

      this.setSessionOption(EDPSessionOption.DECIMALPOINT, decPointStr);
   }

   public int getDecimalPoint() throws CantReadSettingException {
      return this.getDecimalPoint(this.getSessionOption(EDPSessionOption.DECIMALPOINT));
   }

   private int getDecimalPoint(String decPointStr) {
      return decPointStr.equals("COMMA") ? 1 : 0;
   }

   public void setDateMode(int mode) throws InvalidSettingValueException {
      this.setSessionOption(EDPSessionOption.DATEMODE, this.dateMode2String(mode));
   }

   public int getDateMode() throws CantReadSettingException {
      return this.getDateMode(this.getSessionOption(EDPSessionOption.DATEMODE));
   }

   private int getDateMode(String dateModeStr) {
      if (dateModeStr.equals("EKS4")) {
         return 1;
      } else {
         return dateModeStr.equals("SORT") ? 2 : 0;
      }
   }

   public void setFTMode(EDPFTextMode mode) throws InvalidSettingValueException {
      this.setSessionOption(EDPSessionOption.FTMODE, mode.toServerString());
   }

   public EDPFTextMode getFTMode() throws CantReadSettingException {
      String ftModeStr = this.getSessionOption(EDPSessionOption.FTMODE);
      return new EDPFTextMode(ftModeStr);
   }

   public void setLineBreak(int mode) throws InvalidSettingValueException {
      String lineBreakStr;
      if (mode == 0) {
         lineBreakStr = "LF";
      } else {
         if (mode != 1) {
            throw new InvalidSettingValueException("setLineBreak: " + mode);
         }

         lineBreakStr = "CRLF";
      }

      this.setSessionOption(EDPSessionOption.LINEBREAK, lineBreakStr);
   }

   public int getLineBreak() throws CantReadSettingException {
      return this.string2LineBreak(this.getSessionOption(EDPSessionOption.LINEBREAK));
   }

   private int string2LineBreak(String lineBreakStr) {
      return lineBreakStr.equals("CRLF") ? 1 : 0;
   }

   public void setTrimValues(boolean trim) {
      this.setSessionOption(EDPSessionOption.TRIMVALUES, EDPTools.boolean2Token(trim));
   }

   public boolean isTrimValues() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getSessionOption(EDPSessionOption.TRIMVALUES));
   }

   public void setTruncateTextValues(boolean truncate) {
      this.setSessionOption(EDPSessionOption.TRUNCTEXT, EDPTools.boolean2Token(truncate));
   }

   public boolean isTruncateTextValues() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getSessionOption(EDPSessionOption.TRUNCTEXT));
   }

   public boolean isAutoRound() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getSessionOption(EDPSessionOption.AUTOROUND));
   }

   public void setAutoRound(boolean round) throws CantChangeSettingException {
      this.setSessionOption(EDPSessionOption.AUTOROUND, EDPTools.boolean2Token(round));
   }

   public void setNumberMode(int mode) throws InvalidSettingValueException {
      String numModeStr;
      if (mode == 0) {
         numModeStr = "EKS";
      } else if (mode == 1) {
         numModeStr = "RAW";
      } else {
         if (mode != 2) {
            throw new InvalidSettingValueException("setNumberMode: " + mode);
         }

         numModeStr = "EXT";
      }

      this.setSessionOption(EDPSessionOption.NUMMODE, numModeStr);
   }

   public int getNumberMode() throws CantReadSettingException {
      return this.getNumberMode(this.getSessionOption(EDPSessionOption.NUMMODE));
   }

   private int getNumberMode(String numModeStr) {
      return numModeStr.equals("RAW") ? 1 : (numModeStr.equals("EXT") ? 2 : 0);
   }

   public void setBoolMode(int mode) throws InvalidSettingValueException {
      String boolModeStr;
      if (mode == 0) {
         boolModeStr = "EKS";
      } else {
         if (mode != 1) {
            throw new InvalidSettingValueException("setBoolMode: " + mode);
         }

         boolModeStr = "NUM";
      }

      this.setSessionOption(EDPSessionOption.BOOLMODE, boolModeStr);
   }

   public int getBoolMode() throws CantReadSettingException {
      return this.getBoolMode(this.getSessionOption(EDPSessionOption.BOOLMODE));
   }

   private int getBoolMode(String boolModeStr) {
      return boolModeStr.equals("NUM") ? 1 : 0;
   }

   public void setEnumMode(int mode) throws InvalidSettingValueException {
      String enumModeStr;
      if (mode == 0) {
         enumModeStr = "TEXT";
      } else if (mode == 1) {
         enumModeStr = "CODE";
      } else {
         if (mode != 2) {
            throw new InvalidSettingValueException("setEnumMode: " + mode);
         }

         enumModeStr = "BRIEFDESC";
      }

      this.setSessionOption(EDPSessionOption.ENUMMODE, enumModeStr);
   }

   public int getEnumMode() throws CantReadSettingException {
      return this.getEnumMode(this.getSessionOption(EDPSessionOption.ENUMMODE));
   }

   private int getEnumMode(String enumModeStr) {
      return enumModeStr.equals("CODE") ? 1 : (enumModeStr.equals("BRIEFDESC") ? 2 : 0);
   }

   private int str2DisplayMode(String displayModeStr) {
      return displayModeStr.equals("OPERATING") ? 0 : (displayModeStr.equals("OUTPUT") ? 1 : 2);
   }

   public int getDisplayMode() throws CantReadSettingException {
      return this.str2DisplayMode(this.getSessionOption(EDPSessionOption.DISPLAYMODE));
   }

   private String displayMode2Str(int mode) {
      return mode == 1 ? "OUTPUT" : (mode == 2 ? "UNIVERSAL" : "OPERATING");
   }

   public void setDisplayMode(int mode) {
      this.setSessionOption("DISPLAYMODE", this.displayMode2Str(mode));
   }

   public void setFOPMode(boolean fopMode) {
      this.setSessionOption(EDPSessionOption.FOPMODE, EDPTools.boolean2Token(fopMode));
   }

   public boolean getFOPMode() throws CantReadSettingException {
      return EDPTools.token2Boolean(this.getSessionOption(EDPSessionOption.FOPMODE));
   }

   public void setEKSLanguage(String lang) {
      this.setSessionOption(EDPSessionOption.LANG, lang);
   }

   public String getEKSLanguage() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.LANG);
   }

   public String getLanguageISO() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.LANGISO);
   }

   public String getLanguageCode() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.LANGCODE);
   }

   public void setVariableLanguage(EDPVariableLanguage lang) {
      this.setSessionOption(EDPSessionOption.VARLANG, lang.getLangCode());
   }

   public EDPVariableLanguage getVariableLanguage() throws CantReadSettingException {
      return EDPVariableLanguage.forLangCode(this.getSessionOption(EDPSessionOption.VARLANG));
   }

   public String getWebUser() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.WEBUSER);
   }

   public String getOperatorCode() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.OPERATORCODE);
   }

   public void setLockBehavior(EDPLockBehavior behavior) {
      this.setSessionOption(EDPSessionOption.LOCKBEHAVIOR, behavior.toString());
   }

   public EDPLockBehavior getLockBehavior() throws CantReadSettingException {
      return new EDPLockBehavior(this.getSessionOption(EDPSessionOption.LOCKBEHAVIOR));
   }

   public void setSessionTag(String tag) {
      this.sessionTag = tag;
   }

   public String getSessionTag() {
      return this.sessionTag;
   }

   public void setFlag(int flag, boolean state) {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildSET(this.tid, "TESTFLAG", String.valueOf(flag), EDPTools.boolean2Token(state)));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantChangeSettingError(var4);
      }

      this.tid = this.result.getTID();
   }

   public boolean isFlagSet(int flag) throws CantReadSettingException {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildSHO(this.tid, "TESTFLAG", String.valueOf(flag), false));
      } catch (NegativeAcknowledgeException var3) {
         throw new CantReadSettingException(var3);
      }

      if (!this.result.moveNext()) {
         throw new CantReadSettingException("moveNext: No Data");
      } else {
         this.tid = this.result.getTID();
         return EDPTools.token2Boolean(this.result.getFieldVal(3));
      }
   }

   /** @deprecated */
   public void setCharSet(int mode) throws InvalidSettingValueException {
      String charSetStr;
      if (mode == 0) {
         charSetStr = "EKS";
      } else if (mode == 1) {
         charSetStr = "ISO8859";
      } else {
         if (mode != 2) {
            throw new InvalidSettingValueException("setCharSet: " + String.valueOf(mode));
         }

         charSetStr = "ANSI";
      }

      this.setSessionOption("CHARSET", charSetStr);
   }

   /** @deprecated */
   public int getCharSet() throws CantReadSettingException {
      String charSetStr = this.getSessionOption("CHARSET");
      if (!charSetStr.equals("ISO8859") && !charSetStr.equals("ISO8859-1")) {
         if (charSetStr.equals("ISO8859-5")) {
            return 5;
         } else if (charSetStr.equals("ISO8859-9")) {
            return 9;
         } else if (charSetStr.equals("ANSI")) {
            return 2;
         } else {
            return charSetStr.equals("UTF-8") ? 8 : 0;
         }
      } else {
         return 1;
      }
   }

   public String getOneTimePWD() throws CantReadSettingException {
      return this.getSessionOption("ONETIMEPWD");
   }

   public String getOneTimePWD(String forUser, boolean webUser) throws CantReadSettingException {
      try {
         this.setSessionOption(webUser ? "OTPWWEBUSER" : "OTPWUSER", forUser);
      } catch (CantChangeSettingError var4) {
         throw new CantReadSettingException(var4);
      }

      return this.getSessionOption("ONETIMEPWD");
   }

   public String getNewVersionString() throws CantReadSettingException {
      return this.getSessionOption("NEWVERSSTR");
   }

   public String getDate() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.DATE);
   }

   public String getDate(int dateMode) throws CantReadSettingException, InvalidSettingValueException {
      return this.getSessionOption(EDPSessionState.DATE + "(" + this.dateMode2String(dateMode) + ")");
   }

   public String getDBClientID() throws CantReadSettingException {
      return this.getSessionState(EDPSessionState.DBCLIENTID);
   }

   public int executeShell(String cmd) throws CantExecuteShellException {
      return this.executeShell(cmd, false);
   }

   public int executeShell(String cmd, boolean passDownPWD) throws CantExecuteShellException {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildXSH(this.tid, cmd, passDownPWD, false));
      } catch (NegativeAcknowledgeException var5) {
         throw new CantExecuteShellException(var5);
      }

      if (!this.result.moveNext()) {
         throw new CantExecuteShellException("moveNext: No Data");
      } else {
         this.tid = this.result.getTID();

         try {
            return Integer.parseInt(this.result.getFieldVal(1));
         } catch (NumberFormatException var4) {
            throw new CantExecuteShellException("invalid shell exit status: " + this.result.getFieldVal(1));
         }
      }
   }

   public String getSessionOption(String optionName) throws CantReadSettingException {
      if (optionName != null && !optionName.equals("")) {
         if (!this.reuseTID) {
            this.tid = "0";
         }

         try {
            this.result.processCommand(this.tid, EDPCmdBuilder.buildSHO(this.tid, optionName, false));
         } catch (NegativeAcknowledgeException var3) {
            throw new CantReadSettingException(var3);
         }

         if (!this.result.moveNext()) {
            throw new CantReadSettingException("moveNext(SHO): No Data");
         } else {
            this.tid = this.result.getTID();
            return this.result.getFieldVal(2);
         }
      } else {
         throw new CantReadSettingException("optionName is missing");
      }
   }

   public String getSessionOption(EDPSessionOption option) throws CantReadSettingException {
      return this.getSessionOption(option.name());
   }

   public String getSessionState(EDPSessionState state) throws CantReadSettingException {
      return this.getSessionOption(state.name());
   }

   public Map<String, String> getAllSessionOptions() throws CantReadSettingException {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildSHO(this.tid, "", false));
      } catch (NegativeAcknowledgeException var2) {
         throw new CantReadSettingException(var2);
      }

      HashMap sessionOptions = new HashMap();

      while(this.result.moveNext()) {
         sessionOptions.put(this.result.getFieldVal(1), this.result.getFieldVal(2));
      }

      this.tid = this.result.getTID();
      return sessionOptions;
   }

   public void enableNotes(boolean enable) {
      this.setSessionOption(EDPSessionOption.SHOWNOTES, String.valueOf(enable));
   }

   public boolean notesEnabled() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.SHOWNOTES).equals("1");
   }

   public void enableTextMessages(boolean enable) {
      this.setSessionOption(EDPSessionOption.SHOWTEXT, String.valueOf(enable));
   }

   public boolean textMessagesEnabled() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.SHOWTEXT).equals("1");
   }

   public void enableLongLockMessages(boolean longMessages) {
      this.setSessionOption(EDPSessionOption.LONGLOCKMSG, String.valueOf(longMessages));
   }

   public boolean longLockMessagesEnabled() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.LONGLOCKMSG).equals("1");
   }

   public String getUpdateMode() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.UPDATEMODE);
   }

   public void setUpdateMode(String updateMode) throws InvalidSettingValueException {
      this.setSessionOption(EDPSessionOption.UPDATEMODE, updateMode);
   }

   public EDPStoreRowMode getStoreRowMode() throws CantReadSettingException {
      return EDPStoreRowMode.forModeStr(this.getSessionOption(EDPSessionOption.STOREROWMODE));
   }

   public void setStoreRowMode(EDPStoreRowMode mode) {
      this.setSessionOption(EDPSessionOption.STOREROWMODE, mode.getModeStr());
   }

   public String getMessageContext() throws CantReadSettingException {
      return this.getSessionOption(EDPSessionOption.CONTEXT);
   }

   public void setMessageContext(String context) throws CantChangeSettingException {
      this.result.setMessageContext(context);

      try {
         this.setSessionOption(EDPSessionOption.CONTEXT, context);
      } catch (CantChangeSettingError var3) {
         throw new CantChangeSettingException((NegativeAcknowledgeException)var3.getCause());
      }
   }

   public EDPSessionOptions getSessionOptions() throws CantReadSettingException {
      if (this.isConnected()) {
         int displayMode = this.clientVersion >= 3.24D ? this.getDisplayMode() : 0;
         EDPSessionOptions options = new EDPSessionOptions(displayMode);
         Map<String, String> allOptions = this.getAllSessionOptions();
         options.setBoolMode(this.getBoolMode((String)allOptions.get(EDPSessionOption.BOOLMODE.name())));
         options.setDateMode(this.getDateMode((String)allOptions.get(EDPSessionOption.DATEMODE.name())));
         options.setEnumMode(this.getEnumMode((String)allOptions.get(EDPSessionOption.ENUMMODE.name())));
         options.setRefMode(this.getVerwMode((String)allOptions.get(EDPSessionOption.VERWMODE.name())));
         int numberMode = this.getNumberMode((String)allOptions.get(EDPSessionOption.NUMMODE.name()));
         if (displayMode == 0 || numberMode != 0) {
            options.setNumberMode(numberMode);
         }

         if (displayMode == 0 && numberMode == 0) {
            options.setDecimalPoint(this.getDecimalPoint((String)allOptions.get(EDPSessionOption.DECIMALPOINT.name())));
         }

         options.setFTextMode(new EDPFTextMode((String)allOptions.get(EDPSessionOption.FTMODE.name())));
         options.setLineBreak(this.string2LineBreak((String)allOptions.get(EDPSessionOption.LINEBREAK.name())));
         options.setTrimValues(EDPTools.token2Boolean((String)allOptions.get(EDPSessionOption.TRIMVALUES.name())));
         options.setLockBehavior(new EDPLockBehavior((String)allOptions.get(EDPSessionOption.LOCKBEHAVIOR.name())));
         options.setOperatingLanguage((String)allOptions.get(EDPSessionOption.LANGISO.name()));
         options.setVariableLanguage(EDPVariableLanguage.forLangCode((String)allOptions.get(EDPSessionOption.VARLANG.name())));
         options.setUpdateMode((String)allOptions.get(EDPSessionOption.UPDATEMODE.name()));
         options.enableLongLockMessages(((String)allOptions.get(EDPSessionOption.LONGLOCKMSG.name())).equals("1"));
         options.enableNotes(((String)allOptions.get(EDPSessionOption.SHOWNOTES.name())).equals("1"));
         options.enableTextMessages(((String)allOptions.get(EDPSessionOption.SHOWTEXT.name())).equals("1"));
         return options;
      } else {
         return null;
      }
   }

   public void setSessionOptions(EDPSessionOptions sessionOptions) throws InvalidSettingValueException {
      if (sessionOptions != null) {
         int displayMode = 0;
         if (this.clientVersion >= 3.24D) {
            displayMode = sessionOptions.getDisplayMode();
            this.setDisplayMode(displayMode);
         }

         this.setBoolMode(sessionOptions.getBoolMode());
         this.setDateMode(sessionOptions.getDateMode());
         this.setVerwMode(sessionOptions.getRefMode());
         this.setEnumMode(sessionOptions.getEnumMode());
         int numberMode = sessionOptions.getNumberMode();
         if (displayMode == 0 || numberMode != 0) {
            this.setNumberMode(numberMode);
         }

         if (displayMode == 0 && numberMode == 0) {
            this.setDecimalPoint(sessionOptions.getDecimalPoint());
         }

         if (sessionOptions.getFTextMode() != null) {
            this.setFTMode(sessionOptions.getFTextMode());
         }

         this.setLineBreak(sessionOptions.getLineBreak());
         if (this.clientVersion >= 3.27D) {
            this.setTrimValues(sessionOptions.isTrimValues());
         }

         if (sessionOptions.getLockBehavior() != null) {
            this.setLockBehavior(sessionOptions.getLockBehavior());
         }

         if (sessionOptions.getOperatingLanguage() != null) {
            this.setEKSLanguage(sessionOptions.getOperatingLanguage());
         }

         if (sessionOptions.getVariableLanguage() != null) {
            this.setVariableLanguage(sessionOptions.getVariableLanguage());
         }

         if (sessionOptions.getUpdateMode() != null) {
            this.setUpdateMode(sessionOptions.getUpdateMode());
         }

         this.enableLongLockMessages(sessionOptions.longLockMessagesEnabled());
         this.enableNotes(sessionOptions.notesEnabled());
         this.enableTextMessages(sessionOptions.textMessagesEnabled());
      }

   }

   public void setSessionOption(String optionName, String optionVal) {
      if (!this.reuseTID) {
         this.tid = "0";
      }

      try {
         this.result.processCommand(this.tid, EDPCmdBuilder.buildSET(this.tid, optionName, optionVal));
      } catch (NegativeAcknowledgeException var4) {
         throw new CantChangeSettingError(var4);
      }

      this.tid = this.result.getTID();
   }

   public void setSessionOption(EDPSessionOption option, String optionVal) {
      this.setSessionOption(option.name(), optionVal);
   }

   public void setErrorMessageListener(EDPMessageListener listener) {
      this.result.setErrorMessageListener(listener);
   }

   public EDPMessageListener getErrorMessageListener() {
      return this.result.getErrorMessageListener();
   }

   public void pushErrorMessageListener(EDPMessageListener listener) {
      this.result.pushErrorMessageListener(listener);
   }

   public EDPMessageListener popErrorMessageListener() {
      return this.result.popErrorMessageListener();
   }

   public void resetErrorMessageListener() {
      this.result.resetErrorMessageListener();
   }

   public void setStatusMessageListener(EDPMessageListener listener) {
      this.result.setStatusMessageListener(listener);
   }

   public EDPMessageListener getStatusMessageListener() {
      return this.result.getStatusMessageListener();
   }

   public void pushStatusMessageListener(EDPMessageListener listener) {
      this.result.pushStatusMessageListener(listener);
   }

   public EDPMessageListener popStatusMessageListener() {
      return this.result.popStatusMessageListener();
   }

   public void resetStatusMessageListener() {
      this.result.resetStatusMessageListener();
   }

   public void setTextMessageListener(EDPMessageListener listener) {
      this.result.setTextMessageListener(listener);
   }

   public EDPMessageListener getTextMessageListener() {
      return this.result.getTextMessageListener();
   }

   public void pushTextMessageListener(EDPMessageListener listener) {
      this.result.pushTextMessageListener(listener);
   }

   public EDPMessageListener popTextMessageListener() {
      return this.result.popTextMessageListener();
   }

   public void resetTextMessageListener() {
      this.result.resetTextMessageListener();
   }

   public boolean loggingOn(String logFileName) {
      this.loggingOff();

      try {
         Writer logFileWriter = new FileWriter(logFileName, true);
         return this.loggingOn((Writer)logFileWriter);
      } catch (IOException var3) {
         return false;
      }
   }

   public boolean loggingOn(Writer logWriter) {
      WriterEDPLogger logger = new WriterEDPLogger(logWriter);
      logger.setCloseWhenFinished(true);
      return this.loggingOn((EDPLogger)logger);
   }

   public boolean loggingOn(EDPLogger log) {
      this.loggingOff();
      this.log = log;
      return true;
   }

   public void loggingOff() {
      if (this.log != null) {
         try {
            this.log.flush();
            if (this.log.closeWhenFinished()) {
               this.log.close();
            }
         } catch (IOException var3) {
         }
      }

      this.log = null;
      if (this.systemLog != null) {
         try {
            this.systemLog.flush();
         } catch (IOException var2) {
         }
      }

   }

   private String getTerminalID(String username, String passwort, boolean remote) {
      int sessionID;
      if (passwort != null && !passwort.equals("")) {
         sessionID = passwort.indexOf(35);
         if (sessionID == 14 && passwort.length() > 15) {
            return "-";
         }
      }

      if (this.isBatchCall()) {
         return "-";
      } else {
         if (remote) {
            sessionID = EDPFactory.WINDOWS_SESSION_ID;
            if (sessionID >= 0) {
               return this.getLocalHostName() + ":" + sessionID;
            }
         } else {
            try {
               String dvedep = System.getenv("DVEDEP");
               if (dvedep != null) {
                  int termidPos = dvedep.indexOf(35);
                  if (termidPos == 14 && dvedep.length() > 15) {
                     return "-";
                  }
               }

               String display = System.getenv("DISPLAY");
               if (display == null) {
                  display = System.getProperty("DISPLAY");
               }

               if (display != null && display.indexOf(58) > 0) {
                  return display;
               }
            } catch (SecurityException var6) {
            }
         }

         return username.equals("") ? this.getLocalHostName() + ":" + passwort.hashCode() : this.getLocalHostName() + ":" + username.hashCode();
      }
   }

   private boolean isBatchCall() {
      try {
         StackTraceElement[] stackTrace = (new Throwable()).getStackTrace();

         for(int i = 0; i < stackTrace.length; ++i) {
            if (stackTrace[i].getClassName().equals("de.abas.etl.load.EDPImportMain")) {
               return true;
            }
         }

         String sessMode = System.getProperty("de.abas.ceks.jedp.SessionMode");
         if (sessMode != null && sessMode.toLowerCase().equals("portal")) {
            return true;
         }
      } catch (Exception var3) {
      }

      return false;
   }

   public void setDataSetSize(int dataSetSize) {
      if (dataSetSize < 1) {
         dataSetSize = 1;
      }

      this.dataSetSize = dataSetSize;
   }

   public int getDataSetSize() {
      return this.dataSetSize;
   }

   public void reuseTID(boolean flag) {
      if (!this.isConnected()) {
         this.reuseTID = flag;
         this.tid = "1";
      }

   }

   public void setConnectTimeout(int timeout) {
      this.connectTimeout = timeout;
   }

   public int getConnectTimeout() {
      return this.connectTimeout;
   }

   EDPConnection getConnection() {
      return this.connection;
   }

   private String charset2encname(int charset) throws UnsupportedEncodingException {
      if (charset == 8) {
         return "UTF-8";
      } else if (charset == 1) {
         return "ISO-8859-1";
      } else if (charset == 5) {
         return "ISO-8859-5";
      } else if (charset == 9) {
         return "ISO-8859-9";
      } else if (charset == 2) {
         return "CP1252";
      } else {
         throw new UnsupportedEncodingException();
      }
   }

   private String charset2edpname(int charset) throws UnsupportedEncodingException {
      if (charset == 8) {
         return "UTF-8";
      } else if (charset == 1) {
         return "ISO8859-1";
      } else if (charset == 5) {
         return "ISO8859-5";
      } else if (charset == 9) {
         return "ISO8859-9";
      } else if (charset == 2) {
         return "ANSI";
      } else {
         throw new UnsupportedEncodingException();
      }
   }

   private String dateMode2String(int dateMode) throws InvalidSettingValueException {
      String dateModeStr;
      if (dateMode == 1) {
         dateModeStr = "EKS4";
      } else if (dateMode == 2) {
         dateModeStr = "SORT";
      } else {
         if (dateMode != 0) {
            throw new InvalidSettingValueException("setDateMode: " + dateMode);
         }

         dateModeStr = "EKS";
      }

      return dateModeStr;
   }

   private String getLocalHostName() {
      try {
         String hostname = InetAddress.getLocalHost().getHostName();
         int dotPos = hostname.indexOf(46);
         if (dotPos >= 0) {
            hostname = hostname.substring(0, dotPos);
         }

         return hostname;
      } catch (UnknownHostException var3) {
         return "localhost";
      }
   }

   private String getLocalIPAddr() {
      try {
         return InetAddress.getLocalHost().getHostAddress();
      } catch (UnknownHostException var2) {
         return "127.0.0.1";
      }
   }

   protected StackTraceElement[] getCreationStackTrace() {
      return this.creationStack;
   }

   protected void finalize() throws Throwable {
      try {
         if (this.isConnected()) {
            this.endSession();
         }
      } catch (Exception var5) {
      } finally {
         super.finalize();
      }

   }

   boolean isLogEnabled() {
      return this.isLogEnabled(this.log) || this.isLogEnabled(this.systemLog);
   }

   private boolean isLogEnabled(EDPLogger log) {
      return log != null && log.isEnabled();
   }

   void doLog(EDPLoggerEvent.Type eventType, Object object) {
      boolean userLogEnabled = this.isLogEnabled(this.log);
      boolean systemLogEnabled = this.isLogEnabled(this.systemLog);
      if (userLogEnabled || systemLogEnabled) {
         String string = object != null ? object.toString() : null;
         EDPLoggerEvent logEvent = new EDPLoggerEvent(eventType, this.sessionConnectionProperties, this.sessionTag, string);
         if (userLogEnabled) {
            try {
               this.log.log(logEvent);
            } catch (IOException var9) {
               this.loggingOff();
            }
         }

         if (systemLogEnabled) {
            try {
               this.systemLog.log(logEvent);
            } catch (IOException var8) {
            }
         }

      }
   }

   private EDPLogger getSystemLogger() {
      if (systemLogger != null && systemLogger.length() > 0) {
         try {
            String className = systemLogger;
            Class<?> clazz = null;
            if ("abas:slf4j".equals(className)) {
               className = "de.abas.erp.jedp.util.log.DefaultSystemSlf4jEDPLogger";
            } else if ("slf4j".equals(className)) {
               className = "de.abas.erp.jedp.util.log.Slf4jEDPLogger";
            } else if ("commons".equals(className)) {
               className = "de.abas.erp.jedp.util.log.CommonsLoggingEDPLogger";
            } else if ("syserr".equals(className)) {
               clazz = SysErrEDPLogger.class;
            } else if ("sysout".equals(className)) {
               clazz = SysOutEDPLogger.class;
            } else if ("java".equals(className)) {
               clazz = JavaLoggingEDPLogger.class;
            }

            if (clazz == null) {
               ClassLoader cl = Thread.currentThread().getContextClassLoader();
               if (cl != null) {
                  try {
                     clazz = Class.forName(className, true, cl);
                  } catch (ClassNotFoundException var5) {
                     clazz = Class.forName(className);
                  }
               } else {
                  clazz = Class.forName(className);
               }
            }

            return (EDPLogger)clazz.newInstance();
         } catch (Throwable var6) {
            if (HOMESRC != null && HOMESRC.length() > 0) {
               var6.printStackTrace(System.err);
            }
         }
      }

      return null;
   }

   private static enum LoginType {
      MAND_WITH_LGN(false, true),
      MAND_WITH_CHM(true, false),
      MAND_WITH_CHM2(true, true);

      final boolean withCHM;
      final boolean kannInitialSET;

      private LoginType(boolean withCHM, boolean kannInitialSET) {
         this.withCHM = withCHM;
         this.kannInitialSET = kannInitialSET;
      }
   }
}
