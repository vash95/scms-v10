package org.ecm.services.core.security;
import java.io.IOException;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;

import org.apache.ws.security.WSPasswordCallback;


public class DummyWSCallbackHandler implements CallbackHandler  {
		
	public DummyWSCallbackHandler () {
	}
	
	public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
		
		WSPasswordCallback pc = (WSPasswordCallback) callbacks[0];
			if ("admin".equals(pc.getIdentifier())) {	           
				pc.setPassword("alfresco");
			}
	}
}
