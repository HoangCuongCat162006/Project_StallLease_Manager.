param(
    [string]$User = "root",
    [string]$HostName = "localhost",
    [string]$MysqlPath = "mysql"
)

$scriptPath = Join-Path $PSScriptRoot "stalllease_manager_mysql_day9.sql"

if (-not (Test-Path -LiteralPath $scriptPath)) {
    throw "SQL file not found: $scriptPath"
}

Write-Host "Importing Day 9 MySQL database from:"
Write-Host $scriptPath
Write-Host ""
Write-Host "MySQL will ask for the password of user '$User'."
Write-Host ""

Get-Content -Raw -Encoding UTF8 -LiteralPath $scriptPath | & $MysqlPath -h $HostName -u $User -p
