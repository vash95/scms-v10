package org.ecm.services.integration.route;

import javax.security.auth.Subject;

import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.component.cmis.CamelCMISConstants;
import org.apache.ws.security.WSUsernameTokenPrincipal;
import org.ecm.services.core.bean.Credential;
import org.ecm.services.core.bean.Document;
import org.ecm.services.core.security.Decrypter;
import org.ecm.services.exception.EncryptionException;
import org.slf4j.LoggerFactory;

@Slf4j
public class CmisSecurityServiceTransform {



	public void wsAuthToken2Header(Exchange exchange) {

		Subject subject = (Subject) exchange.getIn().getHeader(
				"camelauthentication");
		WSUsernameTokenPrincipal principal = (WSUsernameTokenPrincipal) ((Object[]) subject
				.getPrincipals().toArray())[0];

		exchange.getOut().setHeaders(exchange.getIn().getHeaders());
		exchange.getOut().setBody(exchange.getIn().getBody());
		exchange.getOut().setHeader(CamelCMISConstants.CAMEL_CMIS_USER,
				principal.getName());
		exchange.getOut().setHeader(CamelCMISConstants.CAMEL_CMIS_PASS,
				principal.getPassword());
	}

/*	public void credentialToken2Header (Exchange exchange) throws EncryptionException {
		
		Credential credential = (Credential) exchange.getIn().getBody(Credential.class);
		
		exchange.getOut().setHeaders(exchange.getIn().getHeaders());
		exchange.getOut().setBody(exchange.getIn().getBody());
		exchange.getOut().setHeader(CamelCMISConstants.CAMEL_CMIS_USER, credential.getUsername());
		exchange.getOut().setHeader(CamelCMISConstants.CAMEL_CMIS_PASS, Decrypter.getInstance().decrypt(credential.getPassword()));
	}*/

	public void credentialToken2Header(Exchange exchange) throws EncryptionException {

		Credential credential = exchange.getIn().getBody(Credential.class);

		exchange.getIn().setHeader(
				CamelCMISConstants.CAMEL_CMIS_USER, credential.getUsername()
		);
		exchange.getIn().setHeader(
				CamelCMISConstants.CAMEL_CMIS_PASS, Decrypter.getInstance().decrypt(credential.getPassword())
		);
	}
}
