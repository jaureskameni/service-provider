package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CountServiceProvidersGroupedByDistrictUseCase {
  private final ServiceProviderRepository repository;

  public CountResponse execute(UserDistrictId districtId) {
    return new CountResponse(repository.countProvidersInDistrict(districtId));
  }
}
