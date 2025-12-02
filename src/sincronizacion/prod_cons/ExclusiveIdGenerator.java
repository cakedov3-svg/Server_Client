package sincronizacion.prod_cons;

public class ExclusiveIdGenerator {

	private MonitorProdConsLyC m;
	
	public ExclusiveIdGenerator(int min, int max){ //El maximo es excluyente
		m = new MonitorProdConsLyC(max - min);
		for(int i = 0; i < max - min; i++) {
			m.almacenar(i + min);
		}
	}
	
	public int getId() {
		int aux = m.consumir();
		return aux;
	}
	
	//No podemos comprobar que el id no este repetido, pero solo se van a devolver ids que se hayan pedido (y los que piden si son unicos)
	public void returnId(int id) { 
		m.almacenar(id);
	}

}
