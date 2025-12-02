package sincronizacion.prod_cons;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import sincronizacion.locks.Entero;

public class MonitorProdConsLyC {
	
	private Entero buffer[];
	private int ini, fin, count, N;
	private Lock mutex;
	private Condition vacio, lleno;
	
	public MonitorProdConsLyC(int N) {
		this.N = N;
		buffer = new Entero[N];
		for(int i = 0; i < N; i++) {
			buffer[i] = new Entero();
		}
		ini = 0;
		fin = 0;
		count = 0;
		mutex = new ReentrantLock(true);
		vacio = mutex.newCondition();
		lleno = mutex.newCondition();
	}
	
	public void almacenar(int p) {
		mutex.lock();
		while(count == N) {
			try {
				vacio.await();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		buffer[fin] = new Entero(p);
		fin = (fin + 1) % N;
		count++;
		lleno.signal();
		mutex.unlock();
	}
	
	public int consumir() {
		mutex.lock();
		while(count == 0) {
			try {
				lleno.await();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		Entero p = buffer[ini];
		ini = (ini + 1) % N;
		count--;
		vacio.signal();
		mutex.unlock();
		return p.n;
	}

}
