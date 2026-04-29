package org.ecm.services.integration.route;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.Exchange;
import org.apache.chemistry.opencmis.commons.PropertyIds;
import org.apache.chemistry.opencmis.commons.exceptions.CmisObjectNotFoundException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.cxf.attachment.AttachmentDataSource;
import org.ecm.services.exception.SCMSException;
import org.ecm.services.integration.route.constants.CamelConstants;
import org.ecm.services.integration.route.utils.IC2OperationsUtils;

import com.minsait.ecm.ic2.connector.bean.ContentBean;
import com.minsait.ecm.ic2.connector.bean.DocumentBean;
import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase que recoge las operaciones sobre objetos del repositorio a través del
 * automation client de nuxeo
 * 
 * @author indra
 *
 */
@Slf4j
public class IC2ClientService extends CmisServiceTransform {

	final Logger logger = LoggerFactory.getLogger("content");

	/**
	 * Busca un documento por query.
	 * 
	 * Extrae la query del mensaje de intercambio y la lanza a nuxeo, recoge los
	 * resultados y transforma el mensaje de intercambio con dichos datos
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	
	public void findByQuery(Exchange exchange) throws Exception {
		// Extrae la query
		String query = exchange.getIn().getBody(String.class);
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append(query);
		sbQuery.append((query.toLowerCase().indexOf("where")==-1) ? " WHERE " : " AND ");
		sbQuery.append("ecm:mixinType != 'HiddenInNavigation' AND ecm:isProxy = 0 AND ecm:isVersion = 0 AND ecm:isTrashed = 0 ");

		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		// Hace la consulta
		List<DocumentBean> documentos = ic2Operations.searchByQuery(exchange, sbQuery.toString());
		List<DocumentBean> activeDocs = ic2Operations.checkMigrationId(ic2Operations.getActiveDocuments(documentos));
		// Modifica el mensaje de intercambio con los resultados obtenidos
		exchange.getOut().setBody(activeDocs);
	}


	/**
	 * Busca un documento por su id (establecido en el mensaje de intercambio) y
	 * devuelve todas sus propiedades en el mensaje de intercambio
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * @throws Exception
	 */

	public void findById(Exchange exchange) throws Exception {
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		DocumentBean docBean = null;
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		if (StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_FOLDER) ||
				StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_AUTH_FOLDER)) {
			docBean = ic2Operations.findDocumentById(exchange, false);
		} else {


			Object[] objetos = findDocumentInCache(cacheFolder, exchange.getIn().getBody(String.class), true);
			if(objetos!=null) {
				docBean = (DocumentBean) objetos[1];
				if(docBean.getContent()==null){
					docBean=null;
				}
			}
			if (docBean == null) {
				docBean = ic2Operations.findDocumentById(exchange, true);
				if (!ic2Operations.isDeleteDocument(docBean)) {
					ContentBean contentBean = ic2Operations.getContent(exchange, docBean.getId());

					docBean.setContent(contentBean);
					createOrUpdateDocumentInCache(cacheFolder,docBean);
					docBean = (DocumentBean) findDocumentInCache(cacheFolder,docBean.getId(),true)[1];

					contentBean = docBean.getContent();
					AttachmentDataSource bds = new AttachmentDataSource(contentBean.getMimeType(), contentBean.getContent());
					bds.setName(contentBean.getFilename());
					exchange.setProperty(CamelConstants.CMIS_PROPERTY_CONTENTDATA, bds);
					bds.release();
					docBean.setContent(contentBean);



				} else {
					log.info("El documento {} ({}) está en estado Eliminado", docBean.getTitle(), docBean.getId());
					throw new CmisObjectNotFoundException(docBean.getId());
				}
			} else {
				AttachmentDataSource bds = new AttachmentDataSource(docBean.getContent().getMimeType(), docBean.getContent().getContent());
				bds.setName(docBean.getContent().getFilename());
				exchange.setProperty(CamelConstants.CMIS_PROPERTY_CONTENTDATA, bds);
				bds.release();
			}

		}
		if (null != docBean) {
			exchange.getOut().setBody(ic2Operations.checkMigrationId(docBean));
		}
	}

	/**
	 * Extrae los identificadores de los documentos que se quieren buscar, los
	 * busca y los añade a una lista de documentos que finalmente se añade como
	 * cuerpo del mensaje que se va a devolver.
	 * 
	 * En el caso de que el id sea no válido, es decir, que se refiera a un
	 * documento que no existe se pasará a analizar otros ids sin lanzar
	 * excepcion pero informando en la consola del error
	 * 
	 * @param exchange
	 *            Mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void findByListIds(Exchange exchange) throws Exception {
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();

		List<DocumentBean> activeDocuments = new ArrayList<DocumentBean>();
		List<String> ids = IC2OperationsUtils.getIdsFromExchange(exchange);
		List<String> idsToRemove = new ArrayList<>();
		List<DocumentBean> documentsCache = new ArrayList<>();
		 for(String id : ids){
			 DocumentBean doc = null;
			 Object[] objetos = findDocumentInCache(cacheFolder, id, false);
			 if(objetos!=null) {
				 doc = (DocumentBean) objetos[1];
			 }
			 if(doc!=null){
				 if (!StringUtils.equals(doc.getState(), CamelConstants.DOCUMENT_DELETED_STATE)) {
					 documentsCache.add(doc);
				 }
				idsToRemove.add(id); 
			}
			
		}
		 exchange=IC2OperationsUtils.removeIdsInExchange(exchange,idsToRemove);


		 ids = IC2OperationsUtils.getIdsFromExchange(exchange);
		 if(!ids.isEmpty()){
			 List<DocumentBean> documentsIC2 = ic2Operations.findDocumentsById(exchange);
			 activeDocuments= ic2Operations.getActiveDocuments(documentsIC2);
		 }

		for( DocumentBean docActive :activeDocuments) {
			createOrUpdateDocumentInCache(cacheFolder, docActive);
		}
		 activeDocuments =  ic2Operations.checkMigrationId(activeDocuments);
		 activeDocuments.addAll(documentsCache);
		 exchange.getOut().setBody((Object) activeDocuments);
	}
	
	/**
	 * Borra un documento por id utilizando el Nuxeo Automation Client
	 * 
	 * @param exchange
	 *
	 * @throws Exception
	 */

	public void deleteById(Exchange exchange) throws Exception {
		boolean isDocument = StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_DOCUMENT) ||
				StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_AUTH_DOCUMENT);
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();

		DocumentBean docBeanCache = null;
		String idV10 = "";
		Object[] objetos =  findDocumentInCache(cacheFolder, exchange.getIn().getBody(String.class), true);
		if(objetos!=null) {
			docBeanCache = (DocumentBean) objetos[1];
			idV10 = (String) objetos[0];
		}

		if(docBeanCache!=null) {
			ic2Operations.deleteById(exchange, idV10, CamelConstants.HARD_DELETE, isDocument);
			deleteDocumentInCache(cacheFolder, idV10);
			if (docBeanCache.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) docBeanCache.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))){
				deleteDocumentInCache(cacheFolder, (String) docBeanCache.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
			}

		}else {

			DocumentBean docBean = ic2Operations.findDocumentById(exchange, isDocument);
			if (null != docBean) {
				ic2Operations.deleteById(exchange, docBean.getId(), CamelConstants.HARD_DELETE, isDocument);
				deleteDocumentInCache(cacheFolder,docBean.getId());
				if (docBean.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))){
					deleteDocumentInCache(cacheFolder, (String) docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
				}
			}
		}
	}

	/**
	 * Cambio el ciclo de vida del documento
	 * 
	 * @param exchange
	 *
	 * @throws Exception
	 */

	public void changeDocumentLifeCycle(Exchange exchange) throws Exception {
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);

		DocumentBean docBeanCache = null;
		Object[] objetos =  findDocumentInCache(cacheFolder, exchange.getIn().getBody(String.class), true);
		String idV10 = "";
		if(objetos!=null) {
			docBeanCache = (DocumentBean) objetos[1];
			idV10 = (String) objetos[0];
		}

		if(docBeanCache!=null) {
			ic2Operations.deleteById(exchange, idV10, CamelConstants.LOGICAL_DELETE, true);
			deleteDocumentInCache(cacheFolder, idV10);
			if (docBeanCache.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) docBeanCache.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))){
				deleteDocumentInCache(cacheFolder, (String) docBeanCache.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
			}
		}else {
			DocumentBean document = ic2Operations.findDocumentById(exchange, true);
			if (null != document) {
				ic2Operations.deleteById(exchange, document.getId(), CamelConstants.LOGICAL_DELETE, true);
				deleteDocumentInCache(cacheFolder, document.getId());
				if (document.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) document.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))){
					deleteDocumentInCache(cacheFolder, (String) document.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
				}
			}
		}
	}

	/**
	 * Crea un documento utilizando el Nuxeo Automation Client
	 * 
	 * @param exchange
	 *            mensaje de intercambio
	 * @throws Exception
	 */

	public void create(Exchange exchange) throws Exception {
		DocumentBean docBean = null;
		DocumentBean v5doc = null;
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		if (StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_FOLDER) || 
				StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_AUTH_FOLDER)) {
			docBean = ic2Operations.createFolder(exchange);
		} else {
			ContentBean content = null;
			docBean = ic2Operations.createDocument(exchange,false);

			if (exchange.getIn().getBody() != null) {

				BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
				byte[] contentBytesArray = readAllBytes(source);
				ByteArrayInputStream inputStream1 = new ByteArrayInputStream(contentBytesArray);
				ByteArrayInputStream inputStream2 = new ByteArrayInputStream(contentBytesArray);
				ByteArrayInputStream inputStream3 = new ByteArrayInputStream(contentBytesArray);


				content = new ContentBean();
				content.setContent(inputStream1);  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));

				docBean.setContent(content);

				createOrUpdateDocumentInCache(cacheFolder, docBean);

				content = new ContentBean();
				content.setContent(new BufferedInputStream(inputStream2));  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
				docBean.setContent(content);

				content = new ContentBean();
				content.setContent(new BufferedInputStream(inputStream3));  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));


			}else {
				createOrUpdateDocumentInCache(cacheFolder, docBean);
			}

			if (exchange.getIn().getBody() != null) {
				updateBinarioThread(exchange, docBean, ic2Operations,cacheFolder);
			}

			v5doc = docBean;

			v5doc = ic2Operations.checkMigrationId(v5doc);
			if(!v5doc.getId().equals(docBean.getId())) {
				v5doc.setContent(content);
				createOrUpdateDocumentInCache(cacheFolder, v5doc);
			}


			docBean = v5doc;

		}


		logger.info("Se ha creado el documento {} con estos parametros: {} ", docBean.getId() ,docBean.getProperties().toString());
		//Se añade al mensaje de salida el id del documento creado
		exchange.getOut().setBody(docBean.getId());
	}


	/**
	 * Actualiza las propieades del documento especificadas en el mapa de
	 * propiedades de
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * 
	 * @throws Exception
	 */

	public void update(Exchange exchange) throws Exception {
		DocumentBean ic2Bean = null;
		DocumentBean v5doc = null;
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		if (StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_FOLDER) ||
				StringUtils.equals(exchange.getFromRouteId(), CamelConstants.CAMEL_ROUTE_AUTH_FOLDER)) {
			ic2Bean = ic2Operations.updateFolder(exchange);
		} else {

			ic2Bean = ic2Operations.updateDocument(exchange,false);

			ContentBean content = null;
			if (exchange.getIn().getBody() != null) {

				BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
				byte[] contentBytesArray = readAllBytes(source);
				ByteArrayInputStream inputStream1 = new ByteArrayInputStream(contentBytesArray);
				ByteArrayInputStream inputStream2 = new ByteArrayInputStream(contentBytesArray);
				ByteArrayInputStream inputStream3 = new ByteArrayInputStream(contentBytesArray);


				content = new ContentBean();
				content.setContent(inputStream1);  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));

				ic2Bean.setContent(content);

				createOrUpdateDocumentInCache(cacheFolder, ic2Bean);

				content = new ContentBean();
				content.setContent(new BufferedInputStream(inputStream2));  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
				ic2Bean.setContent(content);

				content = new ContentBean();
				content.setContent(new BufferedInputStream(inputStream3));  // Usar el array de bytes para crear un nuevo flujo
				content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
				content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));


			}else {
				createOrUpdateDocumentInCache(cacheFolder, ic2Bean);
			}


			if (exchange.getIn().getBody() != null) {
				updateBinarioThread(exchange, ic2Bean, ic2Operations, cacheFolder);
			}

			v5doc = ic2Bean;
			v5doc = ic2Operations.checkMigrationId(v5doc);
			if(!v5doc.getId().equals(ic2Bean.getId())) {
				v5doc.setContent(content);
				createOrUpdateDocumentInCache(cacheFolder, v5doc);
			}

			ic2Bean = v5doc;


		}
		logger.info("Se ha actualizado el documento " + ic2Bean.getId() + "con estos parametros: "+ ic2Bean.getProperties().toString());
		exchange.getOut().setBody(ic2Bean.getId());
	}

	/**
	 * Crea la ruta de carpetas del fichero en caso de no existir y esté
	 * especificado en el mensaje de intercambio que se desea crear dicha ruta.
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void createPathIfNotExist(Exchange exchange) throws Exception {
		Boolean createPath = true;
		//Si es de tipo Folder createPath siempre va a ser True, en caso contrario se consulta
		if (exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDER)==null) {
			//Si se ha especificado en el exchange que se desea crear la ruta del fichero
			createPath = (Boolean) exchange.getIn().getHeader(CamelConstants.CAMEL_CREATEPATH_FLAG);
		}

		if (createPath) {
			
			IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
			String path = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDERPATH);
			//log.info("Path recibido" + path);
			//Se van creando de uno en uno los directorios
			String[] dirTree = path.split("/");
			//log.info("Path separado " + String.join(",", Arrays.asList(dirTree)));
			String pathParent = "";
			for (int i = 1; i < dirTree.length; i++) {
				pathParent += dirTree[i - 1] + "/";
			//	log.info("Padre:" + pathParent);
				log.info("Path Completo: "+ pathParent + dirTree[i]);
				if (null == ic2Operations.getFolderByPath(exchange, pathParent + dirTree[i])) {
					log.info("No existe");
					DocumentBean docBean = new DocumentBean();
					docBean.setName(dirTree[i]);
					docBean.setTitle(dirTree[i]);
					docBean.setType("Folder");
					docBean.setParentPath(pathParent);
					ic2Operations.createFolder(exchange, docBean);
				}
			}
		}
	}

	/**
	 * Busca el documento cuyo id se pasa en el mensaje (si se pasa):
	 * si este existe actualiza el documento:
	 * si actualiza contenido sube la versión mayor
	 * si actualiza propiedades, sube la versión menor
	 * si no existe crea el documento
	 * 
	 * @param exchange
	 *            Mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void createOrUpdate(Exchange exchange) throws Exception {
		String cacheFolder = (String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CACHE_FOLDER);
		boolean isDocument = (exchange.getIn().getHeader(CamelConstants.CAMEL_DOCUMENT) != null);
		IC2OperationsUtils ic2Operations = new IC2OperationsUtils();
		DocumentBean ic2Bean = null;
		DocumentBean v5doc = null;



		//Se busca el documento y en caso de que falle su búsqueda se crea, en caso contrario se actualiza
		try {
			String id = (isDocument) ? ((DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_DOCUMENT)).getId() :
				((DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDER)).getId();
			if (StringUtils.isNotBlank(id)) {

				Object[] objetos = findDocumentInCache(cacheFolder,id,true);
				if(objetos!=null) {
					ic2Bean = (DocumentBean) objetos[1];
				}

				if(ic2Bean==null) {
					ic2Bean = ic2Operations.findDocumentById(exchange, isDocument, id);
				}

				if (isDocument) {
					ic2Bean = ic2Operations.updateDocument(exchange,false);
					ContentBean content = null;
					if (exchange.getIn().getBody() != null) {

						BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
						byte[] contentBytesArray = readAllBytes(source);
						ByteArrayInputStream inputStream1 = new ByteArrayInputStream(contentBytesArray);
						int size = contentBytesArray.length;
						content = new ContentBean();
						content.setContent(new BufferedInputStream(inputStream1));  // Usar el array de bytes para crear un nuevo flujo
						content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
						content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
						content.setSize(size);

						ic2Bean.setContent(content);
						createOrUpdateDocumentInCache(cacheFolder, ic2Bean);



						Object[] test = Objects.requireNonNull(findDocumentInCache(cacheFolder, ic2Bean.getId(), true));

						DocumentBean ic2BeanBack = (DocumentBean) test[1];

						updateBinarioThread(exchange, ic2BeanBack, ic2Operations, cacheFolder);



					}else {
						createOrUpdateDocumentInCache(cacheFolder, ic2Bean);
					}

					ic2Bean = ic2Operations.checkMigrationId(ic2Bean);


				} else {
					ic2Bean = ic2Operations.updateFolder(exchange);
				}
			} else {
				try {
					 createPathIfNotExist(exchange);
					 if (isDocument) {


						 ic2Bean = ic2Operations.createDocument(exchange,false);

						 ContentBean content = null;
						 if (exchange.getIn().getBody() != null) {
							 BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
							 byte[] contentBytesArray = readAllBytes(source);
							 ByteArrayInputStream inputStream1 = new ByteArrayInputStream(contentBytesArray);
							 int size = contentBytesArray.length;

							 content = new ContentBean();
							 content.setContent(new BufferedInputStream(inputStream1));  // Usar el array de bytes para crear un nuevo flujo
							 content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
							 content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
							 content.setSize(size);

							 ic2Bean.setContent(content);

							 createOrUpdateDocumentInCache(cacheFolder, ic2Bean);


							 Object[] test = Objects.requireNonNull(findDocumentInCache(cacheFolder, ic2Bean.getId(), true));

							 DocumentBean ic2BeanBack = (DocumentBean) test[1];

							 updateBinarioThread(exchange, ic2BeanBack, ic2Operations, cacheFolder);


						 }else{
							 createOrUpdateDocumentInCache(cacheFolder, ic2Bean);
						 }


					 } else {
						 ic2Bean = ic2Operations.createFolder(exchange);
					 }
				 } catch (Exception ex) {
					 throw ex;
				 }
			}
		} catch (SCMSException e) {
			if (e.getInfoException().getCode().equals(ErrorCode.DOCUMENT_NOT_FOUND)) {
				log.info("El documento no existe.");
				try {
					 createPathIfNotExist(exchange);
					 if (isDocument) {

						 ContentBean content = null;
						 ic2Bean = ic2Operations.createDocument(exchange,false);

						 if (exchange.getIn().getBody() != null) {

							 BufferedInputStream source = (BufferedInputStream) exchange.getIn().getBody();
							 byte[] contentBytesArray = readAllBytes(source);
							 ByteArrayInputStream inputStream1 = new ByteArrayInputStream(contentBytesArray);
							 int size = contentBytesArray.length;

							 content = new ContentBean();
							 content.setContent(new BufferedInputStream(inputStream1));  // Usar el array de bytes para crear un nuevo flujo
							 content.setFilename((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));
							 content.setMimeType((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
							 content.setSize(size);

							 ic2Bean.setContent(content);

							 createOrUpdateDocumentInCache(cacheFolder, ic2Bean);


							 Object[] test = Objects.requireNonNull(findDocumentInCache(cacheFolder, ic2Bean.getId(), true));

							 DocumentBean ic2BeanBack = (DocumentBean) test[1];


							 updateBinarioThread(exchange, ic2BeanBack, ic2Operations, cacheFolder);




						 }else {
							 createOrUpdateDocumentInCache(cacheFolder, ic2Bean);
						 }

						 ic2Bean = ic2Operations.checkMigrationId(ic2Bean);



					 } else {
						 ic2Bean = ic2Operations.createFolder(exchange);
					 }
				 } catch (Exception ex) {
					 throw ex;
				 }
			 } else {
				 log.error("Se ha producido un error al crear o actualizar el documento");
				 throw e;
			 }
		}
		Map<String, Object> propertiesSendInRequest = ((DocumentBean) exchange.getIn().getHeader(CamelConstants.CAMEL_DOCUMENT)).getProperties();
		logger.info("Se ha creado/actualizado el documento " + ic2Bean.getId() + "con estos parametros: "+ propertiesSendInRequest);
		exchange.getOut().setBody(ic2Bean.getId());
	}



	public byte[] readAllBytes(InputStream inputStream) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		byte[] buffer = new byte[1024];
		int bytesRead;
		while ((bytesRead = inputStream.read(buffer)) != -1) {
			baos.write(buffer, 0, bytesRead);
		}
		return baos.toByteArray(); // Convertimos el contenido leído en un arreglo de bytes
	}

	private void updateBinarioThread(Exchange exchange, DocumentBean ic2Bean, IC2OperationsUtils ic2Operations, String cacheFolder) {
		ExecutorService executor = Executors.newSingleThreadExecutor();

		executor.submit(() -> {
			try {

				DocumentBean docActualizado = ic2Operations.updateDocumentBinary(ic2Bean, exchange);
				//createOrUpdateDocumentInCache(cacheFolder, docActualizado);

			} catch (SCMSException es) {
				throw new RuntimeException(es);
			} finally {
				executor.shutdown();
			}
		});
	}

	private void createOrUpdateDocumentInCache(String baseDirectory, DocumentBean docBean) {
		String folderPath = baseDirectory + File.separator + docBean.getId();
		File folder = new File(folderPath);

		try {
			// Verificar si la carpeta ya existe
			if (!folder.exists()) {
				boolean created = folder.mkdirs();  // Crea la carpeta si no existe
				if (created) {
					logger.info("Carpeta creada con éxito en: " + folderPath);
				} else {
					logger.error("No se pudo crear la carpeta en la ruta: " + folderPath);
				}
			} else {
				logger.info("La carpeta ya existe: {}", folderPath);
			}

			// Actualizar o guardar el contenido y los metadatos
			updateDocumentContentAndMetadata(folder, docBean);

			if(docBean.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_ID_MIGRADO) && StringUtils.isNotBlank((String) docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO))) {
				copyV10(folder, baseDirectory + File.separator +docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO));
			}

		} catch (Exception e) {
			logger.error("Error al manejar la carpeta: " + folderPath, e);
		}
	}

	private void copyV10(File folderV10, String folderv5) {

        try {
            FileUtils.copyFileToDirectory(new File(folderV10+File.separator+"document_metadata.json"),new File(folderv5));
			FileUtils.copyFileToDirectory(new File(folderV10+File.separator+"binarios"),new File(folderv5));
        } catch (IOException e) {
            logger.error("Error al copiar l carpeta V10 a V5");
        }


    }

	private boolean deleteDocumentInCache(String baseDirectory, String documentId) throws IOException {


		String folderPath = baseDirectory + File.separator + documentId;
		File folder = new File(folderPath);

		if(!folder.exists()){
			boolean created = folder.mkdirs();  // Crea la carpeta si no existe
			if (created) {
				logger.info("Carpeta creada con éxito en: " + folderPath);
			} else {
				logger.error("No se pudo crear la carpeta en la ruta: " + folderPath);
			}
		}



		// Crear el archivo marcador de eliminación
		File deletedMarker = new File(folder, documentId + ".deleted");
		if (!deletedMarker.exists()) {
			if (deletedMarker.createNewFile()) {
				logger.info("Documento marcado como eliminado: " + deletedMarker.getAbsolutePath());
			} else {
				logger.error("No se pudo marcar el documento como eliminado: " + deletedMarker.getAbsolutePath());
			}
		} else {
			logger.warn("El documento ya estaba marcado como eliminado: " + deletedMarker.getAbsolutePath());
			return false;
		}
		return true;
	}

	private boolean isDocumentDeleted(File folder, String documentId) {
		File deletedMarker = new File(folder, documentId + ".deleted");
		return deletedMarker.exists();
	}

	private void updateDocumentContentAndMetadata(File folder, DocumentBean docBean) throws IOException {
		// Archivo de metadatos: guardamos el Map<String, Object> como JSON
		File metadataFile = new File(folder, "document_metadata.json");

		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Object> currentProperties = null;

		// Si el archivo de metadatos existe, intentar leerlo
		if (metadataFile.exists()) {
			try {
				currentProperties = objectMapper.readValue(metadataFile, Map.class);
			} catch (IOException e) {
				logger.warn("No se pudo leer el archivo de metadatos existente. Se usará un nuevo conjunto.", e);
				currentProperties = new HashMap<>(); // En caso de error, creamos un nuevo HashMap
			}
		} else {
			// Si el archivo no existe, creamos un nuevo conjunto de propiedades
			currentProperties = new HashMap<>();
		}

		// Actualizar las propiedades con los valores nuevos
		Map<String, Object> newProperties = docBean.getProperties();
		if (newProperties != null) {
			for (Map.Entry<String, Object> entry : newProperties.entrySet()) {
				currentProperties.put(entry.getKey(), entry.getValue());
			}
		}

		// Actualizar propiedades específicas
		currentProperties.put("name", docBean.getTitle());
		currentProperties.put("idV10", docBean.getId());
		currentProperties.put("typename", docBean.getType());

		if (docBean.getContent() != null) {
			if (docBean.getProperties().get("file:content") != null) {
				currentProperties.put("file:content", docBean.getProperties().get("file:content"));
			} else {
				Map<String, Object> fileContent = new HashMap<>();
				fileContent.put("name", docBean.getContent().getFilename());
				fileContent.put("mime-type", docBean.getContent().getMimeType());
				fileContent.put("encoding", null);
				fileContent.put("digestAlgorithm", null);
				fileContent.put("digest", null);
				fileContent.put("length", docBean.getContent().getSize());
				fileContent.put("data", null);

				currentProperties.put("file:content", fileContent);
			}

			currentProperties.put("mimeType", docBean.getContent().getMimeType());
			currentProperties.put("size", docBean.getContent().getSize());
			currentProperties.put("filename", docBean.getContent().getFilename());
		}

		// Escribir el mapa actualizado de vuelta al archivo
		try {
			objectMapper.writeValue(metadataFile, currentProperties);
		} catch (IOException e) {
			logger.error("Error al escribir el archivo de metadatos.", e);
		}

		// Manejar el contenido binario (si viene como null, no se sobrescribe)
		if (docBean.getContent() != null ) {
			File contentFile = new File(folder, "binarios");
			// Guardar el nuevo contenido binario
			try (InputStream contentStream = docBean.getContent().getContent();
				 FileOutputStream fileOut = new FileOutputStream(contentFile)) {

				byte[] buffer = new byte[1024];
				int bytesRead;
				while ((bytesRead = contentStream.read(buffer)) != -1) {
					fileOut.write(buffer, 0, bytesRead);
				}
				logger.info("Contenido del documento guardado en: " + contentFile.getAbsolutePath());
			} catch (IOException e) {
				logger.error("Error al escribir el contenido del documento: " + contentFile.getAbsolutePath(), e);
				throw e;
			}
			try {
				String mimeType = Files.probeContentType(contentFile.toPath());
				currentProperties.put("mimeType", docBean.getContent().getMimeType());
				Map<String, Object> fileContent = (Map<String, Object>) currentProperties.get("file:content");
				fileContent.put("mime-type", mimeType);
				currentProperties.put("file:content", fileContent);
				objectMapper.writeValue(metadataFile, currentProperties);
			}catch (IOException e) {
				logger.error("Error al obtener el mimeType del contenido del documento: " + contentFile.getAbsolutePath(), e);
			}

		} else {
			// Si el contenido no viene, mantener el archivo existente
			logger.info("El contenido binario no se proporcionó. Se mantiene el archivo existente.");
		}
	}

	private Object[] findDocumentInCache(String baseDirectory, String documentId, Boolean unico) throws IOException {
		File folder = new File(baseDirectory + File.separator + documentId);

		// Validar que el directorio existe
		if (!folder.exists() || !folder.isDirectory()) {
			log.warn("El directorio {} no existe o no es válido.", folder.getPath());
			return null;
		}

		try {


			// Verificar si el documento está eliminado
			if (isDocumentDeleted(folder, documentId)) {
				if (unico) {
					//log.info("El documento ({}) está en estado Eliminado en la cache.", documentId);
					throw new CmisObjectNotFoundException(documentId);
				} else {
					DocumentBean docBean = new DocumentBean();
					docBean.setState(CamelConstants.DOCUMENT_DELETED_STATE);
					return new Object[]{"",docBean};
				}
			}

			// Referencias a los archivos de metadatos y binario
			File metadataFile = new File(folder, "document_metadata.json");
			File binaryFile = new File(folder, "binarios");

			// Validar la existencia de los archivos necesarios
			if (!metadataFile.exists() || !metadataFile.canRead()) {
				log.error("El archivo de metadatos {} no existe o no es legible.", metadataFile.getPath());
				return null;
			}


			// Inicializar el DocumentBean
			DocumentBean docBean = new DocumentBean();
			String idV10;
			// Cargar los metadatos
			try (FileInputStream metadataStream = new FileInputStream(metadataFile)) {
				ObjectMapper objectMapper = new ObjectMapper();
				Map<String, Object> properties = objectMapper.readValue(metadataStream, Map.class);

				// Mapear propiedades
				docBean.setId(documentId);
				docBean.setType((String) properties.remove("typename"));
				docBean.setName((String) properties.remove("name"));
				docBean.setTitle(docBean.getName());

				idV10 =(String) properties.remove("idV10");


				// Almacenar el resto de las propiedades
				docBean.setProperties(properties);
			} catch (IOException e) {
				log.error("Error al leer los metadatos del documento {}: {}", documentId, e.getMessage());
				throw new RuntimeException("No se pudo leer el archivo de metadatos.", e);
			}

			// Cargar el contenido binario si existe
			if (binaryFile.exists() && binaryFile.canRead() && unico) {
				try (FileInputStream binaryStream = new FileInputStream(binaryFile)) {
					//log.debug("Recuperando el contenido binario del documento {}", documentId);
					byte[] contentBytes = readAllBytes(binaryStream);
					
					ContentBean contentBean = new ContentBean();
					contentBean.setContent(new ByteArrayInputStream(contentBytes)); // Flujo repetible
					//log.debug("Recuperado el content del documento {}", documentId);
					contentBean.setMimeType((String) docBean.getProperties().remove("mimeType"));
					//log.debug("Recuperado el mimeType del documento {}", documentId);
					contentBean.setFilename((String) docBean.getProperties().remove("filename"));
					//log.debug("Recuperado el filename del documento {}", documentId);
					contentBean.setSize(((Integer) docBean.getProperties().remove("size")).longValue());
					//log.debug("Recuperado el size del documento {}", documentId);
					
					docBean.setContent(contentBean);
				} catch (IOException e) {
					log.error("Error al leer el contenido del documento {}: {}", documentId, e.getMessage());
					throw new RuntimeException("No se pudo leer el archivo binario.", e);
				}
			} else {
				log.warn("El archivo binario para el documento {} no está disponible.", documentId);
			}


			updateDateDirectory(baseDirectory,docBean,idV10);

			log.info("Documento encontrado en caché local: {}", documentId);
			return new Object[]{idV10,docBean};

		} catch (IOException e) {
			log.error("Error procesando documento {}: {}", documentId, e.getMessage());
			throw new RuntimeException("Error inesperado al procesar el documento.", e);
		}
	}

	private static void updateDateDirectory(String baseDirectory, DocumentBean docBean, String idV10) throws IOException {
		// Actualizar la fecha de modificación del directorio
		Runtime.getRuntime().exec(new String[]{"touch", baseDirectory+File.separator+idV10});
		String idMigrado = (String) docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_ID_MIGRADO);
		if(StringUtils.isNotBlank(idMigrado)){
			Runtime.getRuntime().exec(new String[]{"touch", baseDirectory+File.separator+idMigrado});
		}
	}

}
