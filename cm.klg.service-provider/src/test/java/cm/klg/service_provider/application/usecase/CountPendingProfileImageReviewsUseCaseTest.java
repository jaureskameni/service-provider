package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountPendingProfileImageReviewsUseCaseTest {

  @Mock private ServiceProviderRepository repository;
  @InjectMocks private CountPendingProfileImageReviewsUseCase useCase;

  @Test
  void execute_shouldReturnPendingProfileImageReviewCount() {
    when(repository.countPendingProfileImageReviews()).thenReturn(4L);

    assertThat(useCase.execute()).isEqualTo(4L);

    verify(repository).countPendingProfileImageReviews();
  }
}
