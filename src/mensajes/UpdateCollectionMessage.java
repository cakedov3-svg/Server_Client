package mensajes;

public class UpdateCollectionMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String client;
	private String nc;
	
	public UpdateCollectionMessage(String c, String nc) {
		client = c;
		this.nc = nc;
	}
	
	public String getClient() {
		return client;
	}
	
	public String getNewCollection() {
		return nc;
	}

}
