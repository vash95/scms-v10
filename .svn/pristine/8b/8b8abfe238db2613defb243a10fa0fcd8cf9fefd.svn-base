package org.ecm.services.core.exception;

import javax.xml.bind.annotation.XmlType;

@XmlType(namespace="http://org.ecm.services/exception")
public class FaultInfoBean {
	
	private String faultCode;
	private String faultString;
	
	public FaultInfoBean() {
    }
	
    public FaultInfoBean(String faultCode) {
        this.faultCode = faultCode;
    }
    
    public String getFaultString() {
		return faultString;
	}
    
	public void setFaultString(String faultString) {
		this.faultString = faultString;
	}
	
    public String getFaultCode() {
        return faultCode;
    }
    
    public void setFaultCode(String faultCode) {
        this.faultCode=faultCode;
    }
    
    @Override
    public String toString () {
    	
    	return faultCode!=null?faultCode+": ":"xxx: " +
    			faultString!=null?faultString:"";
    }
}
