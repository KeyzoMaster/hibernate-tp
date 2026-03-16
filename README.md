# Comment tester le projet ?

Tout d'abord, exécuter à la racine du projet la commande suivante pour installer les dépendances nécessaires:
`mvn clean install -T 1C'
Puis, démarrer le container mysql avec la commande `docker compose up -d`. Une fois le container pret, lancer la fonction **main** de la classe **Main**. 
Ce programme exécutera les actions suivantes:
* Créer deux utilisateurs
* Tous les lister
* Lister une personne en particulier
* Modifier une personne
* Supprimer une personne
