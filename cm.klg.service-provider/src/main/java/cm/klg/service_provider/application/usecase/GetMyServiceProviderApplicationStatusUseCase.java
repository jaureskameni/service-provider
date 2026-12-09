package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.MyServiceProviderApplicationStatus;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetMyServiceProviderApplicationStatusUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public MyServiceProviderApplicationStatus execute(UserId userId) {
    var requestStatus = serviceProviderRepository.findRequestStatusByUserId(userId);
    if (requestStatus == null) {
      return MyServiceProviderApplicationStatus.NOT_APPLIED;
    }
    return switch (requestStatus) {
      case PENDING -> MyServiceProviderApplicationStatus.PENDING;
      case REJECTED -> MyServiceProviderApplicationStatus.REJECTED;
    };
  }
}
