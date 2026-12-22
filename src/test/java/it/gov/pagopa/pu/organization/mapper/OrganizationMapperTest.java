package it.gov.pagopa.pu.organization.mapper;

import it.gov.pagopa.pu.organization.dto.OrganizationDetailDTO;
import it.gov.pagopa.pu.organization.dto.OrganizationUpdateDTO;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeyType;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationCreateDTO;
import it.gov.pagopa.pu.organization.enums.OrganizationAdditionalLanguage;
import it.gov.pagopa.pu.organization.enums.OrganizationStatus;
import it.gov.pagopa.pu.organization.model.Organization;
import it.gov.pagopa.pu.organization.service.organization.OrganizationEncryptionService;
import it.gov.pagopa.pu.organization.service.organizationkeys.OrganizationKeysService;
import it.gov.pagopa.pu.organization.utils.TestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.co.jemos.podam.api.PodamFactory;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationMapperTest {

  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();
  @InjectMocks
  private OrganizationMapper organizationMapper;

  @Mock
  private OrganizationEncryptionService encryptionServiceMock;
  @Mock
  private OrganizationKeysService organizationKeysServiceMock;

  @AfterEach
  void verifyNoMoreInteractions() {
    Mockito.verifyNoMoreInteractions(
      encryptionServiceMock,
      organizationKeysServiceMock
    );
  }

  @Test
  void givenNullOrganizationCreateDTOWhenMapOrganizationCreateDTOToModelThenReturnNull() {
    assertNull(organizationMapper.mapOrganizationCreateDTOToModel(null));
  }

  @Test
  void givenValidOrganizationCreateDTOWhenMapOrganizationCreateDTOToModelThenReturnValidOrganization() {
    OrganizationCreateDTO dto = OrganizationCreateDTO.builder()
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
      .additionalLanguage(OrganizationAdditionalLanguage.EN)
      .startDate(LocalDate.now())
      .brokerId(1L)
      .flagNotifyIo(false)
      .flagNotifyOutcomePush(false)
      .flagPaymentNotification(false)
      .flagTreasury(true)
      .pdndEnabled(true)
      .address("address")
      .zipCode("zipCode")
      .city("city")
      .build();

    byte[] expectedEncryptedPassword = "encryptedPassword".getBytes(StandardCharsets.UTF_8);
    when(encryptionServiceMock.encrypt(dto.getPassword())).thenReturn(expectedEncryptedPassword);

    Organization result = organizationMapper.mapOrganizationCreateDTOToModel(dto);

    assertNotNull(result);
    TestUtils.checkNotNullFields(result, "organizationId", "creationDate", "updateDate", "updateOperatorExternalId",
      "updateTraceId", "defaultOrganizationStationId", "segregationCode", "ioApiKey", "sendApiKey", "generateNoticeApiKey");

    assertThat(result)
      .usingRecursiveComparison()
      .ignoringFields(
        "organizationId",
        "creationDate",
        "updateDate",
        "updateOperatorExternalId",
        "updateTraceId",
        "password",
        "ioApiKey",
        "sendApiKey",
        "generateNoticeApiKey",
        "flagClassification",
        "flagPaymentsReporting",
        "defaultOrganizationStationId",
        "segregationCode"
      )
      .isEqualTo(dto);

    assertThat(result.getPassword()).isEqualTo(expectedEncryptedPassword);
  }

  @Test
  void givenNullOrganizationWhenMapToOrganizationDetailDTOThenReturnNull() {
    assertNull(organizationMapper.mapToOrganizationDetailDTO(null, null, null, null));
  }

  @Test
  void givenValidOrganizationWhenMapToOrganizationDetailDTOThenReturnValidDTO() {
    Organization org = new Organization();
    org.setOrganizationId(1L);
    org.setExternalOrganizationId("externalOrganizationId");
    org.setIpaCode("ipaCode");
    org.setOrgFiscalCode("orgFiscalCode");
    org.setOrgName("orgName");
    org.setOrgTypeCode("orgTypeCode");
    org.setOrgEmail("orgEmail");
    org.setPostalIban("postalIban");
    org.setIban("iban");
    org.setCbillInterBankCode("cbillInterBankCode");
    org.setOrgLogo("orgLogo");
    org.setStatus(OrganizationStatus.DRAFT);
    org.setAdditionalLanguage(OrganizationAdditionalLanguage.EN);
    org.setStartDate(LocalDate.now());
    org.setFlagNotifyIo(true);
    org.setFlagNotifyOutcomePush(false);
    org.setFlagPaymentNotification(true);
    org.setPdndEnabled(true);
    org.setFlagTreasury(false);
    org.setBrokerId(10L);
    org.setAddress("address");
    org.setZipCode("zipCode");
    org.setCity("city");

    byte[] encryptedPassword = "encryptedPassword".getBytes(StandardCharsets.UTF_8);
    org.setPassword(encryptedPassword);

    when(encryptionServiceMock.decryptKey(encryptedPassword)).thenReturn("plainPassword");
    when(organizationKeysServiceMock.getApiKey(org.getOrganizationId(), OrganizationApiKeyType.IO, null)).thenReturn("plainIoApiKey");
    when(organizationKeysServiceMock.getApiKey(org.getOrganizationId(), OrganizationApiKeyType.SEND, null)).thenReturn("plainSendApiKey");
    when(organizationKeysServiceMock.getApiKey(org.getOrganizationId(), OrganizationApiKeyType.GENERATE_NOTICE, null)).thenReturn("plainGenerateNoticeApiKey");

    OrganizationDetailDTO dto = organizationMapper.mapToOrganizationDetailDTO(org, "segregationCode", 1L, "orgTypeDescription");

    assertNotNull(dto);
    assertThat(dto)
      .usingRecursiveComparison()
      .ignoringFields(
        "password",
        "ioApiKey",
        "sendApiKey",
        "generateNoticeApiKey",
        "segregationCode",
        "orgSubUnitCount",
        "orgTypeDescription"
      )
      .isEqualTo(org);

    assertThat(dto.getPassword()).isEqualTo("plainPassword");
    assertThat(dto.getIoApiKey()).isEqualTo("plainIoApiKey");
    assertThat(dto.getSendApiKey()).isEqualTo("plainSendApiKey");
    assertThat(dto.getGenerateNoticeApiKey()).isEqualTo("plainGenerateNoticeApiKey");
    assertThat(dto.getSegregationCode()).isEqualTo("segregationCode");
    assertThat(dto.getOrgSubUnitCount()).isEqualTo(1L);
    assertThat(dto.getOrgTypeDescription()).isEqualTo("orgTypeDescription");
  }

  @Test
  void givenNullOrganizationDetailDTOWhenMapOrganizationUpdateDTOToModelThenReturnNull() {
    assertNull(organizationMapper.mapOrganizationUpdateDTOToModel(null));
  }

  @Test
  void givenValidOrganizationUpdateDTOWhenMmpOrganizationUpdateDTOToModelThenReturnValidOrganization() {
    OrganizationUpdateDTO dto = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);

    byte[] expectedEncryptedPassword = "encryptedPassword".getBytes(StandardCharsets.UTF_8);
    when(encryptionServiceMock.encrypt(dto.getPassword())).thenReturn(expectedEncryptedPassword);


    Organization result = organizationMapper.mapOrganizationUpdateDTOToModel(dto);

    assertNotNull(result);
    TestUtils.checkNotNullFields(result, "creationDate", "updateDate", "updateOperatorExternalId", "updateTraceId", "defaultOrganizationStationId", "segregationCode",  "ioApiKey", "sendApiKey", "generateNoticeApiKey");
    TestUtils.reflectionEqualsByName(dto,result,"password","ioApiKey","sendApiKey","generateNoticeApiKey", "segregationCode");
    assertEquals(expectedEncryptedPassword, result.getPassword());
  }
}
