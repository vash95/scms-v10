package org.ecm.services.core.exception;

import javax.xml.ws.WebFault;

@WebFault(faultBean="org.ecm.services.core.exception.FaultInfoBean", name="UpdateContentException",targetNamespace="http://org.ecm.services/exception")
public class UpdateContentException extends AbstractContentException { 

	private static final long serialVersionUID = -4872703869445763327L;
	
	public UpdateContentException (String message, FaultInfoBean faultInfoBean){
		super(message);
        this.faultInfoBean = faultInfoBean;
	 }
	 
    public UpdateContentException(String message, FaultInfoBean faultInfoBean, Throwable cause) {
    	super(message, cause);
        this.faultInfoBean = faultInfoBean;
    }
}
