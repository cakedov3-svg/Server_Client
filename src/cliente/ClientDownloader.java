package cliente;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientDownloader extends Thread {
	
	private Cliente c;
	private String host;
	private int port;
	private String title;
	private String usrId;
	
	public ClientDownloader(Cliente c, String usrId, String title, String host, int port) {
		this.c = c;
		this.usrId = usrId;
		this.title = title;
		this.host = host;
		this.port = port;
	}
	
	@Override
	public void run() {
		Socket s = null;
		ObjectOutputStream fout = null;
		ObjectInputStream fin = null;
		try {
			s = new Socket(host, port);
			fout = new ObjectOutputStream(s.getOutputStream());
			fin = new ObjectInputStream(s.getInputStream());
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la creacion de un canal P2P");
		}
		File f = null;
		f = new File(System.getProperty("user.dir") + "\\Collections\\" + usrId + "\\" + title);
		try {
			f.createNewFile();
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la creacion del fichero");
		}
		PrintWriter pw = null;
		try {
			pw = new PrintWriter(f);
		} catch (FileNotFoundException e1) {
			System.out.println("Se ha producido un error en la creacion de print-writer");
		}
		String info = null;
		try {
			info = (String) fin.readObject();
		} catch (ClassNotFoundException e) {
			System.out.println("Se ha producido un error en el casting de un objeto del canal");
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la recepcion de informacion por un canal P2P");
		}
		while(info != null) {
			pw.print(info);
			info = null;
			try {
				info = (String) fin.readObject();
			} catch (ClassNotFoundException e) {
				System.out.println("Se ha producido un error en el casting de un objeto del canal");
			} catch (IOException e) {
				System.out.println("Se ha producido un error en la recepcion de informacion por un canal P2P");
			}
			if(info != null) pw.print("\n");
		}	
		pw.close();
		try {
			s.close();
			c.addCollection(title);
		} catch (IOException e) {
			System.out.println("Se ha producido un error al cerrar el canal P2P");
		}
	}
	
}
