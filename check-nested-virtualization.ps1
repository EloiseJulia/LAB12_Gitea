# 检测嵌套式虚拟化支持脚本
# 使用方法: .\check-nested-virtualization.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "嵌套式虚拟化检测工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 方法 1: 检查 CPU 是否支持虚拟化
Write-Host "[1/4] 检查 CPU 虚拟化支持..." -ForegroundColor Yellow
$cpuInfo = Get-WmiObject -Class Win32_Processor
$cpuName = $cpuInfo.Name
$supportsVTx = $cpuInfo.VirtualizationFirmwareEnabled
$supportsSLAT = $cpuInfo.SecondLevelAddressTranslationExtensions

Write-Host "CPU: $cpuName" -ForegroundColor White
if ($supportsVTx) {
    Write-Host "✓ CPU 支持虚拟化 (VT-x/AMD-V)" -ForegroundColor Green
} else {
    Write-Host "✗ CPU 可能不支持虚拟化" -ForegroundColor Red
}

if ($supportsSLAT) {
    Write-Host "✓ CPU 支持 SLAT (二级地址转换)" -ForegroundColor Green
} else {
    Write-Host "✗ CPU 不支持 SLAT" -ForegroundColor Yellow
    Write-Host "  注意: Hyper-V 需要 SLAT 支持" -ForegroundColor Yellow
}
Write-Host ""

# 方法 2: 检查 Hyper-V 功能
Write-Host "[2/4] 检查 Hyper-V 功能..." -ForegroundColor Yellow
$hyperVFeature = Get-WindowsOptionalFeature -Online -FeatureName Microsoft-Hyper-V-All -ErrorAction SilentlyContinue

if ($hyperVFeature) {
    if ($hyperVFeature.State -eq "Enabled") {
        Write-Host "✓ Hyper-V 已启用" -ForegroundColor Green
    } else {
        Write-Host "○ Hyper-V 未启用 (但可以启用)" -ForegroundColor Yellow
    }
} else {
    Write-Host "○ 无法检测 Hyper-V 状态" -ForegroundColor Yellow
}
Write-Host ""

# 方法 3: 检查是否在虚拟机中运行
Write-Host "[3/4] 检查是否在虚拟机中运行..." -ForegroundColor Yellow
$computerSystem = Get-WmiObject -Class Win32_ComputerSystem
$manufacturer = $computerSystem.Manufacturer
$model = $computerSystem.Model

Write-Host "制造商: $manufacturer" -ForegroundColor White
Write-Host "型号: $model" -ForegroundColor White

$vmIndicators = @("VMware", "VirtualBox", "Microsoft Corporation", "Xen", "QEMU", "KVM", "Parallels")
$isVM = $false
foreach ($indicator in $vmIndicators) {
    if ($manufacturer -like "*$indicator*" -or $model -like "*$indicator*") {
        $isVM = $true
        break
    }
}

# 检查其他虚拟机特征
$bios = Get-WmiObject -Class Win32_BIOS
if ($bios.SerialNumber -like "*VMware*" -or $bios.SerialNumber -like "*VirtualBox*") {
    $isVM = $true
}

if ($isVM) {
    Write-Host "⚠ 检测到在虚拟机中运行" -ForegroundColor Yellow
    Write-Host "  嵌套式虚拟化需要主机和虚拟机都支持" -ForegroundColor Yellow
} else {
    Write-Host "✓ 似乎不在虚拟机中运行（物理机）" -ForegroundColor Green
}
Write-Host ""

# 方法 4: 检查嵌套式虚拟化状态（如果在 Hyper-V 虚拟机中）
Write-Host "[4/4] 检查嵌套式虚拟化配置..." -ForegroundColor Yellow

# 尝试使用 PowerShell 检查 Hyper-V 嵌套虚拟化
try {
    $vmProcessor = Get-VMProcessor -VMName $env:COMPUTERNAME -ErrorAction SilentlyContinue
    if ($vmProcessor) {
        if ($vmProcessor.ExposeVirtualizationExtensions) {
            Write-Host "✓ 嵌套式虚拟化已启用" -ForegroundColor Green
        } else {
            Write-Host "○ 嵌套式虚拟化未启用" -ForegroundColor Yellow
            Write-Host "  可以在 Hyper-V 管理器中启用" -ForegroundColor Yellow
        }
    } else {
        # 尝试检查系统信息
        $systemInfo = systeminfo | Select-String "Hyper-V"
        if ($systemInfo) {
            Write-Host "○ 检测到 Hyper-V 环境" -ForegroundColor Yellow
            Write-Host "  需要 Hyper-V 管理器检查嵌套虚拟化状态" -ForegroundColor Yellow
        } else {
            Write-Host "○ 无法自动检测嵌套虚拟化状态" -ForegroundColor Yellow
        }
    }
} catch {
    Write-Host "○ 无法检查嵌套虚拟化配置（可能需要管理员权限）" -ForegroundColor Yellow
}
Write-Host ""

# 方法 5: 使用 systeminfo 获取详细信息
Write-Host "[额外信息] 系统虚拟化信息..." -ForegroundColor Yellow
$systemInfo = systeminfo | Select-String -Pattern "Hyper-V|虚拟化|Virtualization"
if ($systemInfo) {
    $systemInfo | ForEach-Object { Write-Host "  $_" -ForegroundColor White }
} else {
    Write-Host "  未找到相关虚拟化信息" -ForegroundColor Gray
}
Write-Host ""

# 总结和建议
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "检测总结" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

if ($isVM) {
    Write-Host "⚠ 你在虚拟机中运行" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "要启用嵌套式虚拟化，需要：" -ForegroundColor Yellow
    Write-Host "1. 主机 CPU 支持虚拟化" -ForegroundColor White
    Write-Host "2. 主机 BIOS/UEFI 中启用虚拟化" -ForegroundColor White
    Write-Host "3. 在主机 Hyper-V 中为你的虚拟机启用嵌套虚拟化：" -ForegroundColor White
    Write-Host "   Set-VMProcessor -VMName '你的虚拟机名' -ExposeVirtualizationExtensions `$true" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "或者使用 VMware/VirtualBox 的嵌套虚拟化选项" -ForegroundColor White
} else {
    Write-Host "✓ 你在物理机上运行" -ForegroundColor Green
    Write-Host ""
    Write-Host "要使用 Docker Desktop，需要：" -ForegroundColor Yellow
    Write-Host "1. 在 BIOS/UEFI 中启用虚拟化 (Intel VT-x 或 AMD-V)" -ForegroundColor White
    Write-Host "2. 启用 Hyper-V 或 WSL2" -ForegroundColor White
    Write-Host "3. 安装 Docker Desktop" -ForegroundColor White
}
Write-Host ""

# 提供快速检测命令
Write-Host "快速检测命令：" -ForegroundColor Cyan
Write-Host "  # 检查虚拟化是否在 BIOS 中启用" -ForegroundColor Gray
Write-Host "  systeminfo | findstr /C:'Hyper-V'" -ForegroundColor White
Write-Host ""
Write-Host "  # 检查 CPU 虚拟化支持（需要管理员权限）" -ForegroundColor Gray
Write-Host "  Get-WmiObject -Class Win32_Processor | Select-Object Name, VirtualizationFirmwareEnabled" -ForegroundColor White
Write-Host ""

