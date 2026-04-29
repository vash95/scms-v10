package org.ecm.services.core.bean;

import java.util.Map;

/**
 * Reprenstacion de un objeto de repositorio basico
 */
public class RepositoryObject {
	
	private String id;
	private String name;
	private String typeName;
	
	private Map<String,Property> properties;
	
	public RepositoryObject (){}
	
	public RepositoryObject (Map<String,Property> properties) {
		this.properties=properties;
	}
	
	public Map<String, Property> getProperties() {
		return properties;
	}
	public void setProperties(Map<String, Property> properties) {
		this.properties = properties;
	}
	public String getTypeName() {
		return typeName;
	}
	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
}
