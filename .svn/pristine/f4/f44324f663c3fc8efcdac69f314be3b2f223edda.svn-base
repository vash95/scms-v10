package org.ecm.services.core.exception;

public abstract class AbstractContentException extends Exception {

	private static final long serialVersionUID = 6534471682269379887L;
	
	public FaultInfoBean faultInfoBean;
	
	public AbstractContentException (String message) {
		super(message);
	}
	
	public AbstractContentException (String message,Throwable cause) {
		super(message, cause);
	}
	 
	public FaultInfoBean getFaultInfoBean() {
		return faultInfoBean;
	}
	
    public void setFaultInfoBean(FaultInfoBean faultInfoBean) {
		this.faultInfoBean=faultInfoBean;
	}
}
