package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountServiceProviderRequestsUseCase {
  private final ServiceProviderRepository repository;

  public long execute(@Nullable ServiceProviderRequestStatus status) {
    return repository.countRequests(status);
  }
}
