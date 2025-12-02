package servidor;

import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import sincronizacion.locks.*;

import sincronizacion.RW.MonitorReadWriteLyC;
import sincronizacion.RW.MonitorReadWriteSync;
import sincronizacion.RW.SemRW;
import sincronizacion.RW.controladorRW;
import sincronizacion.prod_cons.*;
import tablas.InOutLockTable;
import tablas.UserTable;
import usuario.User;

public class Server {
	
	private Reciever r;
	private UserTable userTable;
	private InOutLockTable inOutLockTable;
	private Lock outLock;
	private ExclusiveIdGenerator eig;
	public final int max_cl_ch = 100;
	
	public Server() {
		userTable = new UserTable();
		inOutLockTable = new InOutLockTable();
		outLock = new LockTicket(max_cl_ch);
		eig = new ExclusiveIdGenerator(1, max_cl_ch + 1);
		r = new Reciever(this);
		r.start();
	}

	public File getFile(String file_name) {
		return new File(file_name);
	}
	
	public void register(User u, ObjectInputStream in, ObjectOutputStream out, Lock l) {
		userTable.register(u.getId(), u);
		inOutLockTable.register(u.getId(), in, out, l, new ExclusiveIdGenerator(2, max_cl_ch + 1));
		int i = eig.getId();
		outLock.takeLock(i);
		System.out.println("CLIENT " + u.getId() + " REGISTERED");
		outLock.releaseLock(i);
		eig.returnId(i);
	}
	
	public List<String> getUsers(){
		print("REQUESTED LISTING ALL ONLINE USERS");
		return userTable.getAllUserId();
	}
	
	public List<String> getCollections(){
		print("REQUESTED LISTING ALL COLLECTIONS AVAILABLE");
		return userTable.getAllCollections();
	}
	
	public String getFileOwner(String solicitant, String title) {
		print("CLIENT " + solicitant + " REQUESTED GETTING THE OWNER OF: " + title);
		String owner = userTable.getFileOwner(title);
		if(owner != null) print("CLIENT " + owner + " IS THE OWNER");
		return owner;
	}
	
	public void updateNewCollection(String c, String nc) {
		print("CLIENT " + c + " GOT THE COLLECTION " + nc + ". TABLE UPDATED");
		userTable.updateNewCollection(c, nc);
	}
	
	public InOutLock getInOutLock(String client) {
		print("SERVER ABOUT TO COMMUNICATE WITH CLIENT " + client);
		return inOutLockTable.getInOutLock(client);
	}
	
	public void disconnect(String id) {
		print("CLIENT " + id + " IS DISCONNECTING");
		userTable.disconnect(id);
		inOutLockTable.disconnect(id);
	}
	
	private void print(String msg) {
		int i = eig.getId();
		outLock.takeLock(i);
		System.out.println(msg);
		System.out.flush();
		outLock.releaseLock(i);
		eig.returnId(i);
	}
}
