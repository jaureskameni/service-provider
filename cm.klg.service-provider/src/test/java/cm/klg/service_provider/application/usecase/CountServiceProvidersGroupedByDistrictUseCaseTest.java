package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountServiceProvidersGroupedByDistrictUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountServiceProvidersGroupedByDistrictUseCase useCase;

  @Test
  void execute_shouldReturnProviderCountForRequestedDistrict() {
    var districtId = UserDistrictId.from(UUID.randomUUID());
    when(repository.countProvidersInDistrict(districtId)).thenReturn(13L);

    assertThat(useCase.execute(districtId)).isEqualTo(new CountResponse(13L));

    verify(repository).countProvidersInDistrict(districtId);
  }
}
