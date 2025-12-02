package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import sincronizacion.locks.*;

public class Reciever extends Thread {
	
	private Server server;
	
	public Reciever(Server s) {
		this.server = s; 
	}

	@Override
	public void run() {
		try (ServerSocket listen = new ServerSocket(1024)) {
			while(true) {
				//Empleamos los locks de java y no los nuestros porque los que hemos visto en clase tienen un limite de procesos
				Socket s = listen.accept();
				Lock lock = new LockTicket(server.max_cl_ch); //Creo un lock para cada OyenteCliente que servira para gestionar su canal
				OyenteCliente oc = new OyenteCliente(s, server, lock);
				oc.start();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
