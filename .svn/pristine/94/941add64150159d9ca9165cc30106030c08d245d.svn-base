package org.ecm.services.integration.route.utils;

import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;
import com.minsait.ecm.ic2.connector.exceptions.IC2ConnectorException;

public class InfoException {
	
	private ErrorCode code;
	private String description;
	private String details;
	private int errorStatus;
	
	private String identificador;
	private String path;
	private String parentPath;
	private String type;
	private String properties;
	private String query;
	
	private boolean createOperation;

	public InfoException() {
		
	}
	
	public ErrorCode getCode() { return code; }
	public void setCode(ErrorCode code) { this.code = code; }
	public void setCode(String code) { this.code = getErrorCode(code); }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getDetails() { return details; }
	public void setDetails(String details) { this.details = details; }
	public int getErrorStatus() { return errorStatus; }
	public void setErrorStatus(int errorStatus) { this.errorStatus = errorStatus; }
	public String getIdentificador() { return identificador; }
	public void setIdentificador(String identificador) { this.identificador = identificador; }
	public String getQuery() { return query; }
	public void setQuery(String query) { this.query = query; }
	public String getPath() { return path; }
	public void setPath(String path) { this.path = path; }
	public String getParentPath() { return parentPath; }
	public void setParentPath(String parentPath) { this.parentPath = parentPath; }
	public String getType() { return type; }
	public void setType(String type) { this.type = type; }
	public String getProperties() { return properties; }
	public void setProperties(String properties) { this.properties = properties; }
	public boolean isCreateOperation() { return createOperation; }
	public void setCreateOperation(boolean createOperation) { this.createOperation = createOperation; }

	private ErrorCode getErrorCode(String code) { return ErrorCode.valueOf(code); }
}
