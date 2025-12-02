package cliente;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ClientUploader extends Thread {
	
	private Cliente c;
	private String usrId;
	private String title;
	private int myPort;
	
	public ClientUploader(Cliente c, String usrId, String title, int myPort) {
		this.c = c;
		this.usrId = usrId;
		this.title = title;
		this.myPort = myPort;
	}
	
	@Override
	public void run() {
		try(ServerSocket ss = new ServerSocket(myPort)) {
			Socket s = ss.accept();
			ObjectOutputStream fout = new ObjectOutputStream(s.getOutputStream());
			ObjectInputStream fin = new ObjectInputStream(s.getInputStream());
			File f = null;
			f = new File(System.getProperty("user.dir") + "\\Collections\\" + usrId + "\\" + title);
			FileReader fr = new FileReader(f);
			BufferedReader bf = new BufferedReader(fr);
			String line = bf.readLine();
			while(line != null) {
				fout.writeObject(line);
				fout.flush();
				line = bf.readLine();
			}
			fout.writeObject(line);
			fout.flush();
			bf.close();
			ss.close();
			c.returnPort(myPort);
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la creacion de un server-socket para una conexion P2P");
			System.out.flush();
			//e.printStackTrace();
		}
		
	}
	
}
