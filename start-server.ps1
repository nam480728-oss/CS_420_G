# Chạy toàn bộ server rồi in link. Dùng qua run.bat:
#   .\run          bật server
#   .\run build    build lại backend trước khi bật (sau khi sửa code Java, cần Internet)
param([string]$Mode = "")

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Set-Location $PSScriptRoot

# Nhấp đúp run.bat thì giữ cửa sổ lại để còn đọc; chạy từ terminal thì thoát luôn
function Stop-Run([int]$Code) {
    $bat = Get-CimInstance Win32_Process -Filter "ProcessId=$((Get-CimInstance Win32_Process -Filter "ProcessId=$PID").ParentProcessId)"
    $launcher = Get-Process -Id $bat.ParentProcessId -ErrorAction SilentlyContinue
    if ($launcher.ProcessName -eq "explorer") { Read-Host "Nhấn Enter để đóng cửa sổ" | Out-Null }
    exit $Code
}

$dockerBin = "C:\Program Files\Docker\Docker\resources\bin"
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { $env:Path += ";$dockerBin" }
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "Chưa cài Docker Desktop: https://www.docker.com/products/docker-desktop/" -ForegroundColor Red
    Stop-Run 1
}

function Test-Docker {
    cmd /c "docker info >nul 2>nul"
    return $LASTEXITCODE -eq 0
}

if (-not (Test-Docker)) {
    Write-Host "Docker Desktop chưa bật, đang mở (có thể mất 1-2 phút)..." -ForegroundColor Yellow
    $desktop = "C:\Program Files\Docker\Docker\Docker Desktop.exe"
    if (Test-Path $desktop) { Start-Process $desktop }
    $limit = (Get-Date).AddMinutes(3)
    while (-not (Test-Docker)) {
        if ((Get-Date) -gt $limit) {
            Write-Host "Docker chưa sẵn sàng. Mở Docker Desktop, đợi 'Engine running' rồi chạy lại." -ForegroundColor Red
            Stop-Run 1
        }
        Start-Sleep -Seconds 3
    }
}

if ($Mode -eq "build") { docker compose up -d --build } else { docker compose up -d }
if ($LASTEXITCODE -ne 0) {
    Write-Host "Không bật được server, xem lỗi ở trên." -ForegroundColor Red
    Stop-Run 1
}

Write-Host "Đang đợi server sẵn sàng..."
$limit = (Get-Date).AddSeconds(90)
$ready = $false
while (-not $ready -and (Get-Date) -lt $limit) {
    try {
        Invoke-RestMethod "http://localhost:8080/api/v1/health" -TimeoutSec 3 | Out-Null
        $ready = $true
    } catch { Start-Sleep -Seconds 1 }
}
if (-not $ready) {
    Write-Host "Server chưa trả lời sau 90 giây. Xem log: docker compose logs backend" -ForegroundColor Red
    Stop-Run 1
}

# IP của card mạng đang có đường ra (Wi-Fi/LAN), bỏ qua card ảo của WSL
$lan = Get-NetIPConfiguration | Where-Object { $_.IPv4DefaultGateway } | Select-Object -First 1
$ip = if ($lan) { @($lan.IPv4Address)[0].IPAddress } else { $null }

Write-Host ""
Write-Host "  SERVER ĐÃ CHẠY (Ctrl + click để mở)" -ForegroundColor Green
Write-Host ""
Write-Host "  Web Thu ngân : http://localhost:8080/"
Write-Host "  Swagger      : http://localhost:8080/swagger-ui.html"
if ($ip) {
    Write-Host "  Máy khác     : http://${ip}:8080/   (cùng Wi-Fi)"
    Write-Host "  App điện thoại: Sơ đồ bàn -> bấm dòng có ⚙ -> nhập ${ip} -> Kết nối server"
}
Write-Host ""
Write-Host "  Xem log: docker compose logs -f backend     Tắt: docker compose stop"
Write-Host ""
Stop-Run 0
