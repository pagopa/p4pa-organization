package it.gov.pagopa.pu.organization.mapper;

import it.gov.pagopa.pu.organization.dto.generated.BrokerRequestDTO;
import it.gov.pagopa.pu.organization.model.Broker;
import it.gov.pagopa.pu.organization.utils.Constants;
import org.springframework.stereotype.Service;

@Service
public class BrokerMapper {

  public Broker toModel(BrokerRequestDTO requestDTO) {
    if (requestDTO == null) {
      return null;
    }

    Broker broker = new Broker();
    broker.setBrokerId(requestDTO.getBrokerId());
    broker.setOrganizationId(requestDTO.getOrganizationId());
    broker.setBrokerFiscalCode(requestDTO.getBrokerFiscalCode());
    broker.setBrokerName(requestDTO.getBrokerName());
    broker.setDefaultStationId(requestDTO.getDefaultStationId());
    broker.setFlagDelegate(requestDTO.getFlagDelegate());
    broker.setFlagPaymentsReporting(requestDTO.getFlagPaymentsReporting());
    broker.setExternalId(requestDTO.getExternalId());
    broker.setIuvSystemId(requestDTO.getIuvSystemId()!=null ? requestDTO.getIuvSystemId() : Constants.DEFAULT_IUV_SYSTEM_ID);

    return broker;
  }

}
