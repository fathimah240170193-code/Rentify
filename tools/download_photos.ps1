# Mengunduh foto asli (lisensi bebas, Wikimedia Commons) untuk 18 barang contoh.
# Jalankan dari folder proyek:  powershell -ExecutionPolicy Bypass -File tools\download_photos.ps1
# Foto disimpan ke app\src\main\assets\seed\seed_01.jpg ... seed_18.jpg (menimpa ilustrasi lama).

[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$ua = 'RentifyStudentApp/1.0 (student project)'
$outDir = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\app\src\main\assets\seed'))
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir | Out-Null }

# Urutan HARUS sama dengan daftar barang (seed_01 .. seed_18). Ubah kata kunci jika hasilnya kurang cocok.
$terms = @(
  'Sony Alpha 6400',            # 01 Kamera Mirrorless Sony A6400
  'Canon EOS 700D',             # 02 Kamera DSLR Canon 700D
  'GoPro Hero action camera',   # 03 Action Cam GoPro
  'dome tent camping',          # 04 Tenda Dome 4 Orang
  'large family camping tent',  # 05 Tenda Family 6 Orang
  'hiking backpack',            # 06 Carrier 60L
  'folding bicycle',            # 07 Sepeda Lipat
  'video projector',            # 08 Proyektor Mini 4K
  'portable bluetooth speaker', # 09 Speaker Bluetooth
  'PA speaker sound system',    # 10 Paket Sound System
  'DJI Mavic Mini drone',       # 11 Drone Mini
  'gaming laptop',              # 12 Laptop Gaming
  'MacBook Pro laptop',         # 13 Laptop Editing
  'projector screen tripod',    # 14 Proyektor + Layar
  'cordless drill',             # 15 Bor Listrik
  'angle grinder',              # 16 Gerinda
  'folding chairs',             # 17 Kursi Lipat
  'event marquee tent'          # 18 Tenda Pesta
)

function Get-Json($url) {
  for ($try = 1; $try -le 3; $try++) {
    try { return Invoke-RestMethod -Uri $url -UserAgent $ua } catch { Start-Sleep -Seconds (3 * $try) }
  }
  return $null
}

$credits = @()
for ($i = 0; $i -lt $terms.Count; $i++) {
  $id = 'seed_{0:D2}' -f ($i + 1)
  $q = [uri]::EscapeDataString($terms[$i] + ' filetype:bitmap')
  $api = "https://commons.wikimedia.org/w/api.php?action=query&format=json&generator=search&gsrnamespace=6&gsrlimit=15&gsrsearch=$q&prop=imageinfo&iiprop=url|mime|size|extmetadata&iiurlwidth=640"
  $res = Get-Json $api
  if (-not $res -or -not $res.query) { Write-Host "[$id] GAGAL mencari '$($terms[$i])' (ilustrasi lama dipertahankan)" -ForegroundColor Yellow; continue }

  $pages = @($res.query.pages.PSObject.Properties | ForEach-Object { $_.Value }) | Sort-Object index
  $pick = $pages | Where-Object {
    $_.imageinfo -and $_.imageinfo[0].mime -eq 'image/jpeg' -and $_.imageinfo[0].thumburl -and $_.imageinfo[0].width -ge 640
  } | Select-Object -First 1
  if (-not $pick) { Write-Host "[$id] Tidak ada foto cocok untuk '$($terms[$i])'" -ForegroundColor Yellow; continue }

  $info = $pick.imageinfo[0]
  $file = Join-Path $outDir "$id.jpg"
  try {
    Invoke-WebRequest -Uri $info.thumburl -OutFile $file -UserAgent $ua
    $artist = ''; $lic = ''
    if ($info.extmetadata.Artist) { $artist = ($info.extmetadata.Artist.value -replace '<[^>]+>', '').Trim() }
    if ($info.extmetadata.LicenseShortName) { $lic = $info.extmetadata.LicenseShortName.value }
    $kb = [math]::Round((Get-Item $file).Length / 1KB)
    Write-Host ("[{0}] {1}  ->  {2} ({3} KB)" -f $id, $terms[$i], $pick.title, $kb) -ForegroundColor Green
    $credits += "$id.jpg | $($pick.title) | $artist | $lic | $($info.descriptionurl)"
  } catch {
    Write-Host "[$id] GAGAL mengunduh foto" -ForegroundColor Yellow
  }
  Start-Sleep -Seconds 2
}

Set-Content -Path (Join-Path $PSScriptRoot 'credits.txt') -Value $credits -Encoding UTF8
Write-Host "`nSelesai. Kredit foto ada di tools\credits.txt" -ForegroundColor Cyan
