package org.ecm.services.core.extension;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Document;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.ConversionContentException;

/**
 * Ofrece funcionalidades para la conversion de contenidos
 */
@WebService(targetNamespace = "http://org.ecm.services/services/extension/conversion")
public interface ConversionService {

	
	/**
	 * Convierte el contenido de un documento de audio a MP3
	 * 
	 * @param document
	 *            Documento sobre el que se aplicará la conversión
	 * @return Documento transformado
	 * @throws ConversionContentException
	 *             Ocurre cuando se produce un error en la conversión del
	 *             contenido.
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "convertToMp3")
	@WebResult(name = "document")
	public Document convertToMp3(@WebParam(name = "document") Document document)
			throws ConversionContentException,ContentServiceException;

}
