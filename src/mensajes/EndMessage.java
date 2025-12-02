package mensajes;

public class EndMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String id;
	
	public EndMessage(String id) {
		this.id = id;
	}
	
	public String getId() {
		return id;
	}

}
