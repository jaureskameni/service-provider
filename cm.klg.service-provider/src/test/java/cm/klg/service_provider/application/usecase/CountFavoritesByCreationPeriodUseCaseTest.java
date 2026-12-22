package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountFavoritesByCreationPeriodUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountFavoritesByCreationPeriodUseCase useCase;

  @Test
  void execute_shouldReturnFavoriteCountsForRequestedPeriod() {
    var from = LocalDateTime.parse("2026-05-01T00:00:00");
    var to = LocalDateTime.parse("2026-06-01T00:00:00");
    when(repository.countFavoritesByCreationPeriod(from, to)).thenReturn(31L);

    assertThat(useCase.execute(from, to)).isEqualTo(new CountResponse(31L));

    verify(repository).countFavoritesByCreationPeriod(from, to);
  }
}
