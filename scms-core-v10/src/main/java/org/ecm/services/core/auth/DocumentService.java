package org.ecm.services.core.auth;

import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Credential;
import org.ecm.services.core.bean.Document;
import org.ecm.services.core.exception.ContentSearchException;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.CreateContentException;
import org.ecm.services.core.exception.RepositoryObjectNotFoundException;
import org.ecm.services.core.exception.UpdateContentException;

@WebService(targetNamespace = "http://org.ecm.services/services/auth/document")
public interface DocumentService {
	
	/**
	 * Crea un documento en el repositorio
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param document
	 *            Documento a crear en el repositorio
	 * @param path
	 *            Ruta de creación del documento
	 * @param createPathIfNotExist
	 *            Indica si debe crear la ruta en caso de no existir
	 * @return Identificador del objeto creado
	 * @throws CreateContentException
	 *             Ocurre cuando el path es invalido o el documento no contiene
	 *             un tipo o metadatos validos
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "create")
	@WebResult(name = "id")
	public String create(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "document") Document document,
			@WebParam(name = "path") String path,@WebParam(name = "createPathIfNotExist") Boolean createPathIfNotExist)
			throws CreateContentException,ContentServiceException;

	/**
	 * Actualiza un documento del repositorio
	 * 
	 * @param credentials
	 * 					Credenciales del usuario
	 * 
	 * @param document
	 * 					Documento a actualizar
	 * @param version
	 * 					Cuando es true genera una nueva versión, cuando es false solo modifica las propiedades
	 * @throws UpdateContentException
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "update")
	public void update(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "document") Document document,
			@WebParam(name = "version") boolean version)
			throws UpdateContentException,ContentServiceException;
	
	
	/**
	 * Recupera el documento con el id pasado por argumento
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param path
	 *            Identificador del documento
	 * @return Objeto @{link Document} que corresponde con el id dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el id pasado por argumento, no corresponde con ningún
	 *             documento en el repositorio.
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "findById")
	@WebResult(name = "document")
	public Document findById(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "id") String id)
			throws RepositoryObjectNotFoundException,ContentServiceException;

	/**
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param name
	 * @return
	 * @throws ContentSearchException
	 * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "findByName")
	@WebResult(name="documents")
	public List<Document> findByName(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "name") String name)
			throws ContentSearchException, ContentServiceException;
	
	
	/**
	 * Elimina el documento y todas sus versiones
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param id
	 * 			Identificador del documento
	 * @throws ContentServiceException
	 */
	@WebMethod(action = "delete")
	public void delete (@WebParam(name = "credentials") Credential credentials,@WebParam(name = "id") String id) throws ContentServiceException;
	
	/**
	 * Recupera una lista de documentos a partir del id pasado
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param listaIds
	 *            Lista de identificadores de documentos
	 * @return Lista con los documentos de la lista de ids solicitadas
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el id pasado por argumento, no corresponde con ningún
	 *             documento en el repositorio.
	 * @throws ContentServiceException
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "findByListIds")
	@WebResult(name = "document")
	public List<Document> findByListIds(@WebParam(name = "credentials") Credential credentials, @WebParam(name = "listaIds") List<String> listaIds)
			throws RepositoryObjectNotFoundException, ContentServiceException;
	
	/**
	 * Crea un documento si no viene informado el id o lo modifica si tiene id en el repositorio
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param document
	 *            Documento a crear o modificar en el repositorio
	 * @param path
	 *            Ruta de creación del documento
	 * @param createPathIfNotExist
	 *            Indica si debe crear la ruta en caso de no existir
	 * @return Identificador del objeto creado
	 * @throws CreateContentException
	 *             Ocurre cuando el path es invalido o el documento no contiene
	 *             un tipo o metadatos validos
	 * @throws ContentServiceException
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "createOrUpdate")
	@WebResult(name = "id")
	public String createOrUpdate(@WebParam(name = "credentials") Credential credentials, @WebParam(name = "document") Document document, @WebParam(name = "path") String path,
			@WebParam(name = "createPathIfNotExist") Boolean createPathIfNotExist)
					throws CreateContentException, UpdateContentException, ContentServiceException;


}
