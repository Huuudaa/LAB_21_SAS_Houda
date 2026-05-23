# LAB_21_SAS_Houda — Application Android Capteurs

> Lab Android développé dans le cadre du cours SAS (Systèmes Avancés et Systèmes embarqués).  
> L'application exploite les capteurs embarqués d'un smartphone Android via l'API `SensorManager`.

<img width="322" height="739" alt="image" src="https://github.com/user-attachments/assets/a2838317-908a-4cf4-a87e-6b6f25b939bc" />

---

## Objectifs pédagogiques

- Comprendre le rôle de `SensorManager` dans Android
- Lister les capteurs disponibles sur un dispositif
- Lire les propriétés techniques d'un capteur
- Exploiter `SensorEventListener` pour recevoir des mesures en temps réel
- Afficher l'évolution d'un capteur sous forme de graphe
- Utiliser l'accéléromètre, le gyroscope, le magnétomètre, le capteur de proximité et le compteur de pas
- Mettre en place une logique simple de reconnaissance d'activité

---

## Structure du projet

```
app/src/main/java/com/example/lab_21_sas_houda/
│
├── MainActivity.java                      ← Navigation drawer + gestion des fragments
│
├── fragments/
│   ├── SensorsListFragment.java           ← Liste tous les capteurs disponibles
│   ├── SensorGraphFragment.java           ← Graphe générique (temp, humidité, prox, magnétique)
│   ├── MotionSensorFragment.java          ← Accéléromètre, gravité, gyroscope
│   ├── StepCounterFragment.java           ← Compteur de pas
│   ├── CompassFragment.java               ← Boussole numérique
│   └── ActivityRecognitionFragment.java   ← Reconnaissance d'activité
│
├── utils/
│   └── SensorFormatter.java              ← Formateur de données capteur en texte lisible
│
└── views/
    └── LineChartView.java                ← Vue graphique personnalisée (sans bibliothèque externe)

res/
├── layout/
│   ├── activity_main.xml                 ← DrawerLayout + Toolbar + FrameLayout
│   └── nav_header.xml                   ← En-tête du menu latéral
└── menu/
    └── nav_menu.xml                     ← 11 entrées de navigation
```

---

## Fonctionnalités par partie

| Partie | Écran | Capteur(s) utilisé(s) | Description |
|--------|-------|----------------------|-------------|
| 2 | Sensors | Tous | Liste complète avec Id, Nom, Fabricant, Version, Type, Résolution, Puissance, Plage, Délai |
| 4 | Température | `TYPE_AMBIENT_TEMPERATURE` | Graphe de l'évolution en temps réel |
| 4 | Humidité | `TYPE_RELATIVE_HUMIDITY` | Graphe de l'évolution en temps réel |
| 4 | Proximité | `TYPE_PROXIMITY` | Détection d'objets proches |
| 4 | Magnetic | `TYPE_MAGNETIC_FIELD` | Norme du champ magnétique `√(x²+y²+z²)` |
| 5 | Accéléromètre | `TYPE_ACCELEROMETER` | Axes X, Y, Z + norme (inclut la gravité) |
| 5 | Gravité | `TYPE_GRAVITY` | Composante gravitationnelle uniquement |
| 5 | Gyroscope | `TYPE_GYROSCOPE` | Taux de rotation en rad/s |
| 6 | Compteur de pas | `TYPE_STEP_COUNTER` | Pas depuis redémarrage + pas de session |
| 7 | Boussole | `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD` | Azimut en degrés + direction cardinale |
| 8 | Activité | `TYPE_ACCELEROMETER` | Détection : Marche, Saut, Stable, Assis/Debout |

---

## 🔬 Algorithmes clés

### Filtre passe-bas (Reconnaissance d'activité)
Permet d'isoler la composante gravitationnelle de l'accélération mesurée :
```java
gravity[i] = ALPHA * gravity[i] + (1 - ALPHA) * rawValue[i];
float linear = rawValue[i] - gravity[i];
```

### Calcul de la norme (magnétomètre, accéléromètre)
```java
float magnitude = (float) Math.sqrt(x*x + y*y + z*z);
```

### Boussole — Matrice de rotation
```java
SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, magneticValues);
SensorManager.getOrientation(rotationMatrix, orientation);
float azimuth = (float) Math.toDegrees(orientation[0]);
```

---

## ⚙️ Configuration requise

| Paramètre | Valeur |
|-----------|--------|
| `minSdk` | 24 (Android 7.0) |
| `targetSdk` | 36 |
| `compileSdk` | 36 |
| Langage | Java |
| Bibliothèques | AndroidX AppCompat, Material Components |

---

## 🔐 Permissions

```xml
<!-- Requise pour le compteur de pas sur Android 10+ -->
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
```

La permission est demandée dynamiquement au runtime lors de l'ouverture du fragment **Compteur de pas**.

---

## 🖥️ Test avec l'émulateur Android

L'émulateur Android Studio permet de simuler les capteurs virtuels :

1. Lancer l'émulateur
2. Cliquer sur **···** (Extended Controls)
3. Aller dans l'onglet **Virtual sensors**
4. Modifier les valeurs d'accéléromètre, magnétomètre, température, etc.

> **Note :** Si un capteur est absent (ex. température sur émulateur), l'application active automatiquement une **simulation** avec des valeurs synthétiques.

---

## 🚀 Lancer le projet

1. Ouvrir le projet dans **Android Studio**
2. Attendre la synchronisation Gradle
3. Connecter un appareil ou démarrer un émulateur
4. Cliquer sur **Run ▶**

---

## 👩‍💻 Auteur

**Houda SAS** — LAB 21  
Université / Établissement — 2026
