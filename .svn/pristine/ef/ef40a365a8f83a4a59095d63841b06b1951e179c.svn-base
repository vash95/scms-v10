package org.ecm.services.integration.route;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.component.cmis.CamelCMISConstants;
import org.apache.chemistry.opencmis.commons.PropertyIds;
import org.ecm.services.core.bean.Property;
import org.ecm.services.core.bean.RepositoryObject;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.integration.route.restricted.CmisRestrictedProperties;

public abstract class CmisServiceTransform {

	private CmisRestrictedProperties cmisRestrictedProperties;

	protected void setMandatoryProperties(Exchange exchange,
			RepositoryObject repositoryObject) throws ContentServiceException {

		//Se procesan las propiedades personalizadas si aplica
		if (repositoryObject.getProperties()!=null) {
			Map<String,Object> customProperties = new HashMap<String,Object>();		
			for(Map.Entry<String, Property> property:repositoryObject.getProperties().entrySet()) {
				customProperties.put(property.getKey(), property.getValue().getValue());
				cmisRestrictedProperties.checkRestriction(property.getKey(), property.getValue().getValue());
				cmisRestrictedProperties.checkRestriction(repositoryObject.getTypeName(),property.getKey(), property.getValue().getValue());
			}
			
			exchange.getIn().getHeaders().put(CamelCMISConstants.CMIS_CUSTOM_PROPERTIES,customProperties);
		}
		
		//Si viene la propiedad ID en el mensaje, se añade a la cabecera
		if (repositoryObject.getId()!=null)
			exchange.getIn().getHeaders().put(PropertyIds.OBJECT_ID, repositoryObject.getId());
		
		//Se establecen las propiedades obligatorias
		exchange.getIn().getHeaders().put(PropertyIds.OBJECT_TYPE_ID, repositoryObject.getTypeName());
		exchange.getIn().getHeaders().put(PropertyIds.NAME, repositoryObject.getName());
	}

	protected RepositoryObject Map2RepositoryObject(
			Map<String, Object> properties) {

		Map<String,Property> customProperties = new HashMap<String,Property>();
		for(Map.Entry<String, Object> property:properties.entrySet()) {
			customProperties.put(property.getKey(),new Property(property.getKey(),getStringPropertyValue(property.getValue())));
		}
		
		//Se cargan las propiedades obligatorias
		RepositoryObject repositoryObject = new RepositoryObject(customProperties);		
		repositoryObject.setName(properties.get(PropertyIds.NAME) != null ? (String) properties.get(PropertyIds.NAME) : null);
		repositoryObject.setTypeName(properties.get(PropertyIds.OBJECT_TYPE_ID) != null ? (String) properties.get(PropertyIds.OBJECT_TYPE_ID) : null);
		repositoryObject.setId(properties.get(PropertyIds.OBJECT_ID) != null ? (String) properties.get(PropertyIds.OBJECT_ID) : null);

		return repositoryObject;
	}
	
	protected String getStringPropertyValue (Object object) {
		//JRE 1.6 no soporta YYYY en mayúsculas, debe ir en minúsculas.
		if (object == null)
		 return null;
		else if (object instanceof Calendar)
			return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX").format(((Calendar) object).getTime());
		else if (object instanceof Date)
			return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX").format((Date) object);
		else return (String) object;
	}


	public CmisRestrictedProperties getCmisRestrictedProperties() {
		return cmisRestrictedProperties;
	}

	public void setCmisRestrictedProperties(CmisRestrictedProperties cmisRestrictedProperties) {
		this.cmisRestrictedProperties = cmisRestrictedProperties;
	}



}
