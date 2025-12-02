package mensajes;

public class RequestInfoMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String title;
	private String sourceId;

	public RequestInfoMessage(String title, String sourceId) {
		this.title = title;
		this.sourceId = sourceId;
	}
	
	public String getTitle() {
		return title;
	}
	
	public String getSource() {
		return sourceId;
	}

}
