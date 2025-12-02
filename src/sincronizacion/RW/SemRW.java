package sincronizacion.RW;

import java.util.concurrent.Semaphore;

import sincronizacion.locks.Entero;

public class SemRW extends controladorRW {
	Semaphore readers;
	Semaphore writers;
	Semaphore access;
	Entero dr;
	Entero dw;
	Entero nr;
	Entero nw;
	
	public SemRW() {
		readers = new Semaphore(0);
		writers = new Semaphore(0);
		access = new Semaphore(1);
		dr = new Entero();
		dw = new Entero();
		nr = new Entero();
		nw = new Entero();
	}
	
	public void request_read() {
		try {
			access.acquire();
		} catch (InterruptedException e) {
			System.out.println("Se ha interrumpido el hilo en access");
		}
		if(nw.n > 0 || dw.n > 0) { //Hemos añadido dw.n > 0 para evitar que los readers acaparen access
			dr.n++;
			access.release();
			try {
				readers.acquire();
			} catch (InterruptedException e) {
				System.out.println("Se ha interrumpido el hilo en readers");
			}
		}
		nr.n++;
		if(dr.n > 0 && dw.n == 0) { //Hemos añadido dw.n == 0 para evitar que los readers acaparen access
			dr.n--;
			readers.release();
		} 
		else {
			access.release();
		}
	}
	
	public void request_write() {
		try {
			access.acquire();
		} catch (InterruptedException e) {
			System.out.println("Se ha interrumpido el hilo en access");
		}
		if (nr.n > 0 || nw.n > 0) {
			dw.n++;
			access.release();
			try {
				writers.acquire();
			} catch (InterruptedException e) {
				System.out.println("Se ha interrumpido el hilo en writers");
			}
		}
		nw.n++;
		access.release();
	}
	
	public void release_read() {
		try {
			access.acquire();
		} catch (InterruptedException e) {
			System.out.println("Se ha interrumpido el hilo en access_2");
		}
		nr.n--;
		if(nr.n == 0 && dw.n > 0)  {
			dw.n--;
			writers.release();
		}
		else access.release();
	}
	
	public void release_write() {
		try {
			access.acquire();
		} catch (InterruptedException e) {
			System.out.println("Se ha interrumpido el hilo en access_2");
		}
		nw.n--;
		if (dr.n > 0) {
			dr.n--;
			readers.release();
		}
		else if (dw.n > 0) {
			dw.n--;
			writers.release();
		}
		else access.release();
	}
}
