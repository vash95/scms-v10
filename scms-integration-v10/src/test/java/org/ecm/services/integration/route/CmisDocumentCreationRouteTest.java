package org.ecm.services.integration.route;

import org.apache.camel.EndpointInject;
import org.apache.camel.Produce;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.mock.MockEndpoint;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.AbstractJUnit4SpringContextTests;

@ContextConfiguration
public class CmisDocumentCreationRouteTest extends
		AbstractJUnit4SpringContextTests {

	@EndpointInject(uri = "mock:result")
	protected MockEndpoint resultEndpoint;

	@Produce(uri = "direct:start")
	protected ProducerTemplate template;

	@Test
	@Ignore
	public void testSendMatchingMessage() throws Exception {
		
		String expectedBody = "<matched/>";
		resultEndpoint.expectedBodiesReceived(expectedBody);
		template.sendBodyAndHeader(expectedBody, "foo", "bar");
		resultEndpoint.assertIsSatisfied();
	}

	@Test
	@Ignore
	public void testSendNotMatchingMessage() throws Exception {

		resultEndpoint.expectedMessageCount(0);
		template.sendBodyAndHeader("<notMatched/>", "foo",
				"notMatchedHeaderValue");
		resultEndpoint.assertIsSatisfied();
	}
}
