package org.ecm.services.integration.route;

import java.util.ArrayList;
import java.util.List;

import org.apache.camel.Exchange;
import org.ecm.services.core.bean.Document;
import org.ecm.services.core.bean.Folder;
import org.ecm.services.integration.route.constants.CamelConstants;

import com.minsait.ecm.ic2.connector.bean.DocumentBean;

public class CmisSearchServiceTransform extends CmisServiceTransform {
	
	public void folder2Cmis(Exchange exchange) throws Exception {
		Folder folder = exchange.getIn().getBody(Folder.class);
		setMandatoryProperties(exchange, folder);
	}

	/**
	 * <p>Mapea documentos del tipo {@linkorg.nuxeo.ecm.automation.client.model.Documents} a una lista de documentos
	 * {@link List<Document>} o {@link List<Folder>} propia de los servicios.</p>
	 *  
	 * <p>Se determinará el tipo de lista de objetos a los que se transforma el mensaje según el tipo de los 
	 * objetos que se hayan recuperado</p>
	 * 
	 * @param exchange
	 * 		Mensaje de intercambio
	 * 
	 * @throws Exception
	 */
	public void map2Objects(Exchange exchange)  {
		//Se recuperan la lista de objetos documento propios del automation
		List<DocumentBean> docs = exchange.getIn().getBody(List.class);
		List<Document> documents=new ArrayList<Document>();
		List<Folder> folders=new ArrayList<Folder>(); 
		
		//Se rellena la lista de documentos o folders según convenga
		for (int i = 0; i < docs.size(); i++) {
			if(!docs.get(i).getType().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
				documents.add(new Document((new TransformService()).ic2Document(docs.get(i))));
			} else {
				folders.add(new Folder((new TransformService()).ic2Document(docs.get(i))));
			}
		}
		
		//Se configura la lista de objetos resultado
		List<Object> objects=new ArrayList<Object>();
		if (documents.size() > 0 && !documents.get(0).getTypeName().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
			objects.add(documents);
		} else if (folders.size() > 0 && folders.get(0).getTypeName().equals(CamelConstants.CAMEL_PROPERTY_FOLDER_TYPE)) {
			objects.add(folders);
		} else { 
			//Si no se ha devuelto ningún elemento simplmente se añade un elemento vacío
			objects.add(new ArrayList<Object>());
		}
		exchange.getOut().setBody(objects);
	}
}
