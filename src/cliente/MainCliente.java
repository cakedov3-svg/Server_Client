package cliente;

public class MainCliente {

	public static void main(String[] args) {
		Cliente c = new Cliente(1024, "localhost", "localhost");
		c.run();
	}

}
