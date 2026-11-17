# Notes Atelier 6 : patrons GoF et principes SOLID

## Partie 1 : analyse de AutoLoc v0 (`legacy/AutoLocManager.java`)

**Question 1 : combien de responsabilités possède `AutoLocManager` ?**
Cinq, plus l'orchestration de `louerVehicule()` :

| # | Responsabilité | Où dans le code |
|---|---|---|
| 1 | Calcul du prix (règles de tarif) | bloc `if / else if` de `louerVehicule` |
| 2 | Création du contrat | `System.out.println("Contrat créé")` |
| 3 | Notification du client (email, SMS) | `envoyerEmail`, `envoyerSMS` |
| 4 | Enregistrement du paiement | `enregistrerPaiement` |
| 5 | Sauvegarde / persistance du contrat | `sauvegarderContrat` |

Une classe, cinq raisons de changer : un nouveau tarif, un nouveau canal de notification ou un changement
de base de données obligent tous à rouvrir la même classe.

**Question 2 : quel principe SOLID n'est pas respecté ?**
- **SRP** (principal) : la classe concentre calcul, contrat, notification, paiement et sauvegarde.
- **DIP** : `louerVehicule` appelle directement des méthodes concrètes (`envoyerEmail`...) ; elle dépend de
  détails et non d'abstractions, on ne peut ni remplacer l'envoi d'email ni le simuler dans un test.

**Question 3 : que se passe-t-il si AutoLoc ajoute un type `PleineSaison` ?**
Il faut modifier `louerVehicule()` pour ajouter un `else if (typeReservation.equals("PleineSaison"))`, puis
retester toute la méthode (risque de régression sur les autres tarifs). Chaque nouveau tarif refait la même
modification, et le `if` grossit sans fin.
Violation du principe **OCP** (Open/Closed) : la classe devrait être ouverte à l'extension (ajouter un tarif)
mais fermée à la modification (ne pas toucher au code existant).

## Parties 2 à 4 : refactoring

| Problème de la v0 | Patron / principe | Classes |
|---|---|---|
| `if / else if` sur le type de réservation | **Strategy** (OCP) | `ITarificationStrategy`, `TarifStandardStrategy`, `TarifWeekendStrategy`, `TarifLongueDureeStrategy` |
| Le client ne doit pas faire `new TarifStandardStrategy()` | **Factory** | `TarificationStrategyFactory` (choix selon durée et jour de début) |
| Canal de notification choisi par `if` / code en dur | **Factory Method** | `NotificationFactory.creerObservateur("EMAIL" \| "SMS")` |
| Notifications mélangées au métier | **Observer** (SRP, DIP) | `IReservationObserver`, `ReservationSubject`, `EmailNotificationObserver`, `SmsNotificationObserver` |

Règles de la factory de tarification :

| Cas | Stratégie |
|---|---|
| durée >= 7 jours | `LONGUE_DUREE` (remise 0.80) |
| durée <= 3 jours et début vendredi ou samedi | `WEEKEND` (remise 0.90) |
| sinon | `STANDARD` |

Ajouter `PleineSaison` aujourd'hui = **une nouvelle classe `@Component`** implémentant `ITarificationStrategy`
(et une ligne de règle dans la factory), sans toucher aux trois stratégies existantes : l'OCP est respecté.
De même, un nouvel observateur (administrateur, statistiques) = une nouvelle classe `@Component`
qui implémente `IReservationObserver` ; `ReservationSubject` ne change pas, Spring l'injecte tout seul.

## Choix de conception

- Les noms de l'énoncé mélangent `TarificationStrategy` / `ITarificationStrategy` et `ReservationObserver` /
  `IReservationObserver` : j'ai gardé le préfixe `I` partout, comme les autres interfaces du projet.
- `creerReservation` enregistre la réservation avant de notifier, pour que les logs affichent l'identifiant généré.
- `DureeSejour` centralise le calcul de la durée (`ChronoUnit.DAYS.between`) pour ne pas le recopier dans
  chaque stratégie et dans la factory.

## Tests

| Classe | Type | Ce qu'elle vérifie |
|---|---|---|
| `TarificationStrategyFactoryTest` | unitaire, sans Spring | les 4 cas de l'énoncé + court séjour en semaine |
| `TarificationStrategyTest` | unitaire, sans Spring | montants : 500 / 450 / 400 pour 100 DT x 5 jours |
| `ReservationSubjectTest` | unitaire, sans Spring | tous les observateurs sont prévenus |
| `ReservationServiceTest` | `@SpringBootTest` (MySQL) | logs `[EMAIL]` et `[SMS]` de confirmation et d'annulation dans la console |
