package it.gov.pagopa.pu.processexecutions.connector.workflowhub.config;

import it.gov.pagopa.pu.processexecutions.config.json.JsonConfig;
import it.gov.pagopa.pu.processexecutions.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.processexecutions.enums.ExportFileTypeEnum;
import it.gov.pagopa.pu.processexecutions.enums.IngestionFlowFileTypeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowHubApisHolderTest extends BaseApiHolderTest {
  @Mock
  private RestTemplateBuilder restTemplateBuilderMock;

  private WorkflowHubApisHolder apisHolder;
  private WorkflowHubApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = WorkflowHubApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new WorkflowHubApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getExportFileApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getIngestionFlowApi(accessToken)
        .ingestFlowFile(1L, IngestionFlowFileTypeEnum.PAYMENTS_REPORTING)
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getIngestionFlowApi(accessToken)
        .ingestFlowFile(1L, IngestionFlowFileTypeEnum.PAYMENTS_REPORTING)
    );
  }

  @Test
  void whenGetIngestionFlowApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getIngestionFlowApi(accessToken)
        .ingestFlowFile(1L, IngestionFlowFileTypeEnum.PAYMENTS_REPORTING),
      apisHolder::unload);
  }

  @Test
  void whenGetExportFileThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getExportFileApi(accessToken)
        .exportFile(1L, ExportFileTypeEnum.PAID),
      apisHolder::unload);
  }
}
