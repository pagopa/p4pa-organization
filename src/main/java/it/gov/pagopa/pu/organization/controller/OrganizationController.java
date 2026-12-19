package it.gov.pagopa.pu.organization.controller;

import it.gov.pagopa.pu.organization.controller.generated.OrganizationApi;
import it.gov.pagopa.pu.organization.dto.OrganizationDetailDTO;
import it.gov.pagopa.pu.organization.dto.OrganizationStationDTO;
import it.gov.pagopa.pu.organization.dto.OrganizationUpdateDTO;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKey;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeyType;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeys;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationCreateDTO;
import it.gov.pagopa.pu.organization.enums.OrganizationStatus;
import it.gov.pagopa.pu.organization.model.Organization;
import it.gov.pagopa.pu.organization.service.organization.OrganizationService;
import it.gov.pagopa.pu.organization.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
public class OrganizationController implements OrganizationApi {

  private final OrganizationService service;

  public OrganizationController(OrganizationService service) {
    this.service = service;
  }

  @Override
  public ResponseEntity<Organization> createOrganization(OrganizationCreateDTO organizationCreateDTO) {
    log.info("Requested organization creation with CF {} and ipaCode {}", organizationCreateDTO.getOrgFiscalCode(), organizationCreateDTO.getIpaCode());
    return ResponseEntity.ok(service.createOrganization(organizationCreateDTO, SecurityUtils.getAccessToken()));
  }

  @Override
  public ResponseEntity<Void> deleteOrganizationApiKey(Long organizationId, OrganizationApiKeyType keyType, String subUnitCode) {
    log.info("Deleting organization {} and subUnitCode {} api key {}", organizationId, subUnitCode, keyType);
    service.deleteOrganizationApiKey(organizationId, keyType, subUnitCode);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }

  @Override
  public ResponseEntity<Void> encryptAndSaveApiKey(Long organizationId, OrganizationApiKeys organizationApiKeys, String subUnitCode) {
    log.info("Updating organization {} api key {}", organizationId, organizationApiKeys.getKeyType());
    service.encryptAndSaveApiKey(organizationId, organizationApiKeys, subUnitCode);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @Override
  public ResponseEntity<OrganizationApiKeys> getOrganizationApiKey(Long organizationId, OrganizationApiKeyType keyType, String subUnitCode) {
    log.info("Retrieving organization {} api key {} and subUnitCode {}", organizationId, keyType, subUnitCode);
    OrganizationApiKeys apiKey = service.getApiKey(organizationId, keyType, subUnitCode);
    return new ResponseEntity<>(
      apiKey,
      apiKey!= null
        ? HttpStatus.OK
        : HttpStatus.NO_CONTENT);
  }

  @Override
  public ResponseEntity<OrganizationStationDTO> getOrganizationStation(Long organizationId, String stationId) {
    log.info("Retrieving organizationStationDTO having orgId{} and stationId {}", organizationId, stationId);
    return ResponseEntity.ok(service.getOrganizationStation(organizationId, stationId));
  }

  @Override
  public ResponseEntity<OrganizationDetailDTO> getOrganization(Long organizationId) {
    log.info("Retrieving organization {}", organizationId);
    return ResponseEntity.ok(service.getOrganization(organizationId));
  }

  @Override
  public ResponseEntity<Void> updateOrganization(OrganizationUpdateDTO organizationUpdateDTO) {
    log.info("Updating organization {}", organizationUpdateDTO.getOrganizationId());
    service.updateOrganization(organizationUpdateDTO, SecurityUtils.getAccessToken());
    return ResponseEntity.ok().build();
  }

  @Override
  public ResponseEntity<Void> updateOrganizationExternalId(Long organizationId, String organizationExternalId) {
    log.info("Updating organizationExternalId for organization {}", organizationId);
    service.updateOrganizationExternalId(organizationId, organizationExternalId);
    return ResponseEntity.ok().build();
  }

  @Override
  public ResponseEntity<Void> updateOrganizationStatus(Long organizationId, OrganizationStatus newStatus) {
    log.info("Updating status of organization {} to {}", organizationId, newStatus);
    service.updateOrganizationStatus(organizationId, newStatus);
    return ResponseEntity.ok().build();
  }

  @Override
  public ResponseEntity<List<OrganizationApiKey>> getOrganizationApiKeys(Long organizationId, String subUnitCode) {
    log.info("Retrieving organization keys for organization having id {} and subUnitCode {}", organizationId, subUnitCode);
    return ResponseEntity.ok(service.getOrganizationApiKeys(organizationId, subUnitCode));
  }
}
