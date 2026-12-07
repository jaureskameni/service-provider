package cm.klg.service_provider.config;

public class Scopes {

  private Scopes() {}

  public static final String SERVICE_PROVIDER_APPROVE = "SCOPE_service-provider:approve";
  public static final String SERVICE_PROVIDER_REJECT = "SCOPE_service-provider:reject";
  public static final String SERVICE_PROVIDER_READ_ALL = "SCOPE_service-provider:read:all";
  public static final String SERVICE_PROVIDER_READ = "SCOPE_service-provider:read";
  public static final String SERVICE_PROVIDER_VERIFY = "SCOPE_service-provider:verify";
  public static final String SERVICE_PROVIDER_BAN = "SCOPE_service-provider:ban";
  public static final String SERVICE_PROVIDER_UNBAN = "SCOPE_service-provider:unban";
}
