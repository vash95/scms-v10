package org.ecm.services.core;

import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Document;
import org.ecm.services.core.exception.ContentSearchException;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.CreateContentException;
import org.ecm.services.core.exception.RepositoryObjectNotFoundException;
import org.ecm.services.core.exception.UpdateContentException;

/**
 * Ofrece funcionalidades para la gestión de contenidos de tipo documento
 */
@WebService(targetNamespace = "http://org.ecm.services/services/document")
public interface DocumentService {

	/**
	 * Crea un documento en el repositorio
	 * 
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
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "create")
	@WebResult(name = "id")
	public String create(@WebParam(name = "document") Document document, @WebParam(name = "path") String path,
			@WebParam(name = "createPathIfNotExist") Boolean createPathIfNotExist)
					throws CreateContentException, ContentServiceException;

	/**
	 * Actualiza un documento del repositorio
	 * 
	 * @param document
	 *            Documento a actualizar
	 * @param version
	 *            Cuando es true genera una nueva versión, cuando es false solo
	 *            modifica las propiedades
	 * @throws UpdateContentException
	 * @throws ContentServiceException
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "update")
	public void update(@WebParam(name = "document") Document document, @WebParam(name = "version") boolean version)
			throws UpdateContentException, ContentServiceException;

	/**
	 * Recupera el documento con el id pasado por argumento
	 * 
	 * @param path
	 *            Identificador del documento
	 * @return Objeto @{link Document} que corresponde con el id dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el id pasado por argumento, no corresponde con ningún
	 *             documento en el repositorio.
	 * @throws ContentServiceException
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "findById")
	@WebResult(name = "document")
	public Document findById(@WebParam(name = "id") String id)
			throws RepositoryObjectNotFoundException, ContentServiceException;

	/**
	 * Busca un documento/s por su nombre
	 * 
	 * @param name
	 * @return
	 * @throws ContentSearchException
	 * @throws ContentServiceException
	 *             Cualquier otra excepción ocurrida en el servicio.
	 */
	@WebMethod(action = "findByName")
	@WebResult(name = "documents")
	public List<Document> findByName(@WebParam(name = "name") String name)
			throws ContentSearchException, ContentServiceException;

	/**
	 * Elimina el documento y todas sus versiones
	 * 
	 * @param id
	 *            Identificador del documento
	 * @throws ContentServiceException
	 */
	@WebMethod(action = "delete")
	public void delete(@WebParam(name = "id") String id) throws ContentServiceException;

	/**
	 * Recupera una lista de documentos a partir del id pasado
	 * 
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
	public List<Document> findByListIds(@WebParam(name = "listaIds") List<String> listaIds)
			throws RepositoryObjectNotFoundException, ContentServiceException;
	
	/**
	 * Crea un documento si no viene informado el id o lo modifica si tiene id en el repositorio
	 * 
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
	public String createOrUpdate(@WebParam(name = "document") Document document, @WebParam(name = "path") String path,
			@WebParam(name = "createPathIfNotExist") Boolean createPathIfNotExist)
					throws CreateContentException, UpdateContentException, ContentServiceException;

	// /**
	// * Elimina la última versión del documento
	// * @param id
	// * Identificador del documento
	// * @throws ContentServiceException
	// */
	// @WebMethod(action = "deleteLastVersion")
	// public void deleteLastVersion (@WebParam(name = "id") String id) throws
	// ContentServiceException;

}
