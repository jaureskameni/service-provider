package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.DomainEventPublisher;
import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderEventFactory;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UnbanServiceProviderUseCase {
  private final ServiceProviderRepository repository;
  private final DomainEventPublisher domainEventPublisher;

  public void execute(UserId adminId, ServiceProviderId serviceProviderId) {
    var provider = repository.load(serviceProviderId);
    provider.unban();
    repository.update(provider);
    domainEventPublisher.serviceProviderUnbannedEvent(
        ServiceProviderEventFactory.serviceProviderUnbanned(provider, adminId));
  }
}
