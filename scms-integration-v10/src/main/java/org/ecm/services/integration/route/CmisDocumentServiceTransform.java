package org.ecm.services.integration.route;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.activation.DataHandler;

import org.apache.camel.Exchange;
import org.apache.camel.component.cmis.CamelCMISConstants;
import org.apache.chemistry.opencmis.commons.PropertyIds;
import org.apache.commons.io.IOUtils;
import org.apache.cxf.attachment.AttachmentDataSource;
import org.apache.cxf.attachment.ByteDataSource;
import org.ecm.services.core.bean.Document;
import org.ecm.services.integration.route.constants.CamelConstants;

import com.minsait.ecm.ic2.connector.bean.DocumentBean;

public class CmisDocumentServiceTransform extends CmisServiceTransform {

	public void document2Cmis(Exchange exchange) throws Exception {
		Document document = exchange.getIn().getBody(Document.class);
		setMandatoryProperties(exchange, document);
		if (document.getContentData() != null) {
			// Se establecen los datos asociados al documento
			exchange.getIn().setBody(IOUtils.toByteArray(document.getContentData().getInputStream()), new byte[0].getClass());
			exchange.getIn().getHeaders().put(PropertyIds.CONTENT_STREAM_MIME_TYPE, document.getContentData().getContentType());
		} else {
			exchange.getIn().setBody(null);
		}
	}

	public void map2Document(Exchange exchange) throws Exception {
		// Se genera el documento de salida con las propiedades
		Document document = new Document(Map2RepositoryObject((Map<String, Object>) exchange.getIn().getHeader(CamelCMISConstants.CMIS_CUSTOM_PROPERTIES)));
		// Se establece el contenido y se devuelve el mensaje
		ByteDataSource bds = new ByteDataSource(exchange.getIn().getBody(new byte[0].getClass()), (String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_MIME_TYPE));
		bds.setName((String) exchange.getIn().getHeader(PropertyIds.CONTENT_STREAM_FILE_NAME));

		DataHandler dh = new DataHandler(bds);
		document.setContentData(dh);

		exchange.getOut().setBody(document);
	}

	public void map2List(Exchange exchange) throws Exception {
		List<Map<String, Object>> nodes = exchange.getIn().getBody(List.class);
		List<Document> documents = new ArrayList<Document>();

		for (Map<String, Object> node : nodes) {
			documents.add(new Document(Map2RepositoryObject(node)));
		}

		List<Object> results = new ArrayList<Object>();
		results.add(documents);

		exchange.getOut().setBody(results);
	}
	
	/**
	 * Recupera el parámetro newversion (crear version nueva) del cuepro del mensaje
	 * y lo traslada su valor a la cabecera si es el caso.
	 * 
	 * @param exchange
	 * 		Mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void version2Header(Exchange exchange){
		Boolean updateVersion = Boolean.valueOf(exchange.getIn().getBody(String.class));
		if(!updateVersion) {
			updateVersion = Boolean.valueOf((String)exchange.getIn().getHeader(CamelConstants.CAMEL_NEWVERSION_FLAG));
		}
		exchange.getIn().setHeader(CamelConstants.CAMEL_NEWVERSION_FLAG,updateVersion);
	}
	
	/**
	 * Mapea un List<{@link org.nuxeo.ecm.automation.client.model.Document}> a un List<{@link Document}>.
	 *  
	 * @param exchange
	 * 		Mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void ic2Documents(Exchange exchange)  {
		//Se recuperan la lista de objetos documento propios del automation
		List<DocumentBean> docs = exchange.getIn().getBody(List.class);
		List<Document> documents=new ArrayList<Document>();
			
		//Se convierten los documentos y se añaden a la lista de resultados
		for (int i = 0; i < docs.size(); i++) {

			Document doc = new Document((new TransformService()).ic2Document(docs.get(i)));
			AttachmentDataSource bds=(AttachmentDataSource)exchange.getProperty(CamelConstants.CMIS_PROPERTY_CONTENTDATA);
 			DataHandler dh = new DataHandler(bds);
 			doc.setContentData(dh);
 			
			documents.add(doc);
		}
		
		//Se configura la lista de objetos resultado
		List<Object> resultObjects=new ArrayList<Object>();
		resultObjects.add(documents);
		exchange.getOut().setBody(resultObjects);
	}
}
