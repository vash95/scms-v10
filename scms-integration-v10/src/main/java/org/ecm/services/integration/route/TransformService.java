package org.ecm.services.integration.route;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import javax.activation.DataHandler;

import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.chemistry.opencmis.commons.PropertyIds;
import org.apache.chemistry.opencmis.commons.exceptions.CmisConstraintException;
import org.apache.commons.lang3.StringUtils;
import org.apache.cxf.attachment.AttachmentDataSource;
import org.ecm.services.core.bean.Document;
import org.ecm.services.core.bean.Folder;
import org.ecm.services.core.bean.Property;
import org.ecm.services.core.bean.RepositoryObject;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.integration.route.constants.CamelConstants;
import org.ecm.services.integration.route.constants.ExceptionConstants;
import org.ecm.services.integration.route.utils.DateUtil;

import com.minsait.ecm.ic2.connector.bean.DocumentBean;

/**
 * Clase que recoge las operaciones sobre objetos del repositorio a través del
 * automation client de nuxeo
 * 
 * @author indra
 *
 */
@Slf4j
public class TransformService extends CmisServiceTransform {

	/**
	 * Máxima longitud del path de un documento
	 */
	public final static int DOCUMENT_PATH_MAX_LENGTH = 24;

	/**
	 * Transforma un documento en formato WS a uno en formato ic2.
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * @throws Exception
	 */
	public void document2ic2(Exchange exchange) throws Exception {


		// Recupera el documento del Body del exchange
		Document document = exchange.getIn().getBody(Document.class);
		log.info("Document recibido antes del mapeo:\n{}", document.getProperties().size());

		// Si no existe la propiedad name en el exchange de los ws se lanza una excepción.
		// La propiedad name del documento es obligatoria.
		if (document.getName() == null || document.getName().isEmpty()) {
			throw new CmisConstraintException(ExceptionConstants.NAME_PROPERTY_NOT_FOUND);
		}

		// Se transforma el mensaje de ws a mensaje de intercambio ic2 con los datos recopilados del documento
		setDocumentProperties(exchange, document);



		// Se establecen los datos asociados al contenido del documento
		if (document.getContentData() != null) {
			log.info("El documento contiene binario");
			exchange.getIn().setBody(new BufferedInputStream(document.getContentData().getInputStream()), BufferedInputStream.class);
			exchange.getIn().getHeaders().put(PropertyIds.CONTENT_STREAM_MIME_TYPE, document.getContentData().getContentType());
			exchange.getIn().getHeaders().put(PropertyIds.CONTENT_STREAM_FILE_NAME, document.getName());
		} else {
			exchange.getIn().setBody(null);
		}
	}

	/**
	 * Crea un documento ic2 y lo añade al Header del mensaje de intercambio.
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * 
	 * @param repositoryObject
	 *            {@RepositoryObject} objeto del repositorio cuyas propiedades
	 *            se van a transformar a propiedades ic2 a las que se van a
	 *            aplicar las pertinentes restricciones especificadas en un
	 *            fichero de configuración
	 * 
	 * @throws ContentServiceException
	 */
	protected void setDocumentProperties(Exchange exchange, RepositoryObject repositoryObject) {
		DocumentBean docBean = new DocumentBean();

		//Si no viene el name en el repositoryObject meter el title si existe
		if (repositoryObject.getProperties() != null && repositoryObject.getProperties().get(CamelConstants.CMIS_PROPERTY_TITLE)!=null) {
			repositoryObject.setName(repositoryObject.getProperties().get(CamelConstants.CMIS_PROPERTY_TITLE).getValue());
		}
		if (repositoryObject.getTypeName().equals(CamelConstants.CAMEL_GENERIC_CMIS_TYPE)) { 
			repositoryObject.setTypeName(CamelConstants.CAMEL_GENERIC_FILE_TYPE);
		}
		docBean.setType(repositoryObject.getTypeName());
		
		//Se trunca el name a 24 posiciones (igual que lo hace el gestor documental actual) para crear la referencia del documento en el gestor documental
		docBean.setId(repositoryObject.getId());
		if (docBean.getType().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
			docBean.setName(generateDocumentReference(repositoryObject.getName()));
		} else {
			docBean.setName(repositoryObject.getName());
		}
	//	log.info("Antes de mapear");
		log.info("Numero de Propiedades : "+ repositoryObject.getProperties().size());
		docBean.setProperties(getProperties(repositoryObject));
		if (docBean.getProperties().containsKey(CamelConstants.CMIS_PROPERTY_TITLE)) {
			docBean.setTitle((String) docBean.getProperties().get(CamelConstants.CMIS_PROPERTY_TITLE));
		} else {
			docBean.setTitle(docBean.getName());
		}
		//Se añade el documento o la carpeta al header del mensaje de intercambio
		if (docBean.getType().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
			exchange.getIn().getHeaders().put(CamelConstants.CAMEL_FOLDER, docBean);
		} else {
		//	log.info("DocumentBean creado:");
		//	log.info(" - properties: {}", docBean.getProperties());
			exchange.getIn().getHeaders().put(CamelConstants.CAMEL_DOCUMENT, docBean);
		//	log.info("DocumentBean añadido al header CAMEL_DOCUMENT");
		}
		if (StringUtils.isNotBlank((String) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDERPATH))) {
			docBean.setParentPath((String) exchange.getIn().getHeader(CamelConstants.CAMEL_FOLDERPATH));
		}
	}
	
	private Map<String, Object> getProperties(RepositoryObject repositoryObject) {
		Map<String, Object> properties = new HashMap<>();
		// Se procesan las propiedades personalizadas si aplica
		if (repositoryObject.getProperties() != null) {
			for (Map.Entry<String, Property> property : repositoryObject.getProperties().entrySet()) {
				Object value;
				try {
					value = DateUtil.parse(property.getValue().getValue());
				} catch (ParseException e) {
					// No es una fecha
					value = property.getValue().getValue();
					value = value.toString().replaceAll("^\\[|\\]$", "");
				}
				//log.info("Propiedad {} , Valor {}",property.getKey(),value);
				properties.put(property.getKey(), value);
			}
		}
		//log.info("Document recibido antes del mapeo:\n{}", properties.size());
		return properties;
	}

	/**
	 * Trunca el name de un objeto a las posiciones permitidas por el gestor
	 * documental y sustituye los símbolos no permitidos.
	 * De esta forma se consigue adaptar la referencia de un objeto a las
	 * restricciones del gestor documental.
	 * 
	 * @param name
	 *            {@link String} path que se quiere adaptar a las necesidades
	 *            del gestor documental.
	 * 
	 * @return Path válido para el gestor documental.
	 */
	public String generateDocumentReference(String name) {
		name = name.trim();
		if (name.length() > DOCUMENT_PATH_MAX_LENGTH) {
			name = name.substring(0, DOCUMENT_PATH_MAX_LENGTH).trim();
		}
		name = name.replace('/', '-');
		name = name.replace('\\', '-');

		return name;
	}

	/**
	 * Convierte un objeto propio del gestor documental a un objeto
	 * {@link Document} propio de los servicios.
	 * 
	 * @param doc
	 *            Objeto del gestor documental que se quiere convertir
	 * 
	 * @return Objeto convertido
	 * 
	 */
	 public RepositoryObject ic2Document (DocumentBean doc) {
		 // Se crea el tipo RepositoryObject para poder tratar Folder o Document por igual
		 RepositoryObject document = new RepositoryObject();
		
		 //Se crea e objeto Document de los servicios y se le van asignando las propiedades del objeto
		 //del gestor documental que se ha pasado por parámetro
		 document.setId(doc.getId());
		 document.setName(doc.getTitle());
		 document.setTypeName(doc.getType());
		
		 Map<String, Object> props = doc.getProperties();
		 if (props != null) {
			 Map<String, Property> customProperties = new HashMap<String, Property>();
			 try {
				 for (Map.Entry<String, Object> property : props.entrySet()) {
					 if (null != property.getValue()) {
						 String value = property.getValue().toString();
						 try {
							 Date d = DateUtil.parse(value);
							 Calendar calendar=new GregorianCalendar();
							 calendar.setTime(d);
							 int offset=calendar.getTimeZone().getOffset(calendar.getTimeInMillis());
							 calendar.setTimeInMillis(calendar.getTimeInMillis()+offset);
							 value = (String) new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(calendar.getTime());
						 } catch (ParseException e) {
							 // No es una fecha 
							 // Quitamos los corchetes para los multivaluados
							 value = value.replaceAll("^\\[|\\]$", "");
						 }
						 customProperties.put(property.getKey(), new Property(property.getKey(), value));
					 }
				 }
			
				 // Se añaden al documento las propiedades cmis
				 if (doc.getContent() != null) {
					 customProperties.put("filename", new Property("filename", doc.getContent().getFilename()));
					 customProperties.put("cmis:contentStreamMimeType", new Property("cmis:contentStreamMimeType", doc.getContent().getMimeType()));
					 customProperties.put("cmis:contentStreamLength", new Property("cmis:contentStreamLength", String.valueOf(doc.getContent().getSize())));
				 }
			 } catch (Exception e) {
				 // TODO Auto-generated catch block
				 e.printStackTrace();
			 }
			 document.setProperties(customProperties);
		 }
		 return document;
	 }

	/**
	 * Trasnforma un mensaje de intercambio que contiene un objeto del gestor
	 * documental al mismo mensaje pero con dicho objeto convertido a un
	 * {@link Document} propio de los servicios.
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * @throws IOException
	 */
	public void ic2Document(Exchange exchange) throws IOException {
		DocumentBean docBean = exchange.getIn().getBody(DocumentBean.class);
		//Se recupera el objeto con sus propiedades para determinar su tipo y devolver en el mensaje el resultado idóneo
		RepositoryObject ic2Document = ic2Document(docBean);
		
		//Se obtiene un objeto propio de los servicios
		//Si es una carpeta
		if (ic2Document.getTypeName().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
			exchange.getOut().setBody(new Folder(ic2Document));
	 	} else {
	 		Document document = new Document(ic2Document);
	 		// Se establecen los datos asociados al contenido del documento
	 		if (exchange.getProperty(CamelConstants.CMIS_PROPERTY_CONTENTDATA) != null) {
	 			AttachmentDataSource bds=(AttachmentDataSource)exchange.getProperty(CamelConstants.CMIS_PROPERTY_CONTENTDATA);
	 			DataHandler dh = new DataHandler(bds);
	 			document.setContentData(dh);
	 			bds.release();
	 		}
	 		//Se modifica el body del mensaje de intercambio con el documento convertido
	 		exchange.getOut().setBody(document);
	 	}
	}

	/**
	 * Transforma una carpeta en formato WS a otra en formato ic2.
	 * 
	 * @param exchange
	 *            {@link Exchange} mensaje de intercambio
	 * @throws Exception
	 */
	public void folder2ic2(Exchange exchange) throws Exception {
		// Recupera el documento del Body del exchange
		Folder folder = exchange.getIn().getBody(Folder.class);

		// Si no existe la propiedad name en el exchange de los ws se lanza una excepción.
		// La propiedad name del documento es obligatoria.
		if (folder.getName() == null || folder.getName().isEmpty()) { 
			throw new CmisConstraintException(ExceptionConstants.NAME_PROPERTY_NOT_FOUND);
		}

		// Se transforma el mensaje de ws a mensaje de intercambio ic2 con los datos recopilados del foldero
		setDocumentProperties(exchange, folder);
		exchange.getIn().setBody(null);
	}
}
