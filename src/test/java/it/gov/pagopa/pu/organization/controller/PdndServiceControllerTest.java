package it.gov.pagopa.pu.organization.controller;

import it.gov.pagopa.pu.organization.dto.generated.PagedPdndServiceView;
import it.gov.pagopa.pu.organization.dto.generated.PdndServiceRequestDTO;
import it.gov.pagopa.pu.organization.dto.generated.PdndServiceUpdateDTO;
import it.gov.pagopa.pu.organization.enums.PdndServiceType;
import it.gov.pagopa.pu.organization.model.PdndService;
import it.gov.pagopa.pu.organization.model.view.PdndServiceView;
import it.gov.pagopa.pu.organization.service.pdnd.PdndServiceService;
import it.gov.pagopa.pu.organization.service.pdnd.PdndServiceUpdaterService;
import it.gov.pagopa.pu.organization.utils.TestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdndServiceControllerTest {

  private final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @Mock
  private PdndServiceService pdndServiceServiceMock;
  @Mock
  private PdndServiceUpdaterService pdndServiceUpdaterServiceMock;
  @InjectMocks
  private PdndServiceController pdndServiceController;

  @AfterEach
  void verifyNoMoreInteractions(){
    Mockito.verifyNoMoreInteractions(pdndServiceServiceMock, pdndServiceUpdaterServiceMock);
  }

  @Test
  void whenSavePdndServiceThenOk(){
    Long organizationId = 1L;
    String subUnitCode = "SUBUNITCODE";
    PdndServiceRequestDTO pdndServiceRequestDTO = podamFactory.manufacturePojo(PdndServiceRequestDTO.class);
    PdndService expectedResponse = podamFactory.manufacturePojo(PdndService.class);

    when(pdndServiceServiceMock.savePdndService(organizationId, pdndServiceRequestDTO, subUnitCode))
      .thenReturn(expectedResponse);

    ResponseEntity<PdndService> response = pdndServiceController
      .savePdndService(organizationId, pdndServiceRequestDTO, subUnitCode);

    assertNotNull(response);
    assertEquals(expectedResponse, response.getBody());
  }


  @Test
  void whenGetPdndServicesThenOk(){
    Long organizationId = 1L;
    String subUnitCode = "SUBUNITCODE";
    List<PdndServiceView> expectedResponse = List.of(podamFactory.manufacturePojo(PdndServiceView.class));

    when(pdndServiceServiceMock.getPdndServices(organizationId, PdndServiceType.SEND, subUnitCode))
      .thenReturn(expectedResponse);

    ResponseEntity<List<PdndServiceView>> response = pdndServiceController
      .getPdndServices(organizationId, subUnitCode, PdndServiceType.SEND);

    assertNotNull(response);
    assertEquals(expectedResponse, response.getBody());
  }

  @Test
  void whenGetPdndServiceThenOk() {
    Long organizationId = 1L;
    String purposeId = "PURPOSE_ID";

    PdndServiceView expectedResponse = podamFactory.manufacturePojo(PdndServiceView.class);

    when(pdndServiceServiceMock.getPdndService(organizationId, purposeId))
      .thenReturn(expectedResponse);

    ResponseEntity<PdndServiceView> response = pdndServiceController.getPdndService(organizationId, purposeId);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(expectedResponse, response.getBody());
  }

  @Test
  void whenDeletePdndServiceThenOk() {
    Long organizationId = 1L;
    String purposeId = "PURPOSE_ID";

    doNothing().when(pdndServiceServiceMock)
      .deletePdndService(purposeId);

    ResponseEntity<Void> response = pdndServiceController.deletePdndService(organizationId, purposeId);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void whenGetOrgSubUnitsPdndServicesThenOk() {
    Long organizationId = 1L;
    String subUnitCode = "CODE";
    String subUnitName = "NAME";

    PagedPdndServiceView expectedResponse = podamFactory.manufacturePojo(PagedPdndServiceView.class);

    when(pdndServiceServiceMock.getOrgSubUnitsPdndServices(organizationId, subUnitCode, subUnitName, null))
      .thenReturn(expectedResponse);

    ResponseEntity<PagedPdndServiceView> response = pdndServiceController.getOrgSubUnitsPdndServices(organizationId, subUnitCode, subUnitName, null);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(expectedResponse, response.getBody());
  }

  @Test
  void whenUpdatePdndServiceThenOk() {
    String purposeId = "PURPOSE_ID";
    PdndServiceUpdateDTO pdndServiceUpdateDTO = podamFactory.manufacturePojo(PdndServiceUpdateDTO.class);
    PdndService expectedResponse = podamFactory.manufacturePojo(PdndService.class);

    when(pdndServiceUpdaterServiceMock.updatePdndService(purposeId, pdndServiceUpdateDTO))
      .thenReturn(expectedResponse);

    ResponseEntity<PdndService> response = pdndServiceController
      .updatePdndService(purposeId, pdndServiceUpdateDTO);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(expectedResponse, response.getBody());
  }
}
