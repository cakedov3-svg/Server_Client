package usuario;

import java.util.List;

public class User {
	
	private String id;
	private List<String> collection;
	private String host;
	
	public User(String id, List<String> c, String host) {
		this.id = id;
		this.collection = c;
		this.host = host;
	}
	
	public boolean contains(String s) {
		return collection.contains(s);
	}
	
	public String getId() {
		return id;
	}
	
	public List<String> getCollection() {
		return collection;
	}
	
	public String getHost() {
		return host;
	}

}
