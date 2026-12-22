package it.gov.pagopa.pu.processexecutions.service;

import it.gov.pagopa.pu.processexecutions.connector.workflowhub.IngestionFlowFileService;
import it.gov.pagopa.pu.processexecutions.dto.generated.IngestionFlowFileRequestDTO;
import it.gov.pagopa.pu.processexecutions.enums.IngestionFlowFileStatus;
import it.gov.pagopa.pu.processexecutions.exception.common.NotFoundException;
import it.gov.pagopa.pu.processexecutions.mapper.IngestionFlowFileRequestMapper;
import it.gov.pagopa.pu.processexecutions.model.IngestionFlowFile;
import it.gov.pagopa.pu.processexecutions.repository.IngestionFlowFileRepository;
import it.gov.pagopa.pu.processexecutions.utils.ErrorCodeConstants;
import org.springframework.stereotype.Service;

@Service
public class IngestionFlowFileRequestServiceImpl implements IngestionFlowFileRequestService {

  private final IngestionFlowFileRequestMapper requestMapper;
  private final IngestionFlowFileRepository repository;
  private final IngestionFlowFileService workflowInvokerService;

  public IngestionFlowFileRequestServiceImpl(IngestionFlowFileRequestMapper requestMapper, IngestionFlowFileRepository repository, IngestionFlowFileService workflowInvokerService) {
    this.requestMapper = requestMapper;
    this.repository = repository;
    this.workflowInvokerService = workflowInvokerService;
  }

  @Override
  public IngestionFlowFile handleUploaded(IngestionFlowFileRequestDTO requestDTO, String operatorExternalId,
    String accessToken) {
    IngestionFlowFile saved;
    if (requestDTO.getIngestionFlowFileId() != null) {
      IngestionFlowFile entity = repository.findById(requestDTO.getIngestionFlowFileId())
        .filter(e -> e.getStatus().equals(IngestionFlowFileStatus.WAITING_FILE))
        .orElseThrow(() -> new NotFoundException(ErrorCodeConstants.ERROR_CODE_FILE_NOT_FOUND, "IngestionFlowFile with id " + requestDTO.getIngestionFlowFileId() + " and status WAITING_FILE not found"));
      saved = repository.save(requestMapper.update(entity, requestDTO, operatorExternalId, IngestionFlowFileStatus.UPLOADED));
    } else {
      saved = repository.save(requestMapper.map(requestDTO, operatorExternalId, IngestionFlowFileStatus.UPLOADED));
    }
    try {
      workflowInvokerService.invokeIngestionWorkflow(saved, accessToken);
    } catch (UnsupportedOperationException e) {
      saved.setStatus(IngestionFlowFileStatus.ERROR);
      saved.setErrorDescription("Flow type not supported");
      repository.save(saved);
    } catch (RuntimeException e) {
      saved.setStatus(IngestionFlowFileStatus.ERROR);
      saved.setErrorDescription(e.getMessage());
      repository.save(saved);
      throw e;
    }
    return saved;
  }

  @Override
  public IngestionFlowFile handleReservation(IngestionFlowFileRequestDTO requestDTO, String operatorExternalId) {
    return repository.save(requestMapper.map(requestDTO, operatorExternalId, IngestionFlowFileStatus.WAITING_FILE));
  }
}
