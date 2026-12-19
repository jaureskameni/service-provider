package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountAllServiceProvidersUseCase {
  private final ServiceProviderRepository repository;

  public long execute(@Nullable ServiceProviderStatus status) {
    return repository.countProviders(status);
  }
}
