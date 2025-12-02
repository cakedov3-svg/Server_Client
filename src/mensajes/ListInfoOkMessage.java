package mensajes;

import java.util.List;

public class ListInfoOkMessage extends Message {

private static final long serialVersionUID = 1L;
	
	private List<String> collections;
	
	public ListInfoOkMessage(List<String> l) {
		collections = l;
	}
	
	public List<String> getCollections() {
		return collections;
	}
	
}
