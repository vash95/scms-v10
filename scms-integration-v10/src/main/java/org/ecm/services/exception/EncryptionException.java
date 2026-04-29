package org.ecm.services.exception;

/**
 * Clase que tipifica las excepciones de encriptación 
 * 
 * @author indra
 *
 */
public class EncryptionException extends Exception {
	
	private static final long serialVersionUID = -1864104945254909465L;

	public EncryptionException(String message, Throwable throwable) {
		super(message, throwable);
	}
}
