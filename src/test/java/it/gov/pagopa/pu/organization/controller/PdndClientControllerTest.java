package it.gov.pagopa.pu.organization.controller;

import it.gov.pagopa.pu.organization.dto.generated.PagedPdndClientView;
import it.gov.pagopa.pu.organization.dto.generated.PdndClientDTO;
import it.gov.pagopa.pu.organization.dto.generated.PdndClientNoSecretDTO;
import it.gov.pagopa.pu.organization.enums.PdndServiceType;
import it.gov.pagopa.pu.organization.model.PdndClient;
import it.gov.pagopa.pu.organization.service.pdnd.PdndClientService;
import it.gov.pagopa.pu.organization.utils.TestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdndClientControllerTest {
  private final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @Mock
  private PdndClientService pdndClientServiceMock;
  @InjectMocks
  private PdndClientController pdndClientController;

  @AfterEach
  void verifyNoMoreInteractions(){
    Mockito.verifyNoMoreInteractions(pdndClientServiceMock);
  }

  @Test
  void whenSavePdndClientThenOk(){
    PdndClientDTO pdndClientDTO = podamFactory.manufacturePojo(PdndClientDTO.class);
    PdndClient expectedResponse = podamFactory.manufacturePojo(PdndClient.class);

    when(pdndClientServiceMock.savePdndClient(pdndClientDTO)).thenReturn(expectedResponse);

    ResponseEntity<PdndClient> response = pdndClientController.savePdndClient(pdndClientDTO);

    assertNotNull(response);
    assertEquals(expectedResponse, response.getBody());
  }

  @Test
  void whenGetPdndClientByOrganizationIdAndPdndServiceTypeThenOk(){
    Long organizationId = 1L;
    PdndServiceType pdndServiceType = PdndServiceType.SEND;
    String subUnitCode = "subUnitCode";
    PdndClientDTO expectedResponse = podamFactory.manufacturePojo(PdndClientDTO.class);

    when(pdndClientServiceMock.getUsablePdndClientByOrganizationIdAndPdndServiceType(organizationId,pdndServiceType,subUnitCode)).thenReturn(expectedResponse);

    ResponseEntity<PdndClientDTO> response = pdndClientController.getUsablePdndClientByOrganizationIdAndPdndServiceType(organizationId, pdndServiceType, subUnitCode);

    assertNotNull(response);
    assertEquals(expectedResponse, response.getBody());
  }

  @Test
  void whenGetPdndClientsByOrganizationIdAndSubUnitCodeThenOk(){
    Long organizationId = 1L;
    String subUnitCode = "subUnitCode";
    List<PdndClientNoSecretDTO> expectedResponse = List.of(podamFactory.manufacturePojo(PdndClientNoSecretDTO.class));

    when(pdndClientServiceMock.getPdndClientsByOrganizationIdAndSubUnitCode(organizationId,subUnitCode))
      .thenReturn(expectedResponse);

    ResponseEntity<List<PdndClientNoSecretDTO>> response = pdndClientController.getPdndClientsByOrganizationIdAndSubUnitCode(organizationId, subUnitCode);

    assertNotNull(response);
    assertEquals(expectedResponse, response.getBody());
  }

  @Test
  void whenGetPdndClientThenOk() {
    Long organizationId = 1L;
    String clientId = "clientId";

    PdndClientNoSecretDTO expectedResponse = podamFactory.manufacturePojo(PdndClientNoSecretDTO.class);

    when(pdndClientServiceMock.getPdndClientDetail(organizationId, clientId))
      .thenReturn(expectedResponse);

    ResponseEntity<PdndClientNoSecretDTO> response = pdndClientController.getPdndClient(organizationId, clientId);

    assertNotNull(response);
    assertSame(expectedResponse, response.getBody());
  }

  @Test
  void whenDeletePdndClientThenOk() {
    Long organizationId = 1L;
    String clientId = "clientId";

    doNothing().when(pdndClientServiceMock).deletePdndClient(organizationId, clientId);

    ResponseEntity<Void> response = pdndClientController.deletePdndClient(organizationId, clientId);

    assertNotNull(response);
    assertEquals(200, response.getStatusCode().value());
  }

  @Test
  void whenGetOrgSubUnitsPdndClientsThenOk() {
    Long organizationId = 1L;
    String subUnitCode = "subUnitCode";
    String subUnitName = "subUnitName";
    Pageable pageable = PageRequest.ofSize(5);

    PagedPdndClientView expectedResponse = podamFactory.manufacturePojo(PagedPdndClientView.class);

    when(pdndClientServiceMock.getOrgSubUnitsPdndClients(organizationId, subUnitCode, subUnitName, pageable))
      .thenReturn(expectedResponse);

    ResponseEntity<PagedPdndClientView> response = pdndClientController.getOrgSubUnitsPdndClients(organizationId, subUnitCode, subUnitName, pageable);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(expectedResponse, response.getBody());
  }
}
