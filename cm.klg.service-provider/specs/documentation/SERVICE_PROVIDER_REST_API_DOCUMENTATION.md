# API REST du microservice `service-provider`

Ce document décrit les routes REST du microservice. Le contrat OpenAPI de référence est
[`main.yml`](../openapi/inbound/main.yml). Les paramètres, DTOs et codes d'erreur détaillés sont définis dans ce
contrat.

## Modèle métier

La demande pour devenir prestataire et le prestataire sont le même agrégat `ServiceProvider`. Les demandes utilisent
`ServiceProviderRequestStatus` (`PENDING`, `REJECTED`); les prestataires validés utilisent `ServiceProviderStatus`
(`APPROVED`, `BANNED`). L'approbation promeut également le rôle de l'utilisateur. Les routes `/request` rendent les
opérations de candidature explicites sans créer une entité métier distincte.

Les endpoints publics exposent uniquement les prestataires approuvés et ne retournent pas leurs coordonnées privées ni
les références CNI. Les détails de demande et de vérification sont réservés aux scopes administratifs indiqués
ci-dessous.
Les identifiants de médias sont des références au service Media; les fichiers ne sont pas téléversés par ces routes.
Toutes les lectures destinées aux clients (recherche, fiche publique, services, portfolio et favoris) filtrent les
prestataires au statut `APPROVED`; un profil `PENDING`, `REJECTED` ou `BANNED` n'est pas visible côté client.
Les changements d'état publient les événements `SERVICE_PROVIDER_APPROVED`, `SERVICE_PROVIDER_REJECTED`,
`SERVICE_PROVIDER_BANNED` et `SERVICE_PROVIDER_UNBANNED`. Les décisions de revue photo publient leurs événements dédiés.

## Sécurité

| Accès                       | Routes                                                                                                                                                       |
|-----------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Public                      | `GET /service-catalog`, `GET /service-providers/search`, `GET /service-providers/{serviceProviderId}/public`, portfolio et services publics d'un prestataire |
| Utilisateur authentifié     | Soumission/lecture/mise à jour de sa demande, lecture/mise à jour de son profil approuvé, gestion de ses services et portfolio, favoris                      |
| `service-provider:read:all` | Liste et détail admin des prestataires, liste des demandes, file et détail des revues photo                                                                  |
| `service-provider:read`     | Données de vérification via `/service-providers/{serviceProviderId}/verification`                                                                            |
| `service-provider:verify`   | Détail d'une demande et données de vérification via `/service-provider/{serviceProviderId}/request`                                                          |
| `service-provider:approve`  | Approbation d'une demande, approbation d'une photo, débannissement                                                                                           |
| `service-provider:reject`   | Rejet d'une demande ou d'une photo, bannissement                                                                                                             |
| `service-provider:ban`      | Bannissement d'un prestataire via `/service-providers/{serviceProviderId}/ban`                                                                               |
| `service-provider:unban`    | Réactivation d'un prestataire via `/service-providers/{serviceProviderId}/unban`                                                                             |

## Demandes pour devenir prestataire

| Méthode et route                                            | Usage                                                                                                                                                                                                        | Corps                                | Réponse                                                                                                                                             |
|-------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| `POST /me/service-provider/request`                         | Soumettre une demande pour l'utilisateur connecté.                                                                                                                                                           | `SubmitServiceProviderRequest`       | `201 CreationResponse`; `400` données invalides; `404` utilisateur ou type de service absent; `409` demande/prestataire ou téléphone déjà existant. |
| `GET /me/service-provider/application-status`               | Pour un utilisateur qui n'est pas encore prestataire, lire l'état de sa demande et choisir le parcours frontend. Renvoie `NOT_APPLIED` si aucune demande n'existe. Le frontend identifie déjà les prestataires via les informations utilisateur et n'a pas besoin d'appeler cette route pour eux. | Aucun | `200 MyServiceProviderApplicationStatus`: `NOT_APPLIED`, `PENDING` ou `REJECTED`. |
| `GET /me/service-provider/request`                          | Consulter le prestataire/demande de l'utilisateur connecté et son état.                                                                                                                                      | Aucun                                | `200 ServiceProvider`; `404` aucune demande.                                                                                                        |
| `PUT /me/service-provider/request`                          | Modifier une demande rejetée et la resoumettre. Les données du service initial sont conservées.                                                                                                              | `UpdateServiceProviderRequest`       | `204`; `404` demande absente; `409` état incompatible ou conflit métier.                                                                            |
| `GET /service-providers/request`                            | Lister les demandes. Query : `status` optionnel (`PENDING`, `REJECTED`), `page` (défaut 0), `limit` requis (minimum 10). Sans statut, retourne les deux états de demande. Scope `service-provider:read:all`. | Aucun                                | `200 ServiceProviderPaginate`; `400` pagination invalide.                                                                                           |
| `GET /service-provider/{serviceProviderId}/request`         | Lire les détails du même prestataire/demande, y compris les données de vérification. Scope `service-provider:verify`.                                                                                        | Aucun                                | `200 ServiceProviderVerification`; `404` prestataire absent.                                                                                        |
| `PUT /service-provider/{serviceProviderId}/request/approve` | Passer le prestataire de `PENDING` à `APPROVED` et promouvoir l'utilisateur. Scope `service-provider:approve`.                                                                                               | Aucun                                | `204`; `404` prestataire absent; `409` état incompatible.                                                                                           |
| `PUT /service-provider/{serviceProviderId}/request/reject`  | Passer le prestataire de `PENDING` à `REJECTED`. Scope `service-provider:reject`.                                                                                                                            | `RejectionReason` (chaîne enum JSON) | `204`; `404` prestataire absent; `409` état incompatible.                                                                                           |

`RejectionReason` accepte `NAME_MISMATCH`, `CNI_EXPIRED`, `CNI_UNREADABLE`, `CNI_INVALID`, `FACE_MISMATCH`,
`FACE_UNCLEAR`, `PHOTO_UNCLEAR`, `DOCUMENT_TAMPERED` ou `PROFILE_IMAGE_UNCLEAR`.

## Prestataires

| Méthode et route                                          | Usage                                                                                                                                                                                                                               | Corps                                                             | Réponse                                                                      |
|-----------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|------------------------------------------------------------------------------|
| `GET /service-providers`                                  | Lister les prestataires côté administration. Query : `status` optionnel (`APPROVED`, `BANNED`), `page` optionnel, `limit` requis (minimum 10). Sans statut, retourne les deux états prestataire. Scope `service-provider:read:all`. | Aucun                                                             | `200 ServiceProviderPaginate`; `400` pagination invalide.                    |
| `GET /service-providers/{serviceProviderId}`              | Consulter le détail administratif d'un prestataire. Scope `service-provider:read:all`.                                                                                                                                              | Aucun                                                             | `200 ServiceProviderVerification`; `404` prestataire absent.                 |
| `GET /service-providers/{serviceProviderId}/verification` | Consulter les données de vérification d'identité. Scope `service-provider:read`.                                                                                                                                                    | Aucun                                                             | `200 ServiceProviderVerification`; `404` prestataire absent.                 |
| `GET /service-providers/search`                           | Rechercher les prestataires approuvés. `serviceTypeId`, `cityId` et `limit` requis; `districtId`, `quarterId`, `page` optionnels. Priorité de localisation : quartier, district, ville. Route publique.                             | Aucun                                                             | `200 ServiceProviderPaginate`; `400` paramètres invalides.                   |
| `GET /service-providers/{serviceProviderId}/public`       | Consulter la fiche publique d'un prestataire approuvé. Aucun téléphone, e-mail ni document CNI n'est renvoyé.                                                                                                                       | Aucun                                                             | `200 ServiceProviderPublicProfile`; `404` prestataire absent ou non visible. |
| `GET /me/service-provider/profile`                        | Consulter le profil du prestataire connecté au statut `APPROVED`.                                                                                                                                                                   | Aucun                                                             | `200 ServiceProvider`; `404` aucun profil approuvé.                          |
| `PUT /me/service-provider/profile-image`                  | Modifier uniquement la photo du prestataire connecté au statut `APPROVED` et la soumettre à revue admin.                                                                                                                            | `UpdateServiceProviderProfileImage` (`profileImageId` uniquement) | `204`; `404` prestataire absent; `409` statut incompatible.                  |
| `PUT /service-providers/{serviceProviderId}/ban`          | Bannir un prestataire. Scope `service-provider:ban`.                                                                                                                                                                                | Aucun                                                             | `204`; `404` prestataire absent; `409` statut incompatible.                  |
| `PUT /service-providers/{serviceProviderId}/unban`        | Réactiver un prestataire banni. Scope `service-provider:unban`.                                                                                                                                                                     | Aucun                                                             | `204`; `404` prestataire absent; `409` statut incompatible.                  |

## Revues de photo de profil

Le prestataire soumet une référence `profileImageId` via `PUT /me/service-provider/profile-image`. Le corps contient
uniquement cette propriété :

```json
{
  "profileImageId": "<media-id>"
}
```

La route ne modifie aucun autre champ du profil. La photo n'est publiée qu'après validation administrative; en cas de
rejet, la photo publique précédente reste active.

| Méthode et route                                                   | Usage                                                                                                       | Corps                        | Réponse                                                         |
|--------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|------------------------------|-----------------------------------------------------------------|
| `GET /service-providers/profile-image-reviews`                     | Lister la file paginée des revues en attente. Scope `service-provider:read:all`.                            | Aucun; query `page`, `limit` | `200 ProfileImageReviewPage`.                                   |
| `GET /service-providers/{serviceProviderId}/profile-image-review`  | Charger le dossier détaillé de revue, qui inclut des références privées. Scope `service-provider:read:all`. | Aucun                        | `200 ServiceProviderProfileImageReview`; `404` revue absente.   |
| `PUT /service-providers/{serviceProviderId}/profile-image/approve` | Approuver la nouvelle photo. Scope `service-provider:approve`.                                              | Aucun                        | `204`; `404` prestataire absent; `409` aucune photo en attente. |
| `PUT /service-providers/{serviceProviderId}/profile-image/reject`  | Rejeter la nouvelle photo. Scope `service-provider:reject`.                                                 | `RejectionReason`            | `204`; `404` prestataire absent; `409` aucune photo en attente. |

## Services, portfolio et favoris

| Méthode et route                                             | Usage                                                                                   | Corps                        | Réponse                                                                       |
|--------------------------------------------------------------|-----------------------------------------------------------------------------------------|------------------------------|-------------------------------------------------------------------------------|
| `GET /service-providers/services`                            | Lister les services du prestataire connecté. Authentification requise.                  | Aucun                        | `200 UserService[]`.                                                          |
| `POST /service-providers/services`                           | Ajouter un service au prestataire connecté. Authentification requise.                   | `CreateProviderService`      | `201`; `400` données invalides; `404` prestataire/type absent; `409` conflit. |
| `DELETE /service-providers/services/{serviceTypeId}`         | Retirer un service du prestataire connecté. Authentification requise.                   | Aucun                        | `204`; `404` prestataire/service absent; `409` statut incompatible.           |
| `GET /service-providers/{serviceProviderId}/services`        | Lister les services publics d'un prestataire.                                           | Aucun                        | `200 UserService[]`; `404` prestataire absent/non visible.                    |
| `POST /service-providers/portfolio`                          | Ajouter une réalisation au portfolio du prestataire connecté. Authentification requise. | `CreatePortfolioItemRequest` | `204`; `404` prestataire absent; `409` conflit d'état.                        |
| `GET /service-providers/portfolio`                           | Lire le portfolio du prestataire connecté. Authentification requise.                    | Aucun                        | `200 PortfolioItem[]`.                                                        |
| `GET /service-providers/{serviceProviderId}/portfolio`       | Lire le portfolio public d'un prestataire.                                              | Aucun                        | `200 PortfolioItem[]`.                                                        |
| `PUT /service-providers/portfolio/{portfolioId}`             | Modifier un élément du portfolio du prestataire connecté. Authentification requise.     | `CreatePortfolioItemRequest` | `204`; `404` élément/prestataire absent.                                      |
| `DELETE /service-providers/portfolio/{portfolioId}`          | Supprimer un élément du portfolio du prestataire connecté. Authentification requise.    | Aucun                        | `204`; `404` élément/prestataire absent.                                      |
| `GET /me/favorites/service-providers`                        | Lister les prestataires favoris. Authentification requise; query `page`, `limit`.       | Aucun                        | `200 ServiceProviderPaginate`; `400` pagination invalide.                     |
| `POST /me/favorites/service-providers/{serviceProviderId}`   | Ajouter un prestataire aux favoris. Authentification requise.                           | Aucun                        | `204`; `400` opération invalide; `404` prestataire absent.                    |
| `DELETE /me/favorites/service-providers/{serviceProviderId}` | Retirer un prestataire des favoris. Authentification requise.                           | Aucun                        | `204`.                                                                        |
| `GET /service-catalog`                                       | Lire les types de service actifs, groupés par catégorie. Route publique.                | Aucun                        | `200` objet de catégories contenant des `ServiceCatalogItem[]`.               |

## DTOs principaux

| DTO                                 | Rôle et champs principaux                                                                                                                                                                                                                         |
|-------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `SubmitServiceProviderRequest`      | Demande initiale : `phoneNumber`, `city`, `district`, `quarter`, `serviceType`, `cniRectoId`, `cniVersoId`, `profileImageId`; `about` optionnel.                                                                                                  |
| `MyServiceProviderApplicationStatus` | Statut retourné par `GET /me/service-provider/application-status`: `NOT_APPLIED`, `PENDING` ou `REJECTED`.                                                                                                                                       |
| `UpdateServiceProviderRequest`      | Correction après rejet : coordonnées, localisation, description, CNI et photo. Les données du service initial sont conservées.                                                                                                                    |
| `ServiceProvider`                   | Même agrégat pour une demande ou un prestataire : utilisateur, localisation, coordonnées selon le contexte, photo, dates et statut. Pour une demande, `status` vaut `PENDING` ou `REJECTED`; pour un prestataire, il vaut `APPROVED` ou `BANNED`. |
| `ServiceProviderRequestStatus`      | Statut de demande : `PENDING` ou `REJECTED`. Utilisé par le filtre de `GET /service-providers/request`.                                                                                                                                           |
| `ServiceProviderStatus`             | Statut de prestataire : `APPROVED` ou `BANNED`. Utilisé par le filtre de `GET /service-providers`.                                                                                                                                                |
| `ServiceProviderPublicProfile`      | Profil public sans téléphone, e-mail ni références CNI.                                                                                                                                                                                           |
| `ServiceProviderPaginate`           | Enveloppe paginée de prestataires avec `serviceProvider` et `count`.                                                                                                                                                                              |
| `UpdateServiceProviderProfileImage` | Seule la nouvelle référence de photo `profileImageId`, à soumettre à revue.                                                                                                                                                                       |
| `ServiceProviderVerification`       | Vue de vérification administrative; peut contenir des informations privées d'identité.                                                                                                                                                            |
| `CreateProviderService`             | Association d'un type de service : `serviceTypeId`, `yearOfExperience`, `document`.                                                                                                                                                               |
| `CreatePortfolioItemRequest`        | Réalisation : `title`, `description`, `mediaId`.                                                                                                                                                                                                  |

Les autres DTOs (revue photo, favoris, catalogue et types communs) ainsi que leurs validations sont détaillés dans le
contrat
OpenAPI. `page` commence à zéro; les contraintes et valeurs par défaut sont définies par opération dans ce contrat.
