package sincronizacion.prod_cons;

import sincronizacion.locks.Entero;

public interface Almacen {

	public void almacenar(int n);
	public Entero extraer();
}
