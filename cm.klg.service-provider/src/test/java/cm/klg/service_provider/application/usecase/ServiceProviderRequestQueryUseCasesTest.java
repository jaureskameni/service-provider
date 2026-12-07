package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderVerificationView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServiceProviderRequestQueryUseCasesTest {
  @Mock private ServiceProviderRepository repository;
  @Mock private ServiceProviderView1 providerView;
  @Mock private ServiceProviderVerificationView verificationView;

  @Test
  void listRequests_shouldQueryOnlyPendingProviders() {
    var pagination = new PaginationFetchRequest(10, 2);
    var expected = new PageData<>(1L, List.of(providerView));
    when(repository.loadAllByStatusAsView(ServiceProviderStatus.PENDING, pagination))
        .thenReturn(expected);

    var result = new GetServiceProviderRequestsUseCase(repository).execute(pagination);

    assertThat(result).isSameAs(expected);
    verify(repository).loadAllByStatusAsView(ServiceProviderStatus.PENDING, pagination);
  }

  @Test
  void requestDetails_shouldLoadTheSameServiceProviderVerificationView() {
    var providerId = ServiceProviderId.from(UUID.randomUUID());
    when(repository.loadForVerification(providerId)).thenReturn(verificationView);

    var result = new GetServiceProviderRequestDetailsUseCase(repository).execute(providerId);

    assertThat(result).isSameAs(verificationView);
    verify(repository).loadForVerification(providerId);
  }
}
