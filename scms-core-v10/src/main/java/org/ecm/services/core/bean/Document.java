package org.ecm.services.core.bean;

import javax.activation.DataHandler;
import javax.xml.bind.annotation.XmlMimeType;
import javax.xml.ws.soap.MTOM;


/**
 * Representa un documento del repositorio 
 */
public class Document extends RepositoryObject {
	
    private DataHandler contentData;
    
    public Document (){}
    
	public Document (RepositoryObject repositoryObject) {
		super(repositoryObject.getProperties());
		setName(repositoryObject.getName());
		setId(repositoryObject.getId());
		setTypeName(repositoryObject.getTypeName());
	}
	
    @XmlMimeType("application/octet-stream")
    @MTOM
	public DataHandler getContentData() {
		return contentData;
	}

	public void setContentData(DataHandler contentData) {
		this.contentData = contentData;
	}
}
