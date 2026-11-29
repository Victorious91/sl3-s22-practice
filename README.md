# SL3 – Sesiunea 22: Workshop Jenkins & GitHub Actions (hapifyMe)

Proiect Maven de testare API (RestAssured + TestNG + Log4j2 + Allure) pentru **hapifyMe**
(`https://apps.qualiadept.eu/hapifyme/api/v1`), folosit în **Curs 22 – Material auxiliar**.
Același proiect rulează automat în **Jenkins** (`Jenkinsfile`) și în **GitHub Actions**
(`.github/workflows/maven-test.yml`).

## Structura proiectului

```
sl3-s22-practice/
├── pom.xml                  (Dependențe: RestAssured, TestNG, Allure, Log4j2)
├── Jenkinsfile              (Pipeline Jenkins – Capitolul 1)
├── .github/
│   └── workflows/
│       └── maven-test.yml   (Workflow GitHub Actions – Capitolul 2)
└── src/
    └── test/
        ├── java/
        │   └── ro/hapifyme/tests/
        │       ├── BaseTest.java
        │       ├── HealthCheckTest.java
        │       └── LoginTest.java
        └── resources/
            ├── log4j2.xml
            └── allure.properties
```

| Test | Ce verifică | Are nevoie de credențiale? |
|------|-------------|----------------------------|
| `HealthCheckTest.testApiIsHealthy` | `GET /health` → 200, `data.status = healthy` | Nu |
| `LoginTest.testLoginWithWrongPassword` | `POST /auth/login` cu parolă greșită → 401 | Nu |
| `LoginTest.testLogin` | `POST /auth/login` → 200 + `data.token` | **Da** (`HAPIFY_USER` / `HAPIFY_PASS`) |

## Rulare locală

Credențialele **nu** se scriu niciodată în cod – le dai prin variabile de mediu.

**PowerShell (Windows):**
```powershell
$env:HAPIFY_USER="userul_tău"; $env:HAPIFY_PASS="parola_ta"; mvn clean test
```

**Bash (Linux / macOS):**
```bash
HAPIFY_USER="userul_tău" HAPIFY_PASS="parola_ta" mvn clean test
```

**IntelliJ:** Run → Edit Configurations… → Environment variables:
`HAPIFY_USER=userul_tău;HAPIFY_PASS=parola_ta`

Raportul Allure local: `mvn allure:serve` (după `mvn clean test`).
Log-urile Log4j2 ajung în `logs/test_execution.log`.

## GitHub Actions (Capitolul 2)

1. Settings → Secrets and variables → Actions → **New repository secret**:
   `HAPIFY_USER` și `HAPIFY_PASS`.
2. Fă un push pe `main` (sau Actions → *hapifyMe API Automation* → **Run workflow**).
3. La final, descarcă artefactele `test-results` (surefire) și `allure-report`
   (raportul Allure este un singur `index.html` – îl deschizi direct în browser).

> Fără secrete, `HealthCheckTest` și testul cu parolă greșită trec, iar `testLogin` pică –
> exact scenariul „Login 401 doar în CI” din FAQ.

## Jenkins (Capitolul 1)

1. Pornește Jenkins:
   ```bash
   docker run -d -p 8080:8080 -p 50000:50000 --name jenkins-local --restart=on-failure -v jenkins_home:/var/jenkins_home jenkins/jenkins:lts-jdk21
   ```
2. Manage Jenkins → Tools → **Add Maven** → Name: `Maven 3.8.x` → Install automatically.
3. Manage Jenkins → Credentials → Global → **Add Credentials** → *Username with password*,
   ID: `hapify-creds`.
4. New Item → `hapifyMe_API_Tests` → **Pipeline** → *Pipeline script from SCM* → Git →
   `https://github.com/gdatcu/sl3-s22-practice.git`, branch `*/main`, Script Path `Jenkinsfile`.
5. **Build Now** → Console Output, Test Result Trend și artefactele arhivate.

## Notă despre rețea

Serverul hapifyMe are și o adresă IPv6. Din rețelele doar-IPv4, Java poate da
„Network is unreachable” – de aceea `pom.xml` pornește testele cu `-Djava.net.preferIPv4Stack=true`.
