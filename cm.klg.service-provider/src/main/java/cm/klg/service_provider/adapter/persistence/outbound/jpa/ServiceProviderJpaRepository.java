package cm.klg.service_provider.adapter.persistence.outbound.jpa;

import static cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus.*;

import cm.klg.common.base.entity.PhoneNumberJpa;
import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.PortfolioView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ProfileImageReviewSummaryView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderVerificationView;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView2;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView3;
import cm.klg.service_provider.application.views.ServiceProviderViews.UserView;
import cm.klg.service_provider.application.views.UserServiceView;
import cm.klg.service_provider.domain.PhoneNumber;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.InvalidServiceProviderStatusException;
import cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProvider;
import cm.klg.service_provider.domain.service_provider.ServiceProviderAlreadyExistsException;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_provider.domain.service_provider.ServiceProviderRequestStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProviderWithPhoneNumberAlreadyExistsException;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import cm.klg.service_provider.domain.service_provider.UserQuarterId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public record ServiceProviderJpaRepository(
    ServiceProviderSpringRepository serviceProviderSpringRepository,
    UserSpringRepository userSpringRepository,
    ServiceTypeSpringRepository serviceTypeSpringRepository,
    JpaMapper jpaMapper,
    EntityManager entityManager)
    implements ServiceProviderRepository {

  @Override
  public void insert(@NonNull ServiceProvider serviceProvider) {
    try {
      serviceProviderSpringRepository.saveAndFlush(jpaMapper.toServiceProviderJpa(serviceProvider));
    } catch (DataIntegrityViolationException _) {
      if (existsByPhoneNumber(serviceProvider.getPhoneNumber())) {
        throw new ServiceProviderWithPhoneNumberAlreadyExistsException();
      }
      throw new ServiceProviderAlreadyExistsException();
    }
  }

  @Override
  public boolean existsByUserId(@NonNull UserId userId) {
    return serviceProviderSpringRepository.existsByUserId(userId.value());
  }

  @Override
  public boolean existsByPhoneNumber(@NonNull PhoneNumber phoneNumber) {
    return serviceProviderSpringRepository.existsByPhoneNumber(
        new PhoneNumberJpa(phoneNumber.countryCode(), phoneNumber.number()));
  }

  @Override
  public boolean existsByPhoneNumberExceptUserId(
      @NonNull PhoneNumber phoneNumber, @NonNull UserId userId) {
    return serviceProviderSpringRepository.existsByPhoneNumberAndUserIdNot(
        new PhoneNumberJpa(phoneNumber.countryCode(), phoneNumber.number()), userId.value());
  }

  @Override
  public ServiceProvider load(@NonNull ServiceProviderId serviceProviderId)
      throws ServiceProviderNotFoundException {
    return findAggregateById(serviceProviderId.value())
        .map(jpaMapper::toServiceProviderDomain)
        .orElseThrow(ServiceProviderNotFoundException::new);
  }

  @Override
  public ServiceProvider loadByUserId(@NonNull UserId userId)
      throws ServiceProviderNotFoundException {
    return findAggregateByUserId(userId.value())
        .map(jpaMapper::toServiceProviderDomain)
        .orElseThrow(ServiceProviderNotFoundException::new);
  }

  @Override
  @Nullable
  public ServiceProviderRequestStatus findRequestStatusByUserId(@NonNull UserId userId) {
    return serviceProviderSpringRepository
        .findByUserId(userId.value())
        .map(ServiceProviderJpa::getStatus)
        .filter(status -> "PENDING".equals(status) || "REJECTED".equals(status))
        .map(ServiceProviderRequestStatus::valueOf)
        .orElse(null);
  }

  @Override
  public void update(@NonNull ServiceProvider serviceProvider) {
    findAggregateById(serviceProvider.getId().value())
        .ifPresentOrElse(
            serviceProviderJpa -> {
              jpaMapper.fromServiceProvider(serviceProviderJpa, serviceProvider);
              try {
                serviceProviderSpringRepository.saveAndFlush(serviceProviderJpa);
              } catch (DataIntegrityViolationException _) {
                throw new ServiceProviderWithPhoneNumberAlreadyExistsException();
              }
            },
            () -> {
              throw new ServiceProviderNotFoundException();
            });
  }

  @Override
  public PageData<ServiceProviderView1> loadAllProvidersAsView(
      @Nullable ServiceProviderStatus status, @NonNull PaginationFetchRequest pagination) {
    Pageable pageable = PageRequest.of(pagination.pageIndex(), pagination.limit());
    return toPageData(
        serviceProviderSpringRepository.findAllProvidersByOptionalStatus(
            status != null ? status.name() : null, pageable));
  }

  @Override
  public long countProviders(@Nullable ServiceProviderStatus status) {
    return serviceProviderSpringRepository.countProvidersByOptionalStatus(
        status != null ? status.name() : null);
  }

  @Override
  public PageData<ServiceProviderView1> loadAllByRequestStatusAsView(
      @Nullable ServiceProviderRequestStatus requestStatus,
      @NonNull PaginationFetchRequest pagination) {
    Pageable pageable = PageRequest.of(pagination.pageIndex(), pagination.limit());
    return toPageData(
        serviceProviderSpringRepository.findAllRequestsByOptionalStatus(
            requestStatus != null ? requestStatus.name() : null, pageable));
  }

  @Override
  public long countRequests(@Nullable ServiceProviderRequestStatus requestStatus) {
    return serviceProviderSpringRepository.countRequestsByOptionalStatus(
        requestStatus != null ? requestStatus.name() : null);
  }

  @Override
  public long countPendingProfileImageReviews() {
    return serviceProviderSpringRepository.countByProfileImageReviewStatus(PENDING_REVIEW.name());
  }

  @Override
  public long countProfileImageReviewsByStatus(ProfileImageReviewStatus status) {
    return serviceProviderSpringRepository.countByProfileImageReviewStatus(status.name());
  }

  @Override
  public long countProvidersInCity(UserCityId cityId) {
    return countNative(
        "SELECT COUNT(*) FROM t_service_provider WHERE c_city = :value", cityId.value());
  }

  @Override
  public long countProvidersInDistrict(UserDistrictId districtId) {
    return countNative(
        "SELECT COUNT(*) FROM t_service_provider WHERE c_district = :value", districtId.value());
  }

  @Override
  public long countProvidersByServiceType(ServiceTypeId serviceTypeId) {
    return countNative(
        "SELECT COUNT(DISTINCT us.c_service_provider_id) FROM t_user_service us"
            + " JOIN t_service_provider sp ON sp.c_id = us.c_service_provider_id"
            + " WHERE us.c_service_type_id = :value",
        serviceTypeId.value());
  }

  @Override
  public long countProvidersByCreationPeriod(
      @Nullable LocalDateTime from, @Nullable LocalDateTime to) {
    return countByCreationPeriod("t_service_provider", from, to);
  }

  @Override
  public long countPortfolioItemsByCreationPeriod(
      @Nullable LocalDateTime from, @Nullable LocalDateTime to) {
    return countByCreationPeriod("t_portfolio_item", from, to);
  }

  @Override
  public long countFavoritesByCreationPeriod(
      @Nullable LocalDateTime from, @Nullable LocalDateTime to) {
    return countByCreationPeriod("t_favorite_provider", from, to);
  }

  private long countByCreationPeriod(
      String table, @Nullable LocalDateTime from, @Nullable LocalDateTime to) {
    Query query =
        entityManager.createNativeQuery(
            "SELECT COUNT(*) FROM "
                + table
                + " WHERE (:fromDate IS NULL OR c_created_at >= :fromDate)"
                + " AND (:toDate IS NULL OR c_created_at < :toDate)");
    query.setParameter("fromDate", from);
    query.setParameter("toDate", to);
    return ((Number) query.getSingleResult()).longValue();
  }

  private long countNative(String sql, Object value) {
    Query query = entityManager.createNativeQuery(sql);
    query.setParameter("value", value);
    return ((Number) query.getSingleResult()).longValue();
  }

  @Override
  public PageData<ServiceProviderView1> searchByLocationAndStatus(
      @Nullable ServiceTypeId serviceTypeId,
      @Nullable UserCityId cityId,
      @Nullable UserDistrictId districtId,
      @Nullable UserQuarterId quarterId,
      @NonNull ServiceProviderStatus status,
      @Nullable ServiceProviderId excludedProviderId,
      @NonNull PaginationFetchRequest pagination) {
    Pageable pageable = PageRequest.of(pagination.pageIndex(), pagination.limit());
    return toPageData(
        serviceProviderSpringRepository.searchIdsByLocationAndStatus(
            serviceTypeId != null ? serviceTypeId.value() : null,
            cityId != null ? cityId.value() : null,
            districtId != null ? districtId.value() : null,
            quarterId != null ? quarterId.value() : null,
            status.name(),
            excludedProviderId != null ? excludedProviderId.value() : null,
            pageable));
  }

  @Override
  public ServiceProviderView2 loadApprovedAsView2(@NonNull ServiceProviderId serviceProviderId) {
    return loadAsView2(serviceProviderId, ServiceProviderStatus.APPROVED);
  }

  @Override
  public ServiceProviderView2 loadAsView2ByUserId(@NonNull UserId userId) {
    ServiceProviderJpa serviceProviderJpa =
        serviceProviderSpringRepository
            .findByUserId(userId.value())
            .orElseThrow(ServiceProviderNotFoundException::new);
    return toView2(serviceProviderJpa);
  }

  @Override
  public ServiceProviderVerificationView loadForVerification(
      @NonNull ServiceProviderId serviceProviderId) {
    ServiceProviderJpa serviceProviderJpa =
        serviceProviderSpringRepository
            .findForVerificationById(serviceProviderId.value())
            .orElseThrow(ServiceProviderNotFoundException::new);
    return toVerificationView(serviceProviderJpa);
  }

  @Override
  public ServiceProviderView3 loadPendingProfileImageReviewAsView3(
      @NonNull ServiceProviderId serviceProviderId) {
    ServiceProviderJpa serviceProviderJpa =
        serviceProviderSpringRepository
            .findForProfileImageReviewById(serviceProviderId.value())
            .orElseThrow(ServiceProviderNotFoundException::new);
    if (!ServiceProviderStatus.APPROVED.name().equals(serviceProviderJpa.getStatus())
        || !PENDING_REVIEW.name().equals(serviceProviderJpa.getProfileImageReviewStatus())) {
      throw new InvalidServiceProviderStatusException();
    }

    UserJpa userJpa =
        userSpringRepository
            .findById(serviceProviderJpa.getUserId())
            .orElseThrow(ServiceProviderNotFoundException::new);
    List<UserServiceView> services = loadUserServiceViews(serviceProviderJpa.getId());
    return jpaMapper.toServiceProviderView3(serviceProviderJpa, userJpa, services);
  }

  private ServiceProviderView2 loadAsView2(
      ServiceProviderId serviceProviderId, @Nullable ServiceProviderStatus status) {
    ServiceProviderJpa serviceProviderJpa =
        (status == null
                ? serviceProviderSpringRepository.findById(serviceProviderId.value())
                : serviceProviderSpringRepository.findByIdAndStatus(
                    serviceProviderId.value(), status.name()))
            .orElseThrow(ServiceProviderNotFoundException::new);

    return toView2(serviceProviderJpa);
  }

  private ServiceProviderView2 toView2(ServiceProviderJpa serviceProviderJpa) {
    UserJpa userJpa =
        userSpringRepository
            .findById(serviceProviderJpa.getUserId())
            .orElseThrow(ServiceProviderNotFoundException::new);

    List<UserServiceView> services = loadUserServiceViews(serviceProviderJpa.getId());

    List<PortfolioItemJpa> portfolioItems =
        serviceProviderSpringRepository.findPortfolioItemsByServiceProviderId(
            serviceProviderJpa.getId());

    return jpaMapper.toServiceProviderView2(serviceProviderJpa, userJpa, services, portfolioItems);
  }

  private ServiceProviderVerificationView toVerificationView(
      ServiceProviderJpa serviceProviderJpa) {
    UserJpa userJpa =
        userSpringRepository
            .findById(serviceProviderJpa.getUserId())
            .orElseThrow(ServiceProviderNotFoundException::new);
    return jpaMapper.toServiceProviderVerificationView(serviceProviderJpa, userJpa);
  }

  @Override
  public List<PortfolioView> loadAllMyPortfolio(@NonNull UserId userId) {
    return serviceProviderSpringRepository.findPortfolioItemsByUserId(userId.value()).stream()
        .map(jpaMapper::toPortfolioView)
        .toList();
  }

  @Override
  public List<PortfolioView> loadAllApprovedProviderPortfolio(
      @NonNull ServiceProviderId providerId) {
    ensureApprovedProviderExists(providerId);
    return serviceProviderSpringRepository
        .findPortfolioItemsByServiceProviderId(providerId.value())
        .stream()
        .map(jpaMapper::toPortfolioView)
        .toList();
  }

  @Override
  public List<UserServiceView> loadAllApprovedProviderServices(
      @NonNull ServiceProviderId providerId) {
    ensureApprovedProviderExists(providerId);
    return loadUserServiceViews(providerId.value());
  }

  private void ensureApprovedProviderExists(ServiceProviderId providerId) {
    boolean exists =
        serviceProviderSpringRepository.existsByIdAndStatus(
            providerId.value(), ServiceProviderStatus.APPROVED.name());
    if (!exists) {
      throw new ServiceProviderNotFoundException();
    }
  }

  @Override
  public List<UserServiceView> loadAllMyServices(@NonNull UserId userId) {
    return loadUserServiceViews(loadByUserId(userId).getId().value());
  }

  @Override
  public PageData<ProfileImageReviewSummaryView> loadPendingProfileImageReviews(
      @NonNull PaginationFetchRequest pagination) {
    Page<ProfileImageReviewView> page =
        serviceProviderSpringRepository.findProfileImageReviewQueue(
            PENDING_REVIEW.name(), PageRequest.of(pagination.pageIndex(), pagination.limit()));
    return new PageData<>(
        page.getTotalElements(),
        page.getContent().stream().map(this::toProfileImageReviewSummaryView).toList());
  }

  private ProfileImageReviewSummaryView toProfileImageReviewSummaryView(
      ProfileImageReviewView view) {
    return new ProfileImageReviewSummaryView(
        view.serviceProviderId(),
        view.userId(),
        new UserView(
            view.userRecordId(),
            view.firstname(),
            view.lastname(),
            view.emailAddress(),
            view.userCreatedAt()),
        PhoneNumber.from(view.phoneNumber().getCountryCode(), view.phoneNumber().getNumber()),
        view.cityId(),
        view.districtId(),
        view.quarterId(),
        ServiceProviderStatus.valueOf(view.providerStatus()),
        view.currentProfileImageId(),
        view.pendingProfileImageId(),
        valueOf(view.profileImageReviewStatus()),
        view.submittedAt());
  }

  private Optional<ServiceProviderJpa> findAggregateById(UUID serviceProviderId) {
    Optional<ServiceProviderJpa> aggregate =
        serviceProviderSpringRepository.findAggregateById(serviceProviderId);
    aggregate.ifPresent(
        serviceProvider ->
            serviceProviderSpringRepository
                .findAggregateWithPortfolioById(serviceProviderId)
                .ifPresent(
                    withPortfolio ->
                        serviceProvider.setPortfolioItems(withPortfolio.getPortfolioItems())));
    return aggregate;
  }

  private Optional<ServiceProviderJpa> findAggregateByUserId(UUID userId) {
    Optional<ServiceProviderJpa> aggregate =
        serviceProviderSpringRepository.findAggregateByUserId(userId);
    aggregate.ifPresent(
        serviceProvider ->
            serviceProviderSpringRepository
                .findAggregateWithPortfolioByUserId(userId)
                .ifPresent(
                    withPortfolio ->
                        serviceProvider.setPortfolioItems(withPortfolio.getPortfolioItems())));
    return aggregate;
  }

  private PageData<ServiceProviderView1> toPageData(Page<ServiceProviderJpa> serviceProviderJpas) {
    if (serviceProviderJpas.isEmpty()) {
      return new PageData<>(serviceProviderJpas.getTotalElements(), Collections.emptyList());
    }

    List<ServiceProviderJpa> providerJpasContent = serviceProviderJpas.getContent();

    List<UUID> userIds =
        serviceProviderJpas.getContent().stream().map(ServiceProviderJpa::getUserId).toList();

    Map<UUID, UserJpa> usersById =
        userSpringRepository.findAllByIdIn(userIds).stream()
            .collect(Collectors.toMap(UserJpa::getId, Function.identity()));

    return new PageData<>(
        serviceProviderJpas.getTotalElements(),
        providerJpasContent.stream()
            .map(sp -> jpaMapper.toServiceProviderView1(sp, usersById.get(sp.getUserId())))
            .toList());
  }

  private List<UserServiceView> loadUserServiceViews(UUID serviceProviderId) {
    List<UserServiceJpa> userServices =
        serviceProviderSpringRepository.findUserServicesByServiceProviderId(serviceProviderId);
    List<UUID> serviceTypeIds =
        userServices.stream().map(service -> service.getId().getServiceTypeId()).toList();
    return jpaMapper.toUserServiceViews(
        userServices, serviceTypeSpringRepository.findAllById(serviceTypeIds));
  }
}
