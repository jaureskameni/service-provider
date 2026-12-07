package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.ServiceProviderViews.ServiceProviderView1;
import cm.klg.service_provider.domain.common.PageData;
import cm.klg.service_provider.domain.common.PaginationFetchRequest;
import cm.klg.service_provider.domain.service_provider.ServiceProviderStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class GetAllServiceProviderUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public Response execute(Command command) {
    PaginationFetchRequest pagination =
        new PaginationFetchRequest(command.limit(), command.pageIndex());

    PageData<ServiceProviderView1> pageData =
        serviceProviderRepository.loadAllProvidersAsView(command.status(), pagination);

    return new Response(pageData.total(), pageData.elements());
  }

  public record Command(int limit, int pageIndex, @Nullable ServiceProviderStatus status) {
    public Command(int limit, int pageIndex) {
      this(limit, pageIndex, null);
    }
  }

  public record Response(long count, List<ServiceProviderView1> serviceProviderViews) {}
}
