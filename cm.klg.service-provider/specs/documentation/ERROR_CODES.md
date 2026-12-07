# Codes d'erreur

Cette liste reflète les codes de [`ServiceProviderErrorCode.java`](../../src/main/java/cm/klg/service_provider/domain/exception/ServiceProviderErrorCode.java)
et leur traduction HTTP dans [`DefaultDomainToHttpExceptionTranslator.java`](../../src/main/java/cm/klg/service_provider/adapter/rest/inbound/DefaultDomainToHttpExceptionTranslator.java).
Le contrat des routes est [`main.yml`](../openapi/inbound/main.yml).

| Exception métier | HTTP | Code | Description | Opérations concernées |
|---|---:|---|---|---|
| `UserNotFoundException` | 404 | `SERVICE-PROVIDER_404_001` | Utilisateur introuvable | `POST /me/service-provider/request` |
| `ServiceProviderNotFoundException` | 404 | `SERVICE-PROVIDER_404_002` | Prestataire introuvable | Détail et décisions de demande, profil courant, profil public/admin, revue photo, portfolio, services et favoris |
| `ServiceTypeNotFoundException` | 404 | `SERVICE-PROVIDER_404_003` | Type de service du catalogue introuvable | `POST /me/service-provider/request`, `POST /service-providers/services` |
| `UserServiceNotFoundException` | 404 | `SERVICE-PROVIDER_404_004` | Le prestataire ne propose pas ce type de service | `DELETE /service-providers/services/{serviceTypeId}` |
| `PortfolioItemNotFoundException` | 404 | `SERVICE-PROVIDER_404_005` | Élément de portfolio introuvable pour ce prestataire | `PUT/DELETE /service-providers/portfolio/{portfolioId}` |
| `ServiceProviderAlreadyExistsException` | 409 | `SERVICE_PROVIDER-409-001` | Cet utilisateur a déjà un profil/demande prestataire | `POST /me/service-provider/request` |
| `ServiceProviderWithPhoneNumberAlreadyExistsException` | 409 | `SERVICE_PROVIDER-409-002` | Le numéro est déjà utilisé par un autre prestataire | `POST /me/service-provider/request`, `PUT /me/service-provider/request` |
| `ServiceProviderAlreadyProvidesServiceException` | 409 | `SERVICE_PROVIDER-409-003` | Le prestataire propose déjà ce type de service | `POST /service-providers/services` |
| `InvalidServiceProviderStatusException` | 409 | `SERVICE_PROVIDER-409-004` | L'opération n'est pas permise dans l'état actuel | Resoumission, approbation/rejet, photo de profil, bannissement/débannissement, portfolio et services |
| `InvalidServiceProviderPaginationDataException` | 400 | `SERVICE_PROVIDER-400-001` | Paramètres de pagination invalides | Listes de prestataires/demandes, recherche, favoris et file de revue photo |
| `CannotFavoriteOwnProfileException` | 400 | `SERVICE_PROVIDER-400-002` | Un utilisateur ne peut pas mettre son propre profil en favori | `POST /me/favorites/service-providers/{serviceProviderId}` |
| `InvalidServiceProviderPhoneNumberException` | 400 | `SERVICE_PROVIDER-400-003` | Numéro de téléphone invalide | `POST /me/service-provider/request`, `PUT /me/service-provider/request` |
| `InvalidServiceProviderYearOfExperienceException` | 400 | `SERVICE_PROVIDER-400-004` | Années d'expérience invalides | Demande initiale et `POST /service-providers/services` |
| `MissingIdentityDocumentsException` | 400 | `SERVICE_PROVIDER-400-005` | Les documents d'identité sont requis pour resoumettre une demande rejetée | `PUT /me/service-provider/request` |
| `UserPhoneNumberAlreadyExistsException` | 409 | `SERVICE_PROVIDER-409-005` | Le numéro de contact est déjà utilisé comme téléphone d'un autre compte | `POST/PUT /me/service-provider/request` |

La mise à jour ou la suppression d'un élément de portfolio renvoie `PortfolioItemNotFoundException` lorsque l'élément
n'appartient pas au prestataire courant.
