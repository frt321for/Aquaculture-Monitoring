param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('start', 'stop', 'restart', 'status')]
    [string]$Action,

    [Parameter(Mandatory = $false)]
    [ValidateSet('all', 'backend', 'admin', 'screen', 'simulator')]
    [string]$Target = 'all'
)

$ErrorActionPreference = 'Stop'
$RepoRoot = Split-Path -Parent $PSScriptRoot
$RuntimeRoot = Join-Path $PSScriptRoot '.runtime'
New-Item -ItemType Directory -Force $RuntimeRoot | Out-Null

function Get-AppConfig {
    param([string]$Name)

    $configs = @{
        backend = @{
            Name = 'backend'
            Port = 18080
            PidFile = Join-Path $RuntimeRoot 'backend.pid'
            OutLog = Join-Path $RuntimeRoot 'backend.out.log'
            ErrLog = Join-Path $RuntimeRoot 'backend.err.log'
            Prepare = {
                Push-Location (Join-Path $RepoRoot 'backend')
                try {
                    & mvn -q package -DskipTests
                    if ($LASTEXITCODE -ne 0) { throw 'backend package failed' }
                } finally {
                    Pop-Location
                }
            }
            Start = {
                Start-Process -FilePath 'java.exe' -ArgumentList '-jar', 'target/backend-0.1.0-SNAPSHOT.jar' -WorkingDirectory (Join-Path $RepoRoot 'backend') -RedirectStandardOutput (Join-Path $RuntimeRoot 'backend.out.log') -RedirectStandardError (Join-Path $RuntimeRoot 'backend.err.log') -WindowStyle Hidden -PassThru
            }
        }
        admin = @{
            Name = 'admin'
            Port = 15173
            PidFile = Join-Path $RuntimeRoot 'admin.pid'
            OutLog = Join-Path $RuntimeRoot 'admin.out.log'
            ErrLog = Join-Path $RuntimeRoot 'admin.err.log'
            Prepare = { }
            Start = {
                Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', 'pnpm dev --host 127.0.0.1 --port 15173' -WorkingDirectory (Join-Path $RepoRoot 'admin-web') -RedirectStandardOutput (Join-Path $RuntimeRoot 'admin.out.log') -RedirectStandardError (Join-Path $RuntimeRoot 'admin.err.log') -WindowStyle Hidden -PassThru
            }
        }
        screen = @{
            Name = 'screen'
            Port = 15174
            PidFile = Join-Path $RuntimeRoot 'screen.pid'
            OutLog = Join-Path $RuntimeRoot 'screen.out.log'
            ErrLog = Join-Path $RuntimeRoot 'screen.err.log'
            Prepare = { }
            Start = {
                Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', 'pnpm dev --host 127.0.0.1 --port 15174' -WorkingDirectory (Join-Path $RepoRoot 'screen-web') -RedirectStandardOutput (Join-Path $RuntimeRoot 'screen.out.log') -RedirectStandardError (Join-Path $RuntimeRoot 'screen.err.log') -WindowStyle Hidden -PassThru
            }
        }
        simulator = @{
            Name = 'simulator'
            Port = $null
            PidFile = Join-Path $RuntimeRoot 'simulator.pid'
            OutLog = Join-Path $RuntimeRoot 'simulator.out.log'
            ErrLog = Join-Path $RuntimeRoot 'simulator.err.log'
            Prepare = {
                Push-Location (Join-Path $RepoRoot 'simulator')
                try {
                    & mvn -q package -DskipTests
                    if ($LASTEXITCODE -ne 0) { throw 'simulator package failed' }
                    & mvn -q 'dependency:build-classpath' '-Dmdep.outputFile=target/cp.txt'
                    if ($LASTEXITCODE -ne 0) { throw 'simulator classpath export failed' }
                } finally {
                    Pop-Location
                }
            }
            Start = {
                $cpFile = Join-Path (Join-Path $RepoRoot 'simulator') 'target/cp.txt'
                $cp = Get-Content $cpFile -Raw
                Start-Process -FilePath 'java.exe' -ArgumentList '-cp', ('target/classes;' + $cp), 'com.iot.aqua.simulator.SimulatorApplication' -WorkingDirectory (Join-Path $RepoRoot 'simulator') -RedirectStandardOutput (Join-Path $RuntimeRoot 'simulator.out.log') -RedirectStandardError (Join-Path $RuntimeRoot 'simulator.err.log') -WindowStyle Hidden -PassThru
            }
        }
    }

    return $configs[$Name]
}

function Get-Targets {
    param([string]$TargetName)
    if ($TargetName -eq 'all') {
        return @('backend', 'admin', 'screen', 'simulator')
    }
    return @($TargetName)
}

function Get-ProcessFromPidFile {
    param([hashtable]$Config)
    if (-not (Test-Path $Config.PidFile)) {
        return $null
    }
    $pidValue = Get-Content $Config.PidFile -Raw
    if (-not $pidValue) {
        return $null
    }
    return Get-Process -Id ([int]$pidValue) -ErrorAction SilentlyContinue
}

function Stop-ByPort {
    param([Nullable[int]]$Port)
    if (-not $Port) { return }
    $connections = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
    foreach ($connection in $connections) {
        Stop-Process -Id $connection.OwningProcess -Force -ErrorAction SilentlyContinue
    }
}

function Start-App {
    param([hashtable]$Config)
    $existing = Get-ProcessFromPidFile -Config $Config
    if ($existing) {
        Write-Host "[$($Config.Name)] already running pid=$($existing.Id)"
        return
    }
    Stop-ByPort -Port $Config.Port
    & $Config.Prepare
    $process = & $Config.Start
    Set-Content -Path $Config.PidFile -Value $process.Id -Encoding ascii
    Write-Host "[$($Config.Name)] started pid=$($process.Id)"
}

function Stop-App {
    param([hashtable]$Config)
    $existing = Get-ProcessFromPidFile -Config $Config
    if ($existing) {
        Stop-Process -Id $existing.Id -Force -ErrorAction SilentlyContinue
        Write-Host "[$($Config.Name)] stopped pid=$($existing.Id)"
    }
    Stop-ByPort -Port $Config.Port
    Remove-Item $Config.PidFile -Force -ErrorAction SilentlyContinue
}

function Show-AppStatus {
    param([hashtable]$Config)
    $existing = Get-ProcessFromPidFile -Config $Config
    if ($existing) {
        Write-Host "[$($Config.Name)] running pid=$($existing.Id) port=$($Config.Port)"
    } else {
        Write-Host "[$($Config.Name)] stopped"
    }
}

$targets = Get-Targets -TargetName $Target
foreach ($name in $targets) {
    $config = Get-AppConfig -Name $name
    switch ($Action) {
        'start' { Start-App -Config $config }
        'stop' { Stop-App -Config $config }
        'restart' { Stop-App -Config $config; Start-App -Config $config }
        'status' { Show-AppStatus -Config $config }
    }
}
