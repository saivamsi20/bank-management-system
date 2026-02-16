# Resolving `mvn test` HTTP 403 from Maven Central

If you get an error like:

```text
Non-resolvable parent POM ... Could not transfer artifact ... from/to central ... 403 Forbidden
```

it usually means **network policy/proxy/mirror restrictions**, not a project code issue.

## 1) Confirm the issue quickly

Run:

```bash
mvn -U -e test
curl -I https://repo.maven.apache.org/maven2/
```

If `curl` returns `403` (or your org blocks this host), Maven will fail to download dependencies.

## 2) Use a reachable Maven mirror in `settings.xml`

Create `~/.m2/settings.xml` (or project-local settings) and configure a mirror:

```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
  <mirrors>
    <mirror>
      <id>central-proxy</id>
      <name>Company/Reachable Maven mirror</name>
      <url>https://YOUR_REACHABLE_MIRROR/repository/maven-public/</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
```

Then run:

```bash
mvn -s ~/.m2/settings.xml -U test
```

> Best practice: use your company Nexus/Artifactory mirror if available.

## 3) If you are behind a proxy, add proxy config

In the same `settings.xml`, add:

```xml
<proxies>
  <proxy>
    <id>corp-proxy</id>
    <active>true</active>
    <protocol>https</protocol>
    <host>PROXY_HOST</host>
    <port>PROXY_PORT</port>
    <username>PROXY_USER</username>
    <password>PROXY_PASSWORD</password>
    <nonProxyHosts>localhost|127.0.0.1</nonProxyHosts>
  </proxy>
</proxies>
```

## 4) Ensure TLS/cert trust is valid

If your org does SSL inspection, import the org CA into JVM truststore used by Maven.

## 5) CI recommendation

For CI environments with restricted internet:
- use internal artifact mirror
- cache Maven local repository between runs
- avoid direct dependency fetch from public Maven Central

## 6) Why this happened here

The project and tests are valid, but this environment could not fetch
`org.springframework.boot:spring-boot-starter-parent:3.2.0` from Maven Central due to `HTTP 403`.
That is an environment access issue; fix connectivity/mirror/proxy and rerun tests.
