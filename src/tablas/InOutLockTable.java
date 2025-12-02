package tablas;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;

import servidor.InOutLock;
import sincronizacion.RW.*;
import sincronizacion.locks.Lock;
import sincronizacion.prod_cons.ExclusiveIdGenerator;

public class InOutLockTable {
	
	private HashMap<String, InOutLock> map;
	private controladorRW cRW;
	
	public InOutLockTable() {
		map = new HashMap<String, InOutLock> ();
		cRW = new SemRW();
	}
	
	public void register(String id, ObjectInputStream in, ObjectOutputStream out, Lock l, ExclusiveIdGenerator eig) {
		cRW.request_write();
		map.put(id, new InOutLock(in, out, l, eig));
		cRW.release_write();
	}
	
	public InOutLock getInOutLock(String id) {
		cRW.request_read();
		if(map.containsKey(id)) {
			cRW.release_read();
			return map.get(id);
		}
		else {
			cRW.release_read();
			return null;
		}
	}
	
	public void disconnect(String id) {
		cRW.request_write();
		map.remove(id);
		cRW.release_write();
	}

}
