package ort.edu.uy.obligatorioDA.utils;

import java.util.Collection;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class Observable {

	private final Collection<Observador> observadores = new CopyOnWriteArrayList<>();

	public void agregarObservador(Observador observador) {
		if (observador != null && !observadores.contains(observador)) {
			observadores.add(observador);
		}
	}

	public void eliminarObservador(Observador observador) {
		observadores.remove(observador);
	}

	protected void avisar(Object evento) {
		for (Observador observador : observadores) {
			observador.actualizar(this, evento);
		}
	}

}
