package org.ecm.services.core.exception;

import javax.xml.ws.WebFault;

@WebFault(faultBean="org.ecm.services.core.exception.FaultInfoBean", name="AuthorizationException",targetNamespace="http://org.ecm.services/exception")
public class AuthorizationException extends AbstractContentException {

	private static final long serialVersionUID = -4872703869445763327L;

	public AuthorizationException(String message, FaultInfoBean faultInfoBean){
        super(message);
        this.faultInfoBean = faultInfoBean;
	}
	 
    public AuthorizationException(String message, FaultInfoBean faultInfoBean, Throwable cause) {
        super(message, cause);
        this.faultInfoBean = faultInfoBean;
    }
}
