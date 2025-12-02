package sincronizacion.locks;

public class LockBakery extends Lock{
	Entero turn[];
	int M;
	
	public LockBakery(int M) {
		this.turn = new Entero[M];
		for(int i = 0; i < M; i++) 
			this.turn[i] = new Entero();
		this.M = M;
	}
	
	private int maximo(Entero a[], int M) {
		int x = a[0].n;
		for(int j = 1; j<M; j++) {
			if(x < a[j].n) x = a[j].n;
		}
		return x;
	}
	
	private boolean comp (int x1, int x2, int y1, int y2) {
		return (x1 > y1) || (x1 == y1 && x2 > y2);
	}

	@Override
	public void takeLock(int i) {
		turn[i-1].n = 1;
		turn[i-1].n = maximo(turn, M) + 1;
		for(int j = 1; j < this.M + 1; j++) {
			if(j != i) {
				while(turn[j-1].n != 0 && comp(turn[i-1].n, i, turn[j-1].n, j));
			}
		}
	}

	@Override
	public void releaseLock(int i) {
		turn[i-1].n = 0;
	}
	
}