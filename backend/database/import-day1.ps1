param(
    [string]$User = "root",
    [string]$HostName = "localhost",
    [string]$MysqlPath = "mysql"
)

$scriptPath = Join-Path $PSScriptRoot "stalllease_manager_day1.sql"

if (-not (Test-Path -LiteralPath $scriptPath)) {
    throw "SQL file not found: $scriptPath"
}

Write-Host "Importing Day 1 database from:"
Write-Host $scriptPath
Write-Host ""
Write-Host "MySQL will ask for the password of user '$User'."
Write-Host ""

Get-Content -Raw -LiteralPath $scriptPath | & $MysqlPath -h $HostName -u $User -p
