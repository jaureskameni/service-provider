package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CountServiceProvidersGroupedByServiceTypeUseCase {
  private final ServiceProviderRepository repository;

  public CountResponse execute(ServiceTypeId serviceTypeId) {
    return new CountResponse(repository.countProvidersByServiceType(serviceTypeId));
  }
}
