package servidor;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import sincronizacion.locks.*;

import mensajes.*;
import usuario.User;

public class OyenteCliente extends Thread {
	
	private Socket s;
	private Server server;
	private Lock chLock;

	public OyenteCliente(Socket s, Server server, Lock lock) {
		this.s = s;
		this.server = server;
		this.chLock = lock;
	}
	
	@Override
	public void run() {
		try {
			ObjectOutputStream fout;
			fout = new ObjectOutputStream(s.getOutputStream());
			ObjectInputStream fin;
			fin = new ObjectInputStream(s.getInputStream());
			
			boolean fin_conex = false, first_msg = true;
			while(!fin_conex) {
				try {
					Message msg = (Message) fin.readObject();
					//Primer msg es usuario
					if(first_msg == true) {
						if(msg instanceof UsrMessage) {
							first_msg = false;
							UsrMessage m = (UsrMessage) msg;
							server.register(new User(m.getUsrId(), m.getCollection(), m.getHost()), fin, fout, chLock);
							chLock.takeLock(1);
							fout.writeObject(new UsrOkMessage());
							fout.flush();
							chLock.releaseLock(1);
						} else {
							System.out.println("Se ha producido un error, el primer mensaje debe ser una solicitud de usuario");
						}
					} 
					else if(msg instanceof ListUsrMessage) {
						List<String> users = server.getUsers();
						ListUsrOkMessage m1 = new ListUsrOkMessage(users);
						chLock.takeLock(1);
						fout.writeObject(m1);
						fout.flush();
						chLock.releaseLock(1);
					} 
					else if(msg instanceof ListInfoMessage) {
						List<String> collections = server.getCollections();
						ListInfoOkMessage m1 = new ListInfoOkMessage(collections);
						chLock.takeLock(1);
						fout.writeObject(m1);
						fout.flush();
						chLock.releaseLock(1);
					} 
					else if(msg instanceof UpdateCollectionMessage) {
						UpdateCollectionMessage m = (UpdateCollectionMessage) msg;
						server.updateNewCollection(m.getClient(), m.getNewCollection());
					}
					else if(msg instanceof RequestInfoMessage) {
						RequestInfoMessage m = (RequestInfoMessage) msg;
						String destId = server.getFileOwner(m.getSource(), m.getTitle());
						if(destId != null) {
							if(!destId.equals(m.getSource())) {
								PrepareInfoMessage m1 = new PrepareInfoMessage(m.getSource(), destId, m.getTitle());
								InOutLock utilsP2P = server.getInOutLock(destId);
								int lock_id = utilsP2P.eig.getId();
								if(utilsP2P.out != null) {
									utilsP2P.lock.takeLock(lock_id);
									utilsP2P.out.writeObject(m1);
									utilsP2P.out.flush();
									utilsP2P.lock.releaseLock(lock_id);
									utilsP2P.eig.returnId(lock_id);
								} else {
									System.out.println("Se ha producido un error buscando el canal de un cliente no registrado");
								}
							}
						} else {
							Message m1 = new FileNotFoundMessage(m.getTitle());
							chLock.takeLock(1);
							fout.writeObject(m1);
							fout.flush();
							chLock.releaseLock(1);
						}
					} 
					else if(msg instanceof PrepareInfoOkMessage) {
						PrepareInfoOkMessage m = (PrepareInfoOkMessage) msg;
						RequestInfoOkMessage m1 = new RequestInfoOkMessage(m.getUploaderHost(), m.getTitle(), m.getUploaderPort());
						InOutLock utilsP2P = server.getInOutLock(m.getSource());
						int lock_id = utilsP2P.eig.getId();
						if(utilsP2P.out != null) {
							utilsP2P.lock.takeLock(lock_id);
							utilsP2P.out.writeObject(m1);
							utilsP2P.out.flush();
							utilsP2P.lock.releaseLock(lock_id);
							utilsP2P.eig.returnId(lock_id);
						} else {
							System.out.println("Se ha producido un error buscando el canal de un cliente no registrado");
						}
					} 
					else if(msg instanceof EndMessage) {
						EndMessage m = (EndMessage) msg;
						server.disconnect(m.getId());
						EndOkMessage m1 = new EndOkMessage();
						chLock.takeLock(1);
						fout.writeObject(m1);
						fout.flush();
						chLock.releaseLock(1);
						fin_conex = true;
					}
					else {
						System.out.println("Se ha producido un error al enviar un mensaje invalido");
					}
				} catch (IOException e) {
					System.out.println("Se ha cerrado el socket inesperadamente");
					fin_conex = true;
				} catch (ClassNotFoundException e) {
					System.out.println("Se ha producido un error en casting");
					fin_conex = true;
				}
			}
		} catch (IOException e) {
			System.out.println("Se ha producido una IOException");
		}
	}
	
}
