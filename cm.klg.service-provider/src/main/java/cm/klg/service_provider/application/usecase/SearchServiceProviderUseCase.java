package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.ServiceProvider;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import cm.klg.service_provider.domain.service_provider.UserQuarterId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class SearchServiceProviderUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public Response execute(Command command) {
    PaginationFetchRequest pagination =
        new PaginationFetchRequest(command.limit(), command.pageIndex());

    ServiceProviderId excludedProviderId = findExcludedProviderId(command.excludedId());

    PageData<ServiceProviderView1> result =
        serviceProviderRepository.searchByLocationAndStatus(
            command.serviceTypeId(),
            command.cityId(),
            command.districtId(),
            command.quarterId(),
            command.status(),
            excludedProviderId,
            pagination);

    return new Response(result.total(), result.elements());
  }

  public record Command(
      @Nullable ServiceTypeId serviceTypeId,
      @Nullable UserCityId cityId,
      @Nullable UserDistrictId districtId,
      @Nullable UserQuarterId quarterId,
      ServiceProviderStatus status,
      @Nullable UserId excludedId,
      int limit,
      int pageIndex) {
    public Command(
        @Nullable ServiceTypeId serviceTypeId,
        @Nullable UserCityId cityId,
        @Nullable UserDistrictId districtId,
        @Nullable UserQuarterId quarterId,
        ServiceProviderStatus status,
        int limit,
        int pageIndex) {
      this(serviceTypeId, cityId, districtId, quarterId, status, null, limit, pageIndex);
    }
  }

  private @Nullable ServiceProviderId findExcludedProviderId(@Nullable UserId excludedId) {
    if (excludedId == null || !serviceProviderRepository.existsByUserId(excludedId)) {
      return null;
    }
    ServiceProvider provider = serviceProviderRepository.loadByUserId(excludedId);
    return provider.getId();
  }

  public record Response(long count, List<ServiceProviderView1> serviceProviderViews) {}
}
