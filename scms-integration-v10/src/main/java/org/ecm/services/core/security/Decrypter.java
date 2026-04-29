/**
 * 
 */
package org.ecm.services.core.security;

import org.ecm.services.exception.EncryptionException;
import org.jasypt.util.text.BasicTextEncryptor;

/**
 * 
 * Class for encrypting and desencrypting messages
 * 
 * @author Indra Sistemas S.A
 * 
 * @version: 1.0
 */
public class Decrypter {

	private static String code;
	private static Decrypter decrypter;
	
	/**
	 * 
	 * Class constructor. The code for encryption / desencryption is setted from
	 * a properties file when class is instancied
	 * 
	 */
	private Decrypter () {
		Decrypter.setCode("WHE32iZSybbiy9/t+0IUm9A4PNNzPi2M");
	}
	
	/**
	 * 
	 * Method to return an static instance of the object
	 * 
	 * @return static instance
	 */
	public static Decrypter getInstance () {
		
		if (decrypter == null)  {
			decrypter = new Decrypter();
		}
		
		return decrypter;
		
	}
	
	/**
	 * 
	 * Method for setting the code used for encryption / desencryption
	 * 
	 * @param code
	 *            code for encryption / desencryption
	 */
	public static void setCode(String code) {
		Decrypter.code = code;
	}

	
	/**
	 * 
	 * Method to encrypt a message
	 * 
	 * @param message2Encrypt message to be encrypted
	 * @return encrypted message
	 * @throws EncryptionException
	 * 			Error in ecnryption task
	 */
	public String encrypt(String message2Encrypt) throws EncryptionException {
		
		try {
			BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
			textEncryptor.setPassword(Decrypter.code);
			return textEncryptor.encrypt(message2Encrypt);
		}catch (Exception e) {
			throw new EncryptionException("The encryption is not possible, check the code for the encryption", e);
		}
	}
	
	public static void main (String...args) {
		try{
		System.out.print(Decrypter.getInstance().encrypt("Administrator"));
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	
	/**
	 * 
	 * Method to decrypt a message
	 * 
	 * @param message2Decrypt message to be decrypted
	 * @return decrypted message
	 * @throws EncryptionException
	 * 			Error in decryption task
	 */
	public String decrypt(String message2Decrypt) throws EncryptionException {
		
		try {
			BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
			textEncryptor.setPassword(Decrypter.code);
			return textEncryptor.decrypt(message2Decrypt);
		}catch (Exception e) {
			throw new EncryptionException("The decrypted is not possible, check the code for the encryption or the message", e);
		}
	
	}
}