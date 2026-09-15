# AWS deployment: fixing-issues

## Required account work before deployment

1. In MongoDB Atlas, rotate or delete the exposed database user immediately. Create a replacement application user limited to the ModPulse database. Do not reuse the exposed password. Removing Git history does not revoke credentials.
2. The `fixing-issues` branch has sanitized ancestry, but older branches, tags, pull requests, local clones, and GitHub cached objects can still contain the secret. Coordinate a repository-wide history rewrite and GitHub sensitive-data cleanup before treating the exposure as resolved. Do not merge an old branch back into the sanitized branch. Fresh-clone the sanitized branch for deployment.
3. Back up the existing database. Before starting this version, inspect `mods` for duplicate `(externalId, sourceApi)` pairs and missing identity fields. Resolve those records deliberately; the new unique index rejects duplicates and startup will fail if incompatible records remain. No production records are automatically deleted by this fix.
4. Use MongoDB Atlas on AWS (this application uses MongoDB, not PostgreSQL/RDS). Configure connectivity from the backend's VPC through Atlas peering/private access, or allow only a stable outbound NAT IP. The backend also needs outbound HTTPS access to Modrinth.

## Backend: Elastic Beanstalk Java SE

Elastic Beanstalk avoids a container build for this executable Spring Boot JAR. Use a current Corretto 21 / Amazon Linux 2023 Java SE platform supporting Secrets Manager environment variables.

### Build the backend

From a fresh checkout of `fixing-issues`, in PowerShell with JDK 21 and npm installed:

```powershell
cd Backend/ModPulse
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21' # adjust for your installation
.\mvnw.cmd clean verify
New-Item -ItemType Directory -Force target/aws-bundle
Copy-Item target/ModPulse-0.0.1-SNAPSHOT.jar target/aws-bundle/application.jar
Copy-Item Procfile target/aws-bundle/Procfile
Compress-Archive -Path target/aws-bundle/* -DestinationPath target/modpulse-aws.zip -Force
```

On Linux/macOS, use `./mvnw clean verify` and zip `application.jar` and `Procfile` directly at the ZIP root. Do not upload the repository, `.env`, Maven cache, or a ZIP with an extra enclosing folder.

The normal tests do not require database writes. To run the database regression test against a local MongoDB server on port 27017, use `./mvnw -Dmodpulse.integration=true verify`. It creates and drops only a randomly named `modpulse_regression_*` database.

### Configure AWS

1. Create two AWS Secrets Manager secrets in the deployment region, each storing a **plain-text** value: the full rotated MongoDB connection URI, including the `/modpulse` database name; and a randomly generated admin token with at least 32 random bytes. Do not store these in frontend variables or Git.
2. Create an Elastic Beanstalk application and web-server environment using **Java SE / Corretto 21**, preferably a load-balanced environment for managed HTTPS. Upload `target/modpulse-aws.zip`.
3. Grant the environment's EC2 instance profile `secretsmanager:GetSecretValue` on those two secret ARNs and `kms:Decrypt` if a customer-managed KMS key requires it. Configure **environment secrets** (not plain text properties):

   | Variable | Value/source |
   | --- | --- |
   | `MONGODB_URI` | Secrets Manager ARN of the plain-text MongoDB URI |
   | `SYNC_ADMIN_TOKEN` | Secrets Manager ARN of the plain-text admin token |
   | `PORT` | Plain environment property: `5000` |
   | `CORS_ALLOWED_ORIGINS` | Plain property: exact frontend HTTPS origin, comma-separated if multiple; no paths or trailing slash |

   Secrets must be configured before the application can start. Redeploy/restart after rotating secrets so processes receive new values.
4. Configure the environment's VPC/subnets, database access, and outbound Modrinth connectivity. Keep the database and application port private; route public traffic through the environment's load balancer.
5. Request an ACM certificate for your API hostname, attach it to the load balancer's HTTPS listener, and point DNS at the environment. Set the health-check path to `/api/mods?size=1` with success code 200. This checks database-backed reads, including an empty database.
6. Verify `GET https://YOUR_API_HOST/api/mods?size=1` returns a JSON array. A missing ID at `/api/mods/nonexistent` must return 404. `POST /api/sync/modrinth` without the admin token must return 401.
7. Populate the catalog using an admin HTTP client: `POST https://YOUR_API_HOST/api/sync/modrinth?query=&page=0&size=100`, with `Authorization: Bearer <admin token>`. Read the token securely from Secrets Manager; do not paste it into source or shared logs. Advance `page` to fetch more, and honor HTTP 429 `Retry-After`. Sync is disabled when no admin token is configured.

## Frontend: Amplify Hosting

No GUI/design changes are included in this branch. Only API connection configuration is changed.

1. Connect Amplify Hosting to the GitHub repository and select `fixing-issues`. Configure the monorepo app root as `Frontend` and use Node.js 22.20+.
2. Add the public build-time environment variable `VITE_API_BASE_URL=https://YOUR_API_HOST`. This must be an HTTPS **origin**, without a path, query, credentials, or fragment. Builds fail if it is missing or malformed. This value is bundled into public JavaScript; it must never contain a secret.
3. Use the following build settings:

```yaml
version: 1
applications:
  - appRoot: Frontend
    frontend:
      phases:
        preBuild:
          commands:
            - npm ci
        build:
          commands:
            - npm run build
      artifacts:
        baseDirectory: dist
        files:
          - '**/*'
      cache:
        paths:
          - node_modules/**/*
```

4. Deploy, then set the backend's `CORS_ALLOWED_ORIGINS` to the exact Amplify HTTPS origin (and custom frontend domain if used). Apply the backend configuration change.
5. In browser developer tools, verify catalog requests go to your HTTPS API hostname, return real database results, and have no CORS or mixed-content errors. Changing the API hostname requires rebuilding the frontend.

## Route and behavior changes

- ID lookup remains `GET /api/mods/{id}`; title lookup is now `GET /api/mods/title/{title}`.
- The nonexistent `game` filter and invalid game repository queries are removed.
- Search is literal and case-insensitive. Limits: query 200 characters, source 100 characters, page 0-10000, size 1-100. Blank search/source values are ignored. Paging uses a stable ID sort.
- Sync requires the admin bearer token, validates pagination, and atomically refreshes records by `(externalId, sourceApi)` with a unique index.
- Dates use explicit UTC MongoDB date conversions. Offset timestamps retain their instant at MongoDB's millisecond precision.
- Modrinth requests use encoded query parameters, an identifying User-Agent, 5-second connect and 10-second read timeouts. Rate limits return 429 and Retry-After without automatic repeated writes.

## References

- [Elastic Beanstalk Java SE](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/java-se-platform.html)
- [Procfile and port configuration](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/java-se-procfile.html)
- [Secrets Manager environment variables](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/AWSHowTo.secrets.env-vars.html)
- [Amplify monorepo configuration](https://docs.aws.amazon.com/amplify/latest/userguide/monorepo-configuration.html)
- [Modrinth API requirements](https://docs.modrinth.com/api/)
- [GitHub sensitive-data removal](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository)
