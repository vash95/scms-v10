package org.ecm.services.exception;

import java.io.IOException;

import org.apache.camel.Exchange;
import org.apache.chemistry.opencmis.commons.exceptions.CmisPermissionDeniedException;
import org.apache.chemistry.opencmis.commons.exceptions.CmisUnauthorizedException;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.binding.soap.interceptor.AbstractSoapInterceptor;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.phase.Phase;
import org.ecm.services.core.exception.AbstractContentException;
import org.ecm.services.core.exception.ContentServiceException;
import org.ecm.services.core.exception.FaultInfoBean;
import org.jasypt.exceptions.EncryptionOperationNotPossibleException;
import org.w3c.dom.Element;

import com.minsait.ecm.ic2.connector.exceptions.ErrorCode;

/**
 * Inteceptor padre de excepciones que permite traducir los errores originados  
 * a errores especializados para la capa de servicios 
 */
public abstract class AbstractExceptionInterceptor extends AbstractSoapInterceptor {
	
	/**
	 * Constructor
	 */
	public AbstractExceptionInterceptor() {
        super(Phase.PRE_MARSHAL);        
    }
	
	/**
	 * <p>Método que transforma un mensaje de error de cmis a un mensaje especializado
	 * de la capa de servicios.</p>
	 *  
	 * @param exchange
	 * 		Mensaje de intercambio que contiene el error que se ha generado
	 * 
	 * @throws Exception
	 */
	public void handleError(Exchange exchange) throws Exception {
		Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
		exchange.getOut().setBody(cause);
		String operationName = (String) exchange.getIn().getHeader("operationname");
		//Según el tipo de operación que haya generado el error se captura y lanza un tipo de mensaje diferente
		AbstractContentException ace = buildException(cause, operationName);
		//Se modifica el mensaje de intercambio con la info de error especializada
		exchange.getOut().setBody(ace.getFaultInfoBean());
		return;
	}
	
	/**
	 * Método que se encarga de trasnformar la excepción que viene en el
	 * mensaje SOAP a un mensaje especializado para los servicios.
	 * 
	 * @param message
	 * 		Mensaje soap con la información de la excepción
	 */
	public void handleMessage(SoapMessage message) throws Fault {
		Fault fault = (Fault) message.getContent(Exception.class);
		//Construye el mensaje personalizado con el error
		fault.setDetail(buildDetail(fault.getOrCreateDetail(),buildException((Exception)fault.getCause(),getOperationName(message))));
	}

	/**
	 * Construye el elemento detalle del Fault con los datos de la excepción
	 * 
	 * @param details
	 * 		Detalle de la excepción generada
	 * 
	 * @param contentException
	 *      Excepción especializada a partir del tipo de operación lanzado
	 *            
	 * @return Elemento construido con los datos de la excepción
	 */
	private Element buildDetail(Element details, AbstractContentException contentException) {

		Element exception = details.getOwnerDocument().createElementNS("http://org.ecm.services/exception",
				"ex:" + contentException.getClass().getAnnotation(javax.xml.ws.WebFault.class).name());

		Element faultcode = details.getOwnerDocument().createElement("faultCode");
		faultcode.setTextContent(contentException.getFaultInfoBean().getFaultCode());
		exception.appendChild(faultcode);

		Element faultString = details.getOwnerDocument().createElement("faultString");
		faultString.setTextContent(contentException.getFaultInfoBean().getFaultString());
		exception.appendChild(faultString);

		details.appendChild(exception);

		return details;
	}
		
	/**
	 * Devuelve el nombre de la operación invocada que ha provocado la excepción
	 * @param message {@link SoapMessage}
	 * 
	 * @return
	 * 		LocalPart del nombre totalmente cualificado
	 */
	private String getOperationName (SoapMessage message) {
		return message.getExchange().getBindingOperationInfo().getOperationInfo().getName().getLocalPart();
	}
	
	/**
	 * Construye las excepciones genéricas tipificadas a la capa de servicios y comunes a todos
	 * los servicios (generalmente errores de contenido y autorización).
	 * @param exception
	 * 			{@link Exception} lanzada desde el servicio
	 * @param operationName
	 * 			Nombre de la operación que lanza la excepción
	 * @return {@link AbstractContentException} que se devolverá al cliente 
	 */
	protected AbstractContentException buildCommonExceptions (Exception exception){
		FaultInfoBean faultInfo;
		ContentServiceException faultEx=null;
		
		//Captura de excepciones genéricas que se pueden dar en cualquiera de las operaciones
		if (exception instanceof SCMSException) {
			ErrorCode errorCode = ((SCMSException) exception).getInfoException().getCode();
			if (errorCode.equals(ErrorCode.CONNECT_UNAUTHORIZED)) {
				faultInfo = new FaultInfoBean("GNR001");
				faultInfo.setFaultString("Usuario no autorizado o credenciales erroneas");
				faultEx = new ContentServiceException("Usuario no autorizado o credenciales erroneas", faultInfo);
			} else if (errorCode.equals(ErrorCode.CONNECT_SERVICE_UNAVAILABLE) || errorCode.equals(ErrorCode.CONNECT_EXCEPTION)) {
				faultInfo = new FaultInfoBean("GNR004");
				faultInfo.setFaultString("Servicio de iC2 no disponible");
				faultEx = new ContentServiceException(exception.getMessage(), faultInfo);
			} else if (errorCode.equals(ErrorCode.TIMEOUT)) {
				faultInfo = new FaultInfoBean("GNR005");
				faultInfo.setFaultString("Se ha excedido el timeout establecido en la sesión con iC2");
				faultEx = new ContentServiceException(exception.getMessage(), faultInfo);
			} else { 
				return null;
			}
		} else if (exception instanceof CmisUnauthorizedException || exception instanceof CmisPermissionDeniedException) {
			faultInfo = new FaultInfoBean("GNR001");
			faultInfo.setFaultString("Usuario no autorizado o credenciales erroneas");
			faultEx = new ContentServiceException("Usuario no autorizado o credenciales erroneas", faultInfo);
		} else if (exception instanceof EncryptionOperationNotPossibleException || exception instanceof EncryptionException) {
			faultInfo = new FaultInfoBean("GNR002");
			faultInfo.setFaultString("Se ha producido un error en el proceso de desencriptación de la contraseña");

			faultEx = new ContentServiceException(exception.getMessage(), faultInfo);
		} else if (exception instanceof IOException) {
			faultInfo = new FaultInfoBean("GNR003");
			faultInfo.setFaultString("Se ha producido un error al acceder a un fichero");

			faultEx = new ContentServiceException(exception.getMessage(), faultInfo);
		} else if (exception instanceof Exception) {
			String cause = "MOCK CAUSE";
			if (cause.indexOf("error create session") > -1) {
				faultInfo = new FaultInfoBean("GNR004");
				faultInfo.setFaultString("Usuario no autorizado o credenciales erroneas");
				faultEx = new ContentServiceException(exception.getMessage(), faultInfo);
			}
		}
		return faultEx;
	}

	
	/**
	 * En base a la operación tipifica el error que se devolverá al cliente
	 * @param fault
	 * 			{@link Exception} lanzada desde el servicio
	 * @param operationName
	 * 			Nombre de la operación que lanza la excepción
	 * @return {@link AbstractContentException} que se devolverá al cliente 
	 */
	protected abstract AbstractContentException buildException (Exception exception, String operationName);
}
