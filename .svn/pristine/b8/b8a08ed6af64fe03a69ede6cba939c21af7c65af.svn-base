package org.ecm.services.core.exception;

import javax.xml.ws.WebFault;

/**
 * 
 * Excepción padre JAX-WS 2 compliance
 */
@WebFault(faultBean="org.ecm.services.core.exception.FaultInfoBean", name="ContentServiceException",targetNamespace="http://org.ecm.services/exception")
public class ContentServiceException extends AbstractContentException {
	
	private static final long serialVersionUID = -1391992016816002906L;
	
	public ContentServiceException(String message, FaultInfoBean faultInfoBean){
        super(message);
        this.faultInfoBean = faultInfoBean;
	 }
	 
    public ContentServiceException(String message, FaultInfoBean faultInfoBean, Throwable cause) {
        super(message, cause);
        this.faultInfoBean = faultInfoBean;
    }
}
