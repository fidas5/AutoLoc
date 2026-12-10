# Requêtes métier AutoLoc

Implémentation : repositories Spring Data JPA → `RequeteService` → `RequeteController`.
Les réponses utilisent des DTO pour éviter les cycles JSON entre entités.

## Démarrer et reproduire les tests

Depuis `autoloc-api`, dans PowerShell :

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:test-run '-Dspring-boot.run.profiles=demo' '-Dspring-boot.run.arguments=--server.port=8081'
```

Ouvrir [Swagger](http://localhost:8081/api/swagger-ui/index.html), rubrique **Requêtes métier**.
Déplier une opération, cliquer **Try it out**, saisir les paramètres ci-dessous, puis **Execute**.
Le profil `demo` utilise une base H2 en mémoire et les données de `src/test/resources/data-demo.sql`.
Il ne modifie pas MySQL et ses données sont recréées au démarrage. H2 est une dépendance de test uniquement.
En fonctionnement normal, les mêmes endpoints sont disponibles sur la base MySQL configurée, sous `/api/requetes`.

## Requêtes keyword

Ce sont des méthodes dérivées : Spring Data génère la requête à partir de leur nom, sans `@Query`.

### K1 — Contrats d'un client par nom et prénom

Dans `IContratRepository` :

```java
List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);
```

`GET /api/requetes/keyword/contrats-client?nom=Ben%20Ali&prenom=Amine`

Résultat observé : contrats **1, 2 et 4**, HTTP **200**. Les homonymes éventuels sont tous inclus.

![K1 — Contrats du client](captures/K1-contrats-client.jpg)

### K2 — Réservations par client, véhicule et intervalle de date de fin

Dans `IReservationRepository` :

```java
List<Reservation> findByClient_IdAndVehicule_IdAndDateFinBetweenOrderByDateFinDesc(
        Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin);
```

`GET /api/requetes/keyword/reservations-client-vehicule?clientId=1&vehiculeId=1&debut=2030-01-15&fin=2030-01-25`

Résultat observé : réservation **2** (25 janvier), puis **1** (15 janvier), HTTP **200**.
`Between` inclut les deux bornes.

![K2 — Réservations triées](captures/K2-reservations.jpg)

### K3 — Agences ayant un contrat supérieur au seuil

Dans `IAgenceRepository` :

```java
List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);
```

`GET /api/requetes/keyword/agences-montant?montant=500`

Résultat observé : **Tunis Centre**, une seule fois malgré plusieurs contrats admissibles, HTTP **200**.
Le contrat de Sousse égal à 500 est exclu : le seuil est strict.
L'agence d'un contrat est celle du véhicule de sa réservation dans le modèle existant.

![K3 — Agences](captures/K3-agences.jpg)

## Requêtes JPQL avec @Query

### J1 — Véhicules disponibles

Dans `IVehiculeRepository` :

```java
@Query("""
    select v from Vehicule v
    where lower(v.agence.ville) = lower(:ville) and v.categorie = :categorie
      and v.statut = tn.esprit.autoloc.autolocapi.domain.StatutVehicule.DISPONIBLE
      and not exists (select r.id from Reservation r where r.vehicule = v
          and (r.statut is null or r.statut <> tn.esprit.autoloc.autolocapi.domain.StatutReservation.ANNULEE)
          and r.dateDebut <= :fin and r.dateFin >= :debut)
    order by v.id
    """)
```

`GET /api/requetes/jpql/vehicules-disponibles?ville=Tunis&categorie=CITADINE&debut=2030-01-12&fin=2030-01-13`

Résultat observé : véhicules **2 et 6**, HTTP **200**. Le véhicule 1 a une réservation chevauchante ;
la réservation annulée du véhicule 2 ne bloque pas sa disponibilité. Ville, catégorie et statut sont également filtrés.
Les périodes sont **inclusives** : une réservation finissant le jour du début demandé bloque ce jour.

![J1 — Disponibilité](captures/J1-disponibilites.jpg)

### J2 — Chiffre d'affaires par agence

Dans `IAgenceRepository` :

```java
@Query("""
    select new tn.esprit.autoloc.autolocapi.dto.ChiffreAffairesDTO(a.id, a.nom, coalesce(sum(c.montantTotal), 0))
    from Agence a left join a.vehicules v left join v.reservations r left join r.contrat c
    group by a.id, a.nom order by a.id
    """)
```

`GET /api/requetes/jpql/chiffre-affaires`

Résultat observé : **Tunis Centre = 2300**, **Sousse Centre = 500**, **Tunis Sans Contrat = 0**, HTTP **200**.
La somme porte sur tous les montants de contrats rattachés, sans filtrage de validité ni de paiement, conformément à l'énoncé.
`LEFT JOIN` et `COALESCE` conservent les agences sans contrat avec zéro.

![J2 — Chiffre d'affaires](captures/J2-chiffre-affaires.jpg)

### J3 — Contrats arrivant à échéance sous N heures

Dans `IContratRepository` (le ContratRepo du projet) :

```java
@Query("""
    select c from Contrat c join c.reservation r
    where c.valide = true and r.statut = tn.esprit.autoloc.autolocapi.domain.StatutReservation.CONFIRMEE
      and r.dateFin between :debut and :fin
    order by r.dateFin, c.id
    """)
```

`GET /api/requetes/jpql/contrats-echeance?heures=24`

Résultat observé le **10 décembre 2026** : contrat **4**, HTTP **200**. Le contrat 5 est invalide et exclu.
Les données de démonstration placent ces deux réservations à échéance le lendemain du démarrage.

**Convention nécessaire au modèle existant :** `Reservation.dateFin` est un `LocalDate`, sans heure.
L'échéance est donc fixée à **00:00 de dateFin, fuseau Africa/Tunis**. Le service calcule maintenant + N heures,
arrondit la borne basse au prochain minuit (sauf si maintenant est exactement minuit), puis transmet les dates
à la requête JPQL. Une fenêtre sans minuit retourne une liste vide. Cela évite de compter comme futures
des échéances déjà passées dans la journée. Pour saisir une heure réelle de restitution, il faudrait faire
évoluer le modèle vers une date et une heure. N doit être compris entre 1 et 8760.

![J3 — Échéances](captures/J3-echeances.jpg)

### J4 — Top 5 clients par nombre de réservations

Dans `IClientRepository` :

```java
@Query("""
    select new tn.esprit.autoloc.autolocapi.dto.ClientReservationsDTO(c.id, c.nom, c.prenom, count(r))
    from Client c join c.reservations r
    group by c.id, c.nom, c.prenom order by count(r) desc, c.id asc
    """)
List<ClientReservationsDTO> topClients(Pageable pageable);
```

Le service appelle `topClients(PageRequest.of(0, 5))` : la limitation est appliquée en base,
car JPQL ne possède pas de clause `LIMIT` portable.

`GET /api/requetes/jpql/top-clients`

Résultat observé : clients **1, 2, 3, 4, 5**, avec **3, 3, 1, 1, 1** réservations, HTTP **200**.
Tous les statuts sont comptés. Les égalités sont départagées par identifiant croissant ;
les clients sans réservation sont exclus. Le sixième client ayant une réservation n'apparaît pas.

![J4 — Top clients](captures/J4-top-clients.jpg)

## Validation automatisée

Exécution finale de `mvnw.cmd clean test` : **9 tests réussis, 0 échec, 0 erreur**
(1 test de contexte et 8 tests d'intégration).

`RequeteIntegrationTests` couvre les sept besoins, les bornes inclusives, le seuil strict,
les différents chevauchements, l'annulation, les agences à zéro, la précision horaire selon
la convention retenue et la limite de cinq clients. Il appelle aussi les sept endpoints via HTTP
et vérifie les réponses 400 pour des paramètres invalides.

Les captures sont de véritables réponses Swagger obtenues sur le profil H2 de démonstration.
La validation sur un serveur MySQL n'a pas été effectuée.
