package sincronizacion.RW;

public abstract class controladorRW {
	
	public abstract void request_read();
	public abstract void release_read();
	public abstract void request_write();
	public abstract void release_write();
	
}
