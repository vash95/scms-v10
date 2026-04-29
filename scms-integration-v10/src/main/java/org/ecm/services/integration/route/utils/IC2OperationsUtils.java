package org.ecm.services.integration.route.utils;

import java.io.BufferedInputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.chemistry.opencmis.commons.PropertyIds;
import org.apache.commons.lang3.StringUtils;
import org.ecm.services.exception.SCMSException;
import org.ecm.services.integration.route.constants.CamelConstants;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import com.minsait.ecm.ic2.connector.bean.ContentBean;
import com.minsait.ecm.ic2.connector.bean.DocumentBean;
import com.minsait.ecm.ic2.connector.bean.SearchBean;
import com.minsait.ecm.ic2.connector.enums.Version;
import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;
import com.minsait.ecm.ic2.connector.exceptions.IC2ConnectorException;
import com.minsait.ecm.ic2.connector.operations.IC2Operations;
import com.minsait.ecm.ic2.connector.operations.impl.IC2OperationsImpl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Configuration
public class IC2OperationsUtils {
	

	final org.slf4j.Logger logger = LoggerFactory.getLogger("content");
	
	public List<DocumentBean> searchByQuery(Exchange exchange, String query) throws SCMSException {
		IC2Operations ic2Operations = getIc2Client(exchange);
		List<DocumentBean> documentos = searchByQuery(ic2Operations, query);
		disconnect(ic2Operations);
		return documentos;
	}
	
	public DocumentBean findDocumentById(Exchange exchange, boolean isDocument) throws SCMSException {
		return findDocumentById(exchange, isDocument, exchange.getIn().getBody(String.class));
	}
	
	public DocumentBean findDocumentById(Exchange exchange, boolean isDocument, String id) throws SCMSException {
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return findByIdV10V5(ic2Operations, id, isDocument);
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}
	
	public List<DocumentBean> findDocumentsById(Exchange exchange) throws SCMSException {
		IC2Operations ic2Operations = null;
		List<DocumentBean> docs = new ArrayList<>();
		try {
			ic2Operations = getIc2Client(exchange);
			List<String> ids = getIdsFromExchange(exchange);
			for (int i = 0; i < ids.size(); i++) {
				try {
					DocumentBean doc = findByIdV10V5(ic2Operations, ids.get(i), true);
					if (null != doc) {
						docs.add(doc);
					}
				} catch (SCMSException e) {
					if (e.getInfoException().getCode().equals(ErrorCode.DOCUMENT_NOT_FOUND)) {
						log.info("No se ha encontrado el documento {}", ids.get(i));
						continue;
					}
				} catch (Exception e) {
					throw new SCMSException(e, new InfoExceptionBuilder().description("Se ha producido un error genérico al obtener el documento").identificador(ids.get(i))
							.code(ErrorCode.GET_DOCUMENT_EXCEPTION).build());
				}
			}
			return docs;
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}
	
	private List<DocumentBean> searchByQuery(IC2Operations ic2Operations, String query) throws SCMSException {
		try {
			SearchBean searchBean = ic2Operations.search().searchByQuery(BeanUtils.getSearchBean(query), CamelConstants.DEFAULT_REPOSITORY);
			return searchBean.getDocuments();
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al realizar una búsqueda en ic2v10. Query: {}. Error: {}", query, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al realizar una búsqueda en ic2v10").query(query).build());
		} catch (Exception e) {
			log.error("Se ha producido un error genérico al realizar una búsqueda en ic2v10. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error genérico al realizar una búsqueda en ic2v10").code(ErrorCode.SEARCH_DOCUMENTS_EXCEPTION).query(query).build());
		}
	}
	
	public void deleteById(Exchange exchange, String id, boolean logicalDelete, boolean isDocument) throws SCMSException {
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			if (isDocument) {
				ic2Operations.document().deleteDocument(id, logicalDelete, CamelConstants.DOCUMENT_DELETE_TRANSITION);
			} else {
				ic2Operations.folder().deleteFolderById(CamelConstants.DEFAULT_REPOSITORY, id, logicalDelete);
			}
		} catch (SCMSException e) {
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al eliminar el documento {}. Error: {}", id, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al eliminar el documento en ic2v10").identificador(id).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al eliminar el documento {}. Error: {}", id, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al eliminar el documento en ic2v10").code(ErrorCode.DELETE_DOCUMENT).identificador(id).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
		logger.info("Se ha eliminado el documento con id "+ id);
	}

	public ContentBean getContent(Exchange exchange, String id) throws SCMSException {
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return ic2Operations.content().getContent(id, CamelConstants.DEFAULT_REPOSITORY);
		} catch (SCMSException e) {
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al obtener el contenido del documento {}. Error: {}", id, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al obtener el contenido del documento en ic2v10").identificador(id).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al obtener el contenido del documento {}. Error: {}", id, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al obtener el contenido del documento en ic2v10").code(ErrorCode.GET_CONTENT_INTERNAL_SERVER_ERROR).
					identificador(id).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}
	
	public DocumentBean createFolder(Exchange exchange) throws SCMSException {
		DocumentBean folderBean = (DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDER);
		return createFolder(exchange, folderBean);
	}
	
	public DocumentBean createFolder(Exchange exchange, DocumentBean folderBean) throws SCMSException {
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return ic2Operations.folder().createFolder(folderBean);
		} catch (SCMSException e) {
			e.getInfoException().setCreateOperation(true);
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al crear la carpeta en ic2v10. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al crear la carpeta en ic2v10").parentPath(folderBean.getParentPath())
					.createOperation(true).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al crear la carpeta en ic2v10. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al crear la carpeta en ic2v10").code(ErrorCode.CREATE_DOCUMENT_PROPERTIES)
					.parentPath(folderBean.getParentPath()).createOperation(true).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}

	public DocumentBean createDocument(Exchange exchange,Boolean binario) throws SCMSException {
		
		DocumentBean docBean = (DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_DOCUMENT);
		if (StringUtils.isNotBlank(docBean.getId())) {
			docBean.addProperty(CamelConstants.CMIS_PROPERTY_ID_MIGRADO, docBean.getId());
		}

		if(binario) {
			if (exchange.getIn().getBody() != null) {
				BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
				ContentBean content = new ContentBean();
				content.setContent(source);
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
				docBean.setContent(content);
			}
		}
		
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return ic2Operations.document().createDocument(docBean);
		} catch (SCMSException e) {
			e.getInfoException().setCreateOperation(true);
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al crear el documento. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al crear el documento en ic2v10").createOperation(true).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al crear el documento. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al crear el documento en ic2v10").code(ErrorCode.CREATE_DOCUMENT_CONTENT).createOperation(true).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}

	public DocumentBean updateFolder(Exchange exchange) throws SCMSException {
		DocumentBean folderBean = (DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDER);
		DocumentBean ic2Bean = null;
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			if (StringUtils.isNotBlank(folderBean.getPath())) {
				ic2Bean = getFolderByPath(ic2Operations, folderBean.getPath());
			} else {
				ic2Bean = getFolderById(ic2Operations, folderBean.getId());
			}
			if (null != ic2Bean) {
				ic2Bean.setProperties(ic2Bean.getProperties());
				return ic2Operations.folder().updateFolder(ic2Bean);
			}
			return null;
		} catch (SCMSException e) {
			e.getInfoException().setCreateOperation(false);
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al actualizar la carpeta {}. Error: {}", ic2Bean.getPath(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al actualizar la carpeta en ic2v10").path(folderBean.getPath())
					.identificador(folderBean.getId()).createOperation(false).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al actualizar la carpeta. Error: {}", ic2Bean.getPath(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al actualizar la carpeta en ic2v10").code(ErrorCode.UPDATE_DOCUMENT_PROPERTIES).path(folderBean.getPath())
					.identificador(folderBean.getId()).createOperation(false).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}
	
	public DocumentBean getFolderByPath(Exchange exchange, String path) throws SCMSException {
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return getFolderByPath(ic2Operations, path);
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	}

	private DocumentBean getFolderByPath(IC2Operations ic2Operations, String path) throws SCMSException {
		try {
			return ic2Operations.folder().getFolderByPath(CamelConstants.DEFAULT_REPOSITORY, path);
		} catch (IC2ConnectorException e) {
			if (e.getCode().equals(ErrorCode.DOCUMENT_NOT_FOUND.getCode())) {
				log.info("La carpeta {} no existe.", path);
				return null;
			}
			log.error("Se ha producido un error al obtener la carpeta {}. Error: {}", path, e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al obtener la carpeta en ic2v10").path(path).build());
		} catch (Exception e) {
			log.error("Se ha producido un error genérico al obtener una carpeta por path en ic2v10. Error: {}", e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error genérico al obtener la carpeta en ic2v10").code(ErrorCode.GET_DOCUMENT_EXCEPTION).path(path).build());
		}
	}
	
	private DocumentBean getFolderById(IC2Operations ic2Operations, String id) throws SCMSException {
		return findByIdV10V5(ic2Operations, id, false);
	}
	

	public DocumentBean updateDocument(Exchange exchange, Boolean binario) throws SCMSException {
		DocumentBean docBean = (DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_DOCUMENT);
		DocumentBean ic2Bean = null;
		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			ic2Bean = findByIdV10V5(ic2Operations, docBean.getId(), true);
			ic2Bean.setType(docBean.getType());
			ic2Bean.setName(docBean.getName());
			ic2Bean.setTitle(docBean.getName());
			if (null != ic2Bean && !isDeleteDocument(ic2Bean)) {
				ic2Bean.setProperties(docBean.getProperties());
				if (!StringUtils.equals(docBean.getId(), ic2Bean.getId())) {
					ic2Bean.addProperty(CamelConstants.CMIS_PROPERTY_ID_MIGRADO, docBean.getId());
				}

				if(binario) {
					if (exchange.getIn().getBody() != null) {
						BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
						if (null != source) {
							ContentBean content = new ContentBean();
							content.setContent(source);
							content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
							content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
							ic2Bean.setContent(content);
						}
					}
				}
				return ic2Operations.document().updateDocument(ic2Bean, Version.NONE);
			}
			throw new Exception("Documento no encontrado");
		} catch (SCMSException e) {
			e.getInfoException().setCreateOperation(false);
			throw e;
		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al actualizar el documento {}. Error: {}", ic2Bean.getId(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al actualizar el documento en ic2v10").identificador(docBean.getId())
					.createOperation(false).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al actualizar el documento documento {}. Error: {}", ic2Bean.getId(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al actualizar el documento en ic2v10").code(ErrorCode.UPDATE_DOCUMENT_PROPERTIES).
					identificador(docBean.getId()).createOperation(false).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}
	
	}

	public DocumentBean updateDocumentBinary(DocumentBean docBean, Exchange exchange) throws SCMSException {

		IC2Operations ic2Operations = null;
		try {
			ic2Operations = getIc2Client(exchange);
			return ic2Operations.document().updateDocument(docBean, Version.NONE);

		} catch (IC2ConnectorException e) {
			log.error("Se ha producido un error al actualizar el documento {}. Error: {}", docBean.getId(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al actualizar el documento en ic2v10").identificador(docBean.getId())
					.createOperation(false).build());
		} catch (Exception e) {
			log.error("Se ha producido un error general al actualizar el documento documento {}. Error: {}", docBean.getId(), e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error al actualizar el documento en ic2v10").code(ErrorCode.UPDATE_DOCUMENT_PROPERTIES).
					identificador(docBean.getId()).createOperation(false).build());
		} finally {
			if (null != ic2Operations) {
				disconnect(ic2Operations);
			}
		}

	}

	public boolean isDeleteDocument(DocumentBean docBean) {
		if (docBean.getState().equals(CamelConstants.DOCUMENT_DELETED_STATE) || docBean.getState().equals(CamelConstants.DOCUMENT_ELIMINADO_STATE)) {
			return true;
		}
		return false;
	}

	private IC2Operations getIc2Client(Exchange exchange) throws SCMSException {
		log.debug("Estableciendo conexión con IC2...");
		try {
			IC2Operations ic2Client = new IC2OperationsImpl();
			ic2Client.connectBasicAuth(BeanUtils.getCredentials(exchange));
			log.debug("Conexión establecida con IC2.");
			return ic2Client;
		} catch (IC2ConnectorException e) {
			log.error(e.getMessage());
			throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("Error al iniciar sesión en ic2v10").build());
		} catch (Exception e) {
			log.error("Se ha producido un error genérico al intentar obtener la sesión en ic2v10");
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error general al iniciar sesión en ic2v10").code(ErrorCode.CONNECT_EXCEPTION).build());
		}
	}
	
	private void disconnect(IC2Operations ic2Operations) {
		ic2Operations.disconnect();
	}
	
	private DocumentBean findByIdV10V5(IC2Operations ic2Operations, String id, boolean isDocument) throws SCMSException {
		try {
			if (isDocument) {
				return ic2Operations.document().getDocumentById(id);
			} else {
				return ic2Operations.folder().getFolderById(CamelConstants.DEFAULT_REPOSITORY, id);
			}
		} catch (IC2ConnectorException e) {
			if (StringUtils.equals(e.getCode(), ErrorCode.DOCUMENT_NOT_FOUND.getCode())) {
				String query = "SELECT * FROM Document WHERE ecm:mixinType != 'HiddenInNavigation' AND ecm:isProxy = 0 AND ecm:isVersion = 0 AND ecm:isTrashed = 0 AND mig:id_migrado = '" + id +"'";
				List<DocumentBean> docs = searchByQuery(ic2Operations, query);
				if (!docs.isEmpty() && docs.size() == 1) {
					return docs.get(0);
				} else {
					//log.error("No se ha encontrado el identificador o hay varios documentos con el mismo id de la versión anterior");
					throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("No se ha encontrado el documento por el id").identificador(id).build());
				}					
			} else {
				//log.error("No se ha podido obtener la sesión");
				throw new SCMSException(e, new InfoExceptionBuilder().ic2ConnectorException(e).description("No se ha encontrado el documento por el id").identificador(id).build());
			}
		} catch (Exception e) {
			//log.error("Se ha producido un error genérico al intentar obtener el id {} en ic2v10", id);
			throw new SCMSException(e, new InfoExceptionBuilder().description("Error general al obtener el id en ic2v10").code(ErrorCode.GET_DOCUMENT_EXCEPTION).build());
		}
	}
	
	public List<DocumentBean> getActiveDocuments(List<DocumentBean> docsBean) {
		List<DocumentBean> activeDocs = new ArrayList<>();
		for (int i = 0; i < docsBean.size(); i++) {
			if (!isDeleteDocument(docsBean.get(i))) {
				activeDocs.add(docsBean.get(i));
			} else {
				//log.info("El documento {} ({}) se encuentra en estado Eliminado", docsBean.get(i).getTitle(), docsBean.get(i).getId());
			}
		}
		return activeDocs;
	}

	/**
	 * Extrae del mensaje de intercambio una lista de ids de documentos
	 * 
	 * @param exchange
	 *            Mensaje de intercambio
	 * 
	 * @return Lista con los ids extraídos del mensaje de intercambio
	 */
	public static List<String> getIdsFromExchange(Exchange exchange) {
		List<String> listIds = new ArrayList<String>();
		Object[] listBody = null;

		// Se recupera la lista de Identificadores
		listBody = exchange.getIn().getBody(Object[].class);
		for (int i = 0; i < listBody.length; i++) {
			if (listBody[i] instanceof ArrayList) {
				listIds = (List<String>) listBody[i];
			}
		}
		return listIds;
	}

	public static Exchange removeIdsInExchange(Exchange exchange, List<String> oldIds) {
		Object[] listBody = exchange.getIn().getBody(Object[].class);

		if (listBody != null) {
			for (int i = 0; i < listBody.length; i++) {
				if (listBody[i] instanceof ArrayList) {
					List<String> listIds = (List<String>) listBody[i];
					listIds.removeAll(oldIds);
					listBody[i] = listIds;
					exchange.getIn().setBody(listBody);
				}
			}
		}
		return exchange;
	}

	public static Exchange removeIdsInExchange(Exchange exchange, String oldId) {
		Object[] listBody = exchange.getIn().getBody(Object[].class);

		if (listBody != null) {
			for (int i = 0; i < listBody.length; i++) {
				if (listBody[i] instanceof ArrayList) {
					List<String> listIds = (List<String>) listBody[i];
					listIds.remove(oldId);
					listBody[i] = listIds;
					exchange.getIn().setBody(listBody);
				}
			}
		}
		return exchange;
	}


	public List<DocumentBean> checkMigrationId(List<DocumentBean> docList) {
		List<DocumentBean> docs = new ArrayList<>();
		for (int i = 0; i < docList.size(); i++) {
			docs.add(checkMigrationId(docList.get(i)));
		}
		return docs;
	}
	
	public DocumentBean checkMigrationId(DocumentBean doc) {
		if (doc.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) doc.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))) {
			doc.setId((String) doc.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
		}
		return doc;
	}
}
