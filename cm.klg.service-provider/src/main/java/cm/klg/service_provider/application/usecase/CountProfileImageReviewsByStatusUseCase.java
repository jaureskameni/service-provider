package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CountProfileImageReviewsByStatusUseCase {
  private final ServiceProviderRepository repository;

  public CountResponse execute(ProfileImageReviewStatus status) {
    return new CountResponse(repository.countProfileImageReviewsByStatus(status));
  }
}
