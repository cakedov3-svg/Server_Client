package sincronizacion.RW;

public class MonitorReadWriteSync extends controladorRW {

	int nr, nw, dr, dw;
	
	public MonitorReadWriteSync() {
		nr = 0;
		nw = 0;
		dr = 0;
		dw = 0;
	}
	
	public synchronized void request_read() {
		while(nw > 0 || dw > 0)
			try {
				wait();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		nr++;
	}
	
	public synchronized void release_read() {
		nr--;
		if(nr == 0) notifyAll();
	}
	
	public synchronized void request_write() {
		while(nr > 0 || nw > 0)
			
			try {
				wait();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		nw++;
	}
	
	public synchronized void release_write() {
		nw--;
		notifyAll();
	}
}
