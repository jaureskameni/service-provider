package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountServiceProviderRequestsUseCaseTest {

  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountServiceProviderRequestsUseCase useCase;

  @Test
  void execute_shouldCountRequestsByStatus() {
    when(repository.countRequests(ServiceProviderRequestStatus.PENDING)).thenReturn(7L);

    assertThat(useCase.execute(ServiceProviderRequestStatus.PENDING)).isEqualTo(7L);

    verify(repository).countRequests(ServiceProviderRequestStatus.PENDING);
  }

  @Test
  void execute_shouldCountAllRequests_whenStatusIsNull() {
    when(repository.countRequests(null)).thenReturn(15L);

    assertThat(useCase.execute(null)).isEqualTo(15L);

    verify(repository).countRequests(null);
  }
}
