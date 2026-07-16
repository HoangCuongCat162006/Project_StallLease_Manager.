param(
    [string]$User = "root",
    [string]$HostName = "localhost",
    [string]$MysqlPath = "mysql"
)

$scriptPath = Join-Path $PSScriptRoot "stalllease_manager_mysql.sql"

if (-not (Test-Path -LiteralPath $scriptPath)) {
    throw "SQL file not found: $scriptPath"
}

Write-Host "Importing the StallLease Manager MySQL database from:"
Write-Host $scriptPath
Write-Host ""
Write-Host "Warning: this demo script resets database 'stalllease_manager' before recreating it."
Write-Host "MySQL will ask for the password of user '$User'."
Write-Host ""

Get-Content -Raw -Encoding UTF8 -LiteralPath $scriptPath | & $MysqlPath -h $HostName -u $User -p
