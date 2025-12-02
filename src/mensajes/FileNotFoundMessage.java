package mensajes;

public class FileNotFoundMessage extends Message {

	private static final long serialVersionUID = 1L;
	
	private String title;
	
	public FileNotFoundMessage(String title) {
		this.title = title;
	}
	
	public String getTitle() {
		return title;
	}

}
