param(
    [ValidateSet("demo", "mysql")]
    [string]$Profile = "demo",

    [switch]$SkipInstall
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$rootDir = if ($PSScriptRoot) { $PSScriptRoot } else { Split-Path -Parent $MyInvocation.MyCommand.Path }
$backendDir = Join-Path $rootDir "backend"
$frontendDir = Join-Path $rootDir "frontend"

function Resolve-Tool {
    param([string[]]$Names)

    foreach ($name in $Names) {
        $command = Get-Command $name -ErrorAction SilentlyContinue
        if ($command) {
            return $command.Source
        }
    }

    throw "Missing required command: $($Names -join ' or ')"
}

function Join-ProcessArguments {
    param([string[]]$Arguments)

    return ($Arguments | ForEach-Object {
        if ($_ -match '[\s"]') {
            '"' + ($_ -replace '"', '\"') + '"'
        } else {
            $_
        }
    }) -join " "
}

function Start-NamedProcess {
    param(
        [string]$Name,
        [string]$FilePath,
        [string[]]$Arguments,
        [string]$WorkingDirectory,
        [ConsoleColor]$Color
    )

    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $FilePath
    $startInfo.Arguments = Join-ProcessArguments $Arguments
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    $startInfo.CreateNoWindow = $true

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    $process.EnableRaisingEvents = $true

    $logAction = {
        if ($EventArgs.Data) {
            $data = $Event.MessageData
            Write-Host ("[{0}] " -f $data.Name) -NoNewline -ForegroundColor $data.Color
            Write-Host $EventArgs.Data
        }
    }

    $outputEvent = Register-ObjectEvent -InputObject $process -EventName OutputDataReceived -Action $logAction -MessageData @{
        Name = $Name
        Color = $Color
    }
    $errorEvent = Register-ObjectEvent -InputObject $process -EventName ErrorDataReceived -Action $logAction -MessageData @{
        Name = $Name
        Color = $Color
    }

    if (-not $process.Start()) {
        throw "Could not start $Name"
    }

    $process.BeginOutputReadLine()
    $process.BeginErrorReadLine()

    return [pscustomobject]@{
        Name = $Name
        Process = $process
        Events = @($outputEvent, $errorEvent)
    }
}

function Stop-NamedProcess {
    param($Service)

    if ($null -eq $Service) {
        return
    }

    foreach ($eventJob in $Service.Events) {
        Remove-Job -Id $eventJob.Id -Force -ErrorAction SilentlyContinue
    }

    if ($Service.Process -and -not $Service.Process.HasExited) {
        Write-Host "Stopping $($Service.Name)..."
        try {
            $Service.Process.Kill($true)
        } catch {
            $Service.Process.Kill()
        }
    }
}

if (-not (Test-Path (Join-Path $backendDir "mvnw.cmd"))) {
    throw "Cannot find backend Maven wrapper at: $backendDir"
}

if (-not (Test-Path (Join-Path $frontendDir "package.json"))) {
    throw "Cannot find frontend package.json at: $frontendDir"
}

Resolve-Tool @("java.exe", "java") | Out-Null
$npm = Resolve-Tool @("npm.cmd", "npm")

if (-not $SkipInstall -and -not (Test-Path (Join-Path $frontendDir "node_modules"))) {
    Write-Host "Installing frontend dependencies..."
    Push-Location $frontendDir
    try {
        & $npm install
        if ($LASTEXITCODE -ne 0) {
            throw "npm install failed with exit code $LASTEXITCODE"
        }
    } finally {
        Pop-Location
    }
}

$backendArgs = @("spring-boot:run")
if ($Profile -eq "demo") {
    $backendArgs += "-Dspring-boot.run.profiles=demo"
}

$services = @()

try {
    $services += Start-NamedProcess `
        -Name "backend" `
        -FilePath (Join-Path $backendDir "mvnw.cmd") `
        -Arguments $backendArgs `
        -WorkingDirectory $backendDir `
        -Color Cyan

    $services += Start-NamedProcess `
        -Name "frontend" `
        -FilePath $npm `
        -Arguments @("run", "dev") `
        -WorkingDirectory $frontendDir `
        -Color Green

    Write-Host ""
    Write-Host "Full-stack dev is starting."
    Write-Host "Backend : http://localhost:8080"
    Write-Host "Frontend: http://localhost:5173"
    Write-Host "Stop both with Ctrl+C."
    Write-Host ""

    while ($true) {
        foreach ($service in $services) {
            if ($service.Process.HasExited) {
                throw "$($service.Name) stopped with exit code $($service.Process.ExitCode)"
            }
        }

        Start-Sleep -Seconds 1
    }
} finally {
    foreach ($service in $services) {
        Stop-NamedProcess $service
    }
}
