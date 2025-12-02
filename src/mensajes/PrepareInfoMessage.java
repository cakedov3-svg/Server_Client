package mensajes;

public class PrepareInfoMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String title;
	private String sourceId;
	private String destId;
	
	public PrepareInfoMessage(String sourceId, String destId, String title) {
		this.sourceId = sourceId;
		this.destId = destId;
		this.title = title;
	}
	
	public String getSource() {
		return sourceId;
	}
	
	public String getDest() {
		return destId;
	}
	
	public String getTitle() {
		return title;
	}

}
