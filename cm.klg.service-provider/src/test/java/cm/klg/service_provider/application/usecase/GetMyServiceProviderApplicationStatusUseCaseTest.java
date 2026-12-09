package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.MyServiceProviderApplicationStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetMyServiceProviderApplicationStatusUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private GetMyServiceProviderApplicationStatusUseCase useCase;

  @Test
  void execute_shouldReturnNotApplied_whenNoApplicationExists() {
    var userId = UserId.from(UUID.randomUUID());
    when(repository.findRequestStatusByUserId(userId)).thenReturn(null);

    assertThat(useCase.execute(userId)).isEqualTo(MyServiceProviderApplicationStatus.NOT_APPLIED);
  }

  @Test
  void execute_shouldMapTheCurrentApplicationStatus() {
    var userId = UserId.from(UUID.randomUUID());
    when(repository.findRequestStatusByUserId(userId))
        .thenReturn(ServiceProviderRequestStatus.REJECTED);

    assertThat(useCase.execute(userId)).isEqualTo(MyServiceProviderApplicationStatus.REJECTED);
  }

  @Test
  void execute_shouldReturnNotApplied_whenNoRequestStatusExists() {
    var userId = UserId.from(UUID.randomUUID());
    when(repository.findRequestStatusByUserId(userId)).thenReturn(null);

    assertThat(useCase.execute(userId)).isEqualTo(MyServiceProviderApplicationStatus.NOT_APPLIED);
  }
}
