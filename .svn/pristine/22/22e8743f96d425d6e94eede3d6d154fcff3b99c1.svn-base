package org.ecm.services.integration.route.restricted;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.chemistry.opencmis.commons.exceptions.CmisConstraintException;
import org.ecm.services.core.bean.Property;
import org.ecm.services.core.bean.RepositoryObject;

public class CmisRestrictedProperties {
	/**
	 * Valores restringidos para las propiedades
	 */
	private Properties restrictedValues;
	/**
	 * Propiedades obligatorias
	 */
	private Properties obligatoryValues;

	/**
	 * Separador para lista de valores restringidos
	 */
	public final String SEPARATOR = "#";

	public Properties getObligatoryValues() {
		return obligatoryValues;
	}

	public void setObligatoryValues(Properties obligatoryValues) {
		this.obligatoryValues = obligatoryValues;
	}

	public Properties getRestrictedValues() {
		return restrictedValues;
	}

	public void setRestrictedValues(Properties restrictedValues) {
		this.restrictedValues = restrictedValues;
	}
	
	public void checkRestriction(String type, String key, String value){
		String propValue = restrictedValues.getProperty(type + SEPARATOR + key, "");
		if (!propValue.equals("")){
			String[] values = propValue.split(SEPARATOR);
			boolean found = false;
			for (int i = 0; i < values.length; i++) {
				if (value.equalsIgnoreCase(values[i])){			
					found = true;
					break;
				}
			}
			if (!found)
				throw new CmisConstraintException("Valor "+ value +" no válido para " +key + " para el tipo " +type );
		}
	}
	
	public void checkRestriction(String key, String value){
		String propValue = restrictedValues.getProperty(key, "");
		if (!propValue.equals("")){
			String[] values = propValue.split(SEPARATOR);
			boolean found = false;
			for (int i = 0; i < values.length; i++) {
				if (value.equalsIgnoreCase(values[i])){			
					found = true;
					break;
				}
			}
			if (!found)
				throw new CmisConstraintException("Valor "+ value +" no válido para " +key );
		}
	}
	

	/**
	 * Comprueba que todas las propiedades obligatorias de un tipo de objeto (type)
	 * están especificadas dentro del Map<String,Object>. En caso contrario lanza una CmisConstraintException.
	 * 
	 * @param type
	 * 		Tipo de objeto cuyas propiedades se van a testear
	 * 
	 * @param properties
	 * 		Map<String,Object> con las propiedades del objeto
	 */
	public void checkObligatory(String type, Map<String, Property> properties) {
		String propValue = obligatoryValues.getProperty(type, "");
		if (!propValue.equals("")) {
			String[] metadata = propValue.split(SEPARATOR);
			for (int i = 0; i < metadata.length; i++) {
				if (properties.get(metadata[i]) == null
				|| properties.get(metadata[i]).getValue() == null 
				|| properties.get(metadata[i]).getValue().toString() == null
				|| properties.get(metadata[i]).getValue().toString().trim().equals(""))
					throw new CmisConstraintException("Valor " + metadata[i] + " obligatorio");
			}
		}
	}
	
	/**
	 * <p>Comprueba que el/los valor/es de una propiedad asignada a un objeto está dentro
	 * de los valores que se permiten asignar a dicha propiedad.</p> 
	 * 
	 * <p>En caso contrario se lanza una CmisConstraintException.</p>
	 * 
	 * <p>En caso de que no exista la propiedad dada se lanza una CmisConstraintException.</p>
	 * 
	 * @param key 
	 * 		Clave de la propiedad
	 * @param type
	 * 		Tipo de objeto al que pertenece dicha propiedad
	 * @param repositoryObject
	 * 		Objeto del repositorio sobre el que se testea la restricción
	 */
	public void checkRestriction(String key, String type, RepositoryObject repositoryObject) {

		// Se obtienen las restricciones para la clave y tipo dados
		String restrictedPropertyPattern = "";
		String keyAux = key;
		if (key.contains(":")) {
			keyAux = key.split(":")[1];
			//Comentado porque no funciona correctamente
			//type=key.split(":")[0];
		}

		if (!restrictedValues.getProperty(type + SEPARATOR + keyAux, "").equals("")) {
			restrictedPropertyPattern = restrictedValues.getProperty(type + SEPARATOR + keyAux, "");
			if (!restrictedValues.getProperty(type, "").equals(""))
				restrictedPropertyPattern = restrictedPropertyPattern + "#" + restrictedValues.getProperty(type, "");
		} else {
			if (!restrictedValues.getProperty(keyAux, "").equals(""))
				restrictedPropertyPattern = restrictedValues.getProperty(keyAux, "");
		}

		// Si existen restricciones
		if (!restrictedPropertyPattern.equals("")) {
			Pattern expreg;
			Matcher matcher;
			String[] values = restrictedPropertyPattern.split(SEPARATOR);
			String valueProperty = "";
			boolean found = false;
			for (int i = 0; i < values.length && !found; i++) {
				// Si la propiedad a evaluar se encuentra en el mapa de
				// propiedades del objeto
				if (repositoryObject.getProperties().containsKey(key)) {
					valueProperty = repositoryObject.getProperties().get(key).getValue();
					expreg = Pattern.compile(values[i]);
					// Se evalua la restriccion
					matcher = expreg.matcher(repositoryObject.getProperties().get(key).getValue().toString());
					// Si el valor de la propiedad no cumple la restriccion
					if (matcher.matches()) found=true;
				} else {
					// Si la propiedad no es encuentra en el mapa de propiedades
					// del objeto
					try {
						valueProperty = (String) RepositoryObject.class.getMethod("get" + key, null).invoke(repositoryObject, null);
						expreg = Pattern.compile(values[i]);
						// se evalua la restriccion
						matcher = expreg.matcher(valueProperty);
						// Si el valor de la propiedad no cumple la restriccion
						if (matcher.matches()) found=true;
					} catch (IllegalArgumentException | SecurityException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
						throw new CmisConstraintException("Valor " + valueProperty + " no válido para " + key);
					}
				}
			}
			if (!found)
				throw new CmisConstraintException("Valor " + valueProperty + " no válido para " + key);
		}
 	}
}
