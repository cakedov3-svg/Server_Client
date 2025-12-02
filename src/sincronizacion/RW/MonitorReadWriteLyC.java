package sincronizacion.RW;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class MonitorReadWriteLyC extends controladorRW {

	int nr, nw, dr, dw;
	Lock mutex;
	Condition oktoread, oktowrite;
	
	public MonitorReadWriteLyC() {
		nr = 0;
		nw = 0;
		mutex = new ReentrantLock(true);
		oktoread = mutex.newCondition();
		oktowrite = mutex.newCondition();
	}
	
	public void request_read() {
		mutex.lock();
		while(nw > 0 || dw > 0)
			try {
				oktoread.await();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		nr++;
		mutex.unlock();
	}
	
	public void release_read() {
		mutex.lock();
		nr--;
		if(nr == 0) oktowrite.signal();
		mutex.unlock();
	}
	
	public void request_write() {
		mutex.lock();
		while(nr > 0 || nw > 0)
			try {
				oktowrite.await();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		nw++;
		mutex.unlock();
	}
	
	public void release_write() {
		mutex.lock();
		nw--;
		oktowrite.signal();
		oktoread.signalAll();
		mutex.unlock();
	}
}
