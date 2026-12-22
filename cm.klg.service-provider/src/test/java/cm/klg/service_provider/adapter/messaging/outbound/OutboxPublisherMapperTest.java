package cm.klg.service_provider.adapter.messaging.outbound;

import static org.assertj.core.api.Assertions.assertThat;

import cm.klg.generated.service.provider.adapter.messaging.outbound.dto.ServiceProviderApprovedEventDTO;
import cm.klg.generated.service.provider.adapter.messaging.outbound.dto.ServiceProviderRejectedEventDTO;
import cm.klg.generated.service.provider.adapter.messaging.outbound.dto.ServiceProviderServiceAddedEventDTO;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.RejectionReason;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.event.ServiceProviderApprovedEvent;
import cm.klg.service_provider.domain.service_provider.event.ServiceProviderRejectedEvent;
import cm.klg.service_provider.domain.service_provider.event.ServiceProviderServiceAddedEvent;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OutboxPublisherMapperTest {

  private final OutboxPublisherMapper objectUnderTest = new OutboxPublisherMapperImpl();

  @Test
  void toServiceProviderApprovedEventDTO_shouldMapAllFieldsCorrectly() {
    // Given
    UUID serviceProviderId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    UUID approvedBy = UUID.randomUUID();
    UUID serviceTypeId = UUID.randomUUID();
    LocalDateTime approvedAt = LocalDateTime.now();

    ServiceProviderApprovedEvent event =
        new ServiceProviderApprovedEvent(
            new ServiceProviderId(serviceProviderId),
            new UserId(userId),
            new UserId(approvedBy),
            approvedAt,
            List.of(
                new ServiceProviderApprovedEvent.ServiceProviderServiceType(
                    new ServiceTypeId(serviceTypeId), true)));

    // When
    ServiceProviderApprovedEventDTO dto = objectUnderTest.toServiceProviderApprovedEventDTO(event);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getServiceProviderId()).isEqualTo(serviceProviderId);
    assertThat(dto.getUserId()).isEqualTo(userId);
    assertThat(dto.getApprovedBy()).isEqualTo(approvedBy);
    assertThat(dto.getApprovedAt()).isEqualTo(approvedAt);
    assertThat(dto.getServiceTypes()).hasSize(1);
    assertThat(dto.getServiceTypes().getFirst().getServiceTypeId()).isEqualTo(serviceTypeId);
    assertThat(dto.getServiceTypes().getFirst().getIsActive()).isTrue();
  }

  @Test
  void toServiceProviderServiceAddedEventDTO_shouldMapProviderTypeAndActiveState() {
    UUID serviceProviderId = UUID.randomUUID();
    UUID serviceTypeId = UUID.randomUUID();
    var addedAt = LocalDateTime.now();
    var event =
        new ServiceProviderServiceAddedEvent(
            new ServiceProviderId(serviceProviderId),
            new ServiceTypeId(serviceTypeId),
            true,
            addedAt);

    ServiceProviderServiceAddedEventDTO dto =
        objectUnderTest.toServiceProviderServiceAddedEventDTO(event);

    assertThat(dto.getServiceProviderId()).isEqualTo(serviceProviderId);
    assertThat(dto.getServiceTypeId()).isEqualTo(serviceTypeId);
    assertThat(dto.getIsActive()).isTrue();
    assertThat(dto.getAddedAt()).isEqualTo(addedAt);
  }

  @Test
  void toServiceProviderRejectedEventDTO_shouldMapAllFieldsCorrectly() {
    // Given
    UUID serviceProviderId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    UUID rejectedBy = UUID.randomUUID();
    RejectionReason reason = RejectionReason.CNI_INVALID;
    LocalDateTime rejectedAt = LocalDateTime.now();
    ServiceProviderRejectedEvent event =
        new ServiceProviderRejectedEvent(
            new ServiceProviderId(serviceProviderId),
            new UserId(userId),
            new UserId(rejectedBy),
            RejectionReason.CNI_INVALID,
            rejectedAt);

    // When
    ServiceProviderRejectedEventDTO dto = objectUnderTest.toServiceProviderRejectedEventDTO(event);

    // Then
    assertThat(dto).isNotNull();
    assertThat(dto.getServiceProviderId()).isEqualTo(serviceProviderId);
    assertThat(dto.getUserId()).isEqualTo(userId);
    assertThat(dto.getRejectedBy()).isEqualTo(rejectedBy);
    assertThat(dto.getReason().name()).isEqualTo(reason.name());
    assertThat(dto.getRejectedAt()).isEqualTo(rejectedAt);
  }
}
