package de.abas.ceks.jedp;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class EDPFactory {
   private static final double minAPIVersion = 2.1D;
   static double maxAPIVersion = 3.35D;
   private static int sessionNr = 0;
   private static final EDPFactory.EDPSessionGovernor edpSessionGovernor;
   static final int WINDOWS_SESSION_ID;

   private EDPFactory() {
   }

   public static EDPSession createEDPSession() {
      return createEDPSession(maxAPIVersion);
   }

   public static EDPSession createEDPSession(double apiVersion) {
      return createEDPSession(apiVersion, -1);
   }

   public static EDPSession createEDPSession(double apiVersion, int charset) {
      if (apiVersion < 2.1D) {
         throw new EDPRuntimeException("Client version " + Double.toString(apiVersion) + " too small. Minimum: " + Double.toString(2.1D));
      } else {
         EDPSessionImpl s = new EDPSessionImpl(apiVersion, charset, nextSessionNumber());
         if (edpSessionGovernor != null) {
            edpSessionGovernor.sessionCreated(s);
         }

         return s;
      }
   }

   public static int closeAllThreadLocalSessions() {
      return edpSessionGovernor != null ? edpSessionGovernor.closeAllThreadLocalSessions() : 0;
   }

   private static synchronized String nextSessionNumber() {
      ++sessionNr;
      return String.valueOf(sessionNr);
   }

   public static double getMaxEDPVersion() {
      return maxAPIVersion;
   }

   private static int getWindowsSessionID() {
      boolean isSessionIDTest = "1".equals(System.getProperty("de.abas.ceks.jedp.session_id_test"));
      boolean isWindows = System.getProperty("os.name").indexOf("Windows") >= 0;
      if (isWindows || isSessionIDTest) {
         try {
            EDPFactory.Kernel32 kernel32 = (EDPFactory.Kernel32)Native.loadLibrary("kernel32", EDPFactory.Kernel32.class);
            IntByReference sessionID = new IntByReference();
            int processID = kernel32.GetCurrentProcessId();
            if (kernel32.ProcessIdToSessionId(processID, sessionID)) {
               return sessionID.getValue();
            }
         } catch (Throwable var5) {
            if (isSessionIDTest) {
               throw new Error(var5);
            }
         }
      }

      return -1;
   }

   static {
      if ("true".equalsIgnoreCase(System.getProperty("de.abas.ceks.jedp.monitorThreadLocalSessions"))) {
         edpSessionGovernor = new EDPFactory.EDPSessionGovernor();
      } else {
         edpSessionGovernor = null;
      }

      WINDOWS_SESSION_ID = getWindowsSessionID();
   }

   private static class EDPSessionGovernor {
      private final ThreadLocal<EDPFactory.EDPSessionGovernor.EDPSessionHolder> threadLocalSessionList;

      private EDPSessionGovernor() {
         this.threadLocalSessionList = new InheritableThreadLocal();
      }

      public void sessionCreated(EDPSession s) {
         EDPFactory.EDPSessionGovernor.EDPSessionHolder h = (EDPFactory.EDPSessionGovernor.EDPSessionHolder)this.threadLocalSessionList.get();
         if (h == null) {
            h = new EDPFactory.EDPSessionGovernor.EDPSessionHolder();
            this.threadLocalSessionList.set(h);
         }

         h.sessions.add(new WeakReference(s));
      }

      private int closeAllThreadLocalSessions() {
         int i = 0;
         EDPFactory.EDPSessionGovernor.EDPSessionHolder holder = (EDPFactory.EDPSessionGovernor.EDPSessionHolder)this.threadLocalSessionList.get();
         if (holder != null) {
            Iterator i$ = holder.sessions.iterator();

            while(i$.hasNext()) {
               WeakReference<EDPSession> wr = (WeakReference)i$.next();
               if (wr != null) {
                  EDPSession s = (EDPSession)wr.get();

                  try {
                     if (s != null && s.isConnected()) {
                        if (s instanceof EDPSessionImpl) {
                           StackTraceElement[] st = ((EDPSessionImpl)s).getCreationStackTrace();
                           if (st != null) {
                              RuntimeException re = new RuntimeException("EDP session left open! Creation stack:");
                              re.setStackTrace(st);
                              re.printStackTrace(System.err);
                           }
                        }

                        s.endSession();
                        ++i;
                     }
                  } catch (Exception var8) {
                  }
               }
            }

            holder.sessions.clear();
            this.threadLocalSessionList.remove();
         }

         return i;
      }

      // $FF: synthetic method
      EDPSessionGovernor(Object x0) {
         this();
      }

      private static class EDPSessionHolder {
         private final List<WeakReference<EDPSession>> sessions;

         private EDPSessionHolder() {
            this.sessions = new ArrayList();
         }

         // $FF: synthetic method
         EDPSessionHolder(Object x0) {
            this();
         }
      }
   }

   private interface Kernel32 extends Library {
      int GetCurrentProcessId();

      boolean ProcessIdToSessionId(int var1, IntByReference var2);
   }
}
