package cliente;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketException;
import sincronizacion.locks.*;

import mensajes.*;

public class OyenteServidor extends Thread {
	
	private Cliente c;
	boolean end;
	
	private ObjectInputStream fin;
	private ObjectOutputStream fout;
	
	private Lock outLock;
	private Lock chLock;
	
	public OyenteServidor(ObjectInputStream fin, ObjectOutputStream fout, Cliente c, Lock out, Lock ch) {
		this.c = c;
		this.fin = fin;
		this.fout = fout;
		end = false;
		outLock = out;
		chLock = ch;
	}
	
	@Override
	public void run() {
		try {
			while(!end) {
				try {
					Message msg = (Message) fin.readObject();
					if(msg instanceof ListUsrOkMessage) {
						ListUsrOkMessage m = (ListUsrOkMessage) msg;
						outLock.takeLock(2);
						System.out.println("USERS ONLINE RIGHT NOW: ");
						for(String s : m.getUsers())
							System.out.println("- " + s);
						outLock.releaseLock(2);
					} 
					else if(msg instanceof ListInfoOkMessage) {
						ListInfoOkMessage m = (ListInfoOkMessage) msg;
						outLock.takeLock(2);
						System.out.println("AVAILABLE COLLECTIONS RIGHT NOW: ");
						for(String s : m.getCollections())
							System.out.println("- " + s);
						outLock.releaseLock(2);
					} 
					else if(msg instanceof RequestInfoOkMessage) {
						RequestInfoOkMessage m = (RequestInfoOkMessage) msg;
						ClientDownloader cd = new ClientDownloader(c, c.getUsrId(), m.getTitle(), m.getUploaderHost(), m.getUploaderPort());
						cd.start();
					} 
					else if(msg instanceof PrepareInfoMessage) {
						PrepareInfoMessage m = (PrepareInfoMessage) msg;
						int port = c.getFreePort();
						ClientUploader cu = new ClientUploader(c, m.getDest(), m.getTitle(), port);
						cu.start();
						Message m1 = new PrepareInfoOkMessage(m.getSource(), m.getDest(), m.getTitle(), port, c.getHost());
						chLock.takeLock(1);
						fout.writeObject(m1);
						fout.flush();
						chLock.releaseLock(1);
					}
					else if(msg instanceof FileNotFoundMessage) {
						FileNotFoundMessage m = (FileNotFoundMessage) msg;
						outLock.takeLock(2);
						System.out.println("COULD NOT FIND THE FILE: " + m.getTitle());
						outLock.releaseLock(2);
					}
					else if(msg instanceof EndOkMessage) {
						end = true;
					}
				} catch (SocketException e) {
					System.out.println("Se ha producido un error por un cierre de socket inesperado");
					end = true;
					c.end();
				}
			}
		} catch (Exception e) {
			System.out.println("Se ha producido un error en un oyenteServidor");
			//e.printStackTrace();
		}
	}

}
