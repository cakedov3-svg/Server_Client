package servidor;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import sincronizacion.locks.*;
import sincronizacion.prod_cons.ExclusiveIdGenerator;

public class InOutLock {
	
	public ObjectInputStream in;
	public ObjectOutputStream out;
	public Lock lock;
	public ExclusiveIdGenerator eig;
	
	public InOutLock(ObjectInputStream in, ObjectOutputStream out, Lock l, ExclusiveIdGenerator eig) {
		this.in = in;
		this.out = out;
		lock = l;
		this.eig = eig;
	}

}
