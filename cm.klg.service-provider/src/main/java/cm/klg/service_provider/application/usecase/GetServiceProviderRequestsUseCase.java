package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class GetServiceProviderRequestsUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public PageData<ServiceProviderView1> execute(
      PaginationFetchRequest pagination, @Nullable ServiceProviderRequestStatus status) {
    return serviceProviderRepository.loadAllByRequestStatusAsView(status, pagination);
  }
}
