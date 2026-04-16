# ⏰ • Tasker

**Tasker** est une librairie légère de planification de tâches pour les plugins Bukkit/Paper. Elle fournit une API unifiée pour planifier des tâches synchrones et asynchrones sans dépendre directement du scheduler Bukkit.

## Fonctionnement

Votre plugin core initialise l'implémentation de `Task` une seule fois avec sa propre instance de plugin. Tous les plugins dépendants peuvent ensuite utiliser librement les méthodes `Task.*`.

**Plugin core**
```java
public class PluginCore {
    
    private final DefaultTaskHandler taskHandler;
    
    public PluginCore() {
        this.taskHandler = new DefaultTaskHandler(this);
        Task.defineHandler(taskHandler);
    }
    
    public void onDisable() {
        taskHandler.cancelAll();
    }
    
}
```

## Utilisation

```java
// Exécuter sur le thread principal
Task.run(() -> System.out.println("sync"));

// Exécuter de manière asynchrone — s'exécute immédiatement dans un thread séparé
// (contrairement au runTaskAsynchronously de Bukkit qui attend le tick suivant)
Task.runAsync(() -> System.out.println("async"));

// Exécuter après un délai (en ticks)
Task.run(() -> System.out.println("delayed"), 20L);

// Exécuter en async après un délai (en ticks)
Task.runAsync(() -> System.out.println("async delayed"), 20L);

// Tâche async répétée
int taskId = Task.runAsync(() -> System.out.println("repeating"), 0L, 20L);

// Tâche async répétée qui s'arrête d'elle-même (retourner false pour annuler)
int taskId = Task.runAsync(() -> {
    System.out.println("tick");
    return true; // retourner false pour stopper
}, 0L, 20L);

// Annuler une tâche
Task.cancel(taskId);
```

## Installation

Remplacez `VERSION` par la dernière version disponible.

<details open>
<summary>Gradle (Kotlin)</summary>

```kotlin
repositories {
    maven("https://repo.lylaw.fr/repository/maven-releases/")
}

dependencies {
    implementation("fr.snowtyy:tasker:VERSION")
}
```

</details>

<details>
<summary>Gradle (Groovy)</summary>

```groovy
repositories {
    maven { url 'https://repo.lylaw.fr/repository/maven-releases/' }
}

dependencies {
    implementation 'fr.snowtyy:tasker:VERSION'
}
```

</details>

<details>
<summary>Maven</summary>

```xml
<repository>
    <id>lylaw</id>
    <url>https://repo.lylaw.fr/repository/maven-releases/</url>
</repository>

<dependency>
    <groupId>fr.snowtyy</groupId>
    <artifactId>tasker</artifactId>
    <version>VERSION</version>
    <scope>compile</scope>
</dependency>
```

</details>