package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountServiceProvidersGroupedByServiceTypeUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountServiceProvidersGroupedByServiceTypeUseCase useCase;

  @Test
  void execute_shouldReturnProviderCountForRequestedServiceType() {
    var serviceTypeId = new ServiceTypeId(UUID.randomUUID());
    when(repository.countProvidersByServiceType(serviceTypeId)).thenReturn(17L);

    assertThat(useCase.execute(serviceTypeId)).isEqualTo(new CountResponse(17L));

    verify(repository).countProvidersByServiceType(serviceTypeId);
  }
}
