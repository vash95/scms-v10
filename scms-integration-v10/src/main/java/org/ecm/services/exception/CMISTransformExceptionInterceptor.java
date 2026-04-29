package org.ecm.services.exception;

import org.apache.chemistry.opencmis.commons.exceptions.CmisConstraintException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisContentAlreadyExistsException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisInvalidArgumentException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisNameConstraintViolationException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisObjectNotFoundException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisRuntimeException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisStorageException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisUpdateConflictException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisVersioningException;
import org.ecm.services.core.exception.AbstractContentException;
import org.ecm.services.core.exception.ContentSearchException;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.CreateContentException;
import org.ecm.services.core.exception.FaultInfoBean;
import org.ecm.services.core.exception.RepositoryObjectNotFoundException;
import org.ecm.services.core.exception.UpdateContentException;

import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;

/**
 * Manejador de excepciones que permite traducir los errores originados en CMIS
 * a errores especializados para la capa de servicios.
 * 
 * Para la capa de servicios SOAP esta clase se usa como interceptor y para
 * los rest se utiliza como un manejador de excepciones.
 * 
 * Esta clase únicamente maneja las excepciones de los servicios que disponibles sobre
 * objetos del repositorio.
 * 
 */
public class CMISTransformExceptionInterceptor extends AbstractExceptionInterceptor{
		
	/**
	 * En base al error generado y la operación, se tipifica el error que se devolverá al cliente
	 * @param exception {@link Exception} lanzada desde el servicio
	 * @param operationName Nombre de la operación que lanza la excepción
	 * @return {@link AbstractContentException} que se devolverá al cliente
	 */
	protected AbstractContentException buildException(Exception exception, String operationName) {
		AbstractContentException abstractContentException=buildCommonExceptions(exception);
		//Captura de excepciones genéricas que se pueden dar en cualquiera de las operaciones
		if (null == abstractContentException) {
			// Si no es un error generico, se genera a partir del nombre de operacion
			switch (operationName) {
				case "create": abstractContentException = buildCreateException(exception); break;
				case "update": abstractContentException = buildUpdateException(exception); break;
				case "delete": abstractContentException = buildFindException(exception); break;
				case "findById": abstractContentException = buildFindException(exception); break;
				case "findByListIds": abstractContentException = buildFindException(exception); break;
				case "getDataById": abstractContentException = buildFindException(exception); break;
				case "findByName": abstractContentException = buildSearchException(exception); break;
				case "findByPath": abstractContentException = buildSearchException(exception); break;
				case "searchByQuery": abstractContentException = buildSearchException(exception); break;
				default: abstractContentException = buildDefaultException(exception); break;
			}
		}
		return abstractContentException;
	}

	/**
	 * Método que captura y tipifica las excepciones que se pueden originar en los métodos de creación de los distintos objetos.
	 * @param exception {@link Exception} lanzada desde el servicio
	 * @return Excepción tipificada que se va a devolver al cliente
	 */
	private AbstractContentException buildCreateException(Exception exception) {
		FaultInfoBean faultInfo;
		CreateContentException faultEx=null;
		if (exception instanceof CmisObjectNotFoundException) {
			faultInfo = new FaultInfoBean("CRT001");
			faultInfo.setFaultString("Objeto " + exception.getMessage() + " no encontrado");
			faultEx = new CreateContentException("Objeto " + exception.getMessage() + " no encontrado", faultInfo);
		} else if (exception instanceof CmisStorageException || exception instanceof CmisInvalidArgumentException) {
			faultInfo = new FaultInfoBean("CRT002");
			faultInfo.setFaultString("Se ha producido un error durante el almacenamiento del contenido");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			return faultEx;
		} else if (exception instanceof CmisUpdateConflictException) {
			faultInfo = new FaultInfoBean("CRT003");
			faultInfo.setFaultString("Se ha producido un error de conflicto durante la creación del objeto");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisContentAlreadyExistsException) {
			faultInfo = new FaultInfoBean("CRT004");
			faultInfo.setFaultString("El objeto que intenta crear ya existe en el repositorio");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisVersioningException) {
			faultInfo = new FaultInfoBean("CRT005");
			faultInfo.setFaultString("Ha ocurrido un error durante el versionado del documento");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisNameConstraintViolationException) {
			faultInfo = new FaultInfoBean("CRT006");
			faultInfo.setFaultString("El nombre del objeto no es valido");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisConstraintException) {
			faultInfo = new FaultInfoBean("CRT007");
			faultInfo.setFaultString("Alguna de las propiedades no satisface una regla de restricción: " + exception.getMessage());
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisObjectNotFoundException) {
			faultInfo = new FaultInfoBean("CRT008");
			faultInfo.setFaultString("El path introdudico no existe");
			faultEx = new CreateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof SCMSException) {
			ErrorCode errorCode = ((SCMSException) exception).getInfoException().getCode();
			if (errorCode.equals(ErrorCode.CONTENT_NOT_DOCUMENT_TYPE) || errorCode.equals(ErrorCode.UNAUTHORIZED) || errorCode.equals(ErrorCode.CONTENT_NOT_FOUND) ||
					errorCode.equals(ErrorCode.ATTACHMENT_NOT_FOUND)) {
				faultInfo = new FaultInfoBean("CRT002");
				faultInfo.setFaultString("Se ha producido un error durante el almacenamiento del contenido");
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.BAD_REQUEST) || errorCode.equals(ErrorCode.DOCUMENT_NOT_FOUND) || errorCode.equals(ErrorCode.DOCUMENT_IS_TRASHED) || 
					errorCode.equals(ErrorCode.GET_DOCUMENT_EXCEPTION)) {
				faultInfo = new FaultInfoBean("CRT008");
				faultInfo.setFaultString("El path introdudico no existe");
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.BUILD_DOCUMENT_PROPERTIES) || errorCode.equals(ErrorCode.BUILD_OBJECT_DOCUMENT)) {
				faultInfo = new FaultInfoBean("CRT009");
				faultInfo.setFaultString("Alguna propiedad no existe");
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.CREATE_DOCUMENT_CONTENT) || errorCode.equals(ErrorCode.CREATE_DOCUMENT_PROPERTIES)) {
				faultInfo = new FaultInfoBean("CRT011");
				faultInfo.setFaultString("Se ha producido un error genérico al crear el objeto");
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			}
		} else if (exception instanceof Exception) {
			String cause = "MOCK CAUSE";
			if (cause.indexOf("Property not found") > -1) {
				faultInfo = new FaultInfoBean("CRT009");
				faultInfo.setFaultString("Alguna propiedad no existe: " + cause);
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			} else if (cause.indexOf("Failed to get document") > -1) {
				faultInfo = new FaultInfoBean("CRT008");
				faultInfo.setFaultString("El path introducido no existe: " + cause);
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			} else if (cause.indexOf("is not a registered core type") > -1) {
				faultInfo = new FaultInfoBean("CRT010");
				faultInfo.setFaultString("El tipo no existe: " + cause);
				faultEx = new CreateContentException(exception.getMessage(), faultInfo);
			}
		}
		return faultEx;
	}
	
	/**
	 * Método que captura y tipifica las excepciones que se pueden originar en los métodos de actualización de propiedades de un objeto.
	 * @param exception {@link Exception} lanzada desde el servicio
	 * @return Excepción tipificada que se va a devolver al cliente
	 */
	private AbstractContentException buildUpdateException(Exception exception) {
		FaultInfoBean faultInfo;
		UpdateContentException faultEx=null;
		if (exception instanceof CmisObjectNotFoundException) {
			faultInfo = new FaultInfoBean("UPD001");
			faultInfo.setFaultString("No se ha podido actualizar el objeto, el identificador del objeto " + exception.getMessage() + " no existe");
			faultEx = new UpdateContentException("Objeto " + exception.getMessage() + " no existe", faultInfo);
		} else if (exception instanceof CmisStorageException || exception instanceof CmisInvalidArgumentException) {
			faultInfo = new FaultInfoBean("UPD002");
			faultInfo.setFaultString("Se ha producido un error durante la actualización del contenido");
			faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisUpdateConflictException) {
			faultInfo = new FaultInfoBean("UPD003");
			faultInfo.setFaultString("Se ha producido un error de conflicto durante la actualización del objeto");
			faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisVersioningException) {
			faultInfo = new FaultInfoBean("UPD004");
			faultInfo.setFaultString("Ha ocurrido un error durante el versionado del documento");
			faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisNameConstraintViolationException) {
			faultInfo = new FaultInfoBean("UPD005");
			faultInfo.setFaultString("El nombre del objeto no es valido");
			faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
		} else if (exception instanceof CmisConstraintException) {
			faultInfo = new FaultInfoBean("UPD006");
			faultInfo.setFaultString("Alguna de las propiedades no satisface una regla de restricción");
			faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
		} // Cliente NUXEO
		else if (exception instanceof SCMSException) {
			ErrorCode errorCode = ((SCMSException) exception).getInfoException().getCode();
			if (errorCode.equals(ErrorCode.BAD_REQUEST) || errorCode.equals(ErrorCode.DOCUMENT_NOT_FOUND) || errorCode.equals(ErrorCode.DOCUMENT_IS_TRASHED) || 
					errorCode.equals(ErrorCode.GET_DOCUMENT_EXCEPTION)) {
				faultInfo = new FaultInfoBean("UPD001");
				faultInfo.setFaultString("No se ha podido actualizar el objeto, el identificador del objeto " + exception.getMessage() + " no existe");
				faultEx = new UpdateContentException("Objeto " + exception.getMessage() + " no existe", faultInfo);
			} else if (errorCode.equals(ErrorCode.CONTENT_NOT_DOCUMENT_TYPE) || errorCode.equals(ErrorCode.UNAUTHORIZED) || errorCode.equals(ErrorCode.CONTENT_NOT_FOUND) ||
					errorCode.equals(ErrorCode.ATTACHMENT_NOT_FOUND)) {
				faultInfo = new FaultInfoBean("UPD002");
				faultInfo.setFaultString("Se ha producido un error durante la actualización del contenido");
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.BUILD_DOCUMENT_PROPERTIES) || errorCode.equals(ErrorCode.BUILD_OBJECT_DOCUMENT)) {
				faultInfo = new FaultInfoBean("UPD009");
				faultInfo.setFaultString("Alguna propiedad no existe");
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.UPDATE_DOCUMENT_CONTENT) || errorCode.equals(ErrorCode.UPDATE_DOCUMENT_PROPERTIES)) {
				faultInfo = new FaultInfoBean("UPD011");
				faultInfo.setFaultString("Se ha producido un error genérico al crear el objeto");
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.CREATE_VERSION)) {
				faultInfo = new FaultInfoBean("UPD012");
				faultInfo.setFaultString("Se ha producido un error genérico al versionar el objeto");
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			}
		} else if (exception instanceof Exception) {
			String cause = "MOCK CAUSE";
			if (cause.indexOf("Property not found") > -1) {
				faultInfo = new FaultInfoBean("CRT009");
				faultInfo.setFaultString("Alguna propiedad no existe: " + cause);
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			} else if (cause.indexOf("is not a registered core type") > -1) {
				faultInfo = new FaultInfoBean("CRT010");
				faultInfo.setFaultString("El tipo no existe: " + cause);
				faultEx = new UpdateContentException(exception.getMessage(), faultInfo);
			}
		}
		return faultEx;
	}

	/**
	 * Método que captura y tipifica las excepciones que se pueden originar en los métodos de búsqueda de los servicios.
	 * @param exception {@link Exception} lanzada desde el servicio
	 * @return Excepción tipificada que se va a devolver al cliente
	 */
	private AbstractContentException buildSearchException(Exception exception) {
		FaultInfoBean faultInfo;
		ContentSearchException faultEx=null;
		if (exception instanceof CmisRuntimeException) {
			faultInfo = new FaultInfoBean("SRC001");
			faultInfo.setFaultString("Objeto " + exception.getMessage() + " no encontrado");
			faultEx = new ContentSearchException("Objeto " + exception.getMessage() + " no encontrado", faultInfo);
		} // Cliente NUXEO
		else if (exception instanceof SCMSException) {
			faultInfo = new FaultInfoBean("SRC001");
			faultInfo.setFaultString("Objeto " + ((SCMSException) exception).getInfoException().getIdentificador() + " no encontrado");
			faultEx = new ContentSearchException("Objeto " + ((SCMSException) exception).getInfoException().getIdentificador() + " no encontrado", faultInfo);
		} // Caso rest 
		else if (exception instanceof Exception) { 
			String cause = "MOCK CAUSE";
			faultInfo = new FaultInfoBean("SRC002");
			faultInfo.setFaultString("Objeto: " + cause+ " no encontrado");
			faultEx = new ContentSearchException(exception.getMessage(), faultInfo);
		}
		return faultEx;
	}

	/**
	 * Método que captura y tipifica las excepciones que se pueden originar en los métodos en los que los datos a devolver se extraen de un objeto
	 * identificado por su id (p.ej.: findById, deleteById, etc.).
	 * @param exception {@link Exception} lanzada desde el servicio
	 * @return Excepción tipificada que se va a devolver al cliente
	 */
	private AbstractContentException buildFindException(Exception exception) {
		//Si falla la búsqueda por id en los soap se lanza un CmisObjectNotFoundException en los rest un RemoteException
		FaultInfoBean faultInfo;
		RepositoryObjectNotFoundException faultEx=null;
		//Caso soap
		if (exception instanceof CmisObjectNotFoundException) {
			faultInfo = new FaultInfoBean("FND001");
			faultInfo.setFaultString("No se ha encontrado el objeto con identificador " + exception.getMessage());
			faultEx = new RepositoryObjectNotFoundException("No se ha encontrado el objeto con identificador " + exception.getMessage(), faultInfo);
		} // Cliente NUXEO
		else if (exception instanceof SCMSException) {
			faultInfo = new FaultInfoBean("FND001");
			faultInfo.setFaultString("Objeto " + ((SCMSException) exception).getInfoException().getIdentificador() + " no encontrado");
			faultEx = new RepositoryObjectNotFoundException("Objeto " + ((SCMSException) exception).getInfoException().getIdentificador() + " no encontrado", faultInfo);
		} // Caso rest 
		else if (exception instanceof Exception) { 
			String cause = "MOCK CAUSE";
			if (cause.indexOf("Failed to get document") > -1) {
				faultInfo = new FaultInfoBean("FND002");
				faultInfo.setFaultString("No se ha encontrado el documento: " + cause);
				faultEx = new RepositoryObjectNotFoundException(exception.getMessage(), faultInfo);
			}
		}
		return faultEx;
	}
	
	private AbstractContentException buildDefaultException(Exception exception) {
		FaultInfoBean faultInfo = new FaultInfoBean("GNR005");
		faultInfo.setFaultString("Ha ocurrido una excepción no definida en el servicio de contenido");
		return new ContentServiceException(exception.getMessage(), faultInfo);
	}
}
