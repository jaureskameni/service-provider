package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CountPendingProfileImageReviewsUseCase {
  private final ServiceProviderRepository repository;

  public long execute() {
    return repository.countPendingProfileImageReviews();
  }
}
