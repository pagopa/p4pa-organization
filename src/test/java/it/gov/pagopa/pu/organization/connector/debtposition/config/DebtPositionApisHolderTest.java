package it.gov.pagopa.pu.organization.connector.debtposition.config;

import it.gov.pagopa.pu.organization.config.json.JsonConfig;
import it.gov.pagopa.pu.organization.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DebtPositionApisHolderTest extends BaseApiHolderTest {

  private DebtPositionApisHolder apisHolder;
  private DebtPositionApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = DebtPositionApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new DebtPositionApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getDebtPositionTypeOrgApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> {
        apisHolder.getDebtPositionTypeOrgApi(accessToken)
          .createTechnicalDebtPositionTypeOrg(1L);
        return voidMock;
      });
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> {
        apisHolder.getDebtPositionTypeOrgApi(accessToken)
          .createTechnicalDebtPositionTypeOrg(1L);
        return voidMock;
      }
    );
  }

  @Test
  void whenCreateTechnicalDebtPositionThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> {
        apisHolder.getDebtPositionTypeOrgApi(accessToken)
          .createTechnicalDebtPositionTypeOrg(1L);
        return voidMock;
      },
      apisHolder::unload);
  }
}
