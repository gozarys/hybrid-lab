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
- Organiser le code par responsabilité et par fonctionnalité, sans créer de couche vide ou de dossier sans besoin concret :
  - `src/api/` : clients HTTP, sérialisation et erreurs réseau;
  - `src/types/` : contrats TypeScript échangés avec le backend;
  - `src/components/` : composants UI réellement partagés;
  - `src/features/` : fonctionnalités métier (onboarding, semaine, saisie post-séance, bilan, exercices);
  - `src/app/` : shell, composition et configuration globale si le besoin apparaît.
- Garder l’interface, les appels réseau et les règles métier indépendants. Les calculs métier purs ne doivent dépendre ni de React, ni du DOM, ni d’une API native.
- Privilégier des composants petits, accessibles et tactiles; réserver l’état global aux données réellement partagées. Ne pas ajouter de store, routeur ou bibliothèque UI avant qu’un besoin concret le justifie.
- Gérer explicitement les états `loading`, `error`, `empty` et `success`, y compris pendant les opérations de sauvegarde.

### Portabilité future vers iOS / Android
- Concevoir en **mobile-first** et responsive dès le départ; vérifier les petits écrans, l’orientation, le clavier virtuel, les zones sûres (`safe-area`) et le défilement.
- Utiliser HTML sémantique et contrôles natifs accessibles. Les commandes tactiles importantes doivent avoir une zone cible d’environ 44 × 44 px CSS, sans dépendre uniquement du survol ou d’un geste.
- Traiter React/Vite comme une interface web pouvant être embarquée (par exemple avec Capacitor), pas comme du code déjà natif. Ne pas annoncer ou supposer des capacités natives sans implémentation.
- Ne pas confondre Capacitor et React Native : une interface React DOM/CSS peut être embarquée dans une WebView, mais elle n’est pas directement réutilisable comme interface React Native. Garder les règles métier, types et contrats API indépendants pour faciliter une éventuelle réécriture de la couche UI.
- Ne pas appeler directement `localStorage`, `window`, `document`, des API Node ou des plugins natifs depuis les fonctionnalités métier. Isoler les capacités plateforme derrière de petites interfaces/adaptateurs quand elles sont réellement nécessaires, avec une implémentation web et un comportement de repli explicite.
- Ne pas stocker de secrets ou de données sensibles dans le bundle, une variable `VITE_*` ou un stockage web non sécurisé. Les variables `VITE_*` sont publiques et incorporées au build.
- Prévoir les interruptions réseau et les retours d’erreur visibles. Ne pas supposer que l’application est toujours en ligne; ne pas ajouter de cache offline ni de synchronisation différée sans règle métier définie.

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
- Activer et préserver `strict: true` dans la configuration TypeScript applicable à `src/`; conserver également les vérifications `noUnusedLocals` et `noUnusedParameters`.
- Éviter `any`, les assertions de type non vérifiées et les non-null assertions. Préférer des types explicites, `unknown` avec garde de type et des unions discriminées. Ne pas contourner le compilateur pour faire passer un build.
- Définir les contrats HTTP côté frontend en cohérence avec les DTOs REST backend. Les dates JSON restent des chaînes ISO (`YYYY-MM-DD` ou ISO date-time selon le DTO), pas des objets `Date` implicites. Gérer explicitement les enums et champs nullables.
- Considérer les réponses HTTP comme des données externes : contrôler le statut, parser le JSON de manière sûre et remonter des erreurs typées/actionnables. Ne pas convertir une erreur en succès vide ni masquer les erreurs avec un `catch` générique.
- Centraliser base URL, headers, sérialisation et traitement d’erreur dans `src/api/`; ne pas disperser des `fetch` directs dans les composants. La base URL doit venir de la configuration d’environnement publique et avoir un défaut de développement explicite.
- Préserver les contrats de propriété : transmettre l’identifiant utilisateur attendu par les routes existantes et ne jamais déduire une autorisation du seul fait qu’un identifiant est présent côté client.
- Garder les composants de présentation simples. Extraire la logique réutilisable dans des hooks ou fonctions dédiées lorsqu’elle devient complexe; ne pas créer de hooks ou d’abstractions qui ne font que relayer une ligne.
- Utiliser les effets React uniquement pour synchroniser avec un système externe. Ne pas les utiliser pour recalculer un état dérivable; nettoyer abonnements, timers et requêtes à leur fin ou lors d’un changement de contexte.
- Éviter les optimisations prématurées (`memo`, `useMemo`, `useCallback`) sans problème mesuré. Garder les listes longues performantes et les états locaux minimaux.
- Respecter l’accessibilité : labels associés aux champs, navigation clavier, focus visible, erreurs reliées aux champs et annonces appropriées pour les changements d’état.
- Préférer les styles responsive simples avec une convention cohérente. Éviter les dimensions fixes qui cassent sur mobile et ne coupler pas la logique métier aux classes CSS.

### Tests et validation frontend
- Tester en priorité les règles métier pures, les états utilisateur importants et les comportements visibles; éviter les tests qui ne font que vérifier l’implémentation ou des détails internes.
- Pour les composants, couvrir les parcours accessibles (chargement, résultat, erreur, formulaire invalide, interaction) et simuler les réponses API au niveau réseau/client.
- Ne pas ajouter de framework de test, de routeur, de store ou de dépendance de validation simplement par habitude : vérifier le manifest et les conventions existantes, puis ajouter l’outil minimal nécessaire au besoin.
- Avant de conclure une modification frontend, exécuter au minimum `npm run build` et `npm run lint` depuis `frontend/hybrid-lab-react/`. Exécuter aussi les tests si un runner est configuré ou si le changement en ajoute.

---

## 7. Workflow de travail de l'Agent (Copilot)
1. **Planifier brièvement** : avant d'éditer plusieurs fichiers, résumer le plan d'action, les fichiers impactés et les hypothèses.
2. **Implémenter incrémentalement** :
   - Commencer par `com.hybrid.engine` + tests unitaires JUnit 5 sur les règles sRPE, ACWR, profils et placement.
   - Enchaîner sur migrations Flyway, entités Panache, endpoints REST et interface React.
3. **Vérifier systématiquement** :
   - Lancer les commandes de build/tests backend pertinentes (`./mvnw test` ou `./gradlew test`) et côté frontend (`npm run build`, `npm run lint`, puis les tests si un runner est configuré); corriger toute erreur causée par les changements avant de conclure.
4. **Rendre compte clairement** : lister les fichiers créés/modifiés, expliquer les décisions clés et indiquer comment tester la fonctionnalité.
