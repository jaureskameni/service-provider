package cm.klg.service_provider.domain.service_provider.event;

import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.time.LocalDateTime;

public record ServiceProviderServiceAddedEvent(
    ServiceProviderId serviceProviderId,
    ServiceTypeId serviceTypeId,
    boolean isActive,
    LocalDateTime addedAt) {}
