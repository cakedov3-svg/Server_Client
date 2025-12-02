package sincronizacion.locks;
import java.util.concurrent.atomic.AtomicInteger;

public class LockTicket extends Lock{
	AtomicInteger number;
	Entero next;
	Entero turn[];
	int M;
	
	public LockTicket(int M) {
		this.number = new AtomicInteger(1);
		this.next = new Entero(1);
		this.turn = new Entero[M];
		for(int i = 0; i < M; i++) 
			this.turn[i] = new Entero();
		this.M = M;
	}

	@Override
	public void takeLock(int i) {
		if((turn[i-1].n = number.getAndAdd(1)) == M) {
			number.getAndAdd(-M);
		}
		if(turn[i-1].n > M) turn[i-1].n = turn[i-1].n - M;
		while(turn[i-1].n != next.n);
	}

	@Override
	public void releaseLock(int i) {
		next.n = next.n % M + 1;
	}
	
}