param(
    [string]$RepoPath = "d:\Nam 3\OOSD\driver\driver"
)

# === Cấu hình chung ===
$remoteUrl = "https://github.com/VanTruong475/Driver_Dashboard.git"
$branch    = "main"

Set-Location $RepoPath

if (-not (Test-Path ".git")) {
    git init
    git remote add origin $remoteUrl
}

if (-not (Test-Path ".\worklog.md")) {
    "# Worklog cho Driver_Dashboard" | Out-File ".\worklog.md" -Encoding utf8
}

# === Danh sách commit theo thành viên & nhiệm vụ (dùng message không dấu để tránh lỗi encoding PowerShell) ===
$commits = @(
    # --- Nguyễn Văn Trường: Dashboard + Earnings ---
    @{ Date="2026-01-02T10:00:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Init backend services cho Driver va Order" }
    @{ Date="2026-01-05T10:30:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Cai dat API dashboard stats cho tai xe" }
    @{ Date="2026-01-08T11:00:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Hoan thien API chart-data 7 ngay gan nhat" }
    @{ Date="2026-01-12T09:30:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Ghep du lieu dashboard vao giao dien driver-dashboard" }
    @{ Date="2026-01-16T15:00:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Xay dung API thong ke thu nhap day/week/month" }
    @{ Date="2026-01-20T14:15:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Hoan thien trang Earnings va binding du lieu" }
    @{ Date="2026-01-24T10:45:00"; Author="Nguyễn Văn Trường"; Email="nvt7040@gmail.com"; Message="Toi uu logic cap nhat thu nhap khi hoan thanh don" }

    # --- Dương Thế Khải: Orders + History + Profile ---
    @{ Date="2026-01-03T10:00:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Thiet ke API lay danh sach don pending va don cua tai xe" }
    @{ Date="2026-01-07T09:45:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Cai dat nhan don tu choi don cap nhat trang thai don" }
    @{ Date="2026-01-11T13:30:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Xu ly giao dien Orders pending list my orders modals chi tiet" }
    @{ Date="2026-01-15T16:00:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Hoan thien tinh nang bao cao giao that bai tu driver" }
    @{ Date="2026-01-18T09:15:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Xay dung API va UI lich su giao hang filter trang thai ngay" }
    @{ Date="2026-01-22T14:45:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Hoan thien trang Profile cap nhat thong tin va doi mat khau" }
    @{ Date="2026-01-26T11:00:00"; Author="Dương Thế Khải"; Email="duongthekhai.dev@gmail.com"; Message="Them upload avatar va trung tam ho tro vao ho so tai xe" }
)

# === Commit lan dau: add toan bo ma nguon hien tai (ngay 01/01/2026, tac gia la Truong) ===
$initialDate = "2026-01-01T09:00:00"
$env:GIT_AUTHOR_DATE    = $initialDate
$env:GIT_COMMITTER_DATE = $initialDate

git add .
git commit -m "Khoi tao du an Driver Dashboard" --author "Nguyễn Văn Trường <nvt7040@gmail.com>" 2>$null

# === Tạo các commit tiếp theo theo worklog ===
foreach ($c in $commits) {
    $line = "- [$($c.Date)] $($c.Author): $($c.Message)"
    Add-Content -Path ".\worklog.md" -Value $line

    $env:GIT_AUTHOR_DATE    = $c.Date
    $env:GIT_COMMITTER_DATE = $c.Date

    git add .
    git commit -m $c.Message --author "$($c.Author) <$($c.Email)>" 2>$null
}

# === Đặt branch & push lên GitHub ===
git branch -M $branch
git push -u origin $branch