# Runs the Car Configurator app with a JDK that is compatible with the Vaadin
# frontend build tooling (Vaadin 24.5.x's bundled classgraph/ASM cannot parse
# class files produced by very new JDKs - e.g. JDK 24/25 - which causes:
#   "Unsupported class file major version 69"
# during the build-frontend Maven goal. This script pins JAVA_HOME to a known
# working JDK (Java 23) just for this process, without touching your global
# environment.

$candidates = @(
    "$env:USERPROFILE\.jdks\temurin-23.0.2",
    "$env:USERPROFILE\.jdks\temurin-23.0.1"
)

$jdk = $candidates | Where-Object { Test-Path $_ } | Select-Object -First 1

if (-not $jdk) {
    Write-Error "No compatible JDK (Java <= 23) found under $env:USERPROFILE\.jdks. Install one (e.g. Temurin 23) or set JAVA_HOME manually before running mvn."
    exit 1
}

Write-Host "Using JAVA_HOME=$jdk"
$env:JAVA_HOME = $jdk
$env:PATH = "$jdk\bin;$env:PATH"

mvn spring-boot:run
