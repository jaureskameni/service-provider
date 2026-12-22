package cm.klg.service_provider.application.outbound;

import cm.klg.service_provider.application.views.PortfolioView;
import cm.klg.service_provider.application.views.ServiceProviderViews;
import cm.klg.service_provider.application.views.ServiceProviderViews.ProfileImageReviewSummaryView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderVerificationView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView3;
import cm.klg.service_provider.application.views.UserServiceView;
import cm.klg.service_provider.domain.PhoneNumber;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProvider;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import cm.klg.service_provider.domain.service_provider.UserQuarterId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.time.LocalDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface ServiceProviderRepository {
  void insert(ServiceProvider serviceProvider);

  boolean existsByUserId(UserId userId);

  boolean existsByPhoneNumber(PhoneNumber phoneNumber);

  boolean existsByPhoneNumberExceptUserId(PhoneNumber phoneNumber, UserId userId);

  ServiceProvider load(ServiceProviderId serviceProviderId) throws ServiceProviderNotFoundException;

  ServiceProvider loadByUserId(UserId userId) throws ServiceProviderNotFoundException;

  @Nullable ServiceProviderRequestStatus findRequestStatusByUserId(UserId userId);

  void update(ServiceProvider serviceProvider);

  PageData<ServiceProviderView1> loadAllProvidersAsView(
      @Nullable ServiceProviderStatus status, PaginationFetchRequest pagination);

  long countProviders(@Nullable ServiceProviderStatus status);

  PageData<ServiceProviderView1> loadAllByRequestStatusAsView(
      @Nullable ServiceProviderRequestStatus requestStatus, PaginationFetchRequest pagination);

  long countRequests(@Nullable ServiceProviderRequestStatus requestStatus);

  long countPendingProfileImageReviews();

  long countProfileImageReviewsByStatus(ProfileImageReviewStatus status);

  long countProvidersInCity(UserCityId cityId);

  long countProvidersInDistrict(UserDistrictId districtId);

  long countProvidersByServiceType(ServiceTypeId serviceTypeId);

  long countProvidersByCreationPeriod(@Nullable LocalDateTime from, @Nullable LocalDateTime to);

  long countPortfolioItemsByCreationPeriod(
      @Nullable LocalDateTime from, @Nullable LocalDateTime to);

  long countFavoritesByCreationPeriod(@Nullable LocalDateTime from, @Nullable LocalDateTime to);

  PageData<ServiceProviderView1> searchByLocationAndStatus(
      @Nullable ServiceTypeId serviceTypeId,
      @Nullable UserCityId cityId,
      @Nullable UserDistrictId districtId,
      @Nullable UserQuarterId quarterId,
      ServiceProviderStatus status,
      @Nullable ServiceProviderId excludedProviderId,
      PaginationFetchRequest pagination);

  ServiceProviderViews.ServiceProviderView2 loadApprovedAsView2(ServiceProviderId serviceProviderId)
      throws ServiceProviderNotFoundException;

  ServiceProviderViews.ServiceProviderView2 loadAsView2ByUserId(UserId userId)
      throws ServiceProviderNotFoundException;

  ServiceProviderVerificationView loadForVerification(ServiceProviderId serviceProviderId)
      throws ServiceProviderNotFoundException;

  ServiceProviderView3 loadPendingProfileImageReviewAsView3(ServiceProviderId serviceProviderId)
      throws ServiceProviderNotFoundException;

  List<PortfolioView> loadAllMyPortfolio(UserId userId);

  List<PortfolioView> loadAllApprovedProviderPortfolio(ServiceProviderId providerId);

  List<UserServiceView> loadAllApprovedProviderServices(ServiceProviderId providerId);

  List<UserServiceView> loadAllMyServices(UserId userId);

  PageData<ProfileImageReviewSummaryView> loadPendingProfileImageReviews(
      PaginationFetchRequest pagination);
}
