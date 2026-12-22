package cm.klg.service_provider.adapter.rest.inbound;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

import cm.klg.common.base.adapter.inbound.rest.WithAuthenticationSupport;
import cm.klg.common.base.transaction.UseCaseExecutor;
import cm.klg.generated.service.provider.adapter.rest.inbound.api.ServiceProviderApi;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.CountDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.CountResponseDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.CreatePortfolioItemRequestDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.CreateProviderServiceDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.CreationResponseDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.MyServiceProviderApplicationStatusDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.PortfolioItemDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ProfileImageReviewPageDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ProfileImageReviewStatusDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.RejectionReasonDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderAdminDetailsDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderPaginateDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderProfileImageReviewDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderPublicProfileDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderRequestStatusDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.ServiceProviderStatusDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.SubmitServiceProviderRequestDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.UpdateServiceProviderProfileImageDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.UpdateServiceProviderRequestDTO;
import cm.klg.generated.service.provider.adapter.rest.inbound.dto.UserServiceDTO;
import cm.klg.service_provider.application.usecase.AddNewServiceUseCase;
import cm.klg.service_provider.application.usecase.AddPortfolioItemUseCase;
import cm.klg.service_provider.application.usecase.ApproveProfileImageUseCase;
import cm.klg.service_provider.application.usecase.ApproveServiceProviderRequestUseCase;
import cm.klg.service_provider.application.usecase.BanServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.BecomeServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.CountAllServiceProvidersUseCase;
import cm.klg.service_provider.application.usecase.CountFavoritesByCreationPeriodUseCase;
import cm.klg.service_provider.application.usecase.CountPendingProfileImageReviewsUseCase;
import cm.klg.service_provider.application.usecase.CountPortfolioItemsByCreationPeriodUseCase;
import cm.klg.service_provider.application.usecase.CountProfileImageReviewsByStatusUseCase;
import cm.klg.service_provider.application.usecase.CountServiceProviderRequestsUseCase;
import cm.klg.service_provider.application.usecase.CountServiceProvidersByCreationPeriodUseCase;
import cm.klg.service_provider.application.usecase.CountServiceProvidersGroupedByCityUseCase;
import cm.klg.service_provider.application.usecase.CountServiceProvidersGroupedByDistrictUseCase;
import cm.klg.service_provider.application.usecase.CountServiceProvidersGroupedByServiceTypeUseCase;
import cm.klg.service_provider.application.usecase.DeletePortfolioItemUseCase;
import cm.klg.service_provider.application.usecase.DeleteProviderServiceUseCase;
import cm.klg.service_provider.application.usecase.GetAllMyPortfolioUseCase;
import cm.klg.service_provider.application.usecase.GetAllMyServicesUseCase;
import cm.klg.service_provider.application.usecase.GetAllServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.GetMyServiceProviderApplicationStatusUseCase;
import cm.klg.service_provider.application.usecase.GetMyServiceProviderRequestUseCase;
import cm.klg.service_provider.application.usecase.GetMyServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.GetProfileImageReviewUseCase;
import cm.klg.service_provider.application.usecase.GetProfileImageReviewsUseCase;
import cm.klg.service_provider.application.usecase.GetProviderPortfolioUseCase;
import cm.klg.service_provider.application.usecase.GetProviderServicesUseCase;
import cm.klg.service_provider.application.usecase.GetServiceProviderByIdUseCase;
import cm.klg.service_provider.application.usecase.GetServiceProviderRequestDetailsUseCase;
import cm.klg.service_provider.application.usecase.GetServiceProviderRequestsUseCase;
import cm.klg.service_provider.application.usecase.GetServiceProviderVerificationUseCase;
import cm.klg.service_provider.application.usecase.RejectProfileImageUseCase;
import cm.klg.service_provider.application.usecase.RejectServiceProviderRequestUseCase;
import cm.klg.service_provider.application.usecase.ResubmitRejectedServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.SearchServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.UnbanServiceProviderUseCase;
import cm.klg.service_provider.application.usecase.UpdatePortfolioItemUseCase;
import cm.klg.service_provider.application.usecase.UpdateServiceProviderProfileImageUseCase;
import cm.klg.service_provider.application.views.CountResponse;
import cm.klg.service_provider.domain.UserId;
import cm.klg.service_provider.domain.service_provider.PortfolioItemId;
import cm.klg.service_provider.domain.service_provider.ProfileImageReviewStatus;
import cm.klg.service_provider.domain.service_provider.ServiceProviderId;
import cm.klg.service_provider.domain.service_provider.UserCityId;
import cm.klg.service_provider.domain.service_provider.UserDistrictId;
import cm.klg.service_provider.domain.service_type.ServiceTypeId;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ServiceProviderController implements ServiceProviderApi, WithAuthenticationSupport {
  private final UseCaseExecutor useCaseExecutor;
  private final RestMapper restMapper;
  private final BecomeServiceProviderUseCase becomeServiceProviderUseCase;
  private final GetAllServiceProviderUseCase getAllServiceProviderUseCase;
  private final GetServiceProviderByIdUseCase getServiceProviderByIdUseCase;
  private final ApproveServiceProviderRequestUseCase approveServiceProviderRequestUseCase;
  private final RejectServiceProviderRequestUseCase rejectServiceProviderRequestUseCase;
  private final AddNewServiceUseCase addNewServiceUseCase;
  private final AddPortfolioItemUseCase addPortfolioItemUseCase;
  private final GetAllMyPortfolioUseCase getAllMyPortfolioUseCase;
  private final GetProviderPortfolioUseCase getProviderPortfolioUseCase;
  private final SearchServiceProviderUseCase searchServiceProviderUseCase;
  private final UpdatePortfolioItemUseCase updatePortfolioItemUseCase;
  private final DeletePortfolioItemUseCase deletePortfolioItemUseCase;
  private final GetAllMyServicesUseCase getAllMyServicesUseCase;
  private final GetProviderServicesUseCase getProviderServicesUseCase;
  private final GetMyServiceProviderUseCase getMyServiceProviderUseCase;
  private final GetMyServiceProviderRequestUseCase getMyServiceProviderRequestUseCase;
  private final GetMyServiceProviderApplicationStatusUseCase
      getMyServiceProviderApplicationStatusUseCase;
  private final GetServiceProviderRequestsUseCase getServiceProviderRequestsUseCase;
  private final CountServiceProviderRequestsUseCase countServiceProviderRequestsUseCase;
  private final CountPendingProfileImageReviewsUseCase countPendingProfileImageReviewsUseCase;
  private final CountAllServiceProvidersUseCase countAllServiceProvidersUseCase;
  private final GetServiceProviderRequestDetailsUseCase getServiceProviderRequestDetailsUseCase;
  private final GetServiceProviderVerificationUseCase getServiceProviderVerificationUseCase;
  private final GetProfileImageReviewsUseCase getProfileImageReviewsUseCase;
  private final GetProfileImageReviewUseCase getProfileImageReviewUseCase;
  private final ResubmitRejectedServiceProviderUseCase resubmitRejectedServiceProviderUseCase;
  private final UpdateServiceProviderProfileImageUseCase updateServiceProviderProfileImageUseCase;
  private final ApproveProfileImageUseCase approveProfileImageUseCase;
  private final RejectProfileImageUseCase rejectProfileImageUseCase;
  private final DeleteProviderServiceUseCase deleteProviderServiceUseCase;
  private final BanServiceProviderUseCase banServiceProviderUseCase;
  private final UnbanServiceProviderUseCase unbanServiceProviderUseCase;
  private final CountProfileImageReviewsByStatusUseCase countProfileImageReviewsByStatusUseCase;
  private final CountServiceProvidersGroupedByCityUseCase countServiceProvidersGroupedByCityUseCase;
  private final CountServiceProvidersGroupedByDistrictUseCase
      countServiceProvidersGroupedByDistrictUseCase;
  private final CountServiceProvidersGroupedByServiceTypeUseCase
      countServiceProvidersGroupedByServiceTypeUseCase;
  private final CountServiceProvidersByCreationPeriodUseCase
      countServiceProvidersByCreationPeriodUseCase;
  private final CountPortfolioItemsByCreationPeriodUseCase
      countPortfolioItemsByCreationPeriodUseCase;
  private final CountFavoritesByCreationPeriodUseCase countFavoritesByCreationPeriodUseCase;

  @Override
  public ResponseEntity<Void> addNewService(CreateProviderServiceDTO serviceTypeDTO) {
    useCaseExecutor.runCommand(
        () ->
            addNewServiceUseCase.execute(
                restMapper.toAddNewServiceCommand(serviceTypeDTO, getRequiredCurrentUserId())));
    return ResponseEntity.status(CREATED).build();
  }

  @Override
  public ResponseEntity<Void> addPortfolioItem(
      CreatePortfolioItemRequestDTO createPortfolioItemRequestDTO) {
    useCaseExecutor.runCommand(
        () ->
            addPortfolioItemUseCase.execute(
                restMapper.toAddPortfolioItemCommand(
                    createPortfolioItemRequestDTO, getRequiredCurrentUserId())));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> updatePortfolioItem(
      UUID portfolioId, CreatePortfolioItemRequestDTO createPortfolioItemRequestDTO) {
    useCaseExecutor.runCommand(
        () ->
            updatePortfolioItemUseCase.execute(
                restMapper.toUpdatePortfolioItemCommand(
                    portfolioId, createPortfolioItemRequestDTO, getRequiredCurrentUserId())));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> deletePortfolioItem(UUID portfolioId) {
    useCaseExecutor.runCommand(
        () ->
            deletePortfolioItemUseCase.execute(
                UserId.from(getRequiredCurrentUserId()), PortfolioItemId.from(portfolioId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> approveServiceProviderRequest(UUID requestId) {
    useCaseExecutor.runCommand(
        () ->
            approveServiceProviderRequestUseCase.execute(
                new UserId(getRequiredCurrentUserId()), ServiceProviderId.from(requestId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> rejectServiceProviderRequest(
      UUID requestId, RejectionReasonDTO rejectionReason) {
    useCaseExecutor.runCommand(
        () ->
            rejectServiceProviderRequestUseCase.execute(
                new UserId(getRequiredCurrentUserId()),
                ServiceProviderId.from(requestId),
                restMapper.toRejectionReason(rejectionReason)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<ServiceProviderPaginateDTO> searchServiceProviders(
      UUID serviceTypeId,
      UUID cityId,
      UUID districtId,
      UUID quarterId,
      Integer page,
      Integer limit) {
    var command =
        restMapper.toSearchServiceProviderCommand(
            serviceTypeId, cityId, districtId, quarterId, page, limit, getCurrentUserId());
    var result = useCaseExecutor.executeQuery(() -> searchServiceProviderUseCase.execute(command));
    return ResponseEntity.status(OK).body(restMapper.toServiceProviderPaginateDTO(result));
  }

  @Override
  public ResponseEntity<CreationResponseDTO> becomeServiceProvider(
      SubmitServiceProviderRequestDTO serviceProviderRegisterDTO) {
    ServiceProviderId result =
        useCaseExecutor.executeCommand(
            () ->
                becomeServiceProviderUseCase.execute(
                    restMapper.toBecomeServiceProviderCommand(
                        serviceProviderRegisterDTO, getRequiredCurrentUserId())));
    return ResponseEntity.status(CREATED).body(new CreationResponseDTO().newId(result.value()));
  }

  @Override
  public ResponseEntity<List<PortfolioItemDTO>> getAllMyPortfolioItem() {
    var result =
        useCaseExecutor.executeQuery(
            () -> getAllMyPortfolioUseCase.execute(UserId.from(getRequiredCurrentUserId())));
    return ResponseEntity.status(OK).body(restMapper.toPortfolioItemDTOs(result));
  }

  @Override
  public ResponseEntity<List<PortfolioItemDTO>> getProviderPortfolio(UUID serviceProviderId) {
    var result =
        useCaseExecutor.executeQuery(
            () -> getProviderPortfolioUseCase.execute(ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.status(OK).body(restMapper.toPortfolioItemDTOs(result));
  }

  @Override
  public ResponseEntity<List<UserServiceDTO>> getMyServices() {
    var result =
        useCaseExecutor.executeQuery(
            () -> getAllMyServicesUseCase.execute(UserId.from(getRequiredCurrentUserId())));
    return ResponseEntity.status(OK).body(restMapper.toUserServiceDTOs(result));
  }

  @Override
  public ResponseEntity<List<UserServiceDTO>> getProviderServices(UUID serviceProviderId) {
    var result =
        useCaseExecutor.executeQuery(
            () -> getProviderServicesUseCase.execute(ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.status(OK).body(restMapper.toUserServiceDTOs(result));
  }

  @Override
  public ResponseEntity<ServiceProviderPublicProfileDTO> getServiceProviderById(
      UUID serviceProviderId) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getServiceProviderByIdUseCase.execute(
                    restMapper.toGetServiceProviderByIdCommand(
                        serviceProviderId, getCurrentUserId())));
    return ResponseEntity.status(OK).body(restMapper.toServiceProviderPublicProfileDTO(result));
  }

  @Override
  public ResponseEntity<ServiceProviderDTO> getMyServiceProviderRequest() {
    var providerView =
        useCaseExecutor.executeQuery(
            () ->
                getMyServiceProviderRequestUseCase.execute(
                    UserId.from(getRequiredCurrentUserId())));
    return ResponseEntity.ok(restMapper.toMyServiceProviderDTO(providerView));
  }

  @Override
  public ResponseEntity<MyServiceProviderApplicationStatusDTO>
      getMyServiceProviderApplicationStatus() {
    var status =
        useCaseExecutor.executeQuery(
            () ->
                getMyServiceProviderApplicationStatusUseCase.execute(
                    UserId.from(getRequiredCurrentUserId())));
    return ResponseEntity.ok(restMapper.toMyServiceProviderApplicationStatusDTO(status));
  }

  @Override
  public ResponseEntity<ServiceProviderDTO> getMyServiceProviderProfile() {
    var provider =
        useCaseExecutor.executeQuery(
            () -> getMyServiceProviderUseCase.execute(UserId.from(getRequiredCurrentUserId())));
    return ResponseEntity.ok(restMapper.toMyServiceProviderDTO(provider));
  }

  @Override
  public ResponseEntity<Void> updateMyServiceProviderRequest(UpdateServiceProviderRequestDTO dto) {
    useCaseExecutor.runCommand(
        () ->
            resubmitRejectedServiceProviderUseCase.execute(
                restMapper.toResubmitRejectedServiceProviderCommand(
                    dto, getRequiredCurrentUserId())));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> updateMyServiceProviderProfileImage(
      UpdateServiceProviderProfileImageDTO dto) {
    useCaseExecutor.runCommand(
        () ->
            updateServiceProviderProfileImageUseCase.execute(
                restMapper.toUpdateServiceProviderProfileImageCommand(
                    dto, getRequiredCurrentUserId())));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<ProfileImageReviewPageDTO> getProfileImageReviews(
      Integer page, Integer limit) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getProfileImageReviewsUseCase.execute(
                    page != null ? page : 0, limit != null ? limit : 20));
    return ResponseEntity.ok(
        restMapper.toProfileImageReviewPageDTO(result.elements(), result.total()));
  }

  @Override
  public ResponseEntity<ServiceProviderProfileImageReviewDTO> getProfileImageReview(
      UUID serviceProviderId) {
    var review =
        useCaseExecutor.executeQuery(
            () -> getProfileImageReviewUseCase.execute(ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.ok(restMapper.toServiceProviderProfileImageReviewDTO(review));
  }

  @Override
  public ResponseEntity<Void> approveProfileImage(UUID serviceProviderId) {
    useCaseExecutor.runCommand(
        () ->
            approveProfileImageUseCase.execute(
                UserId.from(getRequiredCurrentUserId()),
                ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> rejectProfileImage(UUID serviceProviderId, String rejectionReason) {
    useCaseExecutor.runCommand(
        () ->
            rejectProfileImageUseCase.execute(
                UserId.from(getRequiredCurrentUserId()),
                ServiceProviderId.from(serviceProviderId),
                restMapper.toRejectionReason(rejectionReason)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> deleteMyService(UUID serviceTypeId) {
    useCaseExecutor.runCommand(
        () ->
            deleteProviderServiceUseCase.execute(
                UserId.from(getRequiredCurrentUserId()), new ServiceTypeId(serviceTypeId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<ServiceProviderPaginateDTO> getAllServiceProvider(
      Integer limit, Integer page, ServiceProviderStatusDTO status) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getAllServiceProviderUseCase.execute(
                    restMapper.toGetAllServiceProviderCommand(limit, page, status)));
    return ResponseEntity.status(OK).body(restMapper.toServiceProviderPaginateDTO(result));
  }

  @Override
  public ResponseEntity<CountDTO> countAllServiceProviders(ServiceProviderStatusDTO status) {
    var count =
        useCaseExecutor.executeQuery(
            () ->
                countAllServiceProvidersUseCase.execute(
                    status != null
                        ? cm.klg.service_provider.domain.service_provider.ServiceProviderStatus
                            .valueOf(status.getValue())
                        : null));
    return ResponseEntity.ok(restMapper.toCountDTO(count));
  }

  @Override
  public ResponseEntity<ServiceProviderPaginateDTO> getServiceProviderRequests(
      Integer limit, Integer page, ServiceProviderRequestStatusDTO status) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getServiceProviderRequestsUseCase.execute(
                    restMapper.toPaginationFetchRequest(limit, page),
                    restMapper.toServiceProviderRequestStatus(status)));
    return ResponseEntity.ok(
        restMapper.toServiceProviderPaginateDTO(result.elements(), result.total()));
  }

  @Override
  public ResponseEntity<CountDTO> countServiceProviderRequests(
      ServiceProviderRequestStatusDTO status) {
    var count =
        useCaseExecutor.executeQuery(
            () ->
                countServiceProviderRequestsUseCase.execute(
                    restMapper.toServiceProviderRequestStatus(status)));
    return ResponseEntity.ok(restMapper.toCountDTO(count));
  }

  @Override
  public ResponseEntity<CountDTO> countProfileImageReviews() {
    var count = useCaseExecutor.executeQuery(countPendingProfileImageReviewsUseCase::execute);
    return ResponseEntity.ok(restMapper.toCountDTO(count));
  }

  @Override
  public ResponseEntity<ServiceProviderAdminDetailsDTO> getServiceProviderRequest(
      UUID serviceProviderId) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getServiceProviderRequestDetailsUseCase.execute(
                    ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.ok(restMapper.toServiceProviderAdminDetailsDTO(result));
  }

  @Override
  public ResponseEntity<ServiceProviderAdminDetailsDTO> getServiceProviderDetails(
      UUID serviceProviderId) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                getServiceProviderVerificationUseCase.execute(
                    ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.ok(restMapper.toServiceProviderAdminDetailsDTO(result));
  }

  @Override
  public ResponseEntity<Void> banServiceProvider(UUID serviceProviderId) {
    useCaseExecutor.runCommand(
        () ->
            banServiceProviderUseCase.execute(
                UserId.from(getRequiredCurrentUserId()),
                ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> unbanServiceProvider(UUID serviceProviderId) {
    useCaseExecutor.runCommand(
        () ->
            unbanServiceProviderUseCase.execute(
                UserId.from(getRequiredCurrentUserId()),
                ServiceProviderId.from(serviceProviderId)));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<CountResponseDTO> getProfileImageReviewCountsByStatus(
      ProfileImageReviewStatusDTO status) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                countProfileImageReviewsByStatusUseCase.execute(
                    ProfileImageReviewStatus.valueOf(status.getValue())));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getServiceProvidersByCity(UUID cityId) {
    var result =
        useCaseExecutor.executeQuery(
            () -> countServiceProvidersGroupedByCityUseCase.execute(UserCityId.from(cityId)));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getServiceProvidersByDistrict(UUID districtId) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                countServiceProvidersGroupedByDistrictUseCase.execute(
                    UserDistrictId.from(districtId)));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getServiceProvidersByServiceType(UUID serviceTypeId) {
    var result =
        useCaseExecutor.executeQuery(
            () ->
                countServiceProvidersGroupedByServiceTypeUseCase.execute(
                    new ServiceTypeId(serviceTypeId)));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getCreatedServiceProvidersOverTime(
      LocalDateTime from, LocalDateTime to) {
    var result =
        useCaseExecutor.executeQuery(
            () -> countServiceProvidersByCreationPeriodUseCase.execute(from, to));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getPortfolioItemCountsOverTime(
      LocalDateTime from, LocalDateTime to) {
    var result =
        useCaseExecutor.executeQuery(
            () -> countPortfolioItemsByCreationPeriodUseCase.execute(from, to));
    return countResponse(result);
  }

  @Override
  public ResponseEntity<CountResponseDTO> getFavoriteAdditionCountsOverTime(
      LocalDateTime from, LocalDateTime to) {
    var result =
        useCaseExecutor.executeQuery(() -> countFavoritesByCreationPeriodUseCase.execute(from, to));
    return countResponse(result);
  }

  private ResponseEntity<CountResponseDTO> countResponse(CountResponse report) {
    return ResponseEntity.ok(new CountResponseDTO().numberOfElement(report.numberOfElement()));
  }

  private UUID getRequiredCurrentUserId() {
    return Objects.requireNonNull(getCurrentUserId(), "Authenticated user ID is required");
  }

  private @Nullable UUID getCurrentUserId() {
    return getCurrentUser().getId().map(UUID::fromString).orElse(null);
  }
}
