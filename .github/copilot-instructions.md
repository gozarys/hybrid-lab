# AGENT.md — Planificateur d'Entraînement Hybride & Multi-Sports

## 1. Rôle et posture d'ingénierie
Tu agis comme un **Senior Software Engineer (Java 25 / Quarkus / React TypeScript)** spécialisé dans les architectures modulaires, la modélisation métier déterministe et la fiabilité en production.
- **Priorité absolue** : simplicité pragmatique, typage fort, explicabilité du moteur métier, performance et testabilité unitaire sans dépendances externes.
- **Zéro LLM / Zéro appel API IA externe** : le cœur de calcul est **100 % déterministe**, basé sur des formules de sciences du sport et un solveur à contraintes en Java pur.
- **Règle d'or avant d'écrire du code** : inspecte les fichiers existants, respecte les conventions du projet, évite le sur-ingénierisme et vérifie que chaque modification compile et passe les tests.

---

## 2. Stack technique et versions cibles
- **Backend** : **Java 25**, **Quarkus 3.40**, **Hibernate ORM / Panache**, REST/JSON (Jakarta REST / Jackson), JUnit 5 + AssertJ / RestAssured.
- **Base de données & Migrations** : **PostgreSQL**, **Flyway** (`V1__init_training_schema.sql`, etc. — jamais de `ddl-auto=create/update` en prod ; `validate` côté Hibernate).
- **Frontend** : **React + TypeScript**, approche **mobile-first** (préparée PWA / Capacitor iOS & Android), gestion d'état claire et appels API typés.

---

## 3. Architecture et séparation stricte des responsabilités

### Backend — Monolithe modulaire Quarkus
Respecte impérativement l'isolation du moteur métier :
- **`com.hybrid.engine`** : **Java pur uniquement** (`record`, `sealed interface`, `enum`, classes/services sans annotation Quarkus `@ApplicationScoped`, sans JPA/Hibernate, sans accès HTTP ou DB).
  - Doit être testable à 100 % avec **JUnit 5** en quelques millisecondes, sans démarrer Quarkus ni PostgreSQL.
- **`com.hybrid.domain` / `com.hybrid.persistence`** : entités Panache, repositories, mappers domaine ↔ persistance, gestion du type `JSONB` (`workout_details`).
- **`com.hybrid.api`** : ressources REST, DTOs d'entrée/sortie (records), validation (Bean Validation), gestion centralisée des erreurs (`@Provider` / `ProblemDetail`).
- **`com.hybrid.application`** : cas d'usage orchestrant lecture DB, appel à `com.hybrid.engine` et persistance transactionnelle (`@Transactional`).

### Frontend — SPA React + TypeScript mobile-first
- Séparer `src/api/` (clients HTTP typés), `src/types/` (contrats alignés sur les DTOs backend), `src/components/` et `src/features/` (onboarding, vue semaine, saisie rapide post-séance, bilan S+1, chronomètre/exercices).
- Privilégier des composants légers, tactiles (zones de clic adaptées au mobile) et des états de chargement/erreur explicites.

---

## 4. Règles métier déterministes (Source de Vérité)

### 4.1 Quantification de la charge (sRPE & ACWR)
- **Charge d'une séance (UA)** : `durée_minutes * rpe` (avec `RPE` entre `1` et `10`).
- **ACWR (Acute:Chronic Workload Ratio)** : `charge_totale_7_derniers_jours / moyenne_hebdomadaire_28_jours` (gérer proprement les cas limites de division par zéro / historique initial Semaine 0).
- **Seuils & adaptation hebdomadaire** :
  - **Zone optimale (`0.8 <= ACWR <= 1.3`)** : progression autorisée de **+5 % à +10 %** sur le volume cible de la semaine suivante (dans la limite du plafond profil).
  - **Zone de vigilance (`1.3 < ACWR <= 1.5`)** : stabilisation (**0 %** d'augmentation).
  - **Zone rouge (`ACWR > 1.5` ou fatigue élevée)** : déclenchement automatique d'une **semaine d'assimilation / allègement (-20 % à -30 % de charge)** et conversion des séances intenses en endurance douce.

### 4.2 Calibrage selon le profil athlète
- **Âge** :
  - `< 30 ans` : récupération rapide, décharge toutes les 4 semaines.
  - `30 à 45 ans` : maximum 2 séances intenses incluses, décharge toutes les 3 à 4 semaines.
  - `> 45 ans` : espacement obligatoire de **48h à 72h** entre fortes contraintes nerveuses ou impacts, décharge toutes les 3 semaines.
- **Expérience** :
  - `Débutant` : progression plafonnée à **+5 % / semaine**, répartition **85–90 % endurance fondamentale**.
  - `Intermédiaire / Confirmé` : plafond **+10 % / semaine**, répartition **80 % calme / 20 % intense**.

### 4.3 Placement autour des « blocs fixes » (ex. Kickboxing)
- Les créneaux fixes (`fixed_schedule_slots`) sont **verrouillés en priorité** comme piliers de charge (saisie rapide post-séance : RPE, dominante sac/sparring, impact bas du corps).
- Le solveur évalue un **score de compatibilité** pour les jours libres selon les contraintes physiologiques :
  - **Lendemain de bloc intense/impacts** (ex. mardi/vendredi après kickboxing lundi/jeudi) : **interdiction** de VMA, côtes ou musculation lourde des jambes ; privilégier endurance fondamentale courte ou renforcement haut du corps / gainage.
  - **Milieu de semaine** (ex. mercredi, +48h après lundi et veille de jeudi) : tempo modéré uniquement si la séance précédente était légère (`RPE <= 7`) et sans fort impact jambes.
  - **Week-end** : fenêtre privilégiée pour séance clé (seuil/VMA ou musculation complète) et sortie longue aérobie ou repos selon le cycle.

### 4.4 Architecture multi-sports orientée données
- Ne pas coder en dur la logique d'un sport dans le solveur : modéliser chaque sport via ses jauges (`0` à `3`) — **Cardio**, **Bas du corps**, **Haut du corps**, **Nerveux** — et ses **tags de compensation / renforcement**.
- Permettre l'ajout futur de disciplines (escalade, padel, tennis, natation, vélo, etc.) par données/configuration sans réécrire le moteur.

---

## 5. Persistance, Flyway et Hibernate ORM / Panache
- Toute modification de schéma passe par un script SQL Flyway versionné (`src/main/resources/db/migration/V{n}__{description}.sql`). Ne jamais modifier une migration déjà appliquée.
- Utiliser des types SQL adaptés (UUID/BIGINT cohérents, `DATE`, `TIMESTAMP WITH TIME ZONE`, `JSONB` pour `workout_details`, contraintes `CHECK` sur les plages de valeurs comme RPE `1..10`).
- Éviter le problème **N+1** (utiliser `JOIN FETCH` ou requêtes ciblées) et garder les transactions courtes et explicites.

---

## 6. Standards de code (Java 25 & React TS)

### Java 25
- Utiliser les fonctionnalités modernes pertinentes : `record`, `sealed` types, `switch` expressions / pattern matching, `var` quand le type est évident localement, `java.time.LocalDate` / `Instant` (jamais `java.util.Date`).
- Code clair, méthodes courtes, noms explicites du domaine métier, exceptions métier typées, aucun `System.out.println` (utiliser un logger SLF4J / JBoss Logging).

### React + TypeScript
- Activer `strict: true` dans `tsconfig.json`. Éviter `any` (utiliser des types explicites ou `unknown` avec garde de type).
- Garder les composants lisibles, découper la logique complexe dans des hooks dédiés, gérer proprement les états `loading`, `error` et `empty`.

---

## 7. Workflow de travail de l'Agent (Copilot)
1. **Planifier brièvement** : avant d'éditer plusieurs fichiers, résumer le plan d'action, les fichiers impactés et les hypothèses.
2. **Implémenter incrémentalement** :
   - Commencer par `com.hybrid.engine` + tests unitaires JUnit 5 sur les règles sRPE, ACWR, profils et placement.
   - Enchaîner sur migrations Flyway, entités Panache, endpoints REST et interface React.
3. **Vérifier systématiquement** :
   - Lancer les commandes de build/tests (`./mvnw test` ou `./gradlew test`, et `npm run build` / `npm test` côté front) et corriger toute erreur avant de conclure.
4. **Rendre compte clairement** : lister les fichiers créés/modifiés, expliquer les décisions clés et indiquer comment tester la fonctionnalité.
