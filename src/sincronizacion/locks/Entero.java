package sincronizacion.locks;

public class Entero{
	public volatile int n;
	
	public Entero() {
		n = 0;
	}
	
	public Entero(int n) {
		this.n = n;
	}
}