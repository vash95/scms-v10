package org.ecm.services.core.exception;

import javax.xml.ws.WebFault;

@WebFault(faultBean="org.ecm.services.core.exception.FaultInfoBean", name="RepositoryObjectNotFoundException",targetNamespace="http://org.ecm.services/exception")
public class RepositoryObjectNotFoundException extends AbstractContentException {

	private static final long serialVersionUID = 3692132385766440227L;
	
	public RepositoryObjectNotFoundException(String message, FaultInfoBean faultInfoBean){
        super(message);
        this.faultInfoBean = faultInfoBean;
	}
	 
    public RepositoryObjectNotFoundException(String message, FaultInfoBean faultInfoBean, Throwable cause) {
        super(message, cause);
        this.faultInfoBean = faultInfoBean;
    }
}
