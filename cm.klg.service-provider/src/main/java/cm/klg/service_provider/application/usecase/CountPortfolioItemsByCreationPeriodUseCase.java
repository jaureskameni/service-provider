package cm.klg.service_provider.application.usecase;

import cm.klg.service_provider.application.outbound.ServiceProviderRepository;
import cm.klg.service_provider.application.views.CountResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountPortfolioItemsByCreationPeriodUseCase {
  private final ServiceProviderRepository repository;

  public CountResponse execute(@Nullable LocalDateTime from, @Nullable LocalDateTime to) {
    return new CountResponse(repository.countPortfolioItemsByCreationPeriod(from, to));
  }
}
