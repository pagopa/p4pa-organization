package it.gov.pagopa.pu.organization.connector.pagopapayments.config;

import it.gov.pagopa.pu.organization.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pu.organization.connector.pagopapayments.mapper.PagoPaPaymentsErrorDTOMapper;
import it.gov.pagopa.pu.pagopapayments.generated.ApiClient;
import it.gov.pagopa.pu.pagopapayments.client.generated.TaxonomiesApi;
import it.gov.pagopa.pu.pagopapayments.dto.generated.PagoPaPaymentsErrorDTO;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class PagopaPaymentsApisHolder {

  private final TaxonomiesApi taxonomiesApi;

  private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

  public PagopaPaymentsApisHolder(
    PagopaPaymentsApiClientConfig clientConfig,
    RestClient.Builder restClientBuilder,
    JsonMapper jsonMapper
  ) {
    RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
      new HttpClientErrorJsonBodyHandler<>(jsonMapper, "PAGOPA-PAYMENTS", PagoPaPaymentsErrorDTO.class, PagoPaPaymentsErrorDTOMapper::map));
    ApiClient apiClient = new ApiClient(restClient);
    apiClient.setBasePath(clientConfig.getBaseUrl());
    apiClient.setBearerToken(bearerTokenHolder::get);

    this.taxonomiesApi = new TaxonomiesApi(apiClient);
  }

  @PreDestroy
  public void unload(){
    bearerTokenHolder.remove();
  }


  public TaxonomiesApi getTaxonomiesApi(String accessToken) {
    return getApi(accessToken, taxonomiesApi);
  }


  private <T> T getApi(String accessToken, T api) {
    bearerTokenHolder.set(accessToken);
    return api;
  }

}
