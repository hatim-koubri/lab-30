# TP 30 – Pipeline CI/CD avec Jenkins, GitHub et Docker

Application Spring Boot de démonstration créée pour le TP. Le pipeline Jenkins récupère le dépôt, compile le projet, exécute les tests, construit une image Docker puis démarre le conteneur sur le port `8585`.

## Captures importantes

### Projet Spring Boot dans IntelliJ IDEA

![Structure du projet Spring Boot et contrôleur REST](images/projet-spring-boot.png)

### Configuration du job Pipeline dans Jenkins

![Configuration générale du job Jenkins lab30](images/jenkins-job.png)

## Application

- `GET /` retourne les informations de l’application.
- `GET /health` retourne `{"status":"UP"}`.
- Le serveur écoute sur le port conteneur `8282`.
- Le port local `8585` est publié par Docker.

## Prérequis

- JDK 17 ou supérieur. Jenkins 2.580.3 demande un JDK 21 ou 25 pour son installation.
- Git.
- Maven 3.9 ou supérieur, ou l’installation automatique Maven configurée dans Jenkins.
- Docker Desktop démarré en mode conteneurs Linux.
- Jenkins accessible sur `http://localhost:8080`.

## Vérification locale

Dans une nouvelle fenêtre `cmd.exe`, depuis le dossier du projet, configure le JDK 25 installé sur cette machine puis vérifie Java et Maven.

```bat
set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.2"
set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
mvn -version
mvn clean verify
```

Le build doit se terminer par `BUILD SUCCESS`. Le projet cible Java 17, même si le JDK utilisé pour le compiler est le JDK 25.

Pour lancer l’application hors Docker après la compilation, exécute `mvn spring-boot:run`, puis ouvre `http://localhost:8282/health`.

## Pipeline Jenkins

Le fichier `Jenkinsfile` utilise l’outil Maven nommé `maven`, puis exécute les étapes suivantes.

1. Récupération du dépôt avec `checkout scm`.
2. Compilation et tests avec `mvn -B clean verify`.
3. Construction des images `lab30-springboot:<numéro-du-build>` et `lab30-springboot:latest`.
4. Remplacement du conteneur `lab30-app` et publication de `8585:8282`.

Dans Jenkins, l’outil Maven doit porter le nom `maven`. Le Jenkinsfile ajoute le JDK installé sur cette machine au `PATH` pour la compilation. Si son chemin diffère, adapte `JAVA_HOME` et `PATH+JDK` dans `Jenkinsfile`.

Le job `lab30` doit être de type Pipeline, configuré avec **Pipeline script from SCM**, Git, la branche `*/main` et le chemin `Jenkinsfile`.

## Déclenchement GitHub avec ngrok

Pour le webhook, démarre Jenkins sur le port `8080`, puis expose-le temporairement avec ngrok.

```bat
ngrok http 8080
```

Dans **Settings → Webhooks** du dépôt GitHub, ajoute l’URL HTTPS ngrok suivie de `/github-webhook/`. Choisis `application/json` et l’événement `Just the push event`. Dans le job Jenkins, active **GitHub hook trigger for GITScm polling** et vérifie l’URL Jenkins dans **Manage Jenkins → System**.

L’URL ngrok peut changer à chaque lancement. Ne publie pas de jeton ngrok dans ce dépôt. N’expose Jenkins que le temps du TP et conserve l’authentification activée.

## État des vérifications

- Le dépôt GitHub `hatim-koubri/lab-30` est relié au job `lab30`.
- Le build local `mvn clean verify` a réussi avec le JDK 25 et les 2 tests passent.
- Le premier build Jenkins observé a échoué pendant la compilation avec `No compiler is provided in this environment`. Le Jenkinsfile définit maintenant le chemin du JDK 25 installé, mais ce correctif doit être poussé puis vérifié par un nouveau build Jenkins.
- Docker n’a pas encore été exécuté par Jenkins. Le service Jenkins doit avoir accès au moteur Docker Desktop et à son canal nommé. Si Docker affiche `Access is denied`, configure le service Jenkins pour utiliser un compte Windows autorisé à accéder à Docker Desktop, puis relance le build.
- Le webhook GitHub et ngrok restent à activer et tester sur une URL ngrok courante.

Le dossier `.m2/repository` contient le cache Maven local. Il est exclu de Git par `.gitignore` et n’est pas nécessaire pour reconstruire le projet.
