package org.ecm.services.core.exception;

import javax.xml.ws.WebFault;

@WebFault(faultBean="org.ecm.services.core.exception.FaultInfoBean", name="ContentSearchException",targetNamespace="http://org.ecm.services/exception")
public class ContentSearchException extends AbstractContentException {

	private static final long serialVersionUID = -1391992016816002906L;
	
	public ContentSearchException(String message, FaultInfoBean faultInfoBean){
        super(message);
        this.faultInfoBean = faultInfoBean;
	}
	 
    public ContentSearchException(String message, FaultInfoBean faultInfoBean, Throwable cause) {
        super(message, cause);
        this.faultInfoBean = faultInfoBean;
    }
}
