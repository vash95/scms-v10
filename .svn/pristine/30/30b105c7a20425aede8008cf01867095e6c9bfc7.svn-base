package org.ecm.services.exception;

import org.ecm.addons.converters.exception.ConversionException;
import org.ecm.services.core.exception.AbstractContentException;
import org.ecm.services.core.exception.ConversionContentException;
import org.ecm.services.core.exception.FaultInfoBean;

/**
 * Inteceptor de excepciones que permite traducir los errores originados en la 
 * librería de conversores a errores especializados para la capa de servicios.
 */
public class ConversionExceptionInterceptor extends AbstractExceptionInterceptor {
	
	/**
	 * En base al error generado y la operación, se tipifica el error que se devolverá al cliente.
	 * 
	 * @param exception
	 * 			{@link Exception} lanzada desde el servicio
	 * @param operationName
	 * 			Nombre de la operación que lanza la excepción
	 * @return {@link AbstractContentException} que se devolverá al cliente 
	 */
	protected AbstractContentException buildException (Exception exception, String operationName) {			
		//Se comprueba si la excepción es una excepción genérica
		AbstractContentException abstractContentException=buildCommonExceptions(exception);
		FaultInfoBean faultInfo;
		
		//Si la excepción que se ha producido no es ninguna de las excepciones genéricas
		if (abstractContentException==null){
			//Desde los servicios de conversion solo se genera un tipo de excepcion ya tipificada: ConversionException
			if (exception instanceof ConversionException) {
				faultInfo=new FaultInfoBean("CNR001");
				faultInfo.setFaultString(" Se ha producido un error al convertir el fichero");
				
				abstractContentException = new ConversionContentException(exception.getMessage(), faultInfo);
			} else {
				//Si no es un error no contemplado en el servicio de conversion
				faultInfo=new FaultInfoBean("CNR002");
				faultInfo.setFaultString("Ha ocurrido una excepción no definida en el servicio de conversion de ficheros");
				abstractContentException = new ConversionContentException(exception.getMessage(), faultInfo);
			}				
		}
		return abstractContentException;
	}
}
