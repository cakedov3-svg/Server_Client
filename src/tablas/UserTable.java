package tablas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import sincronizacion.RW.SemRW;
import sincronizacion.RW.controladorRW;
import usuario.User;

public class UserTable {
	
	private HashMap<String, User> map;
	private controladorRW cRW;
	
	public UserTable() {
		map = new HashMap<String, User> ();
		cRW = new SemRW();
	}
	
	public void register(String s, User u) {
		cRW.request_write();
		map.put(s, u);
		cRW.release_write();
	}
	
	public List<String> getAllUserId(){
		cRW.request_read();
		List<String> l = new ArrayList<String> ();
		for(String id : map.keySet())
			l.add(id);
		cRW.release_read();
		return l;
	}
	
	public List<String> getAllCollections() {
		cRW.request_read();
		List<String> l = new ArrayList<String> ();
		for(User u : map.values())
			for(String s : u.getCollection())
				if(!l.contains(s)) l.add(s);
		cRW.release_read();
		return l;
	}
	
	public String getFileOwner(String title) {
		cRW.request_read();
		for(User u : map.values()) {
			if(u.contains(title)) {
				cRW.release_read();
				return u.getId();
			}
		}
		cRW.release_read();
		return null;
	}
	
	public void updateNewCollection(String c, String nc) {
		cRW.request_write();
		User u = map.get(c);
		u.getCollection().add(nc);
		cRW.release_write();
	}
	
	public void disconnect(String id) {
		cRW.request_write();
		map.remove(id);
		cRW.release_write();
	}

}
