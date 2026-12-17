package it.gov.pagopa.pu.organization.controller;

import io.micrometer.tracing.Tracer;
import it.gov.pagopa.pu.organization.dto.OrganizationDetailDTO;
import it.gov.pagopa.pu.organization.dto.OrganizationStationDTO;
import it.gov.pagopa.pu.organization.dto.OrganizationUpdateDTO;
import it.gov.pagopa.pu.organization.dto.generated.*;
import it.gov.pagopa.pu.organization.enums.OrganizationAdditionalLanguage;
import it.gov.pagopa.pu.organization.enums.OrganizationStatus;
import it.gov.pagopa.pu.organization.service.organization.OrganizationService;
import it.gov.pagopa.pu.organization.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import uk.co.jemos.podam.api.PodamFactory;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrganizationController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrganizationControllerTest {

  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JsonMapper jsonMapper;

  @MockitoBean
  private OrganizationService organizationServiceMock;
  @MockitoBean
  private Tracer tracerMock;

  @Test
  void whenCreateOrganizationThenOk() throws Exception {
    TestUtils.setFakeAccessTokenInContext();

    OrganizationCreateDTO organizationCreateDTO = OrganizationCreateDTO.builder()
      .externalOrganizationId("externalOrganizationId")
      .ipaCode("ipaCode")
      .orgFiscalCode("orgFiscalCode")
      .orgName("orgName")
      .orgTypeCode("orgTypeCode")
      .orgEmail("orgEmail")
      .postalIban("postalIban")
      .iban("iban")
      .password("plainPassword")
      .segregationCode("segregationCode")
      .cbillInterBankCode("cbillInterBankCode")
      .orgLogo("orgLogo")
      .status(OrganizationStatus.DRAFT)
      .additionalLanguage(OrganizationAdditionalLanguage.DE)
      .startDate(LocalDate.now())
      .brokerId(1L)
      .ioApiKey("ioApiKey")
      .sendApiKey("sendApiKey")
      .generateNoticeApiKey("generateNoticeApiKey")
      .flagNotifyIo(false)
      .flagNotifyOutcomePush(false)
      .flagPaymentNotification(false)
      .flagTreasury(true)
      .pdndEnabled(true)
      .build();

    mockMvc.perform(
        post("/organization")
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .content(jsonMapper.writeValueAsString(organizationCreateDTO)))
      .andExpect(status().isOk())
      .andReturn();

    verify(organizationServiceMock).createOrganization(organizationCreateDTO, TestUtils.getFakeAccessToken());
  }

  @Test
  void whenEncryptAndSaveApiKeyThenOk() throws Exception {

    OrganizationApiKeys organizationApiKeys = new OrganizationApiKeys(OrganizationApiKeys.KeyTypeEnum.IO, "apikey");

    mockMvc.perform(
        post("/organization/1/apiKey")
          .param("subUnitCode", "CODE")
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .content(jsonMapper.writeValueAsString(organizationApiKeys)))
      .andExpect(status().isOk())
      .andReturn();

    verify(organizationServiceMock).encryptAndSaveApiKey(1L, organizationApiKeys, "CODE");
  }

  @Test
  void whenGetApiKeyThenOk() throws Exception {
    OrganizationApiKeys apiKeys = new OrganizationApiKeys();
    apiKeys.setApiKey("apikey");
    apiKeys.setKeyType(OrganizationApiKeys.KeyTypeEnum.IO);

    when(organizationServiceMock.getApiKey(1L, OrganizationApiKeyType.IO, "CODE")).thenReturn(apiKeys);

    MvcResult result = mockMvc.perform(
        get("/organization/1/apiKey/IO")
          .param("subUnitCode", "CODE")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    String responseBody = result.getResponse().getContentAsString();
    OrganizationApiKeys responseDto = jsonMapper.readValue(responseBody, OrganizationApiKeys.class);

    assertEquals(apiKeys, responseDto);
  }

  @Test
  void givenNoKeyWhenGetApiKeyThenOk() throws Exception {
    when(organizationServiceMock.getApiKey(1L, OrganizationApiKeyType.IO, null)).thenReturn(null);

    mockMvc.perform(
        get("/organization/1/apiKey/IO")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isNoContent());
  }

  @Test
  void whenGetOrganizationThenOk() throws Exception {
    OrganizationDetailDTO dto = new OrganizationDetailDTO();
    dto.setOrganizationId(1L);
    dto.setOrgName("My Org");
    dto.setIpaCode("IPA123");

    when(organizationServiceMock.getOrganization(1L)).thenReturn(dto);

    MvcResult result = mockMvc.perform(
        get("/organization/1")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    String responseBody = result.getResponse().getContentAsString();
    OrganizationDetailDTO responseDto = jsonMapper.readValue(responseBody, OrganizationDetailDTO.class);

    assertEquals(dto.getOrganizationId(), responseDto.getOrganizationId());
    assertEquals(dto.getOrgName(), responseDto.getOrgName());
    assertEquals(dto.getIpaCode(), responseDto.getIpaCode());

    verify(organizationServiceMock).getOrganization(1L);
  }

  @Test
  void whenUpdateOrganizationThenOk() throws Exception {
    TestUtils.setFakeAccessTokenInContext();

    OrganizationUpdateDTO organizationUpdateDTO = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);

    mockMvc.perform(
        put("/organization")
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .content(jsonMapper.writeValueAsString(organizationUpdateDTO)))
      .andExpect(status().isOk())
      .andReturn();

    verify(organizationServiceMock).updateOrganization(organizationUpdateDTO, TestUtils.getFakeAccessToken());
  }

  @Test
  void whenUpdateOrganizationExternalIdThenOk() throws Exception {
    TestUtils.setFakeAccessTokenInContext();

    Long organizationId = 1L;
    String organizationExternalId = "ORGEXTID";

    mockMvc.perform(
        put("/organization/{organizationId}/organizationexternalid/{organizationExternalId}",
          organizationId, organizationExternalId
        )
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    verify(organizationServiceMock).updateOrganizationExternalId(organizationId, organizationExternalId);
  }

  @Test
  void whenUpdateOrganizationStatusThenOk() throws Exception {
    TestUtils.setFakeAccessTokenInContext();

    Long organizationId = 1L;
    OrganizationStatus newStatus = OrganizationStatus.ACTIVE;

    mockMvc.perform(
        put("/organization/{organizationId}/status/{newStatus}",
          organizationId, newStatus
        )
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    verify(organizationServiceMock).updateOrganizationStatus(organizationId, newStatus);
  }

  @Test
  void whenGetOrganizationStationThenOk() throws Exception {
    OrganizationStationDTO dto = new OrganizationStationDTO();
    dto.setOrganizationId(1L);
    dto.setOrgName("My Org");
    dto.setIpaCode("IPA123");

    when(organizationServiceMock.getOrganizationStation(1L, null)).thenReturn(dto);

    MvcResult result = mockMvc.perform(
        get("/organization/1/organization-station")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    String responseBody = result.getResponse().getContentAsString();
    OrganizationStationDTO responseDto = jsonMapper.readValue(responseBody, OrganizationStationDTO.class);

    assertEquals(dto.getOrganizationId(), responseDto.getOrganizationId());
    assertEquals(dto.getOrgName(), responseDto.getOrgName());
    assertEquals(dto.getIpaCode(), responseDto.getIpaCode());

    verify(organizationServiceMock).getOrganizationStation(1L, null);
  }

  @Test
  void whenGetOrganizationApiKeysThenOk() throws Exception {
    OrganizationApiKey dto = podamFactory.manufacturePojo(OrganizationApiKey.class);
    List<OrganizationApiKey> expectedResponse = List.of(dto);
    Long orgId = 1L;
    String subUnitCode = "CODE";
    when(organizationServiceMock.getOrganizationApiKeys(orgId, subUnitCode)).thenReturn(expectedResponse);

    MvcResult result = mockMvc.perform(
        get("/organization/1/apiKeys")
          .param("subUnitCode", subUnitCode)
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    String responseBody = result.getResponse().getContentAsString();
    assertNotNull(responseBody);

    List<OrganizationApiKey> actualResponse = jsonMapper.readValue(responseBody, new TypeReference<>() {});

    assertEquals(1, actualResponse.size());

    OrganizationApiKey actualDto = actualResponse.getFirst();
    assertEquals(dto.getKeyType(), actualDto.getKeyType());
    assertEquals(dto.getFlagActive(), actualDto.getFlagActive());

    assertEquals(expectedResponse, actualResponse);

    verify(organizationServiceMock).getOrganizationApiKeys(orgId, subUnitCode);
  }

  @Test
  void whenDeleteOrganizationApiKeyThenOk() throws Exception {

    mockMvc.perform(
        delete("/organization/1/apiKey/IO")
          .param("subUnitCode", "CODE")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isNoContent())
      .andReturn();

    verify(organizationServiceMock).deleteOrganizationApiKey(1L, OrganizationApiKeyType.IO, "CODE");
  }
}
