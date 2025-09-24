Param(
  [string]$ConfigPath = ""
)

if ([string]::IsNullOrWhiteSpace($ConfigPath)) {
  $ConfigPath = Join-Path (Get-Location) "config/central-config.sample.json"
}

if (-Not (Test-Path $ConfigPath)) {
  Write-Error "Config file not found: $ConfigPath"
  exit 1
}

$env:ENV_CONFIG_URL = "file://$ConfigPath"
Write-Host "Using ENV_CONFIG_URL=$($env:ENV_CONFIG_URL)"

./mvnw -q -DskipTests package
java -jar target/booking-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

