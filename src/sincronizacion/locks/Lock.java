package sincronizacion.locks;

public abstract class Lock{
	
	public abstract void takeLock(int i);
	public abstract void releaseLock(int i);
}