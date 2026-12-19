package it.gov.pagopa.pu.organization.utils.faker;

import it.gov.pagopa.pu.organization.enums.OrganizationAdditionalLanguage;
import it.gov.pagopa.pu.organization.enums.OrganizationStatus;
import it.gov.pagopa.pu.organization.model.Organization;

import java.time.LocalDate;

public class OrganizationFaker {

  public static Organization buildOrganization(){
    Organization organization = new Organization();
    organization.setOrganizationId(1L);
    organization.setIpaCode("IPA_CODE");
    organization.setOrgFiscalCode("12345678901");
    organization.setOrgName("orgName");
    organization.setOrgEmail("orgEmail");
    organization.setPostalIban("postalIban");
    organization.setIban("iban");
    organization.setPassword(new byte[]{});
    organization.setCbillInterBankCode("XX");
    organization.setOrgLogo("orgLogo");
    organization.setStatus(OrganizationStatus.ACTIVE);
    organization.setAdditionalLanguage(OrganizationAdditionalLanguage.FR);
    organization.setStartDate(LocalDate.now());
    organization.setBrokerId(1L);
    organization.setFlagNotifyIo(true);
    organization.setFlagNotifyOutcomePush(true);
    organization.setPdndEnabled(false);
    return organization;
  }
}
