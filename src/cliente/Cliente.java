package cliente;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import sincronizacion.locks.*;
import sincronizacion.prod_cons.ExclusiveIdGenerator;
import mensajes.*;

public class Cliente {

	private String myHost;
	private OyenteServidor os;
	private Socket s;
	
	private ObjectInputStream fin;
	private ObjectOutputStream fout;
	
	private String usrId;
	private Scanner scan;
	private List<String> collections;
	private boolean end;
	
	private static ExclusiveIdGenerator eig;
	private ExclusiveIdGenerator collectionsEIG;
	
	private Lock outLock;
	private Lock chLock;
	private Lock collectionsLock;

	public Cliente(int serverPort, String serverHost, String myHost) {
		this.myHost = myHost;
		end = false;
		scan = new Scanner(System.in);
		scan.useDelimiter("\\n|\\s");
		outLock = new LockBakery(2); //Por pantalla solo escriben Cliente y OyenteServidor
		chLock = new LockRompeEmpate(3); //El canal para enviar mensajes al servidor solo lo usan Cliente, OyenteServidor y ClientDownloader
		collectionsLock = new LockRompeEmpate(100); //Lock para actualizar la lista de colecciones cuando se descarga una
		if(eig == null) eig = new ExclusiveIdGenerator(1900, 2001); //Generador de puertos disponibles
		collectionsEIG = new ExclusiveIdGenerator(1, 101); //Generador de ids de lock para el lock de la coleccion
		try {
			s = new Socket(serverHost, serverPort);
			fout = new ObjectOutputStream(s.getOutputStream());
			fin = new ObjectInputStream(s.getInputStream());
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la creacion de los canales con el servidor");
		}
	}
	
	public void run() {
		requestUsrId();
		try {
			os = new OyenteServidor(fin, fout, this, outLock, chLock);
			os.start();
		} catch (Exception e) {
			System.out.println("Se ha producido un error en la creacion del OyenteServidor");
		}
		getRequests();
		close();
	}
	
	public void requestUsrId() {
		//Aun no hace falta usar el lock porque no hemos creado el oyenteServidor (solo este hilo escribe)
		System.out.print("PLEASE, FIRST INTRODUCE YOUR USERNAME (ONLY THE FIRST WORD WILL BE TAKEN INTO ACCOUNT) >> ");
		usrId = scan.next();
		scan.nextLine(); //Consume todo lo que no sea la primera palabra (incluido el '\n')
		getData();
		Message msg = new UsrMessage(usrId, collections, myHost);
		try {
			fout.writeObject(msg);
			fout.flush();
		} catch (IOException e) {
			System.out.println("Se ha producido un error en el envio del username al servidor");
			//e.printStackTrace();
		}
		try {
			Message answer = (Message) fin.readObject();
			if(answer instanceof UsrOkMessage) {
				System.out.println("USER REGISTERED CORRECTLY. WELCOME " + usrId);
			} else {
				System.out.println("Se ha producido un error en la recepcion de la respuesta del servidor (no se recibio un mensaje confirmando el usuario)");
			}
		} catch (ClassNotFoundException e) {
			System.out.println("Se ha producido un error en la recepcion de la respuesta del servidor (no se recibio un Message)");
			//e.printStackTrace();
		} catch (IOException e) {
			System.out.println("Se ha producido un error en la recepcion de la respuesta del servidor al nombre de usuario");
			//e.printStackTrace();
		}
		
	}
	
	public void getData() {
		File f = null;
		f = new File(System.getProperty("user.dir") + "\\Collections\\" + usrId);
		if(!f.exists()) {
			f.mkdir();
			System.out.println("NEW USER DETECTED. NEW FOLDER CREATED TO KEEP ITS INFORMATION.");
		}
		if(!f.isDirectory()) {
			System.out.println("El archivo correspondiente a este usuario no es un directorio");
		} else {
			collections = new ArrayList<String> ();
			for(File i : f.listFiles())
				collections.add(i.getName());
		}
	}
	
	public void getRequests() {
		int option = -1;
		
		while(option != 0 && !end) {
			option = -1;
			outLock.takeLock(1);
			System.out.println("PRESS 1 TO LIST EVERY COLLECTION AVAILABLE");
			System.out.println("PRESS 2 TO LIST ALL ONLINE USERS");
			System.out.println("PRESS 3 TO GET A SPECIFIC COLLECTION");
			System.out.println("PRESS 0 TO EXIT THE SERVER");
			do {
				System.out.print("OPTION >> ");
				try {
					option = Integer.parseInt(scan.next());
					scan.nextLine(); //Consume todo lo que no sea el numero (incluido el '\n')
				} catch(NumberFormatException e) {
					System.out.println("\nPLEASE INTRODUCE A NUMBER IN THE RIGHT FORMAT");
				}
				if(option < 0 || option > 3) {
					System.out.println("\nPLEASE INTRODUCE A NUMBER BETWEEN 0 AND 3.");
				}
			} while (option < 0 || option > 3);
			outLock.releaseLock(1);
			if(option == 1 && !end) {
				Message msg = new ListInfoMessage();
				try {
					chLock.takeLock(1);
					fout.writeObject(msg);
					fout.flush();
					chLock.releaseLock(1);
				} catch (IOException e) {
					System.out.println("Se ha producido un error en el envio de una solicitud al servidor");
				}
			} else if(option == 2 && !end) {
				Message msg = new ListUsrMessage();
				try {
					chLock.takeLock(1);
					fout.writeObject(msg);
					fout.flush();
					chLock.releaseLock(1);
				} catch (IOException e) {
					System.out.println("Se ha producido un error en el envio de una solicitud al servidor");
				}
			} else if(option == 3 && !end) {
				outLock.takeLock(1);
				System.out.print("INTRODUCE WHAT COLLECTION YOU WANT TO DOWNLOAD >> ");
				String title = scan.next();
				scan.nextLine();
				outLock.releaseLock(1);
				Message msg = new RequestInfoMessage(title, usrId);
				try {
					chLock.takeLock(1);
					fout.writeObject(msg);
					fout.flush();
					chLock.releaseLock(1);
				} catch (IOException e) {
					System.out.println("Se ha producido un error en el envio de una solicitud al servidor");
					//e.printStackTrace();
				}
			}
		}
		if(end) {
			outLock.takeLock(1);
			System.out.print("Se ha producido un error que ha cerrado la comunicacion con el servidor");
			outLock.releaseLock(1);
		}
	}
	
	public void end() {
		end = true;
	}
	

	
	public void close() {
		try {
			chLock.takeLock(1);
			fout.writeObject(new EndMessage(usrId));
			fout.flush();
			chLock.releaseLock(1);
			os.join();
			s.close();
		} catch (Exception e) {
			System.out.println("Se ha producido un error en el cierre de un cliente");
		}
	}
	
	public String getUsrId() {
		return usrId;
	}
	
	public String getHost() {
		return myHost;
	}
	
	public int getFreePort() {
		return eig.getId();
	}
	
	public void returnPort(int id) {
		eig.returnId(id);
	}
	
	public void addCollection(String title) {
		int aux = collectionsEIG.getId();
		collectionsLock.takeLock(aux);
		if(!collections.contains(title)) {
			collections.add(title);
			try {
			chLock.takeLock(3);
			fout.writeObject(new UpdateCollectionMessage(usrId, title));
			fout.flush();
			chLock.releaseLock(3);
			} catch (Exception e) {
				System.out.println("Se ha producido un error en la actualizacion de una coleccion");
			}
		}
		collectionsLock.releaseLock(aux);
		collectionsEIG.returnId(aux);
	}
	
}
