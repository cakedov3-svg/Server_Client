package mensajes;

public class RequestInfoOkMessage extends Message {

	private static final long serialVersionUID = 1L;

	private String uploaderHost;
	private int uploaderPort;
	private String title;
	
	public RequestInfoOkMessage(String host, String title, int port) {
		this.uploaderHost = host;
		this.uploaderPort = port;
		this.title = title;
	}
	
	public String getUploaderHost() {
		return uploaderHost;
	}
	
	public int getUploaderPort() {
		return uploaderPort;
	}
	
	public String getTitle() {
		return title;
	}
}
