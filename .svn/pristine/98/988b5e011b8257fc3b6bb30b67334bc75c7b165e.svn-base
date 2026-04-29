package org.ecm.services.core;

import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Document;
import org.ecm.services.core.exception.ContentSearchException;
import org.ecm.services.core.exception.ContentServiceException;

@WebService(targetNamespace = "http://org.ecm.services/services/search")
public interface SearchService {

	/**
	 * Recupera el documento con una query dada
	 * 
	 * @param query
	 *            Query del documento
	 * @return Objeto @{link Document} con los documentos
	 * 
	 * @throws ContentSearchException
     * 				Excepción ocurrida durante la búsqueda.
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 **/

	@WebMethod(action = "searchByQuery")
	@WebResult(name = "document")
	public List<Document> searchByQuery(@WebParam(name = "query") String query)
			throws ContentSearchException,ContentServiceException;
}
