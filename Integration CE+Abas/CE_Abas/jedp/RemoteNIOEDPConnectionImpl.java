package de.abas.ceks.jedp;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class RemoteNIOEDPConnectionImpl extends EDPConnectionImpl {
   private SocketChannel channel;
   private final InetSocketAddress sockAddr;
   private final int connectTimeout;
   private Charset charset;
   private CharsetDecoder decoder;
   private final List<ByteBuffer> sendPending;
   private final ByteBuffer buf;
   private CharBuffer cb;
   private final int bufferSize;
   private boolean eofChannel;

   RemoteNIOEDPConnectionImpl(String host, int port, int connectTimeout, int bufferSize) {
      this.sendPending = new ArrayList();
      this.bufferSize = bufferSize;
      this.sockAddr = new InetSocketAddress(host, port);
      this.connectTimeout = connectTimeout;
      this.buf = ByteBuffer.allocate(bufferSize > 0 ? bufferSize : 8192);
      this.cb = (CharBuffer)CharBuffer.allocate(this.buf.capacity()).flip();
   }

   RemoteNIOEDPConnectionImpl(String host, int port, int connectTimeout) {
      this(host, port, connectTimeout, -1);
   }

   void flush0() throws IOException {
      try {
         Iterator i$ = this.sendPending.iterator();

         while(i$.hasNext()) {
            ByteBuffer bb = (ByteBuffer)i$.next();
            this.channel.write(bb);
         }
      } finally {
         this.sendPending.clear();
      }

   }

   void writeLine(CharSequence line) throws IOException {
      this.sendPending.add(this.charset.encode(CharBuffer.wrap(line)));
      this.sendPending.add((ByteBuffer)ByteBuffer.allocate(1).put((byte)10).flip());
   }

   public void connect() throws IOException {
      this.charset = Charset.forName(this.getEncoding());
      this.decoder = this.charset.newDecoder();
      this.channel = SocketChannel.open();
      this.channel.socket().setSoTimeout(this.connectTimeout);
      if (this.bufferSize > 0) {
         this.channel.socket().setReceiveBufferSize(this.bufferSize);
      }

      this.channel.configureBlocking(true);
      this.channel.connect(this.sockAddr);
      this.channel.socket().setSoTimeout(0);
   }

   public void disconnect() {
      if (this.channel != null) {
         try {
            this.channel.close();
         } catch (IOException var5) {
         } finally {
            this.channel = null;
         }
      }

   }

   public boolean isConnected() {
      return this.channel != null && this.channel.isConnected();
   }

   int read() throws IOException {
      while(this.cb.remaining() <= 0) {
         if (this.eofChannel) {
            return -1;
         }

         this.readNext();
      }

      return this.cb.get();
   }

   private void readNext() throws IOException {
      this.cb.clear();
      this.buf.clear();
      this.decoder.reset();

      while(true) {
         while(true) {
            int read = this.eofChannel ? -1 : this.channel.read(this.buf);
            if (read >= 0) {
               this.buf.flip();
               CoderResult cr = this.decode();
               if (!cr.isUnderflow() || !this.buf.hasRemaining() || this.eofChannel) {
                  if (this.buf.hasRemaining()) {
                     throw new IllegalStateException();
                  } else {
                     this.cb.flip();
                     return;
                  }
               }

               this.buf.compact();
            } else {
               this.eofChannel = true;
            }
         }
      }
   }

   private CoderResult decode() throws CharacterCodingException, IOException {
      int n = (int)((float)this.cb.remaining() * this.decoder.averageCharsPerByte());
      if (n == 0 && this.buf.remaining() == 0) {
         return CoderResult.UNDERFLOW;
      } else {
         CoderResult cr = null;

         while(true) {
            cr = this.buf.hasRemaining() ? this.decoder.decode(this.buf, this.cb, this.eofChannel) : CoderResult.UNDERFLOW;
            if (cr.isUnderflow() && this.eofChannel) {
               cr = this.decoder.flush(this.cb);
            }

            if (cr.isUnderflow()) {
               return cr;
            }

            if (cr.isOverflow()) {
               CharBuffer o = CharBuffer.allocate(this.cb.capacity() * 3 / 2);
               this.cb.flip();
               o.put(this.cb);
               this.cb = o;
            } else {
               cr.throwException();
            }
         }
      }
   }

   public String toString() {
      return this.sockAddr.getHostName() + "/" + this.sockAddr.getPort();
   }
}
