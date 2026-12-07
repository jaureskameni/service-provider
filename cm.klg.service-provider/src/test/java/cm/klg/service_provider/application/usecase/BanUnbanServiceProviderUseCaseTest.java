package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_provider.application.outbound.DomainEventPublisher;
import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.domain.PhoneNumber;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.CniRectoMediaId;
import cm.klg.service_provider.domain.service_provider.CniVersoMediaId;
import cm.klg.service_provider.domain.service_provider.IdentityDocuments;
import cm.klg.service_provider.domain.service_provider.ProfileImageMediaId;
import cm.klg.service_provider.domain.service_provider.ProviderLocation;
import cm.klg.service_provider.domain.service_provider.ServiceProvider;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import cm.klg.service_provider.domain.service_provider.event.ServiceProviderBannedEvent;
import cm.klg.service_provider.domain.service_provider.event.ServiceProviderUnbannedEvent;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BanUnbanServiceProviderUseCaseTest {
  @Mock private ServiceProviderRepository repository;
  @Mock private DomainEventPublisher eventPublisher;

  @Test
  void ban_shouldPersistBannedStatusAndPublishEvent() {
    UserId adminId = new UserId(UUID.randomUUID());
    ServiceProvider provider = approvedProvider();
    when(repository.load(provider.getId())).thenReturn(provider);

    new BanServiceProviderUseCase(repository, eventPublisher).execute(adminId, provider.getId());

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.BANNED);
    verify(repository).update(provider);
    ArgumentCaptor<ServiceProviderBannedEvent> event =
        ArgumentCaptor.forClass(ServiceProviderBannedEvent.class);
    verify(eventPublisher).serviceProviderBannedEvent(event.capture());
    assertThat(event.getValue().serviceProviderId()).isEqualTo(provider.getId());
    assertThat(event.getValue().userId()).isEqualTo(provider.getUserId());
    assertThat(event.getValue().bannedBy()).isEqualTo(adminId);
    assertThat(event.getValue().bannedAt()).isNotNull();
  }

  @Test
  void unban_shouldPersistApprovedStatusAndPublishEvent() {
    UserId adminId = new UserId(UUID.randomUUID());
    ServiceProvider provider = approvedProvider();
    provider.ban();
    when(repository.load(provider.getId())).thenReturn(provider);

    new UnbanServiceProviderUseCase(repository, eventPublisher).execute(adminId, provider.getId());

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.APPROVED);
    verify(repository).update(provider);
    ArgumentCaptor<ServiceProviderUnbannedEvent> event =
        ArgumentCaptor.forClass(ServiceProviderUnbannedEvent.class);
    verify(eventPublisher).serviceProviderUnbannedEvent(event.capture());
    assertThat(event.getValue().serviceProviderId()).isEqualTo(provider.getId());
    assertThat(event.getValue().userId()).isEqualTo(provider.getUserId());
    assertThat(event.getValue().unbannedBy()).isEqualTo(adminId);
    assertThat(event.getValue().unbannedAt()).isNotNull();
  }

  private ServiceProvider approvedProvider() {
    ServiceProvider provider =
        ServiceProvider.of(
            new UserId(UUID.randomUUID()),
            new ProviderLocation(
                new UserCityId(UUID.randomUUID()), new UserDistrictId(UUID.randomUUID()), null),
            PhoneNumber.from("+237", "678901234"),
            null,
            IdentityDocuments.of(
                CniRectoMediaId.from(UUID.randomUUID()), CniVersoMediaId.from(UUID.randomUUID())),
            ProfileImageMediaId.from(UUID.randomUUID()),
            new ArrayList<>());
    provider.approve(new UserId(UUID.randomUUID()));
    return provider;
  }
}
