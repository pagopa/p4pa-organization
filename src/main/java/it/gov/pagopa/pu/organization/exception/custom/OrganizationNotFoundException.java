package it.gov.pagopa.pu.organization.exception.custom;

import it.gov.pagopa.pu.organization.exception.common.NotFoundException;
import it.gov.pagopa.pu.organization.utils.ErrorCodeConstants;

@SuppressWarnings("java:S110") // Suppress "Inheritance tree of classes should not be too deep": allowed for exception hierarchy
public class OrganizationNotFoundException extends NotFoundException {

  public OrganizationNotFoundException(String message) {
            super(ErrorCodeConstants.ERROR_CODE_ORGANIZATION_NOT_FOUND, message);
        }
}
