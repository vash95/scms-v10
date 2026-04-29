package org.ecm.services.exception;

import org.ecm.services.integration.route.utils.InfoException;

import com.minsait.ecm.ic2.connector.exceptions.IC2ConnectorException;

@SuppressWarnings("serial")
public class SCMSException extends Exception {
	
	private InfoException infoException;
	
	public SCMSException() {
		
	}
	
	public SCMSException(InfoException infoException) {
		super(infoException.getDescription());
		this.infoException = infoException;
	}
	
	public SCMSException(Throwable throwable, InfoException infoException) {
		super(infoException.getDescription(), throwable);
		this.infoException = infoException;
	}
	
	public SCMSException(IC2ConnectorException connectorException, InfoException infoException) {
		super(infoException.getDescription(), connectorException);
		this.infoException = infoException;
	}
	
	public InfoException getInfoException() { return infoException; }
	public void setInfoException(InfoException infoException) { this.infoException = infoException; }
}
