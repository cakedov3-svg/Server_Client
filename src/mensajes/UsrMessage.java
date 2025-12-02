package mensajes;

import java.util.List;

public class UsrMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String usrId;
	private List<String> collection;
	private String host;

	public UsrMessage(String usrId, List<String> c, String host) {
		this.usrId = usrId;
		collection = c;
		this.host = host;
	}
	
	public String getUsrId() {
		return usrId;
	}
	
	public String getHost() {
		return host;
	}
	
	public List<String> getCollection() {
		return collection;
	}

}
