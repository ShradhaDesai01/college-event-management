# CI/CD workflow

```mermaid
flowchart TD
 A[Developer pushes to GitHub] --> B[GitHub webhook]
 B --> C[Jenkins checkout]
 C --> D[Maven compile + tests]
 D --> E[Frontend syntax checks]
 E --> F[Build Docker images]
 F --> G[Optional push to Docker Hub]
 G --> H[SSH deploy to EC2]
 H --> I[Docker Compose recreate]
 I --> J[HTTP health check]
 J --> K[Pipeline success / failure]
```

A failed test or image build prevents deployment. Jenkins credentials hold the GitHub
checkout credential if the repository is private, Docker Hub credentials if publishing,
and an SSH private key for EC2. Never place passwords or private keys in the Jenkinsfile.
