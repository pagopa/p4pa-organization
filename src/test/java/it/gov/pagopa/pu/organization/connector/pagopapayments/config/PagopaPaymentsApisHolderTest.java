package it.gov.pagopa.pu.organization.connector.pagopapayments.config;

import it.gov.pagopa.pu.organization.config.json.JsonConfig;
import it.gov.pagopa.pu.organization.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagopaPaymentsApisHolderTest extends BaseApiHolderTest {

  private PagopaPaymentsApisHolder apisHolder;
  private PagopaPaymentsApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = PagopaPaymentsApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new PagopaPaymentsApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getTaxonomiesApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getTaxonomiesApi(accessToken).fetchTaxonomies()
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getTaxonomiesApi(accessToken).fetchTaxonomies()
    );
  }

  @Test
  void whenGetTaxonomiesApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getTaxonomiesApi(accessToken).fetchTaxonomies(),
      apisHolder::unload);
  }
}
