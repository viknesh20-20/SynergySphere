# PowerShell script to create schema in remote database
$schemaContent = Get-Content -Path "synergysphere-main/src/main/resources/schema.sql" -Raw
$dataContent = Get-Content -Path "synergysphere-main/src/main/resources/data.sql" -Raw

# Execute schema creation
Write-Host "Creating schema in remote database..."
docker run --rm postgres:15-alpine psql "postgresql://postgres:postgres%40123@13.201.53.157:5432/synergysphereDB" -c $schemaContent

# Execute data insertion
Write-Host "Inserting initial data..."
docker run --rm postgres:15-alpine psql "postgresql://postgres:postgres%40123@13.201.53.157:5432/synergysphereDB" -c $dataContent

Write-Host "Database setup complete!"
