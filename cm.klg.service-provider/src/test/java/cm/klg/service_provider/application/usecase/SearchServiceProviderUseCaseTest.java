package cm.klg.service_provider.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchServiceProviderUseCaseTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private ServiceProviderView1 serviceProviderView;
  @InjectMocks private SearchServiceProviderUseCase objectUnderTest;

  @Test
  void execute_shouldReturnPrioritizedServiceProviders_whenMandatoryFieldsAreProvided() {
    // Given
    var serviceTypeId = new ServiceTypeId(UUID.randomUUID());
    var cityId = new UserCityId(UUID.randomUUID());
    var districtId = new UserDistrictId(UUID.randomUUID());
    var quarterId = new UserQuarterId(UUID.randomUUID());
    var pagination = new PaginationFetchRequest(10, 0);

    var pageData = new PageData<>(1, List.of(serviceProviderView));

    when(serviceProviderRepository.searchByLocationAndStatus(
            serviceTypeId,
            cityId,
            districtId,
            quarterId,
            ServiceProviderStatus.APPROVED,
            null,
            pagination))
        .thenReturn(pageData);

    var command =
        new SearchServiceProviderUseCase.Command(
            serviceTypeId, cityId, districtId, quarterId, ServiceProviderStatus.APPROVED, 10, 0);

    // When
    var result = objectUnderTest.execute(command);

    // Then
    assertThat(result.serviceProviderViews()).isEqualTo(pageData.elements());
    assertThat(result.count()).isEqualTo(pageData.total());

    verify(serviceProviderRepository)
        .searchByLocationAndStatus(
            serviceTypeId,
            cityId,
            districtId,
            quarterId,
            ServiceProviderStatus.APPROVED,
            null,
            pagination);
  }

  @Test
  void execute_shouldHandleOptionalDistrictAndQuarter() {
    // Given
    var serviceTypeId = new ServiceTypeId(UUID.randomUUID());
    var cityId = new UserCityId(UUID.randomUUID());
    var pagination = new PaginationFetchRequest(10, 0);

    var pageData = new PageData<>(1, List.of(serviceProviderView));

    when(serviceProviderRepository.searchByLocationAndStatus(
            serviceTypeId, cityId, null, null, null, null, pagination))
        .thenReturn(pageData);

    var command =
        new SearchServiceProviderUseCase.Command(serviceTypeId, cityId, null, null, null, 10, 0);

    // When
    var result = objectUnderTest.execute(command);

    // Then
    assertThat(result.serviceProviderViews()).isEqualTo(pageData.elements());

    verify(serviceProviderRepository)
        .searchByLocationAndStatus(serviceTypeId, cityId, null, null, null, null, pagination);
  }

  @Test
  void execute_shouldReturnAllApprovedProviders_whenNoFilterIsProvided() {
    var pagination = new PaginationFetchRequest(20, 0);
    var pageData = new PageData<>(2L, List.of(serviceProviderView));

    when(serviceProviderRepository.searchByLocationAndStatus(
            null, null, null, null, ServiceProviderStatus.APPROVED, null, pagination))
        .thenReturn(pageData);

    var command =
        new SearchServiceProviderUseCase.Command(
            null, null, null, null, ServiceProviderStatus.APPROVED, 20, 0);

    var result = objectUnderTest.execute(command);

    assertThat(result.count()).isEqualTo(2L);
    assertThat(result.serviceProviderViews()).isEqualTo(pageData.elements());
    verify(serviceProviderRepository)
        .searchByLocationAndStatus(
            null, null, null, null, ServiceProviderStatus.APPROVED, null, pagination);
  }

  @Test
  void execute_shouldExcludeCurrentProviderFromSearchResults() {
    var userId = UserId.from(UUID.randomUUID());
    var excludedProviderId = UUID.randomUUID();
    var excludedProvider = mock(ServiceProvider.class);
    var pagination = new PaginationFetchRequest(20, 0);
    var pageData = new PageData<>(1L, List.of(serviceProviderView));
    when(serviceProviderRepository.existsByUserId(userId)).thenReturn(true);
    when(serviceProviderRepository.loadByUserId(userId)).thenReturn(excludedProvider);
    when(excludedProvider.getId()).thenReturn(new ServiceProviderId(excludedProviderId));
    when(serviceProviderRepository.searchByLocationAndStatus(
            null,
            null,
            null,
            null,
            ServiceProviderStatus.APPROVED,
            new ServiceProviderId(excludedProviderId),
            pagination))
        .thenReturn(pageData);

    var command =
        new SearchServiceProviderUseCase.Command(
            null, null, null, null, ServiceProviderStatus.APPROVED, userId, 20, 0);

    var result = objectUnderTest.execute(command);

    assertThat(result.count()).isEqualTo(1);
    assertThat(result.serviceProviderViews()).containsExactly(serviceProviderView);
    verify(serviceProviderRepository)
        .searchByLocationAndStatus(
            null,
            null,
            null,
            null,
            ServiceProviderStatus.APPROVED,
            new ServiceProviderId(excludedProviderId),
            pagination);
  }
}
