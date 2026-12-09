# infrastructure/jenkins

> **Estado:** los `Jenkinsfile` están escritos, pero falta probarlos en un servidor Jenkins.

Hay uno por componente, en su carpeta. Cada uno ejecuta las pruebas y construye la imagen. Se ejecuta en los Pull Requests y cuando cambia su carpeta.

El agente necesita Docker, JDK 25, Node.js 24 y el plugin JUnit. Las credenciales van en *Jenkins Credentials*, nunca en el archivo.
