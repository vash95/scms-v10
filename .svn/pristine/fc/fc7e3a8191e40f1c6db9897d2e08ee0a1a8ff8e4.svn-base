package org.ecm.services.core.auth;

import java.util.List;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;

import org.ecm.services.core.bean.Credential;
import org.ecm.services.core.bean.Folder;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.CreateContentException;
import org.ecm.services.core.exception.RepositoryObjectNotFoundException;
import org.ecm.services.core.exception.UpdateContentException;

@WebService(targetNamespace = "http://org.ecm.services/services/auth/folder")
public interface FolderService {
	
	/**
	 * Crea un directorio en el repositorio
	 * 
	 * @param credentials
	 * 			Credenciales del usuario
	 * @param folder
	 *            Carpeta a crear en el repositorio
	 * @param path
	 *            Ruta de creación del directorio
	 * @return Identificador del objeto creado
	 * @throws CreateUpdateContentException
	 *             Ocurre cuando la carpeta ya existe, el path es invalido o el
	 *             tipo o metados son erroneos.
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio.             
	 */
	@WebMethod(action="create")
	@WebResult(name="id")
	public String create(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "folder") Folder folder,
			@WebParam(name = "path") String path)
			throws CreateContentException, ContentServiceException;;
	
	/**
	 * Actualiza la carpeta del repositorio
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param document
	 *            Carpeta a actualizar
	 * @throws UpdateContentException
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio. 
	 */
	@WebMethod(action = "update")
	public void update(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "folder") Folder folder)
			throws CreateContentException, ContentServiceException;;
	
	
	/**
	 * Recupera la carpeta con el path pasado por argumento.
	 * 
	 * @param credentials
	 * 			Credenciales del usuario
	 * @param path
	 *            Path de la carpeta
	 * @return Objeto @{link Folder} que corresponde con el path dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el path pasado por argumento, no corresponde con
	 *             ninguna ruta en el repositorio.
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio.             
	 */
	@WebMethod(action="findByPath")
	@WebResult(name="folder")
	public List<Folder> findByPath(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "path") String path)
			throws RepositoryObjectNotFoundException, ContentServiceException;;

	/**
	 * Recupera la carpeta con el id pasado por argumento
	 * 
	 * @param credentials
	 * 			Credenciales del usuario 
	 * @param path
	 *            Identificador de la carpeta
	 * @return Objeto @{link Folder} que corresponde con el id dado
	 * @throws RepositoryObjectNotFoundException
	 *             Cuando el id pasado por argumento, no corresponde con ninguna
	 *             carpeta en el repositorio.
     * @throws ContentServiceException
     * 				Cualquier otra excepció ocurrida en el servicio.             
	 */
	@WebMethod(action="findById")
	@WebResult(name="folder")
	public Folder findById(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "id") String id)
			throws RepositoryObjectNotFoundException, ContentServiceException;
	
	
	/**
	 * Elimina la carpeta y todo lo que contenga
	 * 
	 * @param id
	 *            Identificador de la carpeta
	 * @throws ContentServiceException
	 */
	@WebMethod(action = "delete")
	public void delete(@WebParam(name = "credentials") Credential credentials,@WebParam(name = "id") String id) throws RepositoryObjectNotFoundException,ContentServiceException;
	
}
