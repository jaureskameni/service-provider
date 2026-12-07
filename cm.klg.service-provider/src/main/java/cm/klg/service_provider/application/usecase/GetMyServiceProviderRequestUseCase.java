package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView2;
import cm.klg.service_provider.domain.UserId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetMyServiceProviderRequestUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public ServiceProviderView2 execute(UserId userId) {
    return serviceProviderRepository.loadAsView2ByUserId(userId);
  }
}
