# PowerShell script to fix domain events constructors
$eventFiles = Get-ChildItem -Path "synergysphere-domain\src\main\java" -Recurse -Filter "*Event.java" | Where-Object { $_.Name -ne "DomainEvent.java" }

foreach ($file in $eventFiles) {
    Write-Host "Processing: $($file.FullName)"
    
    $content = Get-Content $file.FullName -Raw
    
    # Replace super() with super(aggregateId) - we need to identify the first parameter as aggregateId
    # Pattern: constructor with parameters, then super() call
    $pattern = '(\w+Event\([^)]+\)\s*\{\s*)\s*super\(\);'
    
    # For each event, we need to identify which parameter is the aggregate ID
    # Most events have the aggregate ID as the first parameter
    $eventName = $file.BaseName
    
    # Extract the first parameter name from constructor
    if ($content -match '(\w+Event\(([^,)]+)[^)]*\)\s*\{\s*)\s*super\(\);') {
        $constructorStart = $matches[1]
        $firstParam = $matches[2].Trim()
        
        # Clean up parameter (remove type, keep only name)
        if ($firstParam -match '\s+(\w+)$') {
            $paramName = $matches[1]
        } else {
            $paramName = $firstParam.Split(' ')[-1]
        }
        
        $newContent = $content -replace 'super\(\);', "super($paramName);"
        
        if ($newContent -ne $content) {
            Set-Content -Path $file.FullName -Value $newContent -NoNewline
            Write-Host "Fixed: $($file.Name) - using parameter: $paramName"
        }
    }
}

Write-Host "Domain events fix completed!"
