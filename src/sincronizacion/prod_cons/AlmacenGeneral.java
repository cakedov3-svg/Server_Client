package sincronizacion.prod_cons;

import sincronizacion.locks.Entero;

public class AlmacenGeneral implements Almacen {
	
	Entero buff[];
	int cons, prod;
	int K;
	
	public AlmacenGeneral(int K) {
		cons = 0;
		prod = 0;
		this.K = K;
		buff = new Entero[K];
		for(int i = 0; i < K; i++) buff[i] = new Entero(-1);
	}

	@Override
	public void almacenar(int n) {
		buff[prod].n = n;
		prod = (prod + 1) % K;
	}

	@Override
	public Entero extraer() {
		Entero aux = buff[cons];
		cons = (cons + 1) % K;
		return aux;
	}

}
