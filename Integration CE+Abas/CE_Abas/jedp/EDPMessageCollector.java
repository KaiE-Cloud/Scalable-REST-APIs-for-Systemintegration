package de.abas.ceks.jedp;

import java.util.ArrayList;
import java.util.List;

public class EDPMessageCollector implements EDPMessageListener {
   List<EDPMessage> messages = new ArrayList();

   public void receivedMessage(EDPMessage message) {
      this.messages.add(message);
   }

   public int getMessageCount() {
      return this.messages.size();
   }

   public EDPMessage getMessage(int number) {
      return (EDPMessage)this.messages.get(number - 1);
   }

   public String getMessageText(int number) {
      return ((EDPMessage)this.messages.get(number - 1)).getMessageText();
   }

   public String getAllMessagesText() {
      return this.getAllMessagesText(EDPConstants.localNewLine);
   }

   public String getAllMessagesText(String delimiter) {
      StringBuilder allMessages = new StringBuilder();
      if (this.messages.size() > 0) {
         allMessages.append(((EDPMessage)this.messages.get(0)).getMessageText());

         for(int idx = 1; idx < this.messages.size(); ++idx) {
            allMessages.append(delimiter).append(((EDPMessage)this.messages.get(idx)).getMessageText());
         }
      }

      this.reset();
      return allMessages.toString();
   }

   public EDPMessage[] getAllMessages() {
      return this.getAllMessages(true);
   }

   public EDPMessage[] getAllMessages(boolean reset) {
      EDPMessage[] retArray = (EDPMessage[])this.messages.toArray(new EDPMessage[this.messages.size()]);
      if (reset) {
         this.reset();
      }

      return retArray;
   }

   public List<EDPMessage> getMessageList() {
      List<EDPMessage> ret = this.messages;
      this.messages = new ArrayList();
      return ret;
   }

   public void reset() {
      this.messages.clear();
   }
}
