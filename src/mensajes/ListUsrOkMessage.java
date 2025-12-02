package mensajes;

import java.util.List;

public class ListUsrOkMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private List<String> users;
	
	public ListUsrOkMessage(List<String> l) {
		users = l;
	}
	
	public List<String> getUsers() {
		return users;
	}

}
