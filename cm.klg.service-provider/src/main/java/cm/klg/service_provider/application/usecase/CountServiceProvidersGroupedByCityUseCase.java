package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CountServiceProvidersGroupedByCityUseCase {
  private final ServiceProviderRepository repository;

  public CountResponse execute(UserCityId cityId) {
    return new CountResponse(repository.countProvidersInCity(cityId));
  }
}
