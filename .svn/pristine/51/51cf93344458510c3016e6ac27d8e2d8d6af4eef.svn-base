package org.ecm.services.integration.route.utils;

import org.apache.camel.Exchange;
import org.apache.camel.component.cmis.CamelCMISConstants;
import org.ecm.services.integration.route.constants.CamelConstants;

import com.minsait.ecm.ic2.connector.bean.CredentialsBean;
import com.minsait.ecm.ic2.connector.bean.SearchBean;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BeanUtils {
	
	/**
	 * Máximo de resultados por query
	 */
	private static final String QUERY_MAX_RESULTS = "100";
	private static final String ALL_SCHEMAS = "*";
	
	public static CredentialsBean getCredentials(Exchange exchange) {
		final CredentialsBean credentialsBean = new CredentialsBean();
		credentialsBean.setUsuarioIc2((String) exchange.getIn().getHeader(CamelCMISConstants.CAMEL_CMIS_USER));
		credentialsBean.setPasswordIc2((String) exchange.getIn().getHeader(CamelCMISConstants.CAMEL_CMIS_PASS));
		credentialsBean.setUrlIc2((String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_ENDPOINT));

		credentialsBean.setConnectTimeout((String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_CONNECT_TIMEOUT));
		credentialsBean.setReadTimeout((String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_READ_TIMEOUT));
		credentialsBean.setTimeout((String) exchange.getIn().getHeader(CamelConstants.CAMEL_PROPERTY_TIMEOUT));
		return credentialsBean;
	}
	
	public static SearchBean getSearchBean(String query) {
		final SearchBean searchBean = new SearchBean();
		searchBean.setMaxResults(QUERY_MAX_RESULTS);
		searchBean.setQuery(query);
		searchBean.setSchemas(ALL_SCHEMAS);
		searchBean.setShowProperties(true);
		return searchBean;
	}
}
