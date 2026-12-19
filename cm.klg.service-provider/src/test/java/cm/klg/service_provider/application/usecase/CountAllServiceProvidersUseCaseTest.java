package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountAllServiceProvidersUseCaseTest {

  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountAllServiceProvidersUseCase useCase;

  @Test
  void execute_shouldCountProvidersByStatus() {
    when(repository.countProviders(ServiceProviderStatus.APPROVED)).thenReturn(12L);

    assertThat(useCase.execute(ServiceProviderStatus.APPROVED)).isEqualTo(12L);

    verify(repository).countProviders(ServiceProviderStatus.APPROVED);
  }

  @Test
  void execute_shouldCountAllProviders_whenStatusIsNull() {
    when(repository.countProviders(null)).thenReturn(25L);

    assertThat(useCase.execute(null)).isEqualTo(25L);

    verify(repository).countProviders(null);
  }
}
