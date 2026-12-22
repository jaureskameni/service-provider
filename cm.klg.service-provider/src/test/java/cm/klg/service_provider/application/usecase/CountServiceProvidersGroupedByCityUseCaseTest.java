package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountServiceProvidersGroupedByCityUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountServiceProvidersGroupedByCityUseCase useCase;

  @Test
  void execute_shouldReturnProviderCountForRequestedCity() {
    var cityId = UserCityId.from(UUID.randomUUID());
    when(repository.countProvidersInCity(cityId)).thenReturn(11L);

    assertThat(useCase.execute(cityId)).isEqualTo(new CountResponse(11L));

    verify(repository).countProvidersInCity(cityId);
  }
}
