package org.ecm.services.integration.route.utils;

import org.apache.commons.lang3.StringUtils;

import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;
import com.minsait.ecm.ic2.connector.exceptions.IC2ConnectorException;

public class InfoExceptionBuilder {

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

	public InfoExceptionBuilder ic2ConnectorException(IC2ConnectorException connectorException) {
		code = getErrorCode(connectorException.getCode());
		description = connectorException.getDescription();
		details = connectorException.getDetails();
		errorStatus = connectorException.getStatus();
		return this;
	}

	public InfoExceptionBuilder code(ErrorCode code) {
		this.code = code;
		return this;
	}

	public InfoExceptionBuilder code(String code) {
		this.code = getErrorCode(code);
		return this;
	}

	public InfoExceptionBuilder description(String description) {
		this.description = description;
		return this;
	}

	public InfoExceptionBuilder details(String details) {
		this.details = details;
		return this;
	}

	public InfoExceptionBuilder errorStatus(int errorStatus) {
		this.errorStatus = errorStatus;
		return this;
	}

	public InfoExceptionBuilder identificador(String identificador) {
		this.identificador = identificador;
		return this;
	}

	public InfoExceptionBuilder query(String query) {
		this.query = query;
		return this;
	}

	public InfoExceptionBuilder path(String path) {
		this.path = path;
		return this;
	}

	public InfoExceptionBuilder parentPath(String parentPath) {
		this.parentPath = parentPath;
		return this;
	}

	public InfoExceptionBuilder type(String type) {
		this.type = type;
		return this;
	}
	
	public InfoExceptionBuilder createOperation(boolean createOperation) {
		this.createOperation = createOperation;
		return this;
	}

	private ErrorCode getErrorCode(String code) {
		for (ErrorCode value : ErrorCode.values()) {
			if (StringUtils.equals(value.getCode(), code)) {
				return value;
			}
		}
		return null;
	}
	
	public InfoException build() {
		final InfoException infoException = new InfoException();
		infoException.setCode(code);
		infoException.setDescription(description);
		infoException.setDetails(details);
		infoException.setErrorStatus(errorStatus);
		infoException.setIdentificador(identificador);
		infoException.setQuery(query);
		infoException.setPath(path);
		infoException.setParentPath(parentPath);
		infoException.setType(type);
		infoException.setProperties(properties);
		infoException.setCreateOperation(createOperation);
		return infoException;
	}
}
