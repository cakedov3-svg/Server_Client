package mensajes;

public class PrepareInfoOkMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private int port;
	private String title;
	private String sourceId;
	private String destId;
	private String host;
	
	public PrepareInfoOkMessage(String sourceId, String destId, String title, int port, String host) {
		this.sourceId = sourceId;
		this.destId = destId;
		this.port = port;
		this.title = title;
		this.host = host;
	}
	
	public String getSource() {
		return sourceId;
	}
	
	public String getDest() {
		return destId;
	}
	
	public int getUploaderPort() {
		return port;
	}
	
	public String getTitle() {
		return title;
	}
	
	public String getUploaderHost() {
		return host;
	}

}
