package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountProfileImageReviewsByStatusUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountProfileImageReviewsByStatusUseCase useCase;

  @Test
  void execute_shouldReturnNumberOfReviewsWithRequestedStatus() {
    var status = ProfileImageReviewStatus.PENDING_REVIEW;
    var response = new CountResponse(7L);
    when(repository.countProfileImageReviewsByStatus(status)).thenReturn(7L);

    assertThat(useCase.execute(status)).isEqualTo(response);

    verify(repository).countProfileImageReviewsByStatus(status);
  }
}
