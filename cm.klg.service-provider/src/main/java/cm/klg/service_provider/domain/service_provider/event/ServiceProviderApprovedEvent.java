package cm.klg.service_provider.domain.service_provider.event;

import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceProviderApprovedEvent(
    ServiceProviderId serviceProviderId,
    UserId userId,
    UserId approvedBy,
    LocalDateTime approvedAt,
    List<ServiceProviderServiceType> serviceTypes) {
  public record ServiceProviderServiceType(ServiceTypeId serviceTypeId, boolean isActive) {}
}
