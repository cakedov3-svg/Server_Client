package sincronizacion.locks;

public class LockRompeEmpate extends Lock{
	Entero last[];
	Entero in[];
	int M;
	
	public LockRompeEmpate(int M) {
		this.last = new Entero[M];
		for(int i = 0; i < M; i++) 
			this.last[i] = new Entero();
		this.in = new Entero[M];
		for(int i = 0; i < M; i++) 
			this.in[i] = new Entero();
		this.M = M;
	}

	@Override
	public void takeLock(int i) {
		for(int j = 1; j < this.M + 1; j++) {
			last[j-1].n = i;
			in[i-1].n = j;
			for(int k = 1; k < this.M + 1; k++) {
				if(k != i) {
					while(in[k-1].n >= in[i-1].n && last[j-1].n == i)
						Thread.yield();
				}
			}
		}
	}

	@Override
	public void releaseLock(int i) {
		in[i-1].n = 0;
	}
	
	
}