package org.ecm.services.core;

import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Folder;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.CreateContentException;
import org.ecm.services.core.exception.RepositoryObjectNotFoundException;
import org.ecm.services.core.exception.UpdateContentException;

/**
 * Ofrece funcionalidades para la gestión de contenidos de tipo carpeta
 */
@WebService(targetNamespace = "http://org.ecm.services/services/folder")
public interface FolderService {

	/**
	 * Crea un directorio en el repositorio
	 * 
	 * @param folder
	 *            Carpeta a crear en el repositorio
	 * @param path
	 *            Ruta de creación del directorio
	 * @return Identificador del objeto creado
	 * @throws CreateContentException
	 *             Ocurre cuando la carpeta ya existe, el path es invalido o el
	 *             tipo o metados son erroneos.
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio.             
	 */
	@WebMethod(action = "create")
	@WebResult(name = "id")
	public String create(@WebParam(name = "folder") Folder folder,
			@WebParam(name = "path") String path)
			throws CreateContentException, ContentServiceException;

	/**
	 * Actualiza la carpeta del repositorio
	 * 
	 * @param document
	 *            Carpeta a actualizar
	 * @throws UpdateContentException
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio. 
	 */
	@WebMethod(action = "update")
	public void update(@WebParam(name = "folder") Folder folder)
			throws UpdateContentException, ContentServiceException;

	/**
	 * Recupera la carpeta con el path pasado por argumento.
	 * 
	 * @param path
	 *            Path de la carpeta
	 * @return Objeto @{link Folder} que corresponde con el path dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el path pasado por argumento, no corresponde con
	 *             ninguna ruta en el repositorio.
     * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.             
	 */
	@WebMethod(action = "findByPath")
	@WebResult(name = "folders")
	public List<Folder> findByPath(@WebParam(name = "path") String path)
			throws RepositoryObjectNotFoundException, ContentServiceException;

	/**
	 * Recupera la carpeta con el id pasado por argumento
	 * 
	 * @param path
	 *            Identificador de la carpeta
	 * @return Objeto @{link Folder} que corresponde con el id dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el id pasado por argumento, no corresponde con ninguna
	 *             carpeta en el repositorio.
     * @throws ContentServiceException
     * 				Cualquier otra excepción ocurrida en el servicio.             
	 */
	@WebMethod(action = "findById")
	@WebResult(name = "folder")
	public Folder findById(@WebParam(name = "id") String id)
			throws RepositoryObjectNotFoundException, ContentServiceException;
	
	/**
	 * Elimina la carpeta y todo lo que contenga
	 * 
	 * @param id
	 *            Identificador de la carpeta
	 * @throws ContentServiceException
	 */
	@WebMethod(action = "delete")
	public void delete(@WebParam(name = "id") String id) throws RepositoryObjectNotFoundException, ContentServiceException;
}
